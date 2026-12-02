package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Html;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultCaret;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/** Fábrica de textos con el estilo del tema. */
public final class Textos {

    private Textos() {
    }

    public static JLabel etiqueta(String texto, float tamano, int estilo, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(estilo, tamano));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel titulo(String texto) {
        return etiqueta(texto, 26f, Font.BOLD, Tema.TEXTO);
    }

    public static JLabel subtitulo(String texto) {
        return etiqueta(texto, 14f, Font.PLAIN, Tema.TEXTO_2);
    }

    /** Etiqueta pequeña en mayúsculas (ej. "UNIDAD 3"). */
    public static JLabel antetitulo(String texto, Color color) {
        return etiqueta(texto.toUpperCase(), 11.5f, Font.BOLD, color);
    }

    /** Texto simple que se ajusta al ancho disponible (salto de línea automático). */
    public static JTextArea parrafo(String texto, float tamano, Color color) {
        JTextArea a = new JTextArea() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.min(d.width, 360), d.height);
            }
        };
        sinAutoDesplazamiento(a);
        a.setText(texto);
        a.setFont(Tema.fuente(Font.PLAIN, tamano));
        a.setForeground(color);
        a.setOpaque(false);
        a.setEditable(false);
        a.setFocusable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(0, 0, 0, 0));
        a.setHighlighter(null);
        a.setAlignmentX(Component.LEFT_ALIGNMENT);
        return a;
    }

    /**
     * Texto con formato (acepta `código`, **negrita**, viñetas "- " y párrafos)
     * que se ajusta al ancho disponible.
     */
    public static JEditorPane rico(String texto, float tamano, int estilo, Color color) {
        JEditorPane p = html(Html.parrafos(texto).replace("<p>", "").replace("</p>", "<br>").replaceAll("(<br>)+$", ""),
                tamano, estilo, color);
        return p;
    }

    /** Panel HTML transparente y de solo lectura. */
    public static JEditorPane html(String cuerpo, float tamano, int estilo, Color color) {
        JEditorPane p = new JEditorPane() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.min(d.width, 360), d.height);
            }
        };
        p.setContentType("text/html");
        sinAutoDesplazamiento(p);
        p.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        p.setFont(Tema.fuente(estilo, tamano));
        p.setForeground(color);
        p.setOpaque(false);
        p.setEditable(false);
        p.setFocusable(false);
        p.setHighlighter(null);
        p.setBorder(new EmptyBorder(0, 0, 0, 0));
        p.setText("<html><body>" + cuerpo + "</body></html>");
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /**
     * Evita que el cursor de texto haga desplazar la página hacia abajo al cargar el contenido
     * (los textos son de solo lectura, así que el cursor no se necesita).
     */
    public static void sinAutoDesplazamiento(JTextComponent c) {
        if (c.getCaret() instanceof DefaultCaret caret) {
            caret.setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        }
    }
}
