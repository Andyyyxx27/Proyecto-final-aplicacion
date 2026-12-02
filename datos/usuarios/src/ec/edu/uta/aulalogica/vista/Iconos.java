package ec.edu.uta.aulalogica.vista;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Íconos vectoriales dibujados con Java2D (no usan imágenes ni emojis,
 * así se ven nítidos en cualquier pantalla). Se diseñan en una cuadrícula de 24x24.
 */
public final class Iconos {

    public enum Tipo {
        INICIO, CAMINO, LIBRO, GATO, PERFIL, SALIR, CANDADO, CHECK, ESTRELLA, CORAZON, GOTA, BURBUJAS,
        PESCADO, OVILLO, HUELLA, TROFEO, LAPIZ, BIRRETE, FLECHA_DER, FLECHA_IZQ, OJO, OJO_TACHADO,
        CERRAR, FUEGO, RAYO, RELOJ, INFO, CODIGO, CHISPA
    }

    private Iconos() {
    }

    public static Icon de(Tipo tipo, int tam, Color color) {
        return new IconoVector(tipo, tam, color);
    }

    /** Dibuja un ícono directamente en un Graphics2D. */
    public static void pintar(Graphics2D g0, Tipo tipo, double x, double y, double tam, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.translate(x, y);
        g.scale(tam / 24.0, tam / 24.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g, tipo);
        g.dispose();
    }

    private record IconoVector(Tipo tipo, int tam, Color color) implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            pintar((Graphics2D) g, tipo, x, y, tam, color);
        }

        @Override
        public int getIconWidth() {
            return tam;
        }

        @Override
        public int getIconHeight() {
            return tam;
        }
    }

    private static Path2D linea(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            p.lineTo(xy[i], xy[i + 1]);
        }
        return p;
    }

    private static Ellipse2D circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
    }

    /** Forma de corazón centrada en (cx, cy) con el ancho indicado. */
    public static Path2D corazon(double cx, double cy, double ancho) {
        double s = ancho / 19.0;
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy + 8.5 * s);
        p.curveTo(cx - 7 * s, cy + 3.5 * s, cx - 9.5 * s, cy, cx - 9.5 * s, cy - 3.5 * s);
        p.curveTo(cx - 9.5 * s, cy - 6.5 * s, cx - 7 * s, cy - 8.5 * s, cx - 4.5 * s, cy - 8.5 * s);
        p.curveTo(cx - 2.5 * s, cy - 8.5 * s, cx - 1 * s, cy - 7.4 * s, cx, cy - 5.7 * s);
        p.curveTo(cx + 1 * s, cy - 7.4 * s, cx + 2.5 * s, cy - 8.5 * s, cx + 4.5 * s, cy - 8.5 * s);
        p.curveTo(cx + 7 * s, cy - 8.5 * s, cx + 9.5 * s, cy - 6.5 * s, cx + 9.5 * s, cy - 3.5 * s);
        p.curveTo(cx + 9.5 * s, cy, cx + 7 * s, cy + 3.5 * s, cx, cy + 8.5 * s);
        p.closePath();
        return p;
    }

    /** Destello de cuatro puntas centrado en (cx, cy). */
    public static Path2D destello(double cx, double cy, double r) {
        double k = r * 0.28;
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + k, cy - k);
        p.lineTo(cx + r, cy);
        p.lineTo(cx + k, cy + k);
        p.lineTo(cx, cy + r);
        p.lineTo(cx - k, cy + k);
        p.lineTo(cx - r, cy);
        p.lineTo(cx - k, cy - k);
        p.closePath();
        return p;
    }

    /** Estrella de cinco puntas. */
    public static Path2D estrella(double cx, double cy, double rExt, double rInt) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? rExt : rInt;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double x = cx + Math.cos(a) * r;
            double y = cy + Math.sin(a) * r;
            if (i == 0) {
                p.moveTo(x, y);
            } else {
                p.lineTo(x, y);
            }
        }
        p.closePath();
        return p;
    }

    private static void dibujar(Graphics2D g, Tipo t) {
        switch (t) {
            case INICIO -> {
                g.draw(linea(3.5, 11, 12, 4, 20.5, 11));
                g.draw(linea(6, 9.5, 6, 20, 18, 20, 18, 9.5));
                g.draw(linea(10, 20, 10, 14.5, 14, 14.5, 14, 20));
            }
            case CAMINO -> {
                g.draw(circulo(6, 18, 2.6));
                g.draw(circulo(18, 6, 2.6));
                Path2D s = new Path2D.Double();
                s.moveTo(8.6, 18);
                s.curveTo(17, 18, 7, 6, 15.4, 6);
                g.draw(s);
            }
            case LIBRO -> {
                Path2D izq = new Path2D.Double();
                izq.moveTo(12, 6.5);
                izq.curveTo(9.5, 5, 6, 4.6, 3, 5.2);
                izq.lineTo(3, 18.5);
                izq.curveTo(6, 17.9, 9.5, 18.3, 12, 19.8);
                Path2D der = new Path2D.Double();
                der.moveTo(12, 6.5);
                der.curveTo(14.5, 5, 18, 4.6, 21, 5.2);
                der.lineTo(21, 18.5);
                der.curveTo(18, 17.9, 14.5, 18.3, 12, 19.8);
                g.draw(izq);
                g.draw(der);
                g.draw(new Line2D.Double(12, 6.5, 12, 19.8));
            }
            case GATO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(4.6, 10.5);
                p.lineTo(5, 3.8);
                p.lineTo(9.5, 7.2);
                p.curveTo(11.2, 6.8, 12.8, 6.8, 14.5, 7.2);
                p.lineTo(19, 3.8);
                p.lineTo(19.4, 10.5);
                p.curveTo(20.5, 16, 17, 20, 12, 20);
                p.curveTo(7, 20, 3.5, 16, 4.6, 10.5);
                p.closePath();
                g.draw(p);
                g.fill(new Ellipse2D.Double(8.3, 11.3, 2, 2.4));
                g.fill(new Ellipse2D.Double(13.7, 11.3, 2, 2.4));
                g.fill(linea(11, 14.8, 13, 14.8, 12, 16));
            }
            case PERFIL -> {
                g.draw(circulo(12, 8, 4));
                Path2D p = new Path2D.Double();
                p.moveTo(4, 20.5);
                p.curveTo(4, 16.5, 7.5, 14, 12, 14);
                p.curveTo(16.5, 14, 20, 16.5, 20, 20.5);
                g.draw(p);
            }
            case SALIR -> {
                Path2D puerta = new Path2D.Double();
                puerta.moveTo(10, 4);
                puerta.lineTo(5.5, 4);
                puerta.quadTo(4, 4, 4, 5.5);
                puerta.lineTo(4, 18.5);
                puerta.quadTo(4, 20, 5.5, 20);
                puerta.lineTo(10, 20);
                g.draw(puerta);
                g.draw(linea(15, 7.5, 19.5, 12, 15, 16.5));
                g.draw(new Line2D.Double(19.5, 12, 9.5, 12));
            }
            case CANDADO -> {
                g.draw(new RoundRectangle2D.Double(5, 10.5, 14, 10, 3, 3));
                g.draw(new Arc2D.Double(8, 3.5, 8, 8, 0, 180, Arc2D.OPEN));
                g.draw(new Line2D.Double(8, 7.5, 8, 10.5));
                g.draw(new Line2D.Double(16, 7.5, 16, 10.5));
                g.fill(circulo(12, 15.5, 1.4));
            }
            case CHECK -> {
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(linea(5, 12.5, 10, 17.5, 19.5, 7));
            }
            case ESTRELLA -> g.fill(estrella(12, 12.8, 10, 4.3));
            case CORAZON -> g.fill(corazon(12, 12.5, 19));
            case GOTA -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 3);
                p.curveTo(12, 3, 5.5, 10.5, 5.5, 14.5);
                p.curveTo(5.5, 18.1, 8.4, 21, 12, 21);
                p.curveTo(15.6, 21, 18.5, 18.1, 18.5, 14.5);
                p.curveTo(18.5, 10.5, 12, 3, 12, 3);
                p.closePath();
                g.draw(p);
            }
            case BURBUJAS -> {
                g.draw(circulo(9, 14.5, 5.5));
                g.draw(circulo(17.2, 7.5, 3.4));
                g.draw(circulo(18, 17.5, 2.3));
                g.draw(new Arc2D.Double(5.6, 11, 4.5, 4.5, 100, 70, Arc2D.OPEN));
            }
            case PESCADO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(2.5, 12);
                p.curveTo(5.5, 7, 12.5, 6.5, 16.5, 12);
                p.curveTo(12.5, 17.5, 5.5, 17, 2.5, 12);
                p.closePath();
                g.draw(p);
                g.draw(linea(16.5, 12, 21.5, 8, 21.5, 16, 16.5, 12));
                g.fill(circulo(7.5, 11, 1.2));
            }
            case OVILLO -> {
                g.draw(circulo(12, 12, 8.5));
                Path2D a = new Path2D.Double();
                a.moveTo(4.6, 9.5);
                a.curveTo(10, 9, 15, 13, 16.5, 19.6);
                g.draw(a);
                Path2D b = new Path2D.Double();
                b.moveTo(7.5, 4.8);
                b.curveTo(12.5, 7, 17.5, 9.5, 20.4, 13.5);
                g.draw(b);
                Path2D c = new Path2D.Double();
                c.moveTo(4, 14.5);
                c.curveTo(8, 14, 10.5, 17, 11, 20.4);
                g.draw(c);
            }
            case HUELLA -> {
                g.fill(new Ellipse2D.Double(7.2, 11.3, 9.6, 8.6));
                g.fill(new Ellipse2D.Double(4.3, 7.4, 3.6, 4.6));
                g.fill(new Ellipse2D.Double(8.2, 4.1, 3.6, 4.6));
                g.fill(new Ellipse2D.Double(12.2, 4.1, 3.6, 4.6));
                g.fill(new Ellipse2D.Double(16.1, 7.4, 3.6, 4.6));
            }
            case TROFEO -> {
                Path2D copa = new Path2D.Double();
                copa.moveTo(7, 4);
                copa.lineTo(17, 4);
                copa.lineTo(17, 9);
                copa.curveTo(17, 12, 14.8, 14, 12, 14);
                copa.curveTo(9.2, 14, 7, 12, 7, 9);
                copa.closePath();
                g.draw(copa);
                Path2D asaI = new Path2D.Double();
                asaI.moveTo(7, 6);
                asaI.lineTo(4.5, 6);
                asaI.curveTo(4.5, 9.5, 5.5, 10.5, 7.4, 10.8);
                g.draw(asaI);
                Path2D asaD = new Path2D.Double();
                asaD.moveTo(17, 6);
                asaD.lineTo(19.5, 6);
                asaD.curveTo(19.5, 9.5, 18.5, 10.5, 16.6, 10.8);
                g.draw(asaD);
                g.draw(new Line2D.Double(12, 14, 12, 17.5));
                g.draw(new RoundRectangle2D.Double(8, 17.5, 8, 3, 1.5, 1.5));
            }
            case LAPIZ -> {
                Path2D p = new Path2D.Double();
                p.moveTo(4, 20);
                p.lineTo(5, 15.5);
                p.lineTo(15.5, 5);
                p.curveTo(16.4, 4.1, 17.9, 4.1, 18.8, 5);
                p.lineTo(19, 5.2);
                p.curveTo(19.9, 6.1, 19.9, 7.6, 19, 8.5);
                p.lineTo(8.5, 19);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(13.5, 7, 17, 10.5));
            }
            case BIRRETE -> {
                g.draw(linea(2, 9.5, 12, 5, 22, 9.5, 12, 14, 2, 9.5));
                Path2D p = new Path2D.Double();
                p.moveTo(6, 11.5);
                p.lineTo(6, 16);
                p.curveTo(9, 18.5, 15, 18.5, 18, 16);
                p.lineTo(18, 11.5);
                g.draw(p);
                g.draw(new Line2D.Double(22, 9.5, 22, 15));
            }
            case FLECHA_DER -> {
                g.draw(new Line2D.Double(5, 12, 19, 12));
                g.draw(linea(13, 6, 19, 12, 13, 18));
            }
            case FLECHA_IZQ -> {
                g.draw(new Line2D.Double(19, 12, 5, 12));
                g.draw(linea(11, 6, 5, 12, 11, 18));
            }
            case OJO, OJO_TACHADO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(2, 12);
                p.curveTo(5, 6.5, 19, 6.5, 22, 12);
                p.curveTo(19, 17.5, 5, 17.5, 2, 12);
                p.closePath();
                g.draw(p);
                g.draw(circulo(12, 12, 3));
                if (t == Tipo.OJO_TACHADO) {
                    g.draw(new Line2D.Double(4, 4, 20, 20));
                }
            }
            case CERRAR -> {
                g.draw(new Line2D.Double(6, 6, 18, 18));
                g.draw(new Line2D.Double(18, 6, 6, 18));
            }
            case FUEGO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5);
                p.curveTo(13, 6.5, 18.5, 8.5, 18.5, 14.5);
                p.curveTo(18.5, 18.4, 15.6, 21.5, 12, 21.5);
                p.curveTo(8.4, 21.5, 5.5, 18.4, 5.5, 14.5);
                p.curveTo(5.5, 11, 8, 9, 9.2, 6.5);
                p.curveTo(10.2, 8.5, 10.8, 9.5, 11.6, 10);
                p.curveTo(12.4, 7.5, 12.2, 5, 12, 2.5);
                p.closePath();
                g.fill(p);
            }
            case RAYO -> g.fill(linea(13, 2.5, 5, 13.5, 11, 13.5, 10, 21.5, 19, 9.5, 13, 9.5, 13, 2.5));
            case RELOJ -> {
                g.draw(circulo(12, 12, 9));
                g.draw(linea(12, 7, 12, 12, 15.5, 14));
            }
            case INFO -> {
                g.draw(circulo(12, 12, 9));
                g.draw(new Line2D.Double(12, 11, 12, 16.5));
                g.fill(circulo(12, 7.8, 1.3));
            }
            case CODIGO -> {
                g.draw(linea(8.5, 7, 3.5, 12, 8.5, 17));
                g.draw(linea(15.5, 7, 20.5, 12, 15.5, 17));
                g.draw(new Line2D.Double(13.5, 5, 10.5, 19));
            }
            case CHISPA -> g.fill(destello(12, 12, 10));
        }
    }
}
