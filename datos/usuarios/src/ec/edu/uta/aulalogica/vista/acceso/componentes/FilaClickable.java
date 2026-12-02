package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Fila que se ilumina al pasar el mouse y ejecuta una acción al hacer clic. */
public class FilaClickable extends JPanel {

    private boolean encima;
    private final Runnable accion;

    public FilaClickable(Runnable accion) {
        this(new BorderLayout(12, 0), accion);
    }

    public FilaClickable(LayoutManager layout, Runnable accion) {
        super(layout);
        this.accion = accion;
        setOpaque(false);
        if (accion != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    /** Llamar después de agregar los hijos para que el clic funcione sobre ellos también. */
    public FilaClickable activar() {
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!contains(javax.swing.SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), FilaClickable.this))) {
                    encima = false;
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (accion != null) {
                    accion.run();
                }
            }
        };
        agregar(this, m);
        return this;
    }

    private static void agregar(Component c, MouseAdapter m) {
        c.addMouseListener(m);
        if (c instanceof Container cont) {
            for (Component hijo : cont.getComponents()) {
                agregar(hijo, m);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (encima && accion != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            g2.setColor(Tema.PANEL_2);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
