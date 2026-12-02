package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** Logo original de AulaLógica: cuadrado redondeado morado-azul con el símbolo &lt;&gt; y una chispa. */
public class Logo extends JComponent {

    private final int tamIcono;
    private final boolean conTexto;

    public Logo(int tamIcono, boolean conTexto) {
        this.tamIcono = tamIcono;
        this.conTexto = conTexto;
        setOpaque(false);
    }

    /** Dibuja solo el ícono del logo. */
    public static void pintarIcono(Graphics2D g0, double x, double y, double t) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.translate(x, y);
        g.setPaint(new GradientPaint(0, 0, Tema.MORADO, (float) t, (float) t, Tema.AZUL));
        g.fill(new RoundRectangle2D.Double(0, 0, t, t, t * 0.56, t * 0.56));
        g.setColor(new Color(255, 255, 255, 40));
        g.fill(new RoundRectangle2D.Double(t * 0.06, t * 0.05, t * 0.88, t * 0.42, t * 0.45, t * 0.45));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke((float) (t * 0.085), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D izq = new Path2D.Double();
        izq.moveTo(t * 0.40, t * 0.33);
        izq.lineTo(t * 0.23, t * 0.52);
        izq.lineTo(t * 0.40, t * 0.71);
        g.draw(izq);
        Path2D der = new Path2D.Double();
        der.moveTo(t * 0.60, t * 0.33);
        der.lineTo(t * 0.77, t * 0.52);
        der.lineTo(t * 0.60, t * 0.71);
        g.draw(der);
        g.setColor(new Color(0xFFF3B0));
        g.fill(Iconos.destello(t * 0.80, t * 0.20, t * 0.13));
        g.dispose();
    }

    /** Imagen del logo para el ícono de la ventana. */
    public static BufferedImage imagen(int tam) {
        BufferedImage img = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        pintarIcono(g, 0, 0, tam);
        g.dispose();
        return img;
    }

    @Override
    public Dimension getPreferredSize() {
        if (!conTexto) {
            return new Dimension(tamIcono, tamIcono);
        }
        FontMetrics fm = getFontMetrics(fuente());
        return new Dimension(tamIcono + 10 + fm.stringWidth("AulaLógica") + 4, Math.max(tamIcono, fm.getHeight()));
    }

    private Font fuente() {
        return Tema.fuente(Font.BOLD, tamIcono * 0.56f);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int y = (getHeight() - tamIcono) / 2;
        pintarIcono(g, 0, y, tamIcono);
        if (conTexto) {
            g.setFont(fuente());
            FontMetrics fm = g.getFontMetrics();
            int base = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            int x = tamIcono + 10;
            g.setColor(Tema.TEXTO);
            g.drawString("Aula", x, base);
            int xl = x + fm.stringWidth("Aula");
            g.setPaint(new GradientPaint(xl, 0, Tema.MORADO_CLARO, xl + fm.stringWidth("Lógica"), 0, new Color(0x7EA1FF)));
            g.drawString("Lógica", xl, base);
        }
        g.dispose();
    }
}
