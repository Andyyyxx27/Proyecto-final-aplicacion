package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Ícono dentro de un cuadrado redondeado de color suave. */
public class InsigniaIcono extends JComponent {

    private Iconos.Tipo icono;
    private Color color;
    private final int tam;

    public InsigniaIcono(Iconos.Tipo icono, Color color, int tam) {
        this.icono = icono;
        this.color = color;
        this.tam = tam;
        setOpaque(false);
    }

    public void cambiar(Iconos.Tipo icono, Color color) {
        this.icono = icono;
        this.color = color;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(tam, tam);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int y = (getHeight() - tam) / 2;
        g.setColor(Tema.alfa(color, 38));
        g.fill(new RoundRectangle2D.Float(0, y, tam, tam, tam * 0.45f, tam * 0.45f));
        double ic = tam * 0.56;
        Iconos.pintar(g, icono, (tam - ic) / 2, y + (tam - ic) / 2, ic, color);
        g.dispose();
    }
}
