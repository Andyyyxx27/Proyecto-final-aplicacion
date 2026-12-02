package ec.edu.uta.aulalogica.vista.gato;

import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.TipoGato;
import ec.edu.uta.aulalogica.servicio.GatoServicio;
import ec.edu.uta.aulalogica.servicio.Sesion;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.Dialogos;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;

/** Pantalla "Mi gato": el gato en grande, en su cuarto, con todos sus cuidados. */
public class PanelMiGato extends JPanel {

    private final Sesion sesion;
    private final GatoServicio gatos;
    private final Runnable alGuardar;
    private final GatoAnimado gato;
    private final BurbujaDialogo burbuja = new BurbujaDialogo();
    private final JLabel nombre;
    private final Chip animo;
    private final JLabel vidaTexto;
    private final BarraProgreso vida = new BarraProgreso(0, 14);
    private final BarraProgreso[] barras = new BarraProgreso[4];
    private final JLabel[] valores = new JLabel[4];
    private final JLabel croquetas;
    private final JLabel estadisticas;

    public PanelMiGato(Sesion sesion, GatoServicio gatos, Runnable alGuardar) {
        super(new BorderLayout(0, 18));
        this.sesion = sesion;
        this.gatos = gatos;
        this.alGuardar = alGuardar;
        setOpaque(false);

        Mascota m = mascota();
        TipoGato tipo = gatos.tipoDe(m);

        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.add(Textos.titulo("Mi gato"));
        cabecera.add(Box.createVerticalStrut(4));
        cabecera.add(Textos.subtitulo("Cuídalo mientras estudias: solo se cansa cuando estás usando la app, nunca con la app cerrada."));
        add(cabecera, BorderLayout.NORTH);

        // ---------------- escena
        gato = new GatoAnimado(tipo, this::mascota);
        gato.setAlClic(() -> aplicar(gatos.acariciar(sesion.getUsuario())));
        gato.setToolTipText("Haz clic para acariciarlo");
        gato.setResplandor(false);
        Escena escena = new Escena();
        escena.setLayout(new BorderLayout(0, 6));
        escena.setBorder(new EmptyBorder(22, 30, 16, 30));
        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        arriba.setOpaque(false);
        burbuja.setPreferredSize(new Dimension(360, 56));
        arriba.add(burbuja);
        escena.add(arriba, BorderLayout.NORTH);
        escena.add(gato, BorderLayout.CENTER);

        // ---------------- información
        JPanel info = new PanelScroll(null);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        Tarjeta ficha = new Tarjeta(new BorderLayout(0, 8));
        JPanel filaNombre = new JPanel(new BorderLayout(8, 0));
        filaNombre.setOpaque(false);
        nombre = Textos.etiqueta(m.getNombre(), 24f, Font.BOLD, Tema.TEXTO);
        Boton renombrar = new Boton("Renombrar", Iconos.Tipo.LAPIZ, Boton.Estilo.FANTASMA).compacto();
        renombrar.addActionListener(e -> renombrar());
        filaNombre.add(nombre, BorderLayout.CENTER);
        filaNombre.add(renombrar, BorderLayout.EAST);
        ficha.add(filaNombre, BorderLayout.NORTH);
        JPanel detalles = new JPanel();
        detalles.setOpaque(false);
        detalles.setLayout(new BoxLayout(detalles, BoxLayout.Y_AXIS));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(new Chip(tipo.patron().getNombre(), Iconos.Tipo.GATO, Tema.MORADO_CLARO, Tema.PANEL_2));
        animo = new Chip("", Iconos.Tipo.CORAZON, Tema.ROSA, Tema.PANEL_2);
        chips.add(animo);
        detalles.add(chips);
        detalles.add(Box.createVerticalStrut(10));
        detalles.add(Textos.parrafo(tipo.descripcion(), 13.5f, Tema.TEXTO_2));
        ficha.add(detalles, BorderLayout.CENTER);
        agregar(info, ficha);

        Tarjeta estado = new Tarjeta(new BorderLayout(0, 10));
        JPanel filaVida = new JPanel(new BorderLayout());
        filaVida.setOpaque(false);
        JLabel tVida = Textos.etiqueta("Vida", 16f, Font.BOLD, Tema.TEXTO);
        tVida.setIcon(Iconos.de(Iconos.Tipo.CORAZON, 18, Tema.ROSA));
        tVida.setIconTextGap(8);
        vidaTexto = Textos.etiqueta("", 16f, Font.BOLD, Tema.TEXTO);
        filaVida.add(tVida, BorderLayout.WEST);
        filaVida.add(vidaTexto, BorderLayout.EAST);
        estado.add(filaVida, BorderLayout.NORTH);
        String[] nombres = {"Comida", "Limpieza", "Cariño", "Felicidad"};
        Iconos.Tipo[] iconos = {Iconos.Tipo.PESCADO, Iconos.Tipo.BURBUJAS, Iconos.Tipo.CORAZON, Iconos.Tipo.OVILLO};
        Color[] colores = {Tema.AVISO, Tema.CIAN, Tema.ROSA, Tema.MORADO_CLARO};
        Color[] colores2 = {new Color(0xF59E0B), Tema.AZUL, new Color(0xEC4899), Tema.MORADO};
        JPanel indicadores = new JPanel(new GridLayout(4, 1, 0, 10));
        indicadores.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setOpaque(false);
            JLabel t = Textos.etiqueta(nombres[i], 13f, Font.PLAIN, Tema.TEXTO_2);
            t.setIcon(Iconos.de(iconos[i], 16, colores[i]));
            t.setIconTextGap(6);
            t.setPreferredSize(new Dimension(104, 20));
            barras[i] = new BarraProgreso(0, 9).colores(colores2[i], colores[i]);
            valores[i] = Textos.etiqueta("", 13f, Font.BOLD, Tema.TEXTO);
            valores[i].setPreferredSize(new Dimension(30, 20));
            valores[i].setHorizontalAlignment(JLabel.RIGHT);
            fila.add(t, BorderLayout.WEST);
            fila.add(barras[i], BorderLayout.CENTER);
            fila.add(valores[i], BorderLayout.EAST);
            indicadores.add(fila);
        }
        JPanel centroEstado = new JPanel(new BorderLayout(0, 14));
        centroEstado.setOpaque(false);
        centroEstado.add(vida, BorderLayout.NORTH);
        centroEstado.add(indicadores, BorderLayout.CENTER);
        estado.add(centroEstado, BorderLayout.CENTER);
        agregar(info, estado);

        Tarjeta cuidados = new Tarjeta(new BorderLayout(0, 12));
        cuidados.add(Textos.etiqueta("Cuidados", 16f, Font.BOLD, Tema.TEXTO), BorderLayout.NORTH);
        JPanel botones = new JPanel(new GridLayout(2, 2, 10, 10));
        botones.setOpaque(false);
        Boton acariciar = new Boton("Acariciar", Iconos.Tipo.HUELLA, Boton.Estilo.SECUNDARIO);
        Boton banar = new Boton("Bañar", Iconos.Tipo.BURBUJAS, Boton.Estilo.SECUNDARIO);
        Boton alimentar = new Boton("Alimentar", Iconos.Tipo.PESCADO, Boton.Estilo.SECUNDARIO);
        Boton jugar = new Boton("Jugar", Iconos.Tipo.OVILLO, Boton.Estilo.SECUNDARIO);
        acariciar.addActionListener(e -> aplicar(gatos.acariciar(sesion.getUsuario())));
        banar.addActionListener(e -> aplicar(gatos.banar(sesion.getUsuario())));
        alimentar.addActionListener(e -> aplicar(gatos.alimentar(sesion.getUsuario())));
        jugar.addActionListener(e -> aplicar(gatos.jugar(sesion.getUsuario())));
        botones.add(acariciar);
        botones.add(banar);
        botones.add(alimentar);
        botones.add(jugar);
        cuidados.add(botones, BorderLayout.CENTER);
        croquetas = Textos.etiqueta("", 13f, Font.PLAIN, Tema.TEXTO_2);
        croquetas.setIcon(Iconos.de(Iconos.Tipo.PESCADO, 16, Tema.AVISO));
        croquetas.setIconTextGap(6);
        cuidados.add(croquetas, BorderLayout.SOUTH);
        agregar(info, cuidados);

        Tarjeta consejos = new Tarjeta(new BorderLayout(0, 8));
        consejos.add(Textos.etiqueta("¿Cómo lo hago feliz?", 15f, Font.BOLD, Tema.TEXTO), BorderLayout.NORTH);
        consejos.add(Textos.rico("- Cada respuesta **correcta** le da felicidad y **1 croqueta**.\n"
                + "- Aprobar un examen le da **5 croquetas** y lo hace saltar de alegría.\n"
                + "- Equivocarte no lo castiga: te anima a intentarlo otra vez.\n"
                + "- Si no tocas el mouse ni el teclado por 2 minutos, se duerme y deja de cansarse.",
                13f, Font.PLAIN, Tema.TEXTO_2), BorderLayout.CENTER);
        estadisticas = Textos.etiqueta("", 12.5f, Font.PLAIN, Tema.TEXTO_3);
        consejos.add(estadisticas, BorderLayout.SOUTH);
        agregar(info, consejos);

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.setPreferredSize(new Dimension(370, 100));
        derecha.add(PanelScroll.envolver(info), BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(escena, BorderLayout.CENTER);
        cuerpo.add(derecha, BorderLayout.EAST);
        add(cuerpo, BorderLayout.CENTER);

        burbuja.setTexto(gatos.mensajeEstado(m));
        actualizar();
    }

    private static void agregar(JPanel lista, JPanel tarjeta) {
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        lista.add(tarjeta);
        lista.add(Box.createVerticalStrut(14));
    }

    private Mascota mascota() {
        return sesion.getUsuario().getMascota();
    }

    private void renombrar() {
        String nuevo = Dialogos.pedirTexto(this, "Renombrar a tu gato",
                "Escribe el nuevo nombre de tu compañero (máximo 16 caracteres).", mascota().getNombre(), 16);
        if (nuevo != null) {
            mascota().setNombre(nuevo);
            sesion.getUsuario().getProgreso().registrarActividad("Llamaste a tu gato «" + nuevo + "»");
            alGuardar.run();
            burbuja.setTexto("¡Me encanta mi nombre: " + nuevo + "!");
            gato.reaccionar(GatoAnimado.Reaccion.FELIZ);
            actualizar();
        }
    }

    private void aplicar(GatoServicio.Resultado r) {
        burbuja.setTexto(r.mensaje());
        if (r.exito()) {
            gato.reaccionar(switch (r.accion()) {
                case ACARICIAR -> GatoAnimado.Reaccion.ACARICIAR;
                case BANAR -> GatoAnimado.Reaccion.BANO;
                case ALIMENTAR -> GatoAnimado.Reaccion.COMER;
                case JUGAR -> GatoAnimado.Reaccion.JUGAR;
            });
            alGuardar.run();
        }
        actualizar();
    }

    public void actualizar() {
        Mascota m = mascota();
        nombre.setText(m.getNombre());
        GatoServicio.Animo a = gatos.animo(m);
        animo.setText(gatos.nombreAnimo(a));
        animo.setIcon(Iconos.de(Iconos.Tipo.CORAZON, 14, PanelGatoLateral.colorAnimo(a)));
        double v = m.vida();
        vidaTexto.setText(String.format(Locale.ROOT, "%.0f %%", v));
        vida.setValor(v / 100.0);
        Color c = Tema.colorSalud(v);
        vida.colores(Tema.oscurecer(c, 0.15), c);
        double[] datos = {m.getComida(), m.getLimpieza(), m.getCarino(), m.getFelicidad()};
        for (int i = 0; i < 4; i++) {
            barras[i].setValor(datos[i] / 100.0);
            valores[i].setText(String.valueOf((int) Math.round(datos[i])));
        }
        croquetas.setText("Tienes " + m.getCroquetas() + " croquetas para darle.");
        estadisticas.setText("Caricias: " + m.getCaricias() + "   ·   Baños: " + m.getBanos()
                + "   ·   Comidas: " + m.getComidas() + "   ·   Juegos: " + m.getJuegos());
    }

    public void setDormido(boolean dormido) {
        gato.setDormido(dormido);
    }

    /** Fondo de la escena: un cuarto nocturno con ventana, alfombra y planta. */
    private static final class Escena extends JPanel {
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D marco = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 22, 22);
            g.setPaint(new GradientPaint(0, 0, new Color(0x1E1840), 0, h, new Color(0x161230)));
            g.fill(marco);
            g.clip(marco);
            int piso = (int) (h * 0.74);
            g.setPaint(new GradientPaint(0, piso, new Color(0x231C49), 0, h, new Color(0x120F26)));
            g.fillRect(0, piso, w, h - piso);
            g.setColor(new Color(0x2F2763));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Line2D.Double(0, piso, w, piso));

            // Ventana con cielo nocturno
            double vx = w * 0.08;
            double vy = h * 0.09;
            double vw = Math.min(150, w * 0.22);
            double vh = vw * 0.85;
            RoundRectangle2D ventana = new RoundRectangle2D.Double(vx, vy, vw, vh, 14, 14);
            g.setPaint(new GradientPaint((float) vx, (float) vy, new Color(0x0B1030), (float) vx, (float) (vy + vh), new Color(0x22307A)));
            g.fill(ventana);
            g.setColor(new Color(0xFFF3C4));
            g.fill(new Ellipse2D.Double(vx + vw * 0.58, vy + vh * 0.16, vw * 0.22, vw * 0.22));
            g.setColor(new Color(0x0B1030));
            g.fill(new Ellipse2D.Double(vx + vw * 0.64, vy + vh * 0.12, vw * 0.2, vw * 0.2));
            g.setColor(new Color(255, 255, 255, 200));
            double[][] estrellas = {{0.18, 0.25}, {0.35, 0.55}, {0.22, 0.75}, {0.5, 0.3}, {0.8, 0.7}};
            for (double[] e : estrellas) {
                g.fill(Iconos.destello(vx + vw * e[0], vy + vh * e[1], 3));
            }
            g.setColor(new Color(0x3A3170));
            g.setStroke(new BasicStroke(5f));
            g.draw(ventana);
            g.draw(new Line2D.Double(vx + vw / 2, vy, vx + vw / 2, vy + vh));
            g.draw(new Line2D.Double(vx, vy + vh / 2, vx + vw, vy + vh / 2));

            // Alfombra
            double ax = w * 0.5;
            double ay = piso + (h - piso) * 0.45;
            g.setPaint(new RadialGradientPaint(new Point2D.Double(ax, ay), (float) (w * 0.3),
                    new float[]{0f, 1f}, new Color[]{Tema.alfa(Tema.MORADO, 110), Tema.alfa(Tema.MORADO, 10)}));
            g.fill(new Ellipse2D.Double(ax - w * 0.3, ay - (h - piso) * 0.42, w * 0.6, (h - piso) * 0.84));

            // Planta
            double px = w * 0.86;
            double py = piso + 4;
            g.setColor(new Color(0x2D6A4F));
            for (int i = -2; i <= 2; i++) {
                Path2D hoja = new Path2D.Double();
                hoja.moveTo(px, py - 34);
                hoja.quadTo(px + i * 16, py - 80 - Math.abs(i) * -6, px + i * 22, py - 70 + Math.abs(i) * 12);
                hoja.quadTo(px + i * 6, py - 52, px, py - 34);
                g.fill(hoja);
            }
            g.setColor(new Color(0x7C3AED));
            Path2D maceta = new Path2D.Double();
            maceta.moveTo(px - 22, py - 38);
            maceta.lineTo(px + 22, py - 38);
            maceta.lineTo(px + 16, py);
            maceta.lineTo(px - 16, py);
            maceta.closePath();
            g.fill(maceta);
            g.dispose();
        }
    }
}
