package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Botón redondeado con los estilos del tema (degradado morado-azul, secundario, etc.). */
public class Boton extends JButton {

    public enum Estilo { PRIMARIO, SECUNDARIO, EXITO, PELIGRO, FANTASMA }

    private Estilo estilo;
    private boolean encima;
    private boolean presionado;
    private int radio = 14;

    public Boton(String texto) {
        this(texto, null, Estilo.PRIMARIO);
    }

    public Boton(String texto, Estilo estilo) {
        this(texto, null, estilo);
    }

    public Boton(String texto, Iconos.Tipo icono, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Tema.fuente(Font.BOLD, 14f));
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setIconTextGap(8);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        aplicarColores(icono);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                presionado = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                presionado = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                presionado = false;
                repaint();
            }
        });
    }

    private void aplicarColores(Iconos.Tipo icono) {
        Color texto = switch (estilo) {
            case FANTASMA -> Tema.TEXTO_2;
            case PRIMARIO, EXITO, PELIGRO -> Color.WHITE;
            default -> Tema.TEXTO;
        };
        setForeground(texto);
        if (icono != null) {
            Icon normal = Iconos.de(icono, 18, texto);
            setIcon(normal);
            setDisabledIcon(Iconos.de(icono, 18, Tema.TEXTO_3));
        }
    }

    public void setEstilo(Estilo estilo) {
        this.estilo = estilo;
        setForeground(estilo == Estilo.FANTASMA ? Tema.TEXTO_2
                : (estilo == Estilo.SECUNDARIO ? Tema.TEXTO : Color.WHITE));
        repaint();
    }

    public Boton radio(int r) {
        this.radio = r;
        return this;
    }

    public Boton compacto() {
        setFont(Tema.fuente(Font.BOLD, 13f));
        setBorder(new EmptyBorder(7, 12, 7, 12));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, w - 1f, h - 1f, radio, radio);
        boolean activo = isEnabled();
        switch (estilo) {
            case PRIMARIO -> g2.setPaint(activo ? Tema.degradado(0, 0, w, h) : Tema.PANEL_2);
            case EXITO -> g2.setPaint(activo ? new GradientPaint(0, 0, Tema.EXITO_OSCURO, w, h, Tema.EXITO) : Tema.PANEL_2);
            case PELIGRO -> g2.setPaint(activo ? new GradientPaint(0, 0, new Color(0xDC2626), w, h, Tema.ERROR) : Tema.PANEL_2);
            case SECUNDARIO -> g2.setColor(encima && activo ? Tema.PANEL_3 : Tema.PANEL_2);
            case FANTASMA -> g2.setColor(encima && activo ? Tema.PANEL_2 : new Color(0, 0, 0, 0));
        }
        g2.fill(forma);
        if (estilo == Estilo.SECUNDARIO) {
            g2.setColor(encima && activo ? Tema.MORADO : Tema.BORDE);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(forma);
        }
        if (activo && (estilo == Estilo.PRIMARIO || estilo == Estilo.EXITO || estilo == Estilo.PELIGRO)) {
            if (presionado) {
                g2.setColor(new Color(0, 0, 0, 55));
                g2.fill(forma);
            } else if (encima) {
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fill(forma);
            }
        }
        if (isFocusOwner() && activo) {
            g2.setColor(Tema.alfa(Tema.MORADO_CLARO, 170));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 3f, h - 3f, radio, radio));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
