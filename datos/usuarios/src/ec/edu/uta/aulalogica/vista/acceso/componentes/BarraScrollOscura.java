package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;

/** Barra de desplazamiento delgada y oscura. */
public class BarraScrollOscura extends BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {
        thumbColor = Tema.PANEL_3;
        trackColor = Tema.FONDO;
    }

    @Override
    protected JButton createDecreaseButton(int orientacion) {
        return botonVacio();
    }

    @Override
    protected JButton createIncreaseButton(int orientacion) {
        return botonVacio();
    }

    private static JButton botonVacio() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        b.setVisible(false);
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        // Pista transparente.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.setColor(isThumbRollover() || isDragging ? Tema.MORADO : Tema.PANEL_3);
        int margen = 2;
        g2.fill(new RoundRectangle2D.Float(r.x + margen, r.y + margen, r.width - margen * 2, r.height - margen * 2, 8, 8));
        g2.dispose();
    }
}
