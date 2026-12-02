package ec.edu.uta.aulalogica.vista.gato;

import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.TipoGato;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.gato.DibujanteGato.Expresion;
import ec.edu.uta.aulalogica.vista.gato.DibujanteGato.Pose;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * El gato animado: respira, mueve la cola, parpadea, sigue el mouse con la mirada
 * y reacciona (salta, ronronea, se baña, come, juega, celebra o se preocupa).
 * Su ánimo se calcula con los indicadores de la Mascota.
 */
public class GatoAnimado extends JComponent {

    public enum Reaccion { FELIZ, ACARICIAR, BANO, COMER, JUGAR, CELEBRAR, ANIMO, SALUDO }

    private TipoGato tipo;
    private final Supplier<Mascota> estado;
    private final Timer timer;
    private final Random azar = new Random();
    private final List<Particula> particulas = new ArrayList<>();

    private long ultimoNs;
    private double t;
    private Reaccion reaccion;
    private double reaccionInicio;
    private double reaccionDuracion;
    private double proximoParpadeo = 2.5;
    private double finParpadeo = -1;
    private double proximoTic = 4;
    private double finTic = -1;
    private boolean dormido;
    private boolean mostrarNecesidades = true;
    private boolean resplandor = true;
    private Point2D.Double mouse;
    private Runnable alClic;

    // Geometría del último dibujo (para convertir coordenadas del mouse)
    private double ox;
    private double oy;
    private double tam = 1;

    public GatoAnimado(TipoGato tipo, Supplier<Mascota> estado) {
        this.tipo = tipo;
        this.estado = estado;
        setOpaque(false);
        timer = new Timer(33, e -> avanzar());
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = aGato(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouse = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (alClic != null) {
                    alClic.run();
                }
            }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(240, 220);
    }

    public void setTipo(TipoGato tipo) {
        this.tipo = tipo;
        repaint();
    }

    public TipoGato getTipo() {
        return tipo;
    }

    /** Acción al hacer clic sobre el gato (por ejemplo, acariciarlo). */
    public void setAlClic(Runnable alClic) {
        this.alClic = alClic;
        setCursor(alClic == null ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setDormido(boolean dormido) {
        this.dormido = dormido;
    }

    public void setMostrarNecesidades(boolean mostrar) {
        this.mostrarNecesidades = mostrar;
    }

    public void setResplandor(boolean resplandor) {
        this.resplandor = resplandor;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        ultimoNs = System.nanoTime();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    private Point2D.Double aGato(int x, int y) {
        return new Point2D.Double((x - ox) * 200.0 / tam, (y - oy) * 200.0 / tam);
    }

    // ------------------------------------------------------------ reacciones

    public void reaccionar(Reaccion r) {
        reaccion = r;
        reaccionInicio = t;
        dormido = false;
        reaccionDuracion = switch (r) {
            case FELIZ, SALUDO -> 1.3;
            case ACARICIAR -> 1.4;
            case BANO -> 2.8;
            case COMER -> 2.4;
            case JUGAR -> 2.8;
            case CELEBRAR -> 3.0;
            case ANIMO -> 2.0;
        };
        switch (r) {
            case FELIZ, SALUDO -> {
                for (int i = 0; i < 5; i++) {
                    particulas.add(Particula.corazon(azar, 100 + (azar.nextDouble() - 0.5) * 90, 50 + azar.nextDouble() * 30));
                }
                for (int i = 0; i < 6; i++) {
                    particulas.add(Particula.estrella(azar, 30 + azar.nextDouble() * 140, 30 + azar.nextDouble() * 120));
                }
            }
            case ACARICIAR -> {
                for (int i = 0; i < 4; i++) {
                    particulas.add(Particula.corazon(azar, 100 + (azar.nextDouble() - 0.5) * 70, 40 + azar.nextDouble() * 20));
                }
            }
            case CELEBRAR -> {
                for (int i = 0; i < 40; i++) {
                    particulas.add(Particula.confeti(azar, 100 + (azar.nextDouble() - 0.5) * 60, 60));
                }
                for (int i = 0; i < 8; i++) {
                    particulas.add(Particula.estrella(azar, 20 + azar.nextDouble() * 160, 20 + azar.nextDouble() * 140));
                }
            }
            case BANO -> {
                for (int i = 0; i < 10; i++) {
                    particulas.add(Particula.burbuja(azar, 40 + azar.nextDouble() * 120, 60 + azar.nextDouble() * 120));
                }
            }
            case ANIMO -> particulas.add(Particula.sudor(150, 52));
            default -> {
            }
        }
    }

    // ------------------------------------------------------------- animación

    private void avanzar() {
        if (!isShowing()) {
            return;
        }
        long ahora = System.nanoTime();
        double dt = Math.min(0.1, (ahora - ultimoNs) / 1e9);
        ultimoNs = ahora;
        t += dt;

        Iterator<Particula> it = particulas.iterator();
        while (it.hasNext()) {
            Particula p = it.next();
            p.actualizar(dt);
            if (p.muerta()) {
                it.remove();
            }
        }
        if (reaccion != null && t - reaccionInicio > reaccionDuracion) {
            reaccion = null;
        }
        if (dormido && reaccion == null && azar.nextDouble() < dt * 0.9) {
            particulas.add(Particula.zzz(azar, 140, 48));
        }
        if (reaccion == Reaccion.BANO) {
            if (azar.nextDouble() < dt * 10) {
                particulas.add(Particula.burbuja(azar, 40 + azar.nextDouble() * 120, 80 + azar.nextDouble() * 100));
            }
            if (azar.nextDouble() < dt * 25) {
                particulas.add(Particula.gota(azar, 45 + azar.nextDouble() * 110, -5));
            }
        }
        if (reaccion == Reaccion.COMER && azar.nextDouble() < dt * 6) {
            particulas.add(Particula.migaja(azar, 92 + azar.nextDouble() * 16, 118));
        }
        if (reaccion == Reaccion.ACARICIAR && azar.nextDouble() < dt * 4) {
            particulas.add(Particula.corazon(azar, 100 + (azar.nextDouble() - 0.5) * 70, 40));
        }
        if (t > proximoParpadeo) {
            finParpadeo = t + 0.14;
            proximoParpadeo = t + 2.5 + azar.nextDouble() * 3.5;
        }
        if (t > proximoTic) {
            finTic = t + 0.3;
            proximoTic = t + 4 + azar.nextDouble() * 6;
        }
        repaint();
    }

    private static double saltos(double rt, int cantidad, double periodo, double altura) {
        if (rt > cantidad * periodo) {
            return 0;
        }
        return Math.abs(Math.sin(rt / periodo * Math.PI)) * altura;
    }

    private static double limitar(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private Pose calcularPose() {
        Pose p = new Pose();
        Mascota m = estado == null ? null : estado.get();
        double vida = m == null ? 80 : m.vida();
        p.respiracion = Math.sin(t * 2 * Math.PI / 3.2);
        p.cola = Math.sin(t * 2 * Math.PI / 2.6) * 14;

        if (vida >= 65) {
            p.expresion = Expresion.NORMAL;
            p.rubor = vida >= 85 ? 0.45 : 0.2;
        } else if (vida >= 40) {
            p.expresion = Expresion.NORMAL;
        } else if (vida >= 20) {
            p.expresion = Expresion.TRISTE;
            p.orejasCaidas = 0.55;
            p.mirarY = 0.5;
            p.cola *= 0.4;
        } else {
            p.expresion = Expresion.LLORANDO;
            p.orejasCaidas = 0.9;
            p.mirarY = 0.6;
            p.cola *= 0.25;
            p.lagrimas = (t * 0.6) % 1.0;
        }
        if (m != null) {
            p.suciedad = limitar((40 - m.getLimpieza()) / 40.0, 0, 1);
        }
        if (mouse != null) {
            p.mirarX = limitar((mouse.x - 100) / 60.0, -1, 1);
            p.mirarY = limitar((mouse.y - 87) / 60.0, -1, 1);
        } else if (p.expresion == Expresion.NORMAL) {
            p.mirarX = Math.sin(t * 0.45) * 0.5;
        }
        if (t < finParpadeo && (p.expresion == Expresion.NORMAL || p.expresion == Expresion.TRISTE)) {
            p.expresion = Expresion.PARPADEO;
        }
        if (t < finTic) {
            p.orejaTic = 14 * Math.sin((finTic - t) / 0.3 * Math.PI);
        }
        if (dormido && reaccion == null) {
            p.expresion = Expresion.DORMIDO;
            p.respiracion = Math.sin(t * 2 * Math.PI / 4.5) * 1.6;
            p.cola *= 0.2;
            p.inclinacion = 6;
            p.lagrimas = 0;
        }
        if (reaccion != null) {
            double rt = t - reaccionInicio;
            double f = rt / reaccionDuracion;
            p.lagrimas = 0;
            p.orejasCaidas = 0;
            switch (reaccion) {
                case FELIZ, SALUDO -> {
                    p.expresion = Expresion.RADIANTE;
                    p.rubor = 1;
                    p.salto = saltos(rt, 2, 0.45, 22);
                    p.cola = Math.sin(t * 10) * 20;
                }
                case ACARICIAR -> {
                    p.expresion = Expresion.FELIZ;
                    p.rubor = 1;
                    p.inclinacion = Math.sin(rt * 6) * 8;
                    p.orejasCaidas = 0.25;
                }
                case BANO -> {
                    p.expresion = rt < 0.6 ? Expresion.SORPRENDIDO : Expresion.FELIZ;
                    p.espuma = f < 0.8 ? Math.min(1, rt * 3) : (1 - f) / 0.2;
                    p.suciedad = Math.max(0, p.suciedad * (1 - f * 2));
                    p.inclinacion = Math.sin(rt * 9) * 4;
                }
                case COMER -> {
                    p.expresion = Expresion.COMIENDO;
                    p.masticar = (Math.sin(rt * 14) + 1) / 2;
                    p.mirarY = 0.6;
                    p.inclinacion = 4;
                    p.rubor = 0.5;
                }
                case JUGAR -> {
                    p.expresion = (rt % 0.9) < 0.5 ? Expresion.RADIANTE : Expresion.NORMAL;
                    p.mirarX = Math.sin(rt * 4);
                    p.mirarY = 0.4;
                    p.salto = saltos(rt, 3, 0.5, 16);
                    p.cola = Math.sin(t * 12) * 22;
                }
                case CELEBRAR -> {
                    p.expresion = Expresion.RADIANTE;
                    p.rubor = 1;
                    p.salto = saltos(rt, 4, 0.55, 30);
                    p.cola = Math.sin(t * 12) * 24;
                }
                case ANIMO -> {
                    p.expresion = rt < 0.7 ? Expresion.SORPRENDIDO : Expresion.PREOCUPADO;
                    p.orejasCaidas = 0.35;
                    p.mirarY = 0.3;
                }
            }
        }
        return p;
    }

    // ---------------------------------------------------------------- dibujo

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth();
        int h = getHeight();
        tam = Math.min(w, h) * 0.9;
        ox = (w - tam) / 2;
        oy = (h - tam) / 2 + tam * 0.05;
        if (resplandor) {
            float radio = (float) (tam * 0.58);
            if (radio > 1) {
                g.setPaint(new RadialGradientPaint(new Point2D.Double(w / 2.0, oy + tam * 0.55), radio,
                        new float[]{0f, 1f}, new Color[]{Tema.alfa(Tema.MORADO, 75), Tema.alfa(Tema.MORADO, 0)}));
                g.fillRect(0, 0, w, h);
            }
        }
        Pose pose = calcularPose();
        DibujanteGato.dibujar(g, tipo, pose, ox, oy, tam);

        AffineTransform antes = g.getTransform();
        g.translate(ox, oy);
        g.scale(tam / 200.0, tam / 200.0);
        dibujarAccesorios(g);
        for (Particula p : particulas) {
            p.dibujar(g);
        }
        if (reaccion == null && !dormido && mostrarNecesidades) {
            dibujarNecesidades(g);
        }
        g.setTransform(antes);
        g.dispose();
    }

    private void dibujarAccesorios(Graphics2D g) {
        if (reaccion == Reaccion.COMER) {
            double f = (t - reaccionInicio) / reaccionDuracion;
            Path2D plato = new Path2D.Double();
            plato.moveTo(64, 180);
            plato.lineTo(136, 180);
            plato.quadTo(132, 197, 117, 198);
            plato.lineTo(83, 198);
            plato.quadTo(68, 197, 64, 180);
            plato.closePath();
            g.setPaint(new GradientPaint(64, 180, Tema.MORADO, 136, 198, Tema.AZUL));
            g.fill(plato);
            g.setColor(Tema.MORADO_CLARO);
            g.fill(new Ellipse2D.Double(64, 175, 72, 10));
            g.setColor(new Color(0xA0663A));
            int croquetas = (int) Math.round(7 * (1 - f));
            for (int i = 0; i < croquetas; i++) {
                g.fill(new Ellipse2D.Double(74 + i * 8, 172 + (i % 2) * 3, 8, 6));
            }
        } else if (reaccion == Reaccion.JUGAR) {
            double rt = t - reaccionInicio;
            double bx = 100 + Math.sin(rt * 4) * 72;
            double by = 172 - Math.abs(Math.sin(rt * 8)) * 22;
            Ellipse2D bola = new Ellipse2D.Double(bx - 13, by - 13, 26, 26);
            g.setColor(Tema.ROSA);
            g.fill(bola);
            g.setColor(Tema.oscurecer(Tema.ROSA, 0.3));
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(bola);
            Path2D hilo = new Path2D.Double();
            hilo.moveTo(bx - 10, by - 4);
            hilo.quadTo(bx, by - 10, bx + 9, by + 5);
            g.draw(hilo);
            Path2D hilo2 = new Path2D.Double();
            hilo2.moveTo(bx - 8, by + 7);
            hilo2.quadTo(bx + 2, by, bx + 10, by - 6);
            g.draw(hilo2);
            Path2D suelto = new Path2D.Double();
            suelto.moveTo(bx + 12, by + 4);
            suelto.quadTo(bx + 24, by + 10, bx + 20, by + 18);
            g.draw(suelto);
        }
    }

    private void dibujarNecesidades(Graphics2D g) {
        Mascota m = estado == null ? null : estado.get();
        if (m == null) {
            return;
        }
        if (m.getLimpieza() < 30) {
            g.setColor(new Color(150, 200, 110, 150));
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 2; i++) {
                double fase = (t * 0.6 + i * 0.5) % 1.0;
                double x = i == 0 ? 40 : 160;
                double y0 = 165 - fase * 40;
                Path2D ola = new Path2D.Double();
                ola.moveTo(x, y0);
                ola.quadTo(x + 6, y0 - 8, x, y0 - 16);
                ola.quadTo(x - 6, y0 - 24, x, y0 - 32);
                g.draw(ola);
            }
        }
        Iconos.Tipo icono = null;
        Color color = Tema.MORADO_CLARO;
        double minimo = Math.min(Math.min(m.getComida(), m.getLimpieza()), Math.min(m.getCarino(), m.getFelicidad()));
        if (minimo < 35) {
            if (minimo == m.getComida()) {
                icono = Iconos.Tipo.PESCADO;
                color = Tema.AVISO;
            } else if (minimo == m.getLimpieza()) {
                icono = Iconos.Tipo.BURBUJAS;
                color = Tema.CIAN;
            } else if (minimo == m.getCarino()) {
                icono = Iconos.Tipo.CORAZON;
                color = Tema.ROSA;
            } else {
                icono = Iconos.Tipo.OVILLO;
                color = Tema.MORADO_CLARO;
            }
        }
        if (icono != null) {
            double pulso = 1 + Math.sin(t * 4) * 0.05;
            g.setColor(Tema.PANEL_2);
            g.setStroke(new BasicStroke(1.6f));
            Ellipse2D grande = new Ellipse2D.Double(178 - 17 * pulso, 28 - 17 * pulso, 34 * pulso, 34 * pulso);
            g.fill(grande);
            g.fill(new Ellipse2D.Double(163, 49, 8, 8));
            g.fill(new Ellipse2D.Double(157, 60, 5, 5));
            g.setColor(Tema.alfa(color, 180));
            g.draw(grande);
            g.draw(new Ellipse2D.Double(163, 49, 8, 8));
            Iconos.pintar(g, icono, 178 - 10, 28 - 10, 20, color);
        }
    }

    // ============================================================ partículas

    /** Pequeños efectos: corazones, estrellas, burbujas, confeti, zzz, gotas... */
    private static final class Particula {
        enum Tipo { CORAZON, ESTRELLA, BURBUJA, CONFETI, ZZZ, GOTA, MIGAJA, SUDOR }

        private static final Color[] CONFETI = {Tema.MORADO, Tema.AZUL, Tema.EXITO, Tema.AVISO, Tema.ROSA, Tema.CIAN};

        Tipo tipo;
        double x;
        double y;
        double vx;
        double vy;
        double gravedad;
        double vida;
        double duracion;
        double rot;
        double vrot;
        double tam;
        Color color;

        static Particula corazon(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.CORAZON;
            p.x = x;
            p.y = y;
            p.vx = (r.nextDouble() - 0.5) * 20;
            p.vy = -35 - r.nextDouble() * 25;
            p.duracion = 1.3 + r.nextDouble() * 0.6;
            p.tam = 10 + r.nextDouble() * 8;
            p.color = r.nextBoolean() ? new Color(0xFF6B9A) : new Color(0xFF8FB8);
            return p;
        }

        static Particula estrella(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.ESTRELLA;
            p.x = x;
            p.y = y;
            p.vy = -8;
            p.duracion = 0.8 + r.nextDouble() * 0.6;
            p.tam = 5 + r.nextDouble() * 6;
            p.color = r.nextBoolean() ? Tema.AVISO : Color.WHITE;
            return p;
        }

        static Particula burbuja(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.BURBUJA;
            p.x = x;
            p.y = y;
            p.vx = (r.nextDouble() - 0.5) * 16;
            p.vy = -18 - r.nextDouble() * 22;
            p.duracion = 1.2 + r.nextDouble() * 1.0;
            p.tam = 4 + r.nextDouble() * 7;
            return p;
        }

        static Particula confeti(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.CONFETI;
            p.x = x;
            p.y = y;
            p.vx = (r.nextDouble() - 0.5) * 200;
            p.vy = -120 - r.nextDouble() * 110;
            p.gravedad = 230;
            p.duracion = 1.6 + r.nextDouble() * 0.8;
            p.rot = r.nextDouble() * Math.PI;
            p.vrot = (r.nextDouble() - 0.5) * 14;
            p.tam = 5 + r.nextDouble() * 4;
            p.color = CONFETI[r.nextInt(CONFETI.length)];
            return p;
        }

        static Particula zzz(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.ZZZ;
            p.x = x;
            p.y = y;
            p.vx = 10 + r.nextDouble() * 6;
            p.vy = -16;
            p.duracion = 2.2;
            p.tam = 10;
            return p;
        }

        static Particula gota(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.GOTA;
            p.x = x;
            p.y = y;
            p.vy = 120 + r.nextDouble() * 60;
            p.gravedad = 120;
            p.duracion = 1.2;
            p.tam = 4 + r.nextDouble() * 2;
            return p;
        }

        static Particula migaja(Random r, double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.MIGAJA;
            p.x = x;
            p.y = y;
            p.vx = (r.nextDouble() - 0.5) * 50;
            p.vy = -20;
            p.gravedad = 260;
            p.duracion = 0.6;
            p.tam = 3.5;
            return p;
        }

        static Particula sudor(double x, double y) {
            Particula p = new Particula();
            p.tipo = Tipo.SUDOR;
            p.x = x;
            p.y = y;
            p.vy = 8;
            p.duracion = 1.8;
            p.tam = 7;
            return p;
        }

        void actualizar(double dt) {
            vida += dt;
            vy += gravedad * dt;
            x += vx * dt;
            y += vy * dt;
            rot += vrot * dt;
            if (tipo == Tipo.CORAZON || tipo == Tipo.BURBUJA) {
                x += Math.sin(vida * 5) * 0.35;
            }
        }

        boolean muerta() {
            return vida >= duracion || (tipo == Tipo.GOTA && y > 200);
        }

        void dibujar(Graphics2D g) {
            double f = vida / duracion;
            int alfa = (int) (255 * (f > 0.6 ? Math.max(0, (1 - f) / 0.4) : 1));
            switch (tipo) {
                case CORAZON -> {
                    double s = tam * Math.min(1, vida * 5);
                    g.setColor(Tema.alfa(color, alfa));
                    g.fill(Iconos.corazon(x, y, s));
                }
                case ESTRELLA -> {
                    double s = tam * Math.sin(Math.min(1, f) * Math.PI);
                    g.setColor(Tema.alfa(color, alfa));
                    g.fill(Iconos.destello(x, y, Math.max(0.1, s)));
                }
                case BURBUJA -> {
                    Ellipse2D e = new Ellipse2D.Double(x - tam, y - tam, tam * 2, tam * 2);
                    g.setColor(new Color(160, 210, 255, alfa / 4));
                    g.fill(e);
                    g.setColor(new Color(235, 245, 255, alfa * 3 / 4));
                    g.setStroke(new BasicStroke(1.3f));
                    g.draw(e);
                    g.setColor(new Color(255, 255, 255, alfa));
                    g.fill(new Ellipse2D.Double(x - tam * 0.5, y - tam * 0.6, tam * 0.5, tam * 0.4));
                }
                case CONFETI -> {
                    AffineTransform antes = g.getTransform();
                    g.translate(x, y);
                    g.rotate(rot);
                    g.setColor(Tema.alfa(color, alfa));
                    g.fill(new Rectangle2D.Double(-tam / 2, -tam / 4, tam, tam / 2));
                    g.setTransform(antes);
                }
                case ZZZ -> {
                    g.setColor(Tema.alfa(Tema.MORADO_CLARO, alfa));
                    g.setFont(Tema.fuente(Font.BOLD, (float) (tam + f * 8)));
                    g.drawString("z", (float) x, (float) y);
                }
                case GOTA, SUDOR -> {
                    Path2D gota = new Path2D.Double();
                    gota.moveTo(x, y - tam);
                    gota.quadTo(x + tam * 0.75, y + tam * 0.2, x, y + tam * 0.7);
                    gota.quadTo(x - tam * 0.75, y + tam * 0.2, x, y - tam);
                    gota.closePath();
                    g.setColor(new Color(124, 196, 255, Math.min(alfa, 220)));
                    g.fill(gota);
                }
                case MIGAJA -> {
                    g.setColor(new Color(160, 102, 58, alfa));
                    g.fill(new Ellipse2D.Double(x - tam / 2, y - tam / 2, tam, tam));
                }
            }
        }
    }
}
