package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Etiqueta en forma de píldora con ícono (puntos, nivel, racha...). */
public class Chip extends JLabel {

    private Color fondo;
    private Color borde;

    public Chip(String texto, Iconos.Tipo icono, Color colorIcono, Color fondo) {
        super(texto);
        this.fondo = fondo;
        this.borde = Tema.BORDE;
        setOpaque(false);
        setForeground(Tema.TEXTO);
        setFont(Tema.fuente(Font.BOLD, 12.5f));
        setBorder(new EmptyBorder(5, 10, 5, 12));
        setIconTextGap(6);
        if (icono != null) {
            setIcon(Iconos.de(icono, 15, colorIcono));
        }
    }

    public Chip colores(Color fondo, Color borde) {
        this.fondo = fondo;
        this.borde = borde;
        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f,
                getHeight(), getHeight());
        g2.setColor(fondo);
        g2.fill(forma);
        if (borde != null) {
            g2.setColor(borde);
            g2.draw(forma);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
