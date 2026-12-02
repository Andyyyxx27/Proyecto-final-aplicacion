package ec.edu.uta.aulalogica.vista.gato;

import ec.edu.uta.aulalogica.modelo.Patron;
import ec.edu.uta.aulalogica.modelo.TipoGato;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

/**
 * Dibuja un gato original con Java2D (formas vectoriales, sin imágenes).
 * Todo se dibuja en una cuadrícula de 200 x 200 que luego se escala al tamaño pedido.
 * La "Pose" decide la expresión, el movimiento de la cola, el salto, etc.
 */
public final class DibujanteGato {

    public enum Expresion {
        NORMAL, FELIZ, RADIANTE, TRISTE, LLORANDO, DORMIDO, SORPRENDIDO, PREOCUPADO, COMIENDO, PARPADEO
    }

    /** Estado visual del gato en un instante de la animación. */
    public static final class Pose {
        public Expresion expresion = Expresion.NORMAL;
        public double cola;          // grados
        public double respiracion;   // -1..1
        public double salto;         // unidades hacia arriba
        public double inclinacion;   // grados de la cabeza
        public double orejasCaidas;  // 0..1
        public double orejaTic;      // grados extra de la oreja izquierda
        public double mirarX;        // -1..1
        public double mirarY;        // -1..1
        public double rubor;         // 0..1
        public double masticar;      // 0..1
        public double lagrimas;      // fase 0..1
        public double suciedad;      // 0..1
        public double espuma;        // 0..1
    }

    private static final Color OJO_FONDO = new Color(0x1B1530);
    private static final Color NARIZ = new Color(0xFF8FB0);
    private static final Color BOCA = new Color(0x5A1730);
    private static final Color LENGUA = new Color(0xFF7FA3);
    private static final Color RUBOR = new Color(0xFF7FA8);
    private static final Color LAGRIMA = new Color(0x7CC4FF);
    private static final Color OREJA_INTERIOR = new Color(0xFFB4C8);

    private DibujanteGato() {
    }

    /** Dibuja el gato con la esquina superior izquierda en (x, y) y el tamaño indicado. */
    public static void dibujar(Graphics2D g0, TipoGato tipo, Pose p, double x, double y, double tam) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.translate(x, y);
        g.scale(tam / 200.0, tam / 200.0);
        new Pintor(g, tipo, p).pintar();
        g.dispose();
    }

    /** Hace el trabajo de dibujo para un gato concreto. */
    private static final class Pintor {
        private final Graphics2D g;
        private final TipoGato t;
        private final Pose p;
        private final Color base;
        private final Color sec;
        private final Color extra;
        private final Color contorno;
        private final Color rasgos;
        private final Color rasgosOjos;
        private final boolean oscuro;

        Pintor(Graphics2D g, TipoGato t, Pose p) {
            this.g = g;
            this.t = t;
            this.p = p;
            this.base = t.base();
            this.sec = t.secundario();
            this.extra = t.extra();
            this.oscuro = Tema.luminancia(base) < 0.28;
            this.contorno = oscuro ? new Color(0x6A6390) : Tema.oscurecer(base, 0.45);
            Color hocico = switch (t.patron()) {
                case BICOLOR -> sec;
                case PUNTAS -> Tema.mezclar(base, sec, 0.7);
                default -> base;
            };
            this.rasgos = Tema.luminancia(hocico) < 0.3 ? new Color(0xF2EEFF) : new Color(0x2A2140);
            this.rasgosOjos = oscuro ? new Color(0xF2EEFF) : new Color(0x2A2140);
        }

        void pintar() {
            sombra();
            g.translate(0, -p.salto);
            cola();
            cuerpo();
            patas();
            AffineTransform antes = g.getTransform();
            g.rotate(Math.toRadians(p.inclinacion), 100, 130);
            orejas();
            cabeza();
            cara();
            g.setTransform(antes);
        }

        private void sombra() {
            double escala = 1 - Math.min(p.salto, 40) / 90.0;
            g.setColor(new Color(0, 0, 0, 80));
            g.fill(new Ellipse2D.Double(100 - 54 * escala, 184, 108 * escala, 13));
        }

        // -------------------------------------------------------------- cola

        private void cola() {
            AffineTransform antes = g.getTransform();
            g.rotate(Math.toRadians(p.cola), 130, 172);
            Path2D cola = new Path2D.Double();
            cola.moveTo(126, 176);
            cola.curveTo(168, 186, 188, 150, 170, 116);
            g.setStroke(new BasicStroke(20f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(contorno);
            g.draw(cola);
            Color colorCola = switch (t.patron()) {
                case CALICO -> sec;
                case PUNTAS -> sec;
                default -> base;
            };
            g.setStroke(new BasicStroke(14.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(colorCola);
            g.draw(cola);
            if (t.patron() == Patron.ATIGRADO) {
                g.setStroke(new BasicStroke(14.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f,
                        new float[]{5f, 9f}, 6f));
                g.setColor(sec);
                g.draw(cola);
            } else if (t.patron() == Patron.BICOLOR || t.patron() == Patron.GALAXIA) {
                g.setColor(t.patron() == Patron.BICOLOR ? sec : Tema.aclarar(base, 0.35));
                g.fill(new Ellipse2D.Double(163, 109, 14, 14));
            }
            g.setTransform(antes);
        }

        // ------------------------------------------------------------ cuerpo

        private void cuerpo() {
            AffineTransform antes = g.getTransform();
            double r = 1 + 0.02 * p.respiracion;
            g.translate(100, 190);
            g.scale(1 + 0.01 * p.respiracion, r);
            g.translate(-100, -190);
            Shape cuerpo = new Ellipse2D.Double(52, 104, 96, 86);
            g.setPaint(new GradientPaint(70, 110, Tema.aclarar(base, 0.10), 130, 190, Tema.oscurecer(base, 0.06)));
            g.fill(cuerpo);
            Shape clipAntes = g.getClip();
            g.clip(cuerpo);
            patronCuerpo();
            suciedad(new double[][]{{62, 150, 16, 10}, {116, 166, 13, 8}, {126, 130, 11, 7}});
            g.setClip(clipAntes);
            g.setStroke(new BasicStroke(3f));
            g.setColor(contorno);
            g.draw(cuerpo);
            g.setTransform(antes);
        }

        private void patronCuerpo() {
            switch (t.patron()) {
                case LISO -> {
                    g.setColor(Tema.alfa(Tema.aclarar(base, 0.2), 150));
                    g.fill(new Ellipse2D.Double(76, 126, 48, 56));
                }
                case ATIGRADO -> {
                    g.setColor(sec);
                    g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for (int i = 0; i < 3; i++) {
                        double yy = 124 + i * 18;
                        Path2D a = new Path2D.Double();
                        a.moveTo(48, yy);
                        a.quadTo(62, yy + 6, 72, yy - 3);
                        g.draw(a);
                        Path2D b = new Path2D.Double();
                        b.moveTo(152, yy);
                        b.quadTo(138, yy + 6, 128, yy - 3);
                        g.draw(b);
                    }
                    g.setColor(Tema.alfa(Tema.aclarar(base, 0.25), 140));
                    g.fill(new Ellipse2D.Double(80, 130, 40, 50));
                }
                case BICOLOR -> {
                    g.setColor(sec);
                    g.fill(new Ellipse2D.Double(74, 114, 52, 70));
                }
                case CALICO -> {
                    g.setColor(sec);
                    g.fill(new Ellipse2D.Double(44, 118, 42, 38));
                    g.setColor(extra);
                    g.fill(new Ellipse2D.Double(118, 140, 40, 34));
                    g.setColor(sec);
                    g.fill(new Ellipse2D.Double(128, 112, 22, 18));
                }
                case PUNTAS -> {
                    g.setPaint(new GradientPaint(100, 150, new Color(0, 0, 0, 0), 100, 192, Tema.alfa(sec, 120)));
                    g.fillRect(40, 100, 120, 100);
                }
                case MANCHAS -> {
                    g.setColor(sec);
                    double[][] manchas = {{70, 135, 7}, {122, 128, 6}, {112, 162, 8}, {78, 168, 6}, {134, 152, 5}};
                    for (double[] m : manchas) {
                        g.fill(new Ellipse2D.Double(m[0] - m[2], m[1] - m[2], m[2] * 2, m[2] * 2));
                    }
                }
                case GALAXIA -> {
                    g.setPaint(new GradientPaint(60, 110, base, 140, 190, Tema.mezclar(base, Tema.AZUL, 0.45)));
                    g.fillRect(40, 100, 120, 100);
                    g.setColor(sec);
                    g.fill(Iconos.destello(72, 140, 6));
                    g.fill(Iconos.destello(124, 132, 5));
                    g.fill(Iconos.destello(110, 168, 4));
                    g.fill(Iconos.destello(86, 166, 3.5));
                    g.fill(new Ellipse2D.Double(95, 128, 3, 3));
                    g.fill(new Ellipse2D.Double(130, 160, 2.5, 2.5));
                }
            }
        }

        private void patas() {
            Color colorPata = switch (t.patron()) {
                case BICOLOR, PUNTAS -> sec;
                default -> base;
            };
            for (double cx : new double[]{80, 120}) {
                Shape pata = new Ellipse2D.Double(cx - 15, 176, 30, 17);
                g.setColor(colorPata);
                g.fill(pata);
                g.setColor(contorno);
                g.setStroke(new BasicStroke(2.6f));
                g.draw(pata);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Tema.alfa(contorno, 200));
                g.draw(new Line2D.Double(cx - 4.5, 186, cx - 4.5, 191));
                g.draw(new Line2D.Double(cx + 4.5, 186, cx + 4.5, 191));
            }
        }

        // ------------------------------------------------------------ orejas

        private void orejas() {
            Color izquierda = base;
            Color derecha = base;
            if (t.patron() == Patron.CALICO) {
                izquierda = sec;
                derecha = extra;
            } else if (t.patron() == Patron.PUNTAS) {
                izquierda = sec;
                derecha = sec;
            }
            oreja(izquierda, p.orejasCaidas * -32 - p.orejaTic, false);
            AffineTransform antes = g.getTransform();
            g.translate(200, 0);
            g.scale(-1, 1);
            oreja(derecha, p.orejasCaidas * -32, true);
            g.setTransform(antes);
        }

        private void oreja(Color color, double angulo, boolean espejo) {
            AffineTransform antes = g.getTransform();
            g.rotate(Math.toRadians(angulo), 66, 54);
            Path2D o = new Path2D.Double();
            o.moveTo(42, 72);
            o.lineTo(46, 24);
            o.quadTo(48, 10, 60, 17);
            o.lineTo(94, 42);
            o.closePath();
            g.setColor(color);
            g.fill(o);
            g.setColor(contorno);
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(o);
            Path2D in = new Path2D.Double();
            in.moveTo(53, 58);
            in.lineTo(55, 30);
            in.quadTo(56, 23, 62, 27);
            in.lineTo(82, 43);
            in.closePath();
            Color interior = oscuro ? new Color(0xC97A95) : OREJA_INTERIOR;
            if (t.patron() == Patron.PUNTAS) {
                interior = Tema.mezclar(sec, OREJA_INTERIOR, 0.35);
            }
            g.setColor(interior);
            g.fill(in);
            g.setTransform(antes);
        }

        // ------------------------------------------------------------ cabeza

        private void cabeza() {
            Shape cabeza = new Ellipse2D.Double(34, 30, 132, 110);
            g.setPaint(new GradientPaint(60, 36, Tema.aclarar(base, 0.12), 140, 140, base));
            g.fill(cabeza);
            Shape clipAntes = g.getClip();
            g.clip(cabeza);
            patronCabeza();
            suciedad(new double[][]{{124, 52, 15, 9}, {52, 70, 10, 6}});
            g.setClip(clipAntes);
            g.setColor(contorno);
            g.setStroke(new BasicStroke(3f));
            g.draw(cabeza);
            if (p.espuma > 0.01) {
                espuma();
            }
        }

        private void patronCabeza() {
            switch (t.patron()) {
                case LISO -> {
                    g.setColor(Tema.alfa(Tema.aclarar(base, 0.18), 150));
                    g.fill(new Ellipse2D.Double(70, 92, 60, 40));
                }
                case ATIGRADO -> {
                    g.setColor(sec);
                    g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new Line2D.Double(88, 38, 91, 56));
                    g.draw(new Line2D.Double(100, 34, 100, 54));
                    g.draw(new Line2D.Double(112, 38, 109, 56));
                    g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new Line2D.Double(34, 84, 50, 88));
                    g.draw(new Line2D.Double(36, 96, 50, 97));
                    g.draw(new Line2D.Double(166, 84, 150, 88));
                    g.draw(new Line2D.Double(164, 96, 150, 97));
                    g.setColor(Tema.alfa(Tema.aclarar(base, 0.28), 150));
                    g.fill(new Ellipse2D.Double(70, 94, 60, 38));
                }
                case BICOLOR -> {
                    g.setColor(sec);
                    g.fill(new Ellipse2D.Double(62, 94, 76, 52));
                    Path2D franja = new Path2D.Double();
                    franja.moveTo(100, 50);
                    franja.curveTo(93, 68, 88, 88, 82, 100);
                    franja.lineTo(118, 100);
                    franja.curveTo(112, 88, 107, 68, 100, 50);
                    franja.closePath();
                    g.fill(franja);
                }
                case CALICO -> {
                    g.setColor(sec);
                    g.fill(new Ellipse2D.Double(22, 16, 74, 64));
                    g.setColor(extra);
                    g.fill(new Ellipse2D.Double(116, 26, 64, 56));
                }
                case PUNTAS -> {
                    g.setPaint(new RadialGradientPaint(new Point2D.Double(100, 104), 46,
                            new float[]{0.2f, 1f}, new Color[]{Tema.alfa(sec, 235), Tema.alfa(sec, 0)}));
                    g.fill(new Ellipse2D.Double(46, 58, 108, 86));
                }
                case MANCHAS -> {
                    g.setColor(sec);
                    double[][] manchas = {{58, 54, 7}, {142, 62, 6}, {122, 42, 4.5}, {150, 104, 4}};
                    for (double[] m : manchas) {
                        g.fill(new Ellipse2D.Double(m[0] - m[2], m[1] - m[2], m[2] * 2, m[2] * 2));
                    }
                }
                case GALAXIA -> {
                    g.setPaint(new GradientPaint(50, 30, Tema.aclarar(base, 0.1), 150, 140, Tema.mezclar(base, Tema.AZUL, 0.4)));
                    g.fillRect(30, 26, 140, 120);
                    g.setColor(sec);
                    g.fill(Iconos.destello(58, 56, 6));
                    g.fill(Iconos.destello(140, 52, 4.5));
                    g.fill(Iconos.destello(120, 40, 3.5));
                    g.fill(new Ellipse2D.Double(80, 44, 3, 3));
                    g.fill(new Ellipse2D.Double(150, 78, 2.5, 2.5));
                    g.setColor(Tema.alfa(Tema.aclarar(base, 0.35), 120));
                    g.fill(new Ellipse2D.Double(70, 94, 60, 38));
                }
            }
        }

        private void suciedad(double[][] manchas) {
            if (p.suciedad <= 0.01) {
                return;
            }
            g.setColor(new Color(110, 84, 60, (int) (120 * p.suciedad)));
            for (double[] m : manchas) {
                g.fill(new Ellipse2D.Double(m[0], m[1], m[2], m[3]));
                g.fill(new Ellipse2D.Double(m[0] + m[2] * 0.6, m[1] + m[3] * 0.5, m[2] * 0.5, m[3] * 0.6));
            }
        }

        private void espuma() {
            int alfa = (int) (235 * Math.min(1, p.espuma));
            double[][] burbujas = {{68, 40, 11}, {86, 30, 13}, {105, 27, 14}, {124, 31, 12}, {140, 42, 10},
                    {56, 54, 8}, {150, 56, 7}};
            for (double[] b : burbujas) {
                Ellipse2D e = new Ellipse2D.Double(b[0] - b[2], b[1] - b[2], b[2] * 2, b[2] * 2);
                g.setColor(new Color(255, 255, 255, alfa));
                g.fill(e);
                g.setColor(new Color(170, 210, 255, alfa / 2));
                g.setStroke(new BasicStroke(1.4f));
                g.draw(e);
            }
        }

        // -------------------------------------------------------------- cara

        private void cara() {
            Expresion e = p.expresion;
            boolean triste = e == Expresion.TRISTE || e == Expresion.LLORANDO;
            ojo(75, 87, e, false);
            ojo(125, 87, e, true);
            if (triste || e == Expresion.PREOCUPADO) {
                g.setColor(rasgosOjos);
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(63, 70, 85, 64));
                g.draw(new Line2D.Double(137, 70, 115, 64));
            }
            double rubor = Math.max(p.rubor, 0.0);
            if (rubor > 0.01) {
                g.setColor(Tema.alfa(RUBOR, (int) (60 + 110 * rubor)));
                g.fill(new Ellipse2D.Double(51, 99, 22, 12));
                g.fill(new Ellipse2D.Double(127, 99, 22, 12));
            }
            bigotes();
            nariz();
            boca(e);
            if (e == Expresion.LLORANDO) {
                lagrima(66, 100 + p.lagrimas * 26, 1 - p.lagrimas);
                lagrima(134, 100 + ((p.lagrimas + 0.5) % 1) * 26, 1 - (p.lagrimas + 0.5) % 1);
            }
        }

        private void ojo(double cx, double cy, Expresion e, boolean derecho) {
            switch (e) {
                case FELIZ, RADIANTE, COMIENDO -> {
                    Path2D arco = new Path2D.Double();
                    arco.moveTo(cx - 11, cy + 3);
                    arco.quadTo(cx, cy - 12, cx + 11, cy + 3);
                    g.setColor(rasgosOjos);
                    g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(arco);
                }
                case DORMIDO, PARPADEO -> {
                    Path2D linea = new Path2D.Double();
                    linea.moveTo(cx - 11, cy);
                    linea.quadTo(cx, cy + 7, cx + 11, cy);
                    g.setColor(rasgosOjos);
                    g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(linea);
                }
                default -> ojoAbierto(cx, cy, e);
            }
        }

        private void ojoAbierto(double cx, double cy, Expresion e) {
            boolean sorpresa = e == Expresion.SORPRENDIDO;
            boolean triste = e == Expresion.TRISTE || e == Expresion.LLORANDO;
            double ancho = sorpresa ? 29 : 26;
            double alto = sorpresa ? 32 : (triste ? 25 : 30);
            Shape ojo = new Ellipse2D.Double(cx - ancho / 2, cy - alto / 2 + (triste ? 2 : 0), ancho, alto);
            g.setColor(OJO_FONDO);
            g.fill(ojo);
            Shape clipAntes = g.getClip();
            g.clip(ojo);
            double ix = cx + p.mirarX * 2.8;
            double iy = cy + p.mirarY * 3.2 + (triste ? 2 : 0);
            Color ojos = t.ojos();
            g.setPaint(new GradientPaint((float) ix, (float) (iy - 12), Tema.aclarar(ojos, 0.3),
                    (float) ix, (float) (iy + 12), Tema.oscurecer(ojos, 0.2)));
            g.fill(new Ellipse2D.Double(ix - 10, iy - 12, 20, 24));
            double pw = sorpresa ? 7 : 9;
            double ph = sorpresa ? 8 : 16;
            g.setColor(new Color(0x120E22));
            g.fill(new Ellipse2D.Double(ix - pw / 2, iy - ph / 2, pw, ph));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(ix - 7.5, iy - 10.5, 8.5, 8.5));
            g.fill(new Ellipse2D.Double(ix + 2.5, iy + 4, 3.6, 3.6));
            g.setClip(clipAntes);
            g.setColor(oscuro ? new Color(0x0C0A16) : Tema.oscurecer(contorno, 0.3));
            g.setStroke(new BasicStroke(2f));
            g.draw(ojo);
        }

        private void nariz() {
            Path2D nariz = new Path2D.Double();
            nariz.moveTo(94, 101);
            nariz.quadTo(100, 98, 106, 101);
            nariz.quadTo(104, 107, 100, 108);
            nariz.quadTo(96, 107, 94, 101);
            nariz.closePath();
            g.setColor(NARIZ);
            g.fill(nariz);
            g.setColor(Tema.oscurecer(NARIZ, 0.35));
            g.setStroke(new BasicStroke(1.4f));
            g.draw(nariz);
        }

        private void boca(Expresion e) {
            g.setColor(rasgos);
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (e) {
                case RADIANTE -> bocaAbierta(1.0);
                case COMIENDO -> {
                    if (p.masticar > 0.5) {
                        bocaAbierta(0.55);
                    } else {
                        bocaW();
                    }
                }
                case TRISTE, LLORANDO -> {
                    Path2D b = new Path2D.Double();
                    b.moveTo(91, 118);
                    b.quadTo(100, 110, 109, 118);
                    g.draw(b);
                }
                case SORPRENDIDO -> {
                    Ellipse2D o = new Ellipse2D.Double(95.5, 111, 9, 10);
                    g.setColor(BOCA);
                    g.fill(o);
                    g.setColor(rasgos);
                    g.draw(o);
                }
                case PREOCUPADO -> {
                    Path2D b = new Path2D.Double();
                    b.moveTo(91, 116);
                    b.quadTo(95.5, 112, 100, 116);
                    b.quadTo(104.5, 120, 109, 116);
                    g.draw(b);
                }
                default -> bocaW();
            }
        }

        private void bocaW() {
            Path2D b = new Path2D.Double();
            b.moveTo(100, 108);
            b.lineTo(100, 111);
            b.moveTo(100, 111);
            b.quadTo(96, 118, 90, 113);
            b.moveTo(100, 111);
            b.quadTo(104, 118, 110, 113);
            g.draw(b);
        }

        private void bocaAbierta(double apertura) {
            Path2D b = new Path2D.Double();
            b.moveTo(89, 110);
            b.quadTo(100, 113, 111, 110);
            b.quadTo(108, 110 + 16 * apertura, 100, 111 + 17 * apertura);
            b.quadTo(92, 110 + 16 * apertura, 89, 110);
            b.closePath();
            g.setColor(BOCA);
            g.fill(b);
            Shape clipAntes = g.getClip();
            g.clip(b);
            g.setColor(LENGUA);
            g.fill(new Ellipse2D.Double(93.5, 110 + 9 * apertura, 13, 10));
            g.setClip(clipAntes);
            g.setColor(rasgos);
            g.draw(b);
        }

        private void bigotes() {
            g.setColor(Tema.alfa(rasgos, 150));
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(62, 104, 35, 97));
            g.draw(new Line2D.Double(62, 109, 32, 109));
            g.draw(new Line2D.Double(62, 114, 35, 120));
            g.draw(new Line2D.Double(138, 104, 165, 97));
            g.draw(new Line2D.Double(138, 109, 168, 109));
            g.draw(new Line2D.Double(138, 114, 165, 120));
        }

        private void lagrima(double x, double y, double alfa) {
            Path2D gota = new Path2D.Double();
            gota.moveTo(x, y - 6);
            gota.quadTo(x + 5, y + 1, x, y + 5);
            gota.quadTo(x - 5, y + 1, x, y - 6);
            gota.closePath();
            g.setColor(Tema.alfa(LAGRIMA, (int) (230 * Math.max(0, Math.min(1, alfa)))));
            g.fill(gota);
        }
    }
}
