package ec.edu.uta.aulalogica.vista.gato;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Globo de diálogo del gato, con salto de línea automático y una pequeña animación. */
public class BurbujaDialogo extends JComponent {

    private static final int PADDING = 12;
    private static final int COLA = 9;
    private String texto = "";
    private float aparicion = 1f;
    private final Timer animacion;
    private final Font fuente = Tema.fuente(Font.PLAIN, 13f);

    public BurbujaDialogo() {
        setOpaque(false);
        animacion = new Timer(16, e -> {
            aparicion = Math.min(1f, aparicion + 0.08f);
            if (aparicion >= 1f) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        addComponentListener(new java.awt.event.ComponentAdapter() {
            private int anchoAnterior = -1;

            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (getWidth() != anchoAnterior) {
                    anchoAnterior = getWidth();
                    revalidate();
                }
            }
        });
    }

    public void setTexto(String nuevo) {
        if (nuevo == null || nuevo.equals(texto)) {
            return;
        }
        texto = nuevo;
        aparicion = 0f;
        revalidate();
        repaint();
        animacion.start();
    }

    public String getTexto() {
        return texto;
    }

    private List<String> lineas(FontMetrics fm, int ancho) {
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

    @Override
    public Dimension getPreferredSize() {
        int ancho = getWidth() > 0 ? getWidth() : 250;
        FontMetrics fm = getFontMetrics(fuente);
        int n = Math.max(1, lineas(fm, ancho - PADDING * 2).size());
        return new Dimension(200, n * fm.getHeight() + PADDING * 2 + COLA);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, aparicion));
        int w = getWidth();
        int h = getHeight() - COLA;
        float escala = 0.92f + 0.08f * aparicion;
        g.translate(w / 2.0, h / 2.0);
        g.scale(escala, escala);
        g.translate(-w / 2.0, -h / 2.0);
        Area forma = new Area(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 18, 18));
        Path2D cola = new Path2D.Float();
        cola.moveTo(w / 2.0 - 9, h - 2);
        cola.lineTo(w / 2.0, h + COLA - 1);
        cola.lineTo(w / 2.0 + 9, h - 2);
        cola.closePath();
        forma.add(new Area(cola));
        g.setColor(Tema.PANEL_2);
        g.fill(forma);
        g.setColor(Tema.alfa(Tema.MORADO, 150));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(forma);
        g.setFont(fuente);
        g.setColor(Tema.TEXTO);
        FontMetrics fm = g.getFontMetrics();
        List<String> lineas = lineas(fm, w - PADDING * 2);
        int total = lineas.size() * fm.getHeight();
        int y = (h - total) / 2 + fm.getAscent();
        for (String l : lineas) {
            g.drawString(l, (w - fm.stringWidth(l)) / 2, y);
            y += fm.getHeight();
        }
        g.dispose();
    }
}
