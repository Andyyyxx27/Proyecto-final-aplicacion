package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Lluvia de confeti sobre toda la ventana (para celebrar un examen aprobado). */
public class Confeti extends JComponent {

    private static final Color[] COLORES = {
            Tema.MORADO, Tema.AZUL, Tema.EXITO, Tema.AVISO, Tema.ROSA, Tema.MORADO_CLARO, Tema.CIAN};

    private record Pieza(double x, double y, double vx, double vy, double rot, double vrot, Color color,
                         double ancho, double alto) {
    }

    private final List<Pieza> piezas = new ArrayList<>();
    private final Timer timer;
    private long inicio;
    private long ultimo;

    private Confeti(int ancho) {
        setOpaque(false);
        Random r = new Random();
        for (int i = 0; i < 170; i++) {
            piezas.add(new Pieza(r.nextDouble() * ancho, -20 - r.nextDouble() * 260,
                    -60 + r.nextDouble() * 120, 120 + r.nextDouble() * 220,
                    r.nextDouble() * Math.PI, -6 + r.nextDouble() * 12,
                    COLORES[r.nextInt(COLORES.length)], 6 + r.nextDouble() * 6, 3 + r.nextDouble() * 4));
        }
        timer = new Timer(16, e -> avanzar());
    }

    /** Lanza el confeti sobre la ventana indicada. */
    public static void lanzar(JFrame ventana) {
        JLayeredPane capa = ventana.getLayeredPane();
        Confeti c = new Confeti(capa.getWidth());
        c.setBounds(0, 0, capa.getWidth(), capa.getHeight());
        capa.add(c, JLayeredPane.DRAG_LAYER);
        c.inicio = System.currentTimeMillis();
        c.ultimo = c.inicio;
        c.timer.start();
    }

    private void avanzar() {
        long ahora = System.currentTimeMillis();
        double dt = Math.min(0.05, (ahora - ultimo) / 1000.0);
        ultimo = ahora;
        for (int i = 0; i < piezas.size(); i++) {
            Pieza p = piezas.get(i);
            piezas.set(i, new Pieza(p.x + p.vx * dt + Math.sin((ahora - inicio) / 300.0 + i) * 0.6,
                    p.y + p.vy * dt, p.vx, p.vy + 40 * dt, p.rot + p.vrot * dt, p.vrot, p.color, p.ancho, p.alto));
        }
        if (ahora - inicio > 3200) {
            timer.stop();
            JLayeredPane capa = (JLayeredPane) getParent();
            if (capa != null) {
                capa.remove(this);
                capa.repaint();
            }
            return;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        long t = System.currentTimeMillis() - inicio;
        float alfa = t > 2500 ? Math.max(0f, 1f - (t - 2500) / 700f) : 1f;
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfa));
        AffineTransform base = g.getTransform();
        for (Pieza p : piezas) {
            g.setTransform(base);
            g.translate(p.x, p.y);
            g.rotate(p.rot);
            g.setColor(p.color);
            g.fill(new Rectangle2D.Double(-p.ancho / 2, -p.alto / 2, p.ancho, p.alto));
        }
        g.dispose();
    }
}
