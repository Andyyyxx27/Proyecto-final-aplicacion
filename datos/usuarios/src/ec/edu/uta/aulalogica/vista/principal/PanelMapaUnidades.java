package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.gato.DibujanteGato;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** El camino de unidades al estilo Duolingo: nodos en zigzag que se desbloquean en orden. */
public class PanelMapaUnidades extends JPanel {

    public PanelMapaUnidades(VentanaPrincipal v) {
        super(new BorderLayout(0, 16));
        setOpaque(false);
        Usuario u = v.usuario();
        ProgresoServicio p = v.getProgreso();

        Tarjeta resumen = new Tarjeta(new BorderLayout(24, 0)).degradado(new Color(0x221A48), new Color(0x161B3D));
        resumen.relleno(18, 22, 18, 22);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Textos.etiqueta("Unidades", 24f, Font.BOLD, Tema.TEXTO));
        textos.add(Box.createVerticalStrut(4));
        textos.add(Textos.parrafo("Estudia la materia, resuelve la práctica y aprueba el examen final (70 %) para desbloquear la siguiente unidad.", 14f, Tema.TEXTO_2));
        resumen.add(textos, BorderLayout.CENTER);
        JPanel avance = new JPanel();
        avance.setOpaque(false);
        avance.setLayout(new BoxLayout(avance, BoxLayout.Y_AXIS));
        avance.setPreferredSize(new Dimension(190, 60));
        avance.add(Textos.etiqueta(p.unidadesAprobadas(u) + " de " + p.getUnidades().size() + " aprobadas",
                14f, Font.BOLD, Tema.TEXTO));
        avance.add(Box.createVerticalStrut(8));
        BarraProgreso barra = new BarraProgreso(p.porcentajeTotal(u), 10);
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        avance.add(barra);
        avance.add(Box.createVerticalStrut(6));
        avance.add(Textos.etiqueta(Math.round(p.porcentajeTotal(u) * 100) + " % del curso", 12f, Font.PLAIN,
                Tema.TEXTO_2));
        resumen.add(avance, BorderLayout.EAST);
        add(resumen, BorderLayout.NORTH);

        Camino camino = new Camino(v);
        JScrollPane sp = PanelScroll.envolver(camino);
        add(sp, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(camino::enfocarActual));
    }

    /** El dibujo del camino con sus nodos. */
    private static final class Camino extends JComponent implements javax.swing.Scrollable {

        private enum Estado { BLOQUEADA, ACTUAL, DISPONIBLE, APROBADA }

        private static final double[] DESPLAZAMIENTO = {0, 80, 120, 80, 0, -80, -120, -80};
        private static final int RADIO = 36;
        private static final int PASO = 136;

        private final VentanaPrincipal v;
        private final List<Unidad> unidades;
        private final List<Estado> estados = new ArrayList<>();
        private final List<Double> avances = new ArrayList<>();
        private Rectangle2D[] zonas = new Rectangle2D[0];
        private final Timer timer;
        private int encima = -1;
        private int sacudida = -1;
        private double inicioSacudida;
        private double t;

        Camino(VentanaPrincipal v) {
            this.v = v;
            this.unidades = v.getProgreso().getUnidades();
            Usuario u = v.usuario();
            ProgresoServicio p = v.getProgreso();
            Unidad actual = p.unidadActual(u);
            for (Unidad un : unidades) {
                Estado e;
                if (p.estaAprobada(u, un)) {
                    e = Estado.APROBADA;
                } else if (un == actual) {
                    e = Estado.ACTUAL;
                } else if (p.estaDesbloqueada(u, un)) {
                    e = Estado.DISPONIBLE;
                } else {
                    e = Estado.BLOQUEADA;
                }
                estados.add(e);
                avances.add(p.porcentajeUnidad(u, un));
            }
            setOpaque(false);
            timer = new Timer(33, e -> {
                t += 0.033;
                repaint();
            });
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int i = indiceEn(e.getX(), e.getY());
                    if (i != encima) {
                        encima = i;
                        setCursor(i >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = -1;
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    int i = indiceEn(e.getX(), e.getY());
                    if (i < 0) {
                        return;
                    }
                    if (estados.get(i) == Estado.BLOQUEADA) {
                        sacudida = i;
                        inicioSacudida = t;
                        v.irUnidad(unidades.get(i));
                    } else {
                        v.irUnidad(unidades.get(i));
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        @Override
        public void addNotify() {
            super.addNotify();
            timer.start();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        private double centro() {
            return Math.max(150, getWidth() * 0.27);
        }

        private double x(int i) {
            return centro() + DESPLAZAMIENTO[i % DESPLAZAMIENTO.length];
        }

        private double y(int i) {
            return 104 + i * PASO;
        }

        private int indiceEn(int mx, int my) {
            for (int i = 0; i < unidades.size(); i++) {
                if (i < zonas.length && zonas[i] != null && zonas[i].contains(mx, my)) {
                    return i;
                }
                double dx = mx - x(i);
                double dy = my - y(i);
                if (dx * dx + dy * dy <= (RADIO + 6) * (RADIO + 6)) {
                    return i;
                }
            }
            return -1;
        }

        void enfocarActual() {
            int i = estados.indexOf(Estado.ACTUAL);
            if (i > 0) {
                scrollRectToVisible(new Rectangle(0, (int) y(i) - 160, 10, 320));
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(520, (int) y(unidades.size() - 1) + 100);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 30;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return r.height - 60;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            zonas = new Rectangle2D[unidades.size()];

            // Conexiones
            for (int i = 0; i + 1 < unidades.size(); i++) {
                Path2D linea = new Path2D.Double();
                linea.moveTo(x(i), y(i));
                linea.curveTo(x(i), y(i) + PASO * 0.5, x(i + 1), y(i + 1) - PASO * 0.5, x(i + 1), y(i + 1));
                boolean abierta = estados.get(i + 1) != Estado.BLOQUEADA;
                if (abierta) {
                    g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setPaint(new GradientPaint(0, (float) y(i), Tema.alfa(Tema.MORADO, 200), 0,
                            (float) y(i + 1), Tema.alfa(Tema.AZUL, 200)));
                } else {
                    g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                            new float[]{2f, 14f}, 0f));
                    g.setColor(Tema.PANEL_3);
                }
                g.draw(linea);
            }

            for (int i = 0; i < unidades.size(); i++) {
                dibujarNodo(g, i);
            }
            g.dispose();
        }

        private void dibujarNodo(Graphics2D g, int i) {
            Unidad u = unidades.get(i);
            Estado e = estados.get(i);
            double cx = x(i);
            double cy = y(i);
            if (i == sacudida && t - inicioSacudida < 0.5) {
                cx += Math.sin((t - inicioSacudida) * 50) * 7 * (1 - (t - inicioSacudida) / 0.5);
            }
            double escala = i == encima ? 1.06 : 1.0;
            double r = RADIO * escala;

            Color claro;
            Color oscuro;
            Color labio;
            switch (e) {
                case APROBADA -> {
                    claro = Tema.EXITO;
                    oscuro = Tema.EXITO_OSCURO;
                    labio = new Color(0x047857);
                }
                case ACTUAL, DISPONIBLE -> {
                    claro = Tema.MORADO;
                    oscuro = Tema.AZUL;
                    labio = new Color(0x3B2A9E);
                }
                default -> {
                    claro = Tema.PANEL_3;
                    oscuro = Tema.PANEL_2;
                    labio = new Color(0x15112A);
                }
            }

            if (e == Estado.ACTUAL) {
                double fase = (t * 0.8) % 1.0;
                g.setColor(Tema.alfa(Tema.MORADO_CLARO, (int) (110 * (1 - fase))));
                g.setStroke(new BasicStroke(3f));
                double rr = r + 8 + fase * 16;
                g.draw(new Ellipse2D.Double(cx - rr, cy - rr, rr * 2, rr * 2));
            }
            if (e == Estado.ACTUAL || e == Estado.DISPONIBLE) {
                double ra = r + 9;
                g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Tema.PANEL_2);
                g.draw(new Ellipse2D.Double(cx - ra, cy - ra, ra * 2, ra * 2));
                double av = avances.get(i);
                if (av > 0) {
                    g.setColor(Tema.EXITO);
                    g.draw(new Arc2D.Double(cx - ra, cy - ra, ra * 2, ra * 2, 90, -360 * av, Arc2D.OPEN));
                }
            }

            g.setColor(labio);
            g.fill(new Ellipse2D.Double(cx - r, cy - r + 6, r * 2, r * 2));
            g.setPaint(new GradientPaint((float) (cx - r), (float) (cy - r), claro, (float) (cx + r),
                    (float) (cy + r), oscuro));
            g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g.setColor(new Color(255, 255, 255, e == Estado.BLOQUEADA ? 15 : 45));
            g.fill(new Ellipse2D.Double(cx - r * 0.7, cy - r * 0.85, r * 1.4, r * 0.75));

            if (e == Estado.APROBADA) {
                Iconos.pintar(g, Iconos.Tipo.CHECK, cx - 15, cy - 15, 30, Color.WHITE);
            } else if (e == Estado.BLOQUEADA) {
                Iconos.pintar(g, Iconos.Tipo.CANDADO, cx - 13, cy - 13, 26, Tema.TEXTO_3);
            } else {
                g.setColor(Color.WHITE);
                g.setFont(Tema.fuente(Font.BOLD, 24f));
                FontMetrics fm = g.getFontMetrics();
                String n = String.valueOf(u.getNumero());
                g.drawString(n, (float) (cx - fm.stringWidth(n) / 2.0), (float) (cy - fm.getHeight() / 2.0 + fm.getAscent()));
            }

            dibujarEtiqueta(g, i, cx, cy, e);
        }

        private void dibujarEtiqueta(Graphics2D g, int i, double cx, double cy, Estado e) {
            Unidad u = unidades.get(i);
            double lx = x(i) + RADIO + 30;
            double ancho = Math.min(380, getWidth() - lx - 14);
            if (ancho < 120) {
                return;
            }
            Font fTitulo = Tema.fuente(Font.BOLD, 15f);
            FontMetrics fmT = g.getFontMetrics(fTitulo);
            List<String> lineas = partir(u.getTitulo(), fmT, (int) ancho - 28);
            double alto = 52 + lineas.size() * fmT.getHeight();
            double ly = cy - alto / 2;
            RoundRectangle2D caja = new RoundRectangle2D.Double(lx, ly, ancho, alto, 16, 16);
            zonas[i] = caja.getBounds2D();
            boolean resaltada = i == encima;
            g.setColor(e == Estado.ACTUAL ? new Color(0x221A48) : Tema.PANEL);
            g.fill(caja);
            g.setStroke(new BasicStroke(resaltada || e == Estado.ACTUAL ? 1.6f : 1f));
            g.setColor(resaltada ? Tema.MORADO : (e == Estado.ACTUAL ? Tema.alfa(Tema.MORADO, 170) : Tema.BORDE));
            g.draw(caja);

            g.setFont(Tema.fuente(Font.BOLD, 11.5f));
            g.setColor(e == Estado.BLOQUEADA ? Tema.TEXTO_3 : (e == Estado.APROBADA ? Tema.EXITO : Tema.MORADO_CLARO));
            g.drawString(("UNIDAD " + u.getNumero()), (float) (lx + 14), (float) (ly + 22));
            g.setFont(fTitulo);
            g.setColor(e == Estado.BLOQUEADA ? Tema.TEXTO_2 : Tema.TEXTO);
            double yy = ly + 24 + fmT.getAscent();
            for (String l : lineas) {
                g.drawString(l, (float) (lx + 14), (float) yy);
                yy += fmT.getHeight();
            }
            g.setFont(Tema.fuente(Font.PLAIN, 12f));
            String estado = switch (e) {
                case APROBADA -> "Aprobada · mejor nota " + v.getProgreso().mejorNota(v.usuario(), u).orElse(0) + " %";
                case ACTUAL -> Math.round(avances.get(i) * 100) + " % completado · ¡estás aquí!";
                case DISPONIBLE -> Math.round(avances.get(i) * 100) + " % completado";
                default -> "Bloqueada · aprueba la unidad anterior";
            };
            g.setColor(e == Estado.BLOQUEADA ? Tema.TEXTO_3 : Tema.TEXTO_2);
            g.drawString(estado, (float) (lx + 14), (float) (ly + alto - 12));

            if (e == Estado.ACTUAL) {
                Mascota m = v.usuario().getMascota();
                DibujanteGato.Pose pose = new DibujanteGato.Pose();
                pose.respiracion = Math.sin(t * 2 * Math.PI / 3.2);
                pose.cola = Math.sin(t * 2 * Math.PI / 2.6) * 14;
                pose.mirarX = -0.6;
                pose.mirarY = 0.4;
                pose.rubor = 0.4;
                if ((t % 4.0) < 0.14) {
                    pose.expresion = DibujanteGato.Expresion.PARPADEO;
                } else if (m.vida() < 40) {
                    pose.expresion = DibujanteGato.Expresion.TRISTE;
                    pose.orejasCaidas = 0.5;
                }
                double tam = 72;
                DibujanteGato.dibujar(g, v.getGatos().tipoDe(m), pose, lx + ancho - tam - 6, ly - tam * 0.93, tam);
            }
        }

        private static List<String> partir(String texto, FontMetrics fm, int ancho) {
            List<String> lineas = new ArrayList<>();
            StringBuilder actual = new StringBuilder();
            for (String palabra : texto.split(" ")) {
                String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
                if (fm.stringWidth(prueba) > ancho && actual.length() > 0) {
                    lineas.add(actual.toString());
                    actual = new StringBuilder(palabra);
                } else {
                    actual = new StringBuilder(prueba);
                }
            }
            if (actual.length() > 0) {
                lineas.add(actual.toString());
            }
            return lineas;
        }
    }
}
