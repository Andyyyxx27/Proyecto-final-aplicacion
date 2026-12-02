package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/** Panel con esquinas redondeadas, fondo morado oscuro y borde suave. */
public class Tarjeta extends JPanel {

    private Color fondo = Tema.PANEL;
    private Color fondo2;
    private Color borde = Tema.BORDE;
    private int radio = 18;

    public Tarjeta() {
        this(new BorderLayout());
    }

    public Tarjeta(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(18, 20, 18, 20));
    }

    public Tarjeta fondo(Color c) {
        this.fondo = c;
        this.fondo2 = null;
        repaint();
        return this;
    }

    /** Fondo con degradado diagonal. */
    public Tarjeta degradado(Color a, Color b) {
        this.fondo = a;
        this.fondo2 = b;
        repaint();
        return this;
    }

    public Tarjeta borde(Color c) {
        this.borde = c;
        repaint();
        return this;
    }

    public Tarjeta radio(int r) {
        this.radio = r;
        repaint();
        return this;
    }

    public Tarjeta relleno(int arriba, int izquierda, int abajo, int derecha) {
        setBorder(new EmptyBorder(arriba, izquierda, abajo, derecha));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radio, radio);
        if (fondo2 != null) {
            g2.setPaint(new GradientPaint(0, 0, fondo, getWidth(), getHeight(), fondo2));
        } else {
            g2.setColor(fondo);
        }
        g2.fill(forma);
        if (borde != null) {
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(forma);
        }
        g2.dispose();
    }
}
