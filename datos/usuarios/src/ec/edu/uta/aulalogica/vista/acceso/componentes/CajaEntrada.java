package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** Marco redondeado para un campo de texto: cambia de color con el foco o si hay error. */
public class CajaEntrada extends JPanel {

    private final JTextComponent campo;
    private boolean error;

    public CajaEntrada(JTextComponent campo, JComponent derecha) {
        super(new BorderLayout(6, 0));
        this.campo = campo;
        setOpaque(false);
        setBorder(new EmptyBorder(2, 14, 2, derecha == null ? 14 : 6));
        add(campo, BorderLayout.CENTER);
        if (derecha != null) {
            add(derecha, BorderLayout.EAST);
        }
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    public JTextComponent getCampo() {
        return campo;
    }

    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 14, 14);
        g2.setColor(Tema.FONDO_2);
        g2.fill(forma);
        boolean foco = campo.isFocusOwner();
        g2.setColor(error ? Tema.ERROR : (foco ? Tema.MORADO : Tema.BORDE));
        g2.setStroke(new BasicStroke(foco || error ? 1.6f : 1f));
        g2.draw(forma);
        g2.dispose();
    }
}
