package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Ejercicio;
import ec.edu.uta.aulalogica.modelo.TipoEjercicio;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.InsigniaIcono;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/** Resultado del examen final: nota, si aprobó, y revisión de cada pregunta. */
public class PanelResultadoExamen extends JPanel {

    public PanelResultadoExamen(VentanaPrincipal v, ProgresoServicio.ResultadoExamen r) {
        super(new BorderLayout());
        setOpaque(false);

        PanelScroll col = new PanelScroll(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(new EmptyBorder(0, 0, 10, 8));

        Color color = r.aprobado() ? Tema.EXITO : Tema.AVISO;
        Tarjeta cabecera = new Tarjeta(new BorderLayout(26, 0)).degradado(
                r.aprobado() ? new Color(0x10332B) : new Color(0x33280F), Tema.PANEL);
        cabecera.borde(Tema.alfa(color, 150));
        cabecera.relleno(24, 28, 24, 28);
        cabecera.add(new Medidor(r.nota(), color), BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Textos.antetitulo(r.unidad().etiqueta() + " · Examen final", color));
        textos.add(Box.createVerticalStrut(6));
        textos.add(Textos.etiqueta(r.aprobado() ? "¡Aprobaste!" : "Aún no lo apruebas", 28f, Font.BOLD, Tema.TEXTO));
        textos.add(Box.createVerticalStrut(6));
        textos.add(Textos.etiqueta(r.correctas() + " de " + r.total() + " respuestas correctas · nota mínima "
                + ProgresoServicio.NOTA_MINIMA + " %", 14f, Font.PLAIN, Tema.TEXTO_2));
        textos.add(Box.createVerticalStrut(10));
        String mensaje;
        if (r.aprobado() && r.desbloqueada() != null) {
            mensaje = "Desbloqueaste la **" + r.desbloqueada().etiqueta() + ": " + r.desbloqueada().getTitulo()
                    + "**. Tu gato ganó 5 croquetas.";
        } else if (r.aprobado() && r.primeraAprobacion()) {
            mensaje = "¡Terminaste la última unidad! Tu gato está orgulloso de ti.";
        } else if (r.aprobado()) {
            mensaje = "Ya tenías esta unidad aprobada. Se guarda tu mejor nota.";
        } else {
            mensaje = "Revisa abajo las preguntas que fallaste, repasa la materia y vuelve a intentarlo. "
                    + "Puedes repetir el examen las veces que quieras.";
        }
        textos.add(Textos.rico(mensaje, 14f, Font.PLAIN, Tema.TEXTO));
        textos.add(Box.createVerticalStrut(14));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        Boton volver = new Boton("Volver a la unidad", Iconos.Tipo.FLECHA_IZQ, Boton.Estilo.SECUNDARIO);
        volver.addActionListener(e -> v.irUnidad(r.unidad()));
        botones.add(volver);
        botones.add(Box.createHorizontalStrut(10));
        if (r.aprobado() && r.desbloqueada() != null) {
            Boton siguiente = new Boton("Ir a la " + r.desbloqueada().etiqueta(), Iconos.Tipo.FLECHA_DER,
                    Boton.Estilo.EXITO);
            siguiente.addActionListener(e -> v.irUnidad(r.desbloqueada()));
            botones.add(siguiente);
        } else if (!r.aprobado()) {
            Boton repetir = new Boton("Intentar de nuevo", Iconos.Tipo.BIRRETE, Boton.Estilo.PRIMARIO);
            repetir.addActionListener(e -> v.irExamen(r.unidad()));
            botones.add(repetir);
        } else {
            Boton mapa = new Boton("Ver unidades", Iconos.Tipo.CAMINO, Boton.Estilo.PRIMARIO);
            mapa.addActionListener(e -> v.irUnidades());
            botones.add(mapa);
        }
        textos.add(botones);
        cabecera.add(textos, BorderLayout.CENTER);
        agregar(col, cabecera, 22);

        col.add(Textos.etiqueta("Revisión de tus respuestas", 19f, Font.BOLD, Tema.TEXTO));
        col.add(Box.createVerticalStrut(12));
        for (int i = 0; i < r.total(); i++) {
            Ejercicio e = r.unidad().getExamen().get(i);
            boolean ok = r.detalle().get(i);
            Tarjeta t = new Tarjeta(new BorderLayout(14, 0));
            t.borde(Tema.alfa(ok ? Tema.EXITO : Tema.ERROR, 110));
            t.relleno(16, 18, 16, 18);
            JPanel izq = new JPanel(new BorderLayout());
            izq.setOpaque(false);
            izq.add(new InsigniaIcono(ok ? Iconos.Tipo.CHECK : Iconos.Tipo.CERRAR, ok ? Tema.EXITO : Tema.ERROR, 36),
                    BorderLayout.NORTH);
            t.add(izq, BorderLayout.WEST);
            JPanel c = new JPanel();
            c.setOpaque(false);
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.add(Textos.antetitulo("Pregunta " + (i + 1) + " · " + e.getTipo().getEtiqueta(), Tema.TEXTO_3));
            c.add(Box.createVerticalStrut(4));
            c.add(Textos.rico(e.getEnunciado(), 14.5f, Font.BOLD, Tema.TEXTO));
            c.add(Box.createVerticalStrut(6));
            boolean codigo = e.getTipo() == TipoEjercicio.CODIGO;
            String tuya = e.describirRespuesta(r.respuestas().get(i));
            c.add(Textos.rico("**Tu respuesta:** " + (codigo ? "`" + tuya + "`" : tuya), 13.5f, Font.PLAIN,
                    ok ? Tema.EXITO : Tema.ERROR));
            if (!ok) {
                String buena = e.respuestaCorrectaTexto();
                c.add(Textos.rico("**Correcta:** " + (codigo ? "`" + buena + "`" : buena), 13.5f, Font.PLAIN,
                        Tema.TEXTO));
            }
            if (!e.getExplicacion().isBlank()) {
                c.add(Box.createVerticalStrut(4));
                c.add(Textos.rico(e.getExplicacion(), 13f, Font.PLAIN, Tema.TEXTO_2));
            }
            t.add(c, BorderLayout.CENTER);
            agregar(col, t, 10);
        }
        add(PanelScroll.envolver(col), BorderLayout.CENTER);
    }

    private static void agregar(JPanel col, JComponent c, int espacio) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(c);
        col.add(Box.createVerticalStrut(espacio));
    }

    /** Anillo animado con la nota. */
    private static final class Medidor extends JComponent {
        private final int nota;
        private final Color color;
        private double mostrado;
        private final Timer timer;

        Medidor(int nota, Color color) {
            this.nota = nota;
            this.color = color;
            setPreferredSize(new Dimension(150, 150));
            timer = new Timer(16, e -> {
                mostrado += (nota - mostrado) * 0.08 + 0.3;
                if (mostrado >= nota) {
                    mostrado = nota;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            timer.start();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            double tam = Math.min(getWidth(), getHeight()) - 16;
            double x = (getWidth() - tam) / 2;
            double y = (getHeight() - tam) / 2;
            g.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Tema.PANEL_2);
            g.draw(new Ellipse2D.Double(x, y, tam, tam));
            g.setColor(color);
            g.draw(new Arc2D.Double(x, y, tam, tam, 90, -3.6 * mostrado, Arc2D.OPEN));
            String texto = Math.round(mostrado) + "%";
            g.setFont(Tema.fuente(Font.BOLD, 32f));
            g.setColor(Tema.TEXTO);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(texto, (float) (getWidth() - fm.stringWidth(texto)) / 2f,
                    (float) (getHeight() - fm.getHeight()) / 2f + fm.getAscent());
            g.dispose();
        }
    }
}
