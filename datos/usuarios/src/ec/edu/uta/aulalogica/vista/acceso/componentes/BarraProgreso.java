package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Barra de progreso redondeada con degradado y animación suave. */
public class BarraProgreso extends JComponent {

    private double valor;
    private double mostrado;
    private Color colorA = Tema.MORADO;
    private Color colorB = Tema.AZUL;
    private Color pista = Tema.PANEL_2;
    private final int alto;
    private final Timer animacion;

    public BarraProgreso(double valor, int alto) {
        this.valor = limitar(valor);
        this.mostrado = this.valor;
        this.alto = alto;
        setOpaque(false);
        animacion = new Timer(16, e -> {
            mostrado += (this.valor - mostrado) * 0.2;
            if (Math.abs(this.valor - mostrado) < 0.002) {
                mostrado = this.valor;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
    }

    private static double limitar(double v) {
        return Math.max(0, Math.min(1, v));
    }

    /** Valor entre 0 y 1. */
    public void setValor(double v) {
        double nuevo = limitar(v);
        if (nuevo == valor) {
            return;
        }
        valor = nuevo;
        if (isShowing()) {
            animacion.start();
        } else {
            mostrado = valor;
            repaint();
        }
    }

    public double getValor() {
        return valor;
    }

    public BarraProgreso colores(Color a, Color b) {
        this.colorA = a;
        this.colorB = b;
        repaint();
        return this;
    }

    public BarraProgreso pista(Color c) {
        this.pista = c;
        return this;
    }

    @Override
    public void removeNotify() {
        animacion.stop();
        mostrado = valor;
        super.removeNotify();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, alto);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(20, alto);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, alto);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = Math.min(getHeight(), alto);
        int y = (getHeight() - h) / 2;
        g2.setColor(pista);
        g2.fill(new RoundRectangle2D.Float(0, y, w, h, h, h));
        double ancho = mostrado * w;
        if (ancho > 0.5) {
            ancho = Math.max(ancho, h);
            g2.setPaint(new GradientPaint(0, 0, colorA, w, 0, colorB));
            g2.fill(new RoundRectangle2D.Double(0, y, ancho, h, h, h));
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fill(new RoundRectangle2D.Double(2, y + 1, Math.max(0, ancho - 4), Math.max(1, h / 2.5), h / 2.0, h / 2.0));
        }
        g2.dispose();
    }
}
