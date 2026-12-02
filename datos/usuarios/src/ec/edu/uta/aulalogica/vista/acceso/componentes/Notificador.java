package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Notificaciones flotantes ("toasts") en la esquina superior derecha de la ventana. */
public class Notificador {

    private static final int ANCHO = 330;
    private static final int ALTO = 82;
    private final JLayeredPane capa;
    private final List<Aviso> activos = new ArrayList<>();
    private int margenSuperior = 74;
    private int margenDerecho = 20;

    public Notificador(JFrame ventana) {
        this.capa = ventana.getLayeredPane();
        ventana.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reacomodar();
            }
        });
    }

    public void setMargenes(int superior, int derecho) {
        this.margenSuperior = superior;
        this.margenDerecho = derecho;
    }

    public void mostrar(String titulo, String texto, Iconos.Tipo icono, Color acento) {
        Aviso a = new Aviso(titulo, texto, icono, acento);
        activos.add(0, a);
        while (activos.size() > 3) {
            Aviso viejo = activos.remove(activos.size() - 1);
            capa.remove(viejo);
        }
        capa.add(a, JLayeredPane.POPUP_LAYER);
        reacomodar();
        a.iniciar();
    }

    private void reacomodar() {
        int y = margenSuperior;
        for (Aviso a : activos) {
            a.setBounds(capa.getWidth() - ANCHO - margenDerecho, y, ANCHO, ALTO);
            y += ALTO + 10;
        }
        capa.repaint();
    }

    private void quitar(Aviso a) {
        activos.remove(a);
        capa.remove(a);
        reacomodar();
    }

    private final class Aviso extends JComponent {
        private final String titulo;
        private final String texto;
        private final Iconos.Tipo icono;
        private final Color acento;
        private float opacidad;
        private long inicio;
        private final Timer timer;

        Aviso(String titulo, String texto, Iconos.Tipo icono, Color acento) {
            this.titulo = titulo;
            this.texto = texto;
            this.icono = icono;
            this.acento = acento;
            setOpaque(false);
            timer = new Timer(30, e -> avanzar());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    timer.stop();
                    quitar(Aviso.this);
                }
            });
        }

        void iniciar() {
            inicio = System.currentTimeMillis();
            timer.start();
        }

        private void avanzar() {
            long t = System.currentTimeMillis() - inicio;
            if (t < 250) {
                opacidad = t / 250f;
            } else if (t < 3600) {
                opacidad = 1f;
            } else if (t < 4100) {
                opacidad = 1f - (t - 3600) / 500f;
            } else {
                timer.stop();
                quitar(this);
                return;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, opacidad))));
            int w = getWidth();
            int h = getHeight();
            g.setColor(new Color(0, 0, 0, 90));
            g.fill(new RoundRectangle2D.Float(2, 4, w - 3, h - 4, 16, 16));
            RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, w - 2, h - 5, 16, 16);
            g.setColor(Tema.PANEL_2);
            g.fill(forma);
            g.setColor(Tema.alfa(acento, 160));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(forma);
            g.setColor(Tema.alfa(acento, 60));
            g.fill(new Ellipse2D.Float(14, (h - 5 - 40) / 2f, 40, 40));
            Iconos.pintar(g, icono, 24, (h - 5 - 20) / 2.0, 20, acento);
            g.setColor(Tema.TEXTO);
            g.setFont(Tema.fuente(Font.BOLD, 14f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(recortar(titulo, fm, w - 80), 66, 28);
            g.setColor(Tema.TEXTO_2);
            g.setFont(Tema.fuente(Font.PLAIN, 12.5f));
            fm = g.getFontMetrics();
            int y = 47;
            for (String linea : dosLineas(texto, fm, w - 80)) {
                g.drawString(linea, 66, y);
                y += fm.getHeight();
            }
            g.dispose();
        }

        /** Parte el texto en un máximo de dos líneas (la segunda se recorta con "…"). */
        private java.util.List<String> dosLineas(String s, FontMetrics fm, int max) {
            java.util.List<String> lineas = new java.util.ArrayList<>();
            if (s == null || s.isEmpty()) {
                return lineas;
            }
            StringBuilder actual = new StringBuilder();
            String[] palabras = s.split(" ");
            int i = 0;
            for (; i < palabras.length; i++) {
                String prueba = actual.length() == 0 ? palabras[i] : actual + " " + palabras[i];
                if (fm.stringWidth(prueba) > max && actual.length() > 0) {
                    break;
                }
                actual = new StringBuilder(prueba);
            }
            lineas.add(actual.toString());
            if (i < palabras.length) {
                lineas.add(recortar(String.join(" ", java.util.Arrays.copyOfRange(palabras, i, palabras.length)), fm, max));
            }
            return lineas;
        }

        private String recortar(String s, FontMetrics fm, int max) {
            if (s == null) {
                return "";
            }
            if (fm.stringWidth(s) <= max) {
                return s;
            }
            String r = s;
            while (r.length() > 1 && fm.stringWidth(r + "…") > max) {
                r = r.substring(0, r.length() - 1);
            }
            return r + "…";
        }
    }
}
