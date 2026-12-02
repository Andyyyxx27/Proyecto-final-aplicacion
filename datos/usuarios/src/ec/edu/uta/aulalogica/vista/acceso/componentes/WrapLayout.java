package ec.edu.uta.aulalogica.vista.componentes;

import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * FlowLayout que calcula bien su altura cuando los elementos pasan a otra fila.
 * (FlowLayout normal informa una sola fila y corta el contenido.)
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout(int alineacion, int hgap, int vgap) {
        super(alineacion, hgap, vgap);
    }

    /** Hace que el contenedor se vuelva a acomodar cuando cambia de ancho. */
    public static void vigilar(Container c) {
        c.addComponentListener(new ComponentAdapter() {
            private int anchoAnterior = -1;

            @Override
            public void componentResized(ComponentEvent e) {
                if (c.getWidth() != anchoAnterior) {
                    anchoAnterior = c.getWidth();
                    SwingUtilities.invokeLater(() -> {
                        c.revalidate();
                        c.repaint();
                    });
                }
            }
        });
    }

    @Override
    public Dimension preferredLayoutSize(Container objetivo) {
        return tamano(objetivo, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container objetivo) {
        Dimension m = tamano(objetivo, false);
        m.width -= getHgap() + 1;
        return m;
    }

    private Dimension tamano(Container objetivo, boolean preferido) {
        synchronized (objetivo.getTreeLock()) {
            Container c = objetivo;
            while (c.getSize().width == 0 && c.getParent() != null) {
                c = c.getParent();
            }
            int anchoObjetivo = c.getSize().width;
            if (anchoObjetivo == 0) {
                anchoObjetivo = Integer.MAX_VALUE;
            }
            int hgap = getHgap();
            int vgap = getVgap();
            Insets in = objetivo.getInsets();
            int margenes = in.left + in.right + hgap * 2;
            int maximo = anchoObjetivo - margenes;

            Dimension dim = new Dimension(0, 0);
            int anchoFila = 0;
            int altoFila = 0;
            for (Component m : objetivo.getComponents()) {
                if (!m.isVisible()) {
                    continue;
                }
                Dimension d = preferido ? m.getPreferredSize() : m.getMinimumSize();
                if (anchoFila + d.width > maximo && anchoFila > 0) {
                    agregarFila(dim, anchoFila, altoFila);
                    anchoFila = 0;
                    altoFila = 0;
                }
                if (anchoFila != 0) {
                    anchoFila += hgap;
                }
                anchoFila += d.width;
                altoFila = Math.max(altoFila, d.height);
            }
            agregarFila(dim, anchoFila, altoFila);
            dim.width += margenes;
            dim.height += in.top + in.bottom + vgap * 2;
            if (SwingUtilities.getAncestorOfClass(JScrollPane.class, objetivo) != null && objetivo.isValid()) {
                dim.width -= hgap + 1;
            }
            return dim;
        }
    }

    private void agregarFila(Dimension dim, int anchoFila, int altoFila) {
        dim.width = Math.max(dim.width, anchoFila);
        if (dim.height > 0) {
            dim.height += getVgap();
        }
        dim.height += altoFila;
    }
}
