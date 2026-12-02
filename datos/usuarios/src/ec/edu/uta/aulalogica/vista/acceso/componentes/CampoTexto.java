package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/** Campos de texto transparentes con texto guía (placeholder). Se usan dentro de CajaEntrada. */
public final class CampoTexto {

    private CampoTexto() {
    }

    public static JTextField texto(String guia) {
        JTextField campo = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                pintarGuia(this, g, guia);
            }
        };
        configurar(campo);
        return campo;
    }

    public static JPasswordField clave(String guia) {
        JPasswordField campo = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                pintarGuia(this, g, guia);
            }
        };
        configurar(campo);
        campo.setEchoChar('•');
        return campo;
    }

    private static void configurar(JTextComponent c) {
        c.setOpaque(false);
        c.setForeground(Tema.TEXTO);
        c.setCaretColor(Tema.MORADO_CLARO);
        c.setSelectionColor(Tema.alfa(Tema.MORADO, 130));
        c.setSelectedTextColor(Tema.TEXTO);
        c.setFont(Tema.fuente(Font.PLAIN, 14f));
        c.setBorder(new EmptyBorder(9, 2, 9, 2));
    }

    private static void pintarGuia(JTextComponent c, Graphics g, String guia) {
        if (guia == null || c.getDocument().getLength() > 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.setColor(Tema.TEXTO_3);
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        Insets in = c.getInsets();
        int y = in.top + (c.getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(guia, in.left, y);
        g2.dispose();
    }
}
