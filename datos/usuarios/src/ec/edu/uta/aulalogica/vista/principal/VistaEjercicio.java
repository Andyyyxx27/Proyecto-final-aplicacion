package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Ejercicio;
import ec.edu.uta.aulalogica.modelo.EjercicioCodigo;
import ec.edu.uta.aulalogica.modelo.EjercicioFrase;
import ec.edu.uta.aulalogica.modelo.EjercicioOpcion;
import ec.edu.uta.aulalogica.modelo.PlantillaHuecos;
import ec.edu.uta.aulalogica.vista.Html;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.componentes.WrapLayout;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Vista de un ejercicio: muestra las opciones o los huecos y recoge la respuesta.
 * La vista NO decide si es correcta; eso lo hace ProgresoServicio.
 */
public abstract class VistaEjercicio extends JPanel {

    protected final Runnable alCambiar;
    protected boolean bloqueado;

    protected VistaEjercicio(Runnable alCambiar) {
        this.alCambiar = alCambiar;
        setOpaque(false);
    }

    public abstract boolean estaRespondido();

    public abstract List<String> respuestas();

    /** Bloquea la edición y colorea según el resultado (solo en la práctica). */
    public abstract void mostrarResultado(boolean correcta);

    public void enfocar() {
    }

    public static VistaEjercicio crear(Ejercicio e, Runnable alCambiar, Random azar) {
        return switch (e.getTipo()) {
            case OPCION -> new VistaOpcion((EjercicioOpcion) e, alCambiar, azar);
            case CODIGO -> new VistaCodigo((EjercicioCodigo) e, alCambiar);
            case FRASE -> new VistaFrase((EjercicioFrase) e, alCambiar, azar);
        };
    }

    private static void propagarMouse(Component c, MouseAdapter m) {
        c.addMouseListener(m);
        if (c instanceof Container cont) {
            for (Component hijo : cont.getComponents()) {
                propagarMouse(hijo, m);
            }
        }
    }

    // ===================================================== opción múltiple

    private static final class VistaOpcion extends VistaEjercicio {
        private final EjercicioOpcion ejercicio;
        private final List<Integer> orden = new ArrayList<>();
        private final List<FilaOpcion> filas = new ArrayList<>();
        private int elegida = -1;

        VistaOpcion(EjercicioOpcion e, Runnable alCambiar, Random azar) {
            super(alCambiar);
            this.ejercicio = e;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            for (int i = 0; i < e.getOpciones().size(); i++) {
                orden.add(i);
            }
            Collections.shuffle(orden, azar);
            for (int k = 0; k < orden.size(); k++) {
                int original = orden.get(k);
                FilaOpcion f = new FilaOpcion((char) ('A' + k), e.getOpciones().get(original), () -> elegir(original));
                f.setAlignmentX(Component.LEFT_ALIGNMENT);
                filas.add(f);
                add(f);
                add(Box.createVerticalStrut(10));
                String tecla1 = String.valueOf(k + 1);
                String tecla2 = String.valueOf((char) ('A' + k));
                for (String tecla : new String[]{tecla1, tecla2}) {
                    getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), "opcion" + k);
                }
                getActionMap().put("opcion" + k, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent ev) {
                        elegir(original);
                    }
                });
            }
        }

        private void elegir(int original) {
            if (bloqueado) {
                return;
            }
            elegida = original;
            for (int k = 0; k < filas.size(); k++) {
                filas.get(k).estado = orden.get(k) == original ? FilaOpcion.ELEGIDA : FilaOpcion.NORMAL;
                filas.get(k).repaint();
            }
            alCambiar.run();
        }

        @Override
        public boolean estaRespondido() {
            return elegida >= 0;
        }

        @Override
        public List<String> respuestas() {
            return List.of(String.valueOf(elegida));
        }

        @Override
        public void mostrarResultado(boolean correcta) {
            bloqueado = true;
            for (int k = 0; k < filas.size(); k++) {
                int original = orden.get(k);
                FilaOpcion f = filas.get(k);
                if (original == ejercicio.getCorrecta()) {
                    f.estado = FilaOpcion.CORRECTA;
                } else if (original == elegida) {
                    f.estado = FilaOpcion.INCORRECTA;
                } else {
                    f.estado = FilaOpcion.APAGADA;
                }
                f.setCursor(Cursor.getDefaultCursor());
                f.repaint();
            }
        }
    }

    /** Una opción (A, B, C, D) que se puede elegir. */
    private static final class FilaOpcion extends JPanel {
        static final int NORMAL = 0;
        static final int ELEGIDA = 1;
        static final int CORRECTA = 2;
        static final int INCORRECTA = 3;
        static final int APAGADA = 4;

        int estado = NORMAL;
        boolean encima;
        private final char letra;

        FilaOpcion(char letra, String texto, Runnable accion) {
            super(new BorderLayout(14, 0));
            this.letra = letra;
            setOpaque(false);
            setBorder(new EmptyBorder(13, 14, 13, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JComponent insignia = new JComponent() {
                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(30, 30);
                }

                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Tema.suavizar(g);
                    Color fondo = switch (estado) {
                        case ELEGIDA -> Tema.MORADO;
                        case CORRECTA -> Tema.EXITO_OSCURO;
                        case INCORRECTA -> new Color(0xDC2626);
                        default -> Tema.PANEL_3;
                    };
                    int y = (getHeight() - 30) / 2;
                    g.setColor(fondo);
                    g.fill(new Ellipse2D.Float(0, y, 30, 30));
                    g.setColor(Color.WHITE);
                    g.setFont(Tema.fuente(Font.BOLD, 13.5f));
                    FontMetrics fm = g.getFontMetrics();
                    String s = String.valueOf(letra);
                    g.drawString(s, (30 - fm.stringWidth(s)) / 2f, y + (30 - fm.getHeight()) / 2f + fm.getAscent());
                    g.dispose();
                }
            };
            JPanel izquierda = new JPanel(new BorderLayout());
            izquierda.setOpaque(false);
            izquierda.add(insignia, BorderLayout.NORTH);
            add(izquierda, BorderLayout.WEST);
            add(Textos.rico(texto, 15f, Font.PLAIN, Tema.TEXTO), BorderLayout.CENTER);
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    accion.run();
                }
            };
            propagarMouse(this, m);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16);
            Color fondo;
            Color borde;
            switch (estado) {
                case ELEGIDA -> {
                    fondo = new Color(0x2B2161);
                    borde = Tema.MORADO;
                }
                case CORRECTA -> {
                    fondo = new Color(0x0F3B30);
                    borde = Tema.EXITO;
                }
                case INCORRECTA -> {
                    fondo = new Color(0x3F1820);
                    borde = Tema.ERROR;
                }
                case APAGADA -> {
                    fondo = Tema.PANEL;
                    borde = Tema.BORDE;
                }
                default -> {
                    fondo = encima ? Tema.PANEL_3 : Tema.PANEL_2;
                    borde = encima ? Tema.alfa(Tema.MORADO, 160) : Tema.BORDE;
                }
            }
            g.setColor(fondo);
            g.fill(forma);
            g.setColor(borde);
            g.setStroke(new BasicStroke(estado == NORMAL ? 1.2f : 2f));
            g.draw(forma);
            g.dispose();
        }
    }

    // ===================================================== completar código

    private static final class VistaCodigo extends VistaEjercicio {
        private final List<CampoHueco> campos = new ArrayList<>();

        VistaCodigo(EjercicioCodigo e, Runnable alCambiar) {
            super(alCambiar);
            setLayout(new BorderLayout());
            JPanel editor = new JPanel() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Tema.suavizar(g);
                    g.setColor(Tema.CODIGO);
                    g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 16, 16));
                    g.setColor(Tema.BORDE);
                    g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1.5f, getHeight() - 1.5f, 16, 16));
                    g.dispose();
                }
            };
            editor.setOpaque(false);
            editor.setLayout(new BoxLayout(editor, BoxLayout.Y_AXIS));
            editor.setBorder(new EmptyBorder(14, 6, 14, 18));
            Font mono = Tema.mono(15.5f);
            int numero = 1;
            DocumentListener oyente = new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent ev) {
                    alCambiar.run();
                }

                @Override
                public void removeUpdate(DocumentEvent ev) {
                    alCambiar.run();
                }

                @Override
                public void changedUpdate(DocumentEvent ev) {
                    alCambiar.run();
                }
            };
            for (List<PlantillaHuecos.Parte> linea : e.getPlantilla().getLineas()) {
                JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                fila.setOpaque(false);
                fila.setAlignmentX(Component.LEFT_ALIGNMENT);
                JLabel num = new JLabel(String.format("%3d", numero++));
                num.setFont(mono);
                num.setForeground(Tema.TEXTO_3);
                num.setBorder(new EmptyBorder(0, 0, 0, 16));
                fila.add(num);
                for (PlantillaHuecos.Parte parte : linea) {
                    if (parte.esHueco()) {
                        CampoHueco c = new CampoHueco(e.getPlantilla().largoMaximo(parte.hueco()), mono);
                        c.getDocument().addDocumentListener(oyente);
                        campos.add(c);
                        fila.add(c);
                    } else {
                        JLabel l = new JLabel("<html>" + Html.resaltarJava(parte.texto(), true) + "</html>");
                        l.setFont(mono);
                        fila.add(l);
                    }
                }
                fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height + 4));
                editor.add(fila);
                editor.add(Box.createVerticalStrut(3));
            }
            JScrollPane sp = PanelScroll.envolver(editor);
            sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            sp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
            add(sp, BorderLayout.CENTER);
            JLabel ayuda = Textos.etiqueta("Escribe en los espacios vacíos. Usa Tab para pasar al siguiente y Enter para verificar.",
                    12.5f, Font.PLAIN, Tema.TEXTO_3);
            ayuda.setBorder(new EmptyBorder(10, 4, 0, 0));
            add(ayuda, BorderLayout.SOUTH);
        }

        @Override
        public boolean estaRespondido() {
            for (CampoHueco c : campos) {
                if (c.getText().isBlank()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public List<String> respuestas() {
            List<String> r = new ArrayList<>();
            for (CampoHueco c : campos) {
                r.add(c.getText());
            }
            return r;
        }

        @Override
        public void mostrarResultado(boolean correcta) {
            bloqueado = true;
            for (CampoHueco c : campos) {
                c.setEditable(false);
                c.resultado = correcta ? 1 : 2;
                c.repaint();
            }
        }

        @Override
        public void enfocar() {
            if (!campos.isEmpty()) {
                campos.get(0).requestFocusInWindow();
            }
        }
    }

    /** Campo de texto para un hueco del código. */
    private static final class CampoHueco extends JTextField {
        int resultado;

        CampoHueco(int largo, Font fuente) {
            super(Math.max(3, largo + 1));
            setFont(fuente);
            setOpaque(false);
            setForeground(Tema.TEXTO);
            setCaretColor(Tema.MORADO_CLARO);
            setSelectionColor(Tema.alfa(Tema.MORADO, 130));
            setSelectedTextColor(Tema.TEXTO);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(3, 6, 3, 6));
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(1, 1, getWidth() - 2f, getHeight() - 2f, 8, 8);
            Color fondo = switch (resultado) {
                case 1 -> new Color(0x0F3B30);
                case 2 -> new Color(0x3F1820);
                default -> Tema.PANEL_2;
            };
            Color borde = switch (resultado) {
                case 1 -> Tema.EXITO;
                case 2 -> Tema.ERROR;
                default -> isFocusOwner() ? Tema.MORADO_CLARO : Tema.MORADO;
            };
            g.setColor(fondo);
            g.fill(forma);
            g.setColor(borde);
            if (resultado == 0 && !isFocusOwner() && getText().isEmpty()) {
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                        new float[]{4f, 4f}, 0f));
            } else {
                g.setStroke(new BasicStroke(1.6f));
            }
            g.draw(forma);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ===================================================== completar frase

    private static final class VistaFrase extends VistaEjercicio {
        private final List<HuecoFrase> huecos = new ArrayList<>();
        private final List<ChipPalabra> chips = new ArrayList<>();

        VistaFrase(EjercicioFrase e, Runnable alCambiar, Random azar) {
            super(alCambiar);
            setLayout(new BorderLayout(0, 18));
            Font fuente = Tema.fuente(Font.PLAIN, 18f);
            List<String> banco = e.bancoMezclado(azar);
            FontMetrics fm = getFontMetrics(Tema.fuente(Font.BOLD, 16f));
            int anchoHueco = 60;
            for (String palabra : banco) {
                anchoHueco = Math.max(anchoHueco, fm.stringWidth(palabra) + 34);
            }

            JPanel frase = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 8));
            frase.setOpaque(false);
            WrapLayout.vigilar(frase);
            for (List<PlantillaHuecos.Parte> linea : e.getPlantilla().getLineas()) {
                for (PlantillaHuecos.Parte parte : linea) {
                    if (parte.esHueco()) {
                        HuecoFrase h = new HuecoFrase(anchoHueco, this::devolver);
                        huecos.add(h);
                        frase.add(h);
                    } else {
                        for (String palabra : parte.texto().strip().split("\\s+")) {
                            if (palabra.isEmpty()) {
                                continue;
                            }
                            JLabel l = new JLabel(palabra.replace("`", ""));
                            boolean esCodigo = palabra.startsWith("`") || palabra.endsWith("`");
                            l.setFont(esCodigo ? Tema.mono(17f) : fuente);
                            l.setForeground(esCodigo ? new Color(0xC4B5FD) : Tema.TEXTO);
                            frase.add(l);
                        }
                    }
                }
            }
            add(frase, BorderLayout.NORTH);

            JPanel bancoPanel = new JPanel(new BorderLayout(0, 10));
            bancoPanel.setOpaque(false);
            bancoPanel.add(Textos.etiqueta("Toca las palabras para completar (toca un espacio lleno para quitarla):",
                    12.5f, Font.PLAIN, Tema.TEXTO_3), BorderLayout.NORTH);
            JPanel fichas = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 10));
            fichas.setOpaque(false);
            WrapLayout.vigilar(fichas);
            for (String palabra : banco) {
                ChipPalabra c = new ChipPalabra(palabra, this::colocar);
                chips.add(c);
                fichas.add(c);
            }
            bancoPanel.add(fichas, BorderLayout.CENTER);
            add(bancoPanel, BorderLayout.CENTER);
        }

        private void colocar(ChipPalabra chip) {
            if (bloqueado || chip.usada) {
                return;
            }
            for (HuecoFrase h : huecos) {
                if (h.chip == null) {
                    h.chip = chip;
                    chip.usada = true;
                    h.repaint();
                    chip.repaint();
                    alCambiar.run();
                    return;
                }
            }
        }

        private void devolver(HuecoFrase h) {
            if (bloqueado || h.chip == null) {
                return;
            }
            h.chip.usada = false;
            h.chip.repaint();
            h.chip = null;
            h.repaint();
            alCambiar.run();
        }

        @Override
        public boolean estaRespondido() {
            for (HuecoFrase h : huecos) {
                if (h.chip == null) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public List<String> respuestas() {
            List<String> r = new ArrayList<>();
            for (HuecoFrase h : huecos) {
                r.add(h.chip == null ? "" : h.chip.palabra);
            }
            return r;
        }

        @Override
        public void mostrarResultado(boolean correcta) {
            bloqueado = true;
            for (HuecoFrase h : huecos) {
                h.resultado = correcta ? 1 : 2;
                h.setCursor(Cursor.getDefaultCursor());
                h.repaint();
            }
            for (ChipPalabra c : chips) {
                c.setCursor(Cursor.getDefaultCursor());
            }
        }
    }

    /** Espacio vacío de la frase. */
    private static final class HuecoFrase extends JComponent {
        ChipPalabra chip;
        int resultado;
        private final int ancho;

        HuecoFrase(int ancho, java.util.function.Consumer<HuecoFrase> alQuitar) {
            this.ancho = ancho;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alQuitar.accept(HuecoFrase.this);
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(ancho, 40);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            if (chip == null) {
                g.setColor(Tema.alfa(Tema.MORADO, 40));
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g.setColor(Tema.MORADO);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                        new float[]{5f, 4f}, 0f));
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
            } else {
                Color fondo = resultado == 1 ? new Color(0x0F3B30) : (resultado == 2 ? new Color(0x3F1820) : new Color(0x2B2161));
                Color borde = resultado == 1 ? Tema.EXITO : (resultado == 2 ? Tema.ERROR : Tema.MORADO);
                g.setColor(fondo);
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g.setColor(borde);
                g.setStroke(new BasicStroke(1.8f));
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g.setColor(Tema.TEXTO);
                g.setFont(Tema.fuente(Font.BOLD, 16f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(chip.palabra, (w - fm.stringWidth(chip.palabra)) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
            }
            g.dispose();
        }
    }

    /** Palabra del banco que se puede colocar en un hueco. */
    private static final class ChipPalabra extends JComponent {
        final String palabra;
        boolean usada;
        boolean encima;

        ChipPalabra(String palabra, java.util.function.Consumer<ChipPalabra> alElegir) {
            this.palabra = palabra;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alElegir.accept(ChipPalabra.this);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(Tema.fuente(Font.BOLD, 16f));
            return new Dimension(fm.stringWidth(palabra) + 32, 42);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            if (usada) {
                g.setColor(Tema.PANEL);
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 4, 12, 12));
                g.setColor(Tema.BORDE);
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 4, 12, 12));
            } else {
                g.setColor(new Color(0x15112A));
                g.fill(new RoundRectangle2D.Float(1, 4, w - 2, h - 5, 12, 12));
                g.setColor(encima ? Tema.PANEL_3 : Tema.PANEL_2);
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 5, 12, 12));
                g.setColor(encima ? Tema.MORADO : Tema.BORDE);
                g.setStroke(new BasicStroke(1.3f));
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 5, 12, 12));
                g.setColor(Tema.TEXTO);
                g.setFont(Tema.fuente(Font.BOLD, 16f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(palabra, (w - fm.stringWidth(palabra)) / 2f, (h - 4 - fm.getHeight()) / 2f + fm.getAscent());
            }
            g.dispose();
        }
    }
}
