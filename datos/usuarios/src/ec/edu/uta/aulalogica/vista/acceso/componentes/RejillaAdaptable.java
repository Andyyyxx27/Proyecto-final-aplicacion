package ec.edu.uta.aulalogica.vista.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * Rejilla que cambia su número de columnas según el ancho disponible
 * (por ejemplo, 4 columnas en pantalla grande y 2 en una ventana pequeña).
 * Cada fila toma la altura del elemento más alto de esa fila.
 */
public class RejillaAdaptable implements LayoutManager {

    private final int anchoMinimo;
    private final int maxColumnas;
    private final int hgap;
    private final int vgap;

    public RejillaAdaptable(int anchoMinimo, int maxColumnas, int hgap, int vgap) {
        this.anchoMinimo = anchoMinimo;
        this.maxColumnas = maxColumnas;
        this.hgap = hgap;
        this.vgap = vgap;
    }

    /** Aplica la rejilla a un panel y hace que se reacomode al cambiar de ancho. */
    public static void aplicar(Container c, int anchoMinimo, int maxColumnas, int hgap, int vgap) {
        c.setLayout(new RejillaAdaptable(anchoMinimo, maxColumnas, hgap, vgap));
        WrapLayout.vigilar(c);
    }

    private int ancho(Container c) {
        Insets in = c.getInsets();
        int w = c.getWidth();
        if (w <= 0) {
            Container p = c.getParent();
            while (p != null && p.getWidth() <= 0) {
                p = p.getParent();
            }
            w = p == null ? 800 : p.getWidth();
        }
        return Math.max(1, w - in.left - in.right);
    }

    private int columnas(Container c, int ancho) {
        int n = Math.max(1, c.getComponentCount());
        int cols = (ancho + hgap) / (anchoMinimo + hgap);
        return Math.max(1, Math.min(Math.min(cols, maxColumnas), n));
    }

    @Override
    public Dimension preferredLayoutSize(Container c) {
        synchronized (c.getTreeLock()) {
            Insets in = c.getInsets();
            int ancho = ancho(c);
            int cols = columnas(c, ancho);
            int alto = 0;
            int n = c.getComponentCount();
            for (int inicio = 0; inicio < n; inicio += cols) {
                int fila = 0;
                for (int i = inicio; i < Math.min(n, inicio + cols); i++) {
                    fila = Math.max(fila, c.getComponent(i).getPreferredSize().height);
                }
                alto += fila + (inicio > 0 ? vgap : 0);
            }
            return new Dimension(anchoMinimo + in.left + in.right, alto + in.top + in.bottom);
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container c) {
        return preferredLayoutSize(c);
    }

    @Override
    public void layoutContainer(Container c) {
        synchronized (c.getTreeLock()) {
            Insets in = c.getInsets();
            int ancho = Math.max(1, c.getWidth() - in.left - in.right);
            int cols = columnas(c, ancho);
            int celda = Math.max(1, (ancho - hgap * (cols - 1)) / cols);
            int n = c.getComponentCount();
            int y = in.top;
            for (int inicio = 0; inicio < n; inicio += cols) {
                int fila = 0;
                for (int i = inicio; i < Math.min(n, inicio + cols); i++) {
                    fila = Math.max(fila, c.getComponent(i).getPreferredSize().height);
                }
                for (int i = inicio; i < Math.min(n, inicio + cols); i++) {
                    Component comp = c.getComponent(i);
                    int x = in.left + (i - inicio) * (celda + hgap);
                    comp.setBounds(x, y, celda, fila);
                }
                y += fila + vgap;
            }
        }
    }

    @Override
    public void addLayoutComponent(String nombre, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }
}
