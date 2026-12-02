package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Opción del menú lateral con ícono, texto y estado seleccionado. */
public class ItemMenu extends JComponent {

    private final String texto;
    private final Iconos.Tipo icono;
    private final Runnable accion;
    private boolean seleccionado;
    private boolean encima;
    private Color acento = null;

    public ItemMenu(String texto, Iconos.Tipo icono, Runnable accion) {
        this.texto = texto;
        this.icono = icono;
        this.accion = accion;
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(texto);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                accion.run();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    accion.run();
                }
            }
        });
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                repaint();
            }
        });
    }

    /** Color especial (por ejemplo, rojo suave para "Cerrar sesión"). */
    public ItemMenu acento(Color c) {
        this.acento = c;
        return this;
    }

    public void setSeleccionado(boolean s) {
        this.seleccionado = s;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(188, 46);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 46);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight() - 4;
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 2, w - 1, h, 14, 14);
        if (seleccionado) {
            g2.setColor(Tema.alfa(Tema.MORADO, 60));
            g2.fill(new RoundRectangle2D.Float(2, 6, w - 3, h, 14, 14));
            g2.setPaint(Tema.degradado(0, 0, w, h));
            g2.fill(forma);
        } else if (encima) {
            g2.setColor(Tema.PANEL_2);
            g2.fill(forma);
        }
        if (isFocusOwner() && !seleccionado) {
            g2.setColor(Tema.alfa(Tema.MORADO_CLARO, 150));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(forma);
        }
        Color color;
        if (seleccionado) {
            color = Color.WHITE;
        } else if (acento != null) {
            color = encima ? acento : Tema.mezclar(acento, Tema.TEXTO_2, 0.4);
        } else {
            color = encima ? Tema.TEXTO : Tema.TEXTO_2;
        }
        Iconos.pintar(g2, icono, 16, 2 + (h - 20) / 2.0, 20, color);
        g2.setFont(Tema.fuente(seleccionado ? Font.BOLD : Font.PLAIN, 14.5f));
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, 48, 2 + (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
