package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Html;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.FilaClickable;
import ec.edu.uta.aulalogica.vista.componentes.InsigniaIcono;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.RejillaAdaptable;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;

/** Página de inicio: saludo, progreso, introducción a Java y lo que se aprenderá. */
public class PanelInicio extends JPanel {

    public PanelInicio(VentanaPrincipal v) {
        super(new BorderLayout());
        setOpaque(false);
        Usuario u = v.usuario();
        ProgresoServicio p = v.getProgreso();

        PanelScroll col = new PanelScroll(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(new EmptyBorder(0, 0, 10, 8));

        col.add(Textos.etiqueta("¡Hola, " + u.primerNombre() + "!", 30f, Font.BOLD, Tema.TEXTO));
        col.add(Box.createVerticalStrut(4));
        col.add(Textos.subtitulo("Aprende  •  Practica  •  Avanza. Hoy es un buen día para programar en Java."));
        col.add(Box.createVerticalStrut(18));

        // ---------- continuar
        Unidad actual = p.unidadActual(u);
        if (actual != null) {
            boolean todoAprobado = p.unidadesAprobadas(u) == p.getUnidades().size();
            Tarjeta hero = new Tarjeta(new BorderLayout(20, 0)).degradado(new Color(0x2B1F5E), new Color(0x162452));
            hero.borde(Tema.alfa(Tema.MORADO, 120));
            hero.relleno(22, 24, 22, 24);
            JPanel texto = columna();
            texto.add(Textos.antetitulo(todoAprobado ? "¡Felicitaciones!" : "Continúa donde lo dejaste",
                    Tema.MORADO_CLARO));
            texto.add(Box.createVerticalStrut(6));
            JTextArea titulo = Textos.parrafo(todoAprobado
                    ? "Aprobaste las " + p.getUnidades().size() + " unidades. ¡Eres un Maestro Java!"
                    : actual.etiqueta() + " · " + actual.getTitulo(), 21f, Tema.TEXTO);
            titulo.setFont(Tema.fuente(Font.BOLD, 21f));
            texto.add(titulo);
            texto.add(Box.createVerticalStrut(12));
            double avance = todoAprobado ? 1 : p.porcentajeUnidad(u, actual);
            BarraProgreso barra = new BarraProgreso(avance, 10);
            barra.setAlignmentX(Component.LEFT_ALIGNMENT);
            texto.add(barra);
            texto.add(Box.createVerticalStrut(6));
            texto.add(Textos.etiqueta(Math.round(avance * 100) + " % de la unidad completado", 12.5f,
                    Font.PLAIN, Tema.TEXTO_2));
            hero.add(texto, BorderLayout.CENTER);
            Boton continuar = new Boton(todoAprobado ? "Ver unidades" : "Continuar", Iconos.Tipo.FLECHA_DER,
                    Boton.Estilo.PRIMARIO);
            continuar.setHorizontalTextPosition(SwingConstants.LEFT);
            continuar.addActionListener(e -> {
                if (todoAprobado) {
                    v.irUnidades();
                } else {
                    v.irUnidad(actual);
                }
            });
            JPanel centrar = new JPanel(new GridBagLayout());
            centrar.setOpaque(false);
            centrar.add(continuar);
            hero.add(centrar, BorderLayout.EAST);
            agregar(col, hero, 16);
        }

        // ---------- estadísticas
        JPanel stats = new JPanel();
        stats.setOpaque(false);
        RejillaAdaptable.aplicar(stats, 165, 4, 12, 12);
        stats.add(dato(Iconos.Tipo.CAMINO, Tema.MORADO_CLARO, p.unidadesAprobadas(u) + " / " + p.getUnidades().size(),
                "Aprobadas"));
        stats.add(dato(Iconos.Tipo.LAPIZ, Tema.CIAN, String.valueOf(u.getProgreso().getEjerciciosResueltos().size()),
                "Ejercicios"));
        stats.add(dato(Iconos.Tipo.ESTRELLA, Tema.AVISO, String.valueOf(u.getProgreso().getPuntos()), "Puntos"));
        stats.add(dato(Iconos.Tipo.CHECK, Tema.EXITO, Math.round(p.porcentajeTotal(u) * 100) + " %",
                "Progreso"));
        agregar(col, stats, 26);

        // ---------- introducción a Java
        col.add(Textos.etiqueta("¿Qué es Java?", 21f, Font.BOLD, Tema.TEXTO));
        col.add(Box.createVerticalStrut(4));
        col.add(Textos.subtitulo("Lo que necesitas saber antes de empezar."));
        col.add(Box.createVerticalStrut(14));
        JPanel intro = new JPanel();
        intro.setOpaque(false);
        RejillaAdaptable.aplicar(intro, 300, 2, 14, 14);
        intro.add(info(Iconos.Tipo.CODIGO, Tema.MORADO_CLARO, "¿Qué es?",
                "Java es un lenguaje de programación de propósito general, **orientado a objetos** y con "
                        + "**tipado estático**. El código se compila a **bytecode**, que ejecuta la "
                        + "**Máquina Virtual de Java (JVM)**. Por eso el mismo programa funciona en Windows, "
                        + "macOS o Linux: «escribe una vez, ejecuta en cualquier lugar»."));
        intro.add(info(Iconos.Tipo.RELOJ, Tema.CIAN, "Breve historia",
                "Nació en **Sun Microsystems** a inicios de los años 90, en un equipo liderado por "
                        + "**James Gosling**; al principio se llamó **Oak**. Se presentó públicamente en **1995**. "
                        + "En **2010** Oracle compró Sun y hoy dirige su desarrollo junto con la comunidad "
                        + "**OpenJDK**. Desde 2018 sale una versión nueva cada seis meses; **Java 21** es una "
                        + "versión LTS (con soporte extendido)."));
        intro.add(info(Iconos.Tipo.RAYO, Tema.AVISO, "¿Para qué se usa?",
                "- Sistemas empresariales y servidores web (por ejemplo, con Spring).\n"
                        + "- Aplicaciones Android (junto con Kotlin).\n"
                        + "- Aplicaciones de escritorio, como esta, hecha con **Swing**.\n"
                        + "- Big data (Hadoop está escrito en Java) y juegos como Minecraft: Java Edition."));
        intro.add(info(Iconos.Tipo.CHECK, Tema.EXITO, "Ventajas",
                "- **Portable:** la JVM lo ejecuta en cualquier sistema.\n"
                        + "- **Robusto:** el compilador detecta muchos errores antes de ejecutar.\n"
                        + "- **Memoria automática:** el recolector de basura libera lo que ya no usas.\n"
                        + "- **Enorme biblioteca estándar** y una comunidad gigante."));
        agregar(col, intro, 16);

        // ---------- primer programa
        Tarjeta programa = new Tarjeta(new BorderLayout(0, 10));
        programa.add(encabezado(Iconos.Tipo.CODIGO, Tema.MORADO_CLARO, "Tu primer programa en Java"),
                BorderLayout.NORTH);
        JEditorPane codigo = new JEditorPane();
        codigo.setContentType("text/html");
        Textos.sinAutoDesplazamiento(codigo);
        codigo.setText(Html.documento(Html.bloqueCodigo(
                "public class HolaMundo {\n    public static void main(String[] args) {\n"
                        + "        System.out.println(\"¡Hola, mundo!\");\n    }\n}"), 13));
        codigo.setEditable(false);
        codigo.setOpaque(false);
        codigo.setFocusable(false);
        programa.add(codigo, BorderLayout.CENTER);
        programa.add(Textos.rico("`public class HolaMundo` define una clase (el archivo debe llamarse **HolaMundo.java**). "
                + "`main` es el punto de entrada: ahí empieza a ejecutarse el programa. "
                + "`System.out.println` muestra un texto en la consola y salta de línea.", 13.5f, Font.PLAIN,
                Tema.TEXTO_2), BorderLayout.SOUTH);
        agregar(col, programa, 26);

        // ---------- temario
        col.add(Textos.etiqueta("¿Qué aprenderás?", 21f, Font.BOLD, Tema.TEXTO));
        col.add(Box.createVerticalStrut(4));
        col.add(Textos.subtitulo(p.getUnidades().size() + " unidades, cada una con materia, práctica y un examen final. "
                + "Apruebas una y se desbloquea la siguiente."));
        col.add(Box.createVerticalStrut(14));
        Tarjeta temario = new Tarjeta();
        RejillaAdaptable.aplicar(temario, 300, 2, 10, 4);
        temario.relleno(14, 14, 14, 14);
        for (Unidad un : p.getUnidades()) {
            boolean aprobada = p.estaAprobada(u, un);
            boolean abierta = p.estaDesbloqueada(u, un);
            FilaClickable fila = new FilaClickable(new BorderLayout(10, 0), () -> v.irUnidad(un));
            fila.setBorder(new EmptyBorder(8, 10, 8, 10));
            JLabel ico = new JLabel(Iconos.de(aprobada ? Iconos.Tipo.CHECK : (abierta ? Iconos.Tipo.LIBRO : Iconos.Tipo.CANDADO),
                    18, aprobada ? Tema.EXITO : (abierta ? Tema.MORADO_CLARO : Tema.TEXTO_3)));
            fila.add(ico, BorderLayout.WEST);
            fila.add(Textos.etiqueta(un.getNumero() + ". " + un.getTitulo(), 13.5f, Font.PLAIN,
                    abierta ? Tema.TEXTO : Tema.TEXTO_2), BorderLayout.CENTER);
            fila.activar();
            temario.add(fila);
        }
        agregar(col, temario, 10);

        add(PanelScroll.envolver(col), BorderLayout.CENTER);
    }

    private static JPanel columna() {
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    private static void agregar(JPanel col, JComponent c, int espacio) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(c);
        col.add(Box.createVerticalStrut(espacio));
    }

    static JPanel encabezado(Iconos.Tipo icono, Color color, String titulo) {
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        fila.add(new InsigniaIcono(icono, color, 36), BorderLayout.WEST);
        fila.add(Textos.etiqueta(titulo, 16.5f, Font.BOLD, Tema.TEXTO), BorderLayout.CENTER);
        return fila;
    }

    private static Tarjeta info(Iconos.Tipo icono, Color color, String titulo, String texto) {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 12));
        t.add(encabezado(icono, color, titulo), BorderLayout.NORTH);
        t.add(Textos.rico(texto, 13.5f, Font.PLAIN, Tema.TEXTO_2), BorderLayout.CENTER);
        return t;
    }

    private static Tarjeta dato(Iconos.Tipo icono, Color color, String valor, String texto) {
        Tarjeta t = new Tarjeta(new BorderLayout(12, 0));
        t.relleno(16, 16, 16, 16);
        t.add(new InsigniaIcono(icono, color, 40), BorderLayout.WEST);
        JPanel c = columna();
        c.add(Textos.etiqueta(valor, 22f, Font.BOLD, Tema.TEXTO));
        c.add(Textos.etiqueta(texto, 12f, Font.PLAIN, Tema.TEXTO_2));
        t.add(c, BorderLayout.CENTER);
        return t;
    }
}

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Leccion;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Html;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/** Lectura de una lección con su teoría y ejemplos de código. */
public class PanelLeccion extends JPanel {

    public PanelLeccion(VentanaPrincipal v, Unidad unidad, int indice) {
        super(new BorderLayout(0, 14));
        setOpaque(false);
        ProgresoServicio p = v.getProgreso();
        Leccion leccion = unidad.getLecciones().get(indice);
        int total = unidad.getLecciones().size();
        boolean leida = p.leccionLeida(v.usuario(), leccion);
        boolean ultima = indice == total - 1;

        // ---------- cabecera
        JPanel cabecera = new JPanel(new BorderLayout(0, 8));
        cabecera.setOpaque(false);
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        Boton volver = new Boton(unidad.etiqueta(), Iconos.Tipo.FLECHA_IZQ, Boton.Estilo.FANTASMA).compacto();
        volver.addActionListener(e -> v.irUnidad(unidad));
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izq.setOpaque(false);
        izq.add(volver);
        fila.add(izq, BorderLayout.WEST);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        der.setOpaque(false);
        if (leida) {
            der.add(new Chip("Leída", Iconos.Tipo.CHECK, Tema.EXITO, Tema.PANEL_2));
        }
        der.add(new Chip("Lección " + (indice + 1) + " de " + total, Iconos.Tipo.LIBRO, Tema.MORADO_CLARO, Tema.PANEL_2));
        fila.add(der, BorderLayout.EAST);
        cabecera.add(fila, BorderLayout.NORTH);
        JTextArea titulo = Textos.parrafo(leccion.titulo(), 26f, Tema.TEXTO);
        titulo.setFont(Tema.fuente(Font.BOLD, 26f));
        titulo.setBorder(new EmptyBorder(0, 4, 0, 0));
        cabecera.add(titulo, BorderLayout.CENTER);
        add(cabecera, BorderLayout.NORTH);

        // ---------- contenido
        JEditorPane texto = new JEditorPane();
        texto.setContentType("text/html");
        Textos.sinAutoDesplazamiento(texto);
        texto.setEditable(false);
        texto.setOpaque(false);
        texto.setBorder(new EmptyBorder(0, 0, 0, 0));
        texto.setText(Html.leccion(leccion));
        Tarjeta hoja = new Tarjeta(new BorderLayout());
        hoja.relleno(22, 26, 14, 14);
        JScrollPane sp = PanelScroll.envolver(texto);
        hoja.add(sp, BorderLayout.CENTER);
        add(hoja, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> sp.getVerticalScrollBar().setValue(0));

        // ---------- navegación
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        Boton anterior = new Boton("Anterior", Iconos.Tipo.FLECHA_IZQ, Boton.Estilo.SECUNDARIO);
        anterior.setEnabled(indice > 0);
        anterior.addActionListener(e -> v.irLeccion(unidad, indice - 1));
        pie.add(anterior, BorderLayout.WEST);

        String textoBoton;
        if (!leida) {
            textoBoton = ultima ? "Entendido, terminar materia" : "Entendido, siguiente lección";
        } else {
            textoBoton = ultima ? "Volver a la unidad" : "Siguiente lección";
        }
        Boton siguiente = new Boton(textoBoton, ultima && leida ? Iconos.Tipo.CHECK : Iconos.Tipo.FLECHA_DER,
                Boton.Estilo.PRIMARIO);
        siguiente.setHorizontalTextPosition(SwingConstants.LEFT);
        siguiente.addActionListener(e -> {
            if (!leida) {
                p.marcarLeccionLeida(v.usuario(), unidad, leccion);
                v.guardar();
            }
            if (ultima) {
                v.irUnidad(unidad);
            } else {
                v.irLeccion(unidad, indice + 1);
            }
        });
        pie.add(siguiente, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
        SwingUtilities.invokeLater(() -> {
            if (getRootPane() != null) {
                getRootPane().setDefaultButton(siguiente);
            }
        });
    }
}

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.gato.DibujanteGato;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** El camino de unidades al estilo Duolingo: nodos en zigzag que se desbloquean en orden. */
public class PanelMapaUnidades extends JPanel {

    public PanelMapaUnidades(VentanaPrincipal v) {
        super(new BorderLayout(0, 16));
        setOpaque(false);
        Usuario u = v.usuario();
        ProgresoServicio p = v.getProgreso();

        Tarjeta resumen = new Tarjeta(new BorderLayout(24, 0)).degradado(new Color(0x221A48), new Color(0x161B3D));
        resumen.relleno(18, 22, 18, 22);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Textos.etiqueta("Unidades", 24f, Font.BOLD, Tema.TEXTO));
        textos.add(Box.createVerticalStrut(4));
        textos.add(Textos.parrafo("Estudia la materia, resuelve la práctica y aprueba el examen final (70 %) para desbloquear la siguiente unidad.", 14f, Tema.TEXTO_2));
        resumen.add(textos, BorderLayout.CENTER);
        JPanel avance = new JPanel();
        avance.setOpaque(false);
        avance.setLayout(new BoxLayout(avance, BoxLayout.Y_AXIS));
        avance.setPreferredSize(new Dimension(190, 60));
        avance.add(Textos.etiqueta(p.unidadesAprobadas(u) + " de " + p.getUnidades().size() + " aprobadas",
                14f, Font.BOLD, Tema.TEXTO));
        avance.add(Box.createVerticalStrut(8));
        BarraProgreso barra = new BarraProgreso(p.porcentajeTotal(u), 10);
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        avance.add(barra);
        avance.add(Box.createVerticalStrut(6));
        avance.add(Textos.etiqueta(Math.round(p.porcentajeTotal(u) * 100) + " % del curso", 12f, Font.PLAIN,
                Tema.TEXTO_2));
        resumen.add(avance, BorderLayout.EAST);
        add(resumen, BorderLayout.NORTH);

        Camino camino = new Camino(v);
        JScrollPane sp = PanelScroll.envolver(camino);
        add(sp, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(camino::enfocarActual));
    }

    /** El dibujo del camino con sus nodos. */
    private static final class Camino extends JComponent implements javax.swing.Scrollable {

        private enum Estado { BLOQUEADA, ACTUAL, DISPONIBLE, APROBADA }

        private static final double[] DESPLAZAMIENTO = {0, 80, 120, 80, 0, -80, -120, -80};
        private static final int RADIO = 36;
        private static final int PASO = 136;

        private final VentanaPrincipal v;
        private final List<Unidad> unidades;
        private final List<Estado> estados = new ArrayList<>();
        private final List<Double> avances = new ArrayList<>();
        private Rectangle2D[] zonas = new Rectangle2D[0];
        private final Timer timer;
        private int encima = -1;
        private int sacudida = -1;
        private double inicioSacudida;
        private double t;

        Camino(VentanaPrincipal v) {
            this.v = v;
            this.unidades = v.getProgreso().getUnidades();
            Usuario u = v.usuario();
            ProgresoServicio p = v.getProgreso();
            Unidad actual = p.unidadActual(u);
            for (Unidad un : unidades) {
                Estado e;
                if (p.estaAprobada(u, un)) {
                    e = Estado.APROBADA;
                } else if (un == actual) {
                    e = Estado.ACTUAL;
                } else if (p.estaDesbloqueada(u, un)) {
                    e = Estado.DISPONIBLE;
                } else {
                    e = Estado.BLOQUEADA;
                }
                estados.add(e);
                avances.add(p.porcentajeUnidad(u, un));
            }
            setOpaque(false);
            timer = new Timer(33, e -> {
                t += 0.033;
                repaint();
            });
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int i = indiceEn(e.getX(), e.getY());
                    if (i != encima) {
                        encima = i;
                        setCursor(i >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = -1;
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    int i = indiceEn(e.getX(), e.getY());
                    if (i < 0) {
                        return;
                    }
                    if (estados.get(i) == Estado.BLOQUEADA) {
                        sacudida = i;
                        inicioSacudida = t;
                        v.irUnidad(unidades.get(i));
                    } else {
                        v.irUnidad(unidades.get(i));
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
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

        private double centro() {
            return Math.max(150, getWidth() * 0.27);
        }

        private double x(int i) {
            return centro() + DESPLAZAMIENTO[i % DESPLAZAMIENTO.length];
        }

        private double y(int i) {
            return 104 + i * PASO;
        }

        private int indiceEn(int mx, int my) {
            for (int i = 0; i < unidades.size(); i++) {
                if (i < zonas.length && zonas[i] != null && zonas[i].contains(mx, my)) {
                    return i;
                }
                double dx = mx - x(i);
                double dy = my - y(i);
                if (dx * dx + dy * dy <= (RADIO + 6) * (RADIO + 6)) {
                    return i;
                }
            }
            return -1;
        }

        void enfocarActual() {
            int i = estados.indexOf(Estado.ACTUAL);
            if (i > 0) {
                scrollRectToVisible(new Rectangle(0, (int) y(i) - 160, 10, 320));
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(520, (int) y(unidades.size() - 1) + 100);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 30;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return r.height - 60;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            zonas = new Rectangle2D[unidades.size()];

            // Conexiones
            for (int i = 0; i + 1 < unidades.size(); i++) {
                Path2D linea = new Path2D.Double();
                linea.moveTo(x(i), y(i));
                linea.curveTo(x(i), y(i) + PASO * 0.5, x(i + 1), y(i + 1) - PASO * 0.5, x(i + 1), y(i + 1));
                boolean abierta = estados.get(i + 1) != Estado.BLOQUEADA;
                if (abierta) {
                    g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.setPaint(new GradientPaint(0, (float) y(i), Tema.alfa(Tema.MORADO, 200), 0,
                            (float) y(i + 1), Tema.alfa(Tema.AZUL, 200)));
                } else {
                    g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                            new float[]{2f, 14f}, 0f));
                    g.setColor(Tema.PANEL_3);
                }
                g.draw(linea);
            }

            for (int i = 0; i < unidades.size(); i++) {
                dibujarNodo(g, i);
            }
            g.dispose();
        }

        private void dibujarNodo(Graphics2D g, int i) {
            Unidad u = unidades.get(i);
            Estado e = estados.get(i);
            double cx = x(i);
            double cy = y(i);
            if (i == sacudida && t - inicioSacudida < 0.5) {
                cx += Math.sin((t - inicioSacudida) * 50) * 7 * (1 - (t - inicioSacudida) / 0.5);
            }
            double escala = i == encima ? 1.06 : 1.0;
            double r = RADIO * escala;

            Color claro;
            Color oscuro;
            Color labio;
            switch (e) {
                case APROBADA -> {
                    claro = Tema.EXITO;
                    oscuro = Tema.EXITO_OSCURO;
                    labio = new Color(0x047857);
                }
                case ACTUAL, DISPONIBLE -> {
                    claro = Tema.MORADO;
                    oscuro = Tema.AZUL;
                    labio = new Color(0x3B2A9E);
                }
                default -> {
                    claro = Tema.PANEL_3;
                    oscuro = Tema.PANEL_2;
                    labio = new Color(0x15112A);
                }
            }

            if (e == Estado.ACTUAL) {
                double fase = (t * 0.8) % 1.0;
                g.setColor(Tema.alfa(Tema.MORADO_CLARO, (int) (110 * (1 - fase))));
                g.setStroke(new BasicStroke(3f));
                double rr = r + 8 + fase * 16;
                g.draw(new Ellipse2D.Double(cx - rr, cy - rr, rr * 2, rr * 2));
            }
            if (e == Estado.ACTUAL || e == Estado.DISPONIBLE) {
                double ra = r + 9;
                g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Tema.PANEL_2);
                g.draw(new Ellipse2D.Double(cx - ra, cy - ra, ra * 2, ra * 2));
                double av = avances.get(i);
                if (av > 0) {
                    g.setColor(Tema.EXITO);
                    g.draw(new Arc2D.Double(cx - ra, cy - ra, ra * 2, ra * 2, 90, -360 * av, Arc2D.OPEN));
                }
            }

            g.setColor(labio);
            g.fill(new Ellipse2D.Double(cx - r, cy - r + 6, r * 2, r * 2));
            g.setPaint(new GradientPaint((float) (cx - r), (float) (cy - r), claro, (float) (cx + r),
                    (float) (cy + r), oscuro));
            g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g.setColor(new Color(255, 255, 255, e == Estado.BLOQUEADA ? 15 : 45));
            g.fill(new Ellipse2D.Double(cx - r * 0.7, cy - r * 0.85, r * 1.4, r * 0.75));

            if (e == Estado.APROBADA) {
                Iconos.pintar(g, Iconos.Tipo.CHECK, cx - 15, cy - 15, 30, Color.WHITE);
            } else if (e == Estado.BLOQUEADA) {
                Iconos.pintar(g, Iconos.Tipo.CANDADO, cx - 13, cy - 13, 26, Tema.TEXTO_3);
            } else {
                g.setColor(Color.WHITE);
                g.setFont(Tema.fuente(Font.BOLD, 24f));
                FontMetrics fm = g.getFontMetrics();
                String n = String.valueOf(u.getNumero());
                g.drawString(n, (float) (cx - fm.stringWidth(n) / 2.0), (float) (cy - fm.getHeight() / 2.0 + fm.getAscent()));
            }

            dibujarEtiqueta(g, i, cx, cy, e);
        }

        private void dibujarEtiqueta(Graphics2D g, int i, double cx, double cy, Estado e) {
            Unidad u = unidades.get(i);
            double lx = x(i) + RADIO + 30;
            double ancho = Math.min(380, getWidth() - lx - 14);
            if (ancho < 120) {
                return;
            }
            Font fTitulo = Tema.fuente(Font.BOLD, 15f);
            FontMetrics fmT = g.getFontMetrics(fTitulo);
            List<String> lineas = partir(u.getTitulo(), fmT, (int) ancho - 28);
            double alto = 52 + lineas.size() * fmT.getHeight();
            double ly = cy - alto / 2;
            RoundRectangle2D caja = new RoundRectangle2D.Double(lx, ly, ancho, alto, 16, 16);
            zonas[i] = caja.getBounds2D();
            boolean resaltada = i == encima;
            g.setColor(e == Estado.ACTUAL ? new Color(0x221A48) : Tema.PANEL);
            g.fill(caja);
            g.setStroke(new BasicStroke(resaltada || e == Estado.ACTUAL ? 1.6f : 1f));
            g.setColor(resaltada ? Tema.MORADO : (e == Estado.ACTUAL ? Tema.alfa(Tema.MORADO, 170) : Tema.BORDE));
            g.draw(caja);

            g.setFont(Tema.fuente(Font.BOLD, 11.5f));
            g.setColor(e == Estado.BLOQUEADA ? Tema.TEXTO_3 : (e == Estado.APROBADA ? Tema.EXITO : Tema.MORADO_CLARO));
            g.drawString(("UNIDAD " + u.getNumero()), (float) (lx + 14), (float) (ly + 22));
            g.setFont(fTitulo);
            g.setColor(e == Estado.BLOQUEADA ? Tema.TEXTO_2 : Tema.TEXTO);
            double yy = ly + 24 + fmT.getAscent();
            for (String l : lineas) {
                g.drawString(l, (float) (lx + 14), (float) yy);
                yy += fmT.getHeight();
            }
            g.setFont(Tema.fuente(Font.PLAIN, 12f));
            String estado = switch (e) {
                case APROBADA -> "Aprobada · mejor nota " + v.getProgreso().mejorNota(v.usuario(), u).orElse(0) + " %";
                case ACTUAL -> Math.round(avances.get(i) * 100) + " % completado · ¡estás aquí!";
                case DISPONIBLE -> Math.round(avances.get(i) * 100) + " % completado";
                default -> "Bloqueada · aprueba la unidad anterior";
            };
            g.setColor(e == Estado.BLOQUEADA ? Tema.TEXTO_3 : Tema.TEXTO_2);
            g.drawString(estado, (float) (lx + 14), (float) (ly + alto - 12));

            if (e == Estado.ACTUAL) {
                Mascota m = v.usuario().getMascota();
                DibujanteGato.Pose pose = new DibujanteGato.Pose();
                pose.respiracion = Math.sin(t * 2 * Math.PI / 3.2);
                pose.cola = Math.sin(t * 2 * Math.PI / 2.6) * 14;
                pose.mirarX = -0.6;
                pose.mirarY = 0.4;
                pose.rubor = 0.4;
                if ((t % 4.0) < 0.14) {
                    pose.expresion = DibujanteGato.Expresion.PARPADEO;
                } else if (m.vida() < 40) {
                    pose.expresion = DibujanteGato.Expresion.TRISTE;
                    pose.orejasCaidas = 0.5;
                }
                double tam = 72;
                DibujanteGato.dibujar(g, v.getGatos().tipoDe(m), pose, lx + ancho - tam - 6, ly - tam * 0.93, tam);
            }
        }

        private static List<String> partir(String texto, FontMetrics fm, int ancho) {
            List<String> lineas = new ArrayList<>();
            StringBuilder actual = new StringBuilder();
            for (String palabra : texto.split(" ")) {
                String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
                if (fm.stringWidth(prueba) > ancho && actual.length() > 0) {
                    lineas.add(actual.toString());
                    actual = new StringBuilder(palabra);
                } else {
                    actual = new StringBuilder(prueba);
                }
            }
            if (actual.length() > 0) {
                lineas.add(actual.toString());
            }
            return lineas;
        }
    }
}

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Logro;
import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.Progreso;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.InsigniaIcono;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.RejillaAdaptable;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.gato.DibujanteGato;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.Ellipse2D;
import java.util.Optional;

/** Perfil del estudiante: datos, nivel, progreso por unidad, logros, gato y actividad. */
public class PanelPerfil extends JPanel {

    public PanelPerfil(VentanaPrincipal v) {
        super(new BorderLayout());
        setOpaque(false);
        Usuario u = v.usuario();
        Progreso g = u.getProgreso();
        ProgresoServicio p = v.getProgreso();

        PanelScroll col = new PanelScroll(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(new EmptyBorder(0, 0, 10, 8));

        // ---------- ficha
        Tarjeta ficha = new Tarjeta(new BorderLayout(22, 0)).degradado(new Color(0x261D52), new Color(0x17203F));
        ficha.relleno(22, 24, 22, 24);
        ficha.add(new AvatarGrande(u.iniciales()), BorderLayout.WEST);
        JPanel datos = columna();
        datos.add(Textos.etiqueta(u.getNombre(), 26f, Font.BOLD, Tema.TEXTO));
        datos.add(Box.createVerticalStrut(2));
        datos.add(Textos.etiqueta("@" + u.getUsuario() + "   ·   " + u.getCorreo(), 14f, Font.PLAIN, Tema.TEXTO_2));
        datos.add(Box.createVerticalStrut(2));
        datos.add(Textos.etiqueta("Miembro desde " + u.getFechaRegistro(), 12.5f, Font.PLAIN, Tema.TEXTO_3));
        datos.add(Box.createVerticalStrut(12));
        int nivel = p.nivel(u);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(new Chip("Nivel " + nivel + " · " + p.nombreNivel(nivel), Iconos.Tipo.TROFEO, Tema.MORADO_CLARO, Tema.PANEL_2));
        chips.add(new Chip(g.getPuntos() + " puntos", Iconos.Tipo.ESTRELLA, Tema.AVISO, Tema.PANEL_2));
        chips.add(new Chip("Mejor racha: " + g.getMejorRacha(), Iconos.Tipo.FUEGO, new Color(0xFB923C), Tema.PANEL_2));
        datos.add(chips);
        datos.add(Box.createVerticalStrut(12));
        BarraProgreso barraNivel = new BarraProgreso(p.avanceNivel(u), 9);
        barraNivel.setAlignmentX(Component.LEFT_ALIGNMENT);
        datos.add(barraNivel);
        datos.add(Box.createVerticalStrut(4));
        int faltan = ProgresoServicio.PUNTOS_POR_NIVEL - g.getPuntos() % ProgresoServicio.PUNTOS_POR_NIVEL;
        datos.add(Textos.etiqueta("Te faltan " + faltan + " puntos para el nivel " + (nivel + 1), 12f, Font.PLAIN, Tema.TEXTO_2));
        ficha.add(datos, BorderLayout.CENTER);
        agregar(col, ficha, 16);

        // ---------- números
        JPanel numeros = new JPanel();
        numeros.setOpaque(false);
        RejillaAdaptable.aplicar(numeros, 165, 4, 12, 12);
        numeros.add(numero(Iconos.Tipo.CHECK, Tema.EXITO, Math.round(p.porcentajeTotal(u) * 100) + " %", "Progreso"));
        numeros.add(numero(Iconos.Tipo.CAMINO, Tema.MORADO_CLARO, p.unidadesAprobadas(u) + " / " + p.getUnidades().size(), "Aprobadas"));
        numeros.add(numero(Iconos.Tipo.LIBRO, Tema.CIAN, String.valueOf(g.getLeccionesLeidas().size()), "Lecciones"));
        int intentos = g.getRespuestasCorrectas() + g.getRespuestasIncorrectas();
        String precision = intentos == 0 ? "—" : Math.round(g.getRespuestasCorrectas() * 100.0 / intentos) + " %";
        numeros.add(numero(Iconos.Tipo.RAYO, Tema.AVISO, precision, "Precisión"));
        agregar(col, numeros, 16);

        // ---------- gato + logros
        JPanel fila = new JPanel(new BorderLayout(14, 0));
        fila.setOpaque(false);
        Mascota m = u.getMascota();
        Tarjeta gato = new Tarjeta(new BorderLayout(0, 8));
        gato.setPreferredSize(new Dimension(230, 100));
        gato.add(Textos.antetitulo("Tu gato", Tema.MORADO_CLARO), BorderLayout.NORTH);
        JComponent dibujo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g0) {
                double tam = Math.min(getWidth(), getHeight());
                DibujanteGato.Pose pose = new DibujanteGato.Pose();
                pose.rubor = 0.4;
                if (m.vida() < 40) {
                    pose.expresion = DibujanteGato.Expresion.TRISTE;
                    pose.orejasCaidas = 0.5;
                }
                DibujanteGato.dibujar((Graphics2D) g0, v.getGatos().tipoDe(m), pose, (getWidth() - tam) / 2, 0, tam);
            }
        };
        dibujo.setPreferredSize(new Dimension(150, 150));
        gato.add(dibujo, BorderLayout.CENTER);
        JPanel pieGato = columna();
        JLabel nombreGato = Textos.etiqueta(m.getNombre(), 18f, Font.BOLD, Tema.TEXTO);
        nombreGato.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel vida = Textos.etiqueta("Vida " + Math.round(m.vida()) + " %  ·  " + v.getGatos().tipoDe(m).patron().getNombre(),
                12.5f, Font.PLAIN, Tema.TEXTO_2);
        vida.setAlignmentX(Component.CENTER_ALIGNMENT);
        pieGato.add(nombreGato);
        pieGato.add(vida);
        gato.add(pieGato, BorderLayout.SOUTH);
        fila.add(gato, BorderLayout.WEST);

        Tarjeta logros = new Tarjeta(new BorderLayout(0, 12));
        logros.add(Textos.etiqueta("Logros  (" + g.getLogros().size() + " de " + Logro.values().length + ")", 17f,
                Font.BOLD, Tema.TEXTO), BorderLayout.NORTH);
        JPanel grid = new JPanel();
        grid.setOpaque(false);
        RejillaAdaptable.aplicar(grid, 220, 2, 10, 10);
        for (Logro l : Logro.values()) {
            boolean tiene = g.getLogros().contains(l.name());
            JPanel item = new JPanel(new BorderLayout(10, 0));
            item.setOpaque(false);
            item.add(new InsigniaIcono(tiene ? Iconos.Tipo.TROFEO : Iconos.Tipo.CANDADO,
                    tiene ? Tema.AVISO : Tema.TEXTO_3, 34), BorderLayout.WEST);
            JPanel txt = columna();
            txt.add(Textos.etiqueta(l.getTitulo(), 13.5f, Font.BOLD, tiene ? Tema.TEXTO : Tema.TEXTO_3));
            txt.add(Textos.etiqueta(l.getDescripcion(), 11.5f, Font.PLAIN, tiene ? Tema.TEXTO_2 : Tema.TEXTO_3));
            item.add(txt, BorderLayout.CENTER);
            grid.add(item);
        }
        logros.add(grid, BorderLayout.CENTER);
        fila.add(logros, BorderLayout.CENTER);
        agregar(col, fila, 16);

        // ---------- progreso por unidad
        Tarjeta tabla = new Tarjeta(new BorderLayout(0, 10));
        tabla.add(Textos.etiqueta("Progreso por unidad", 17f, Font.BOLD, Tema.TEXTO), BorderLayout.NORTH);
        JPanel filas = columna();
        filas.add(filaTabla(new String[]{"Unidad", "Lecciones", "Práctica", "Mejor nota", "Estado"}, true, null));
        for (Unidad un : p.getUnidades()) {
            Optional<Integer> mejor = p.mejorNota(u, un);
            String estado = p.estaAprobada(u, un) ? "Aprobada" : (p.estaDesbloqueada(u, un) ? "En curso" : "Bloqueada");
            Color color = p.estaAprobada(u, un) ? Tema.EXITO : (p.estaDesbloqueada(u, un) ? Tema.MORADO_CLARO : Tema.TEXTO_3);
            filas.add(filaTabla(new String[]{
                    un.getNumero() + ". " + un.getTitulo(),
                    p.leccionesLeidas(u, un) + " / " + un.getLecciones().size(),
                    p.ejerciciosResueltos(u, un) + " / " + un.getPractica().size(),
                    mejor.map(n -> n + " %").orElse("—"),
                    estado}, false, color));
        }
        tabla.add(filas, BorderLayout.CENTER);
        agregar(col, tabla, 16);

        // ---------- actividad
        Tarjeta actividad = new Tarjeta(new BorderLayout(0, 10));
        actividad.add(Textos.etiqueta("Actividad reciente", 17f, Font.BOLD, Tema.TEXTO), BorderLayout.NORTH);
        JPanel lista = columna();
        if (g.getActividad().isEmpty()) {
            lista.add(Textos.etiqueta("Todavía no hay actividad.", 13f, Font.PLAIN, Tema.TEXTO_2));
        }
        int n = 0;
        for (String a : g.getActividad()) {
            if (n++ >= 12) {
                break;
            }
            JLabel l = Textos.etiqueta(a, 13f, Font.PLAIN, Tema.TEXTO_2);
            l.setIcon(Iconos.de(Iconos.Tipo.CHISPA, 12, Tema.MORADO_CLARO));
            l.setIconTextGap(8);
            l.setBorder(new EmptyBorder(3, 0, 3, 0));
            lista.add(l);
        }
        actividad.add(lista, BorderLayout.CENTER);
        agregar(col, actividad, 10);

        add(PanelScroll.envolver(col), BorderLayout.CENTER);
    }

    private static JPanel columna() {
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    private static void agregar(JPanel col, JComponent c, int espacio) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(c);
        col.add(Box.createVerticalStrut(espacio));
    }

    private static Tarjeta numero(Iconos.Tipo icono, Color color, String valor, String texto) {
        Tarjeta t = new Tarjeta(new BorderLayout(12, 0));
        t.relleno(16, 16, 16, 16);
        t.add(new InsigniaIcono(icono, color, 40), BorderLayout.WEST);
        JPanel c = columna();
        c.add(Textos.etiqueta(valor, 21f, Font.BOLD, Tema.TEXTO));
        c.add(Textos.etiqueta(texto, 12f, Font.PLAIN, Tema.TEXTO_2));
        t.add(c, BorderLayout.CENTER);
        return t;
    }

    private static JPanel filaTabla(String[] celdas, boolean cabecera, Color colorEstado) {
        JPanel fila = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                if (!cabecera) {
                    g.setColor(Tema.BORDE);
                    g.fillRect(0, 0, getWidth(), 1);
                }
            }
        };
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(8, 4, 8, 4));
        Font f = Tema.fuente(cabecera ? Font.BOLD : Font.PLAIN, cabecera ? 12f : 13f);
        Color c = cabecera ? Tema.TEXTO_3 : Tema.TEXTO;
        JLabel nombre = new JLabel(celdas[0]);
        nombre.setFont(f);
        nombre.setForeground(c);
        fila.add(nombre, BorderLayout.CENTER);
        JPanel resto = new JPanel(new GridLayout(1, 4, 8, 0));
        resto.setOpaque(false);
        resto.setPreferredSize(new Dimension(380, 20));
        for (int i = 1; i < celdas.length; i++) {
            JLabel l = new JLabel(celdas[i]);
            l.setFont(i == 4 && !cabecera ? Tema.fuente(Font.BOLD, 13f) : f);
            l.setForeground(i == 4 && colorEstado != null ? colorEstado : c);
            resto.add(l);
        }
        fila.add(resto, BorderLayout.EAST);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        return fila;
    }

    /** Avatar anónimo grande con las iniciales. */
    private static final class AvatarGrande extends JComponent {
        private final String iniciales;

        AvatarGrande(String iniciales) {
            this.iniciales = iniciales;
            setPreferredSize(new Dimension(96, 96));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int t = Math.min(getWidth(), 96);
            int y = (getHeight() - t) / 2;
            g.setPaint(Tema.degradado(0, y, t, y + t));
            g.fill(new Ellipse2D.Float(0, y, t, t));
            g.setColor(Color.WHITE);
            g.setFont(Tema.fuente(Font.BOLD, 34f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(iniciales, (t - fm.stringWidth(iniciales)) / 2f, y + (t - fm.getHeight()) / 2f + fm.getAscent());
            g.dispose();
        }
    }
}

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

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Ejercicio;
import ec.edu.uta.aulalogica.modelo.TipoEjercicio;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.servicio.AccesoDenegadoException;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.Dialogos;
import ec.edu.uta.aulalogica.vista.componentes.InsigniaIcono;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Sesión de ejercicios, al estilo Duolingo.
 * PRACTICA: se verifica cada respuesta; si fallas, el ejercicio se repite al final.
 * EXAMEN: se responden todas las preguntas sin ver la corrección y al final se calcula la nota.
 */
public class PanelSesion extends JPanel {

    public enum Modo { PRACTICA, EXAMEN }

    private final VentanaPrincipal v;
    private final Unidad unidad;
    private final Modo modo;
    private final Random azar = new Random();

    private final Deque<Ejercicio> cola = new ArrayDeque<>();
    private final Set<String> falladas = new HashSet<>();
    private int total;
    private int resueltas;
    private int aciertosPrimera;

    private final List<Ejercicio> preguntas;
    private final List<List<String>> respuestasExamen = new ArrayList<>();
    private int indiceExamen;

    private final BarraProgreso barra = new BarraProgreso(0, 14).colores(Tema.EXITO_OSCURO, Tema.EXITO);
    private final JLabel contador = Textos.etiqueta("", 14f, Font.BOLD, Tema.TEXTO_2);
    private final JPanel centro = new JPanel(new BorderLayout());
    private final Tarjeta pie = new Tarjeta(new BorderLayout(18, 0));
    private final JPanel retro = new JPanel(new BorderLayout(14, 0));
    private final Boton principal = new Boton("Verificar", Iconos.Tipo.CHECK, Boton.Estilo.PRIMARIO);

    private VistaEjercicio vista;
    private Ejercicio actual;
    private boolean verificado;

    public PanelSesion(VentanaPrincipal v, Unidad unidad, Modo modo) {
        super(new BorderLayout(0, 16));
        this.v = v;
        this.unidad = unidad;
        this.modo = modo;
        setOpaque(false);
        ProgresoServicio p = v.getProgreso();

        if (modo == Modo.PRACTICA) {
            List<Ejercicio> pendientes = new ArrayList<>();
            for (Ejercicio e : unidad.getPractica()) {
                if (!p.ejercicioResuelto(v.usuario(), e)) {
                    pendientes.add(e);
                }
            }
            cola.addAll(pendientes.isEmpty() ? unidad.getPractica() : pendientes);
            total = cola.size();
            preguntas = List.of();
        } else {
            preguntas = unidad.getExamen();
            total = preguntas.size();
        }

        // ---------- barra superior
        JPanel arriba = new JPanel(new BorderLayout(16, 0));
        arriba.setOpaque(false);
        Boton salir = new Boton("Salir", Iconos.Tipo.CERRAR, Boton.Estilo.FANTASMA).compacto();
        salir.addActionListener(e -> salir());
        arriba.add(salir, BorderLayout.WEST);
        JPanel barraCaja = new JPanel(new GridBagLayout());
        barraCaja.setOpaque(false);
        barra.setPreferredSize(new java.awt.Dimension(400, 14));
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        barraCaja.add(barra, gc);
        arriba.add(barraCaja, BorderLayout.CENTER);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        derecha.add(new Chip(modo == Modo.EXAMEN ? "Examen final" : "Práctica",
                modo == Modo.EXAMEN ? Iconos.Tipo.BIRRETE : Iconos.Tipo.LAPIZ,
                modo == Modo.EXAMEN ? Tema.AVISO : Tema.MORADO_CLARO, Tema.PANEL_2));
        derecha.add(contador);
        arriba.add(derecha, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);

        centro.setOpaque(false);
        add(centro, BorderLayout.CENTER);

        pie.relleno(16, 20, 16, 20);
        retro.setOpaque(false);
        pie.add(retro, BorderLayout.CENTER);
        principal.setHorizontalTextPosition(SwingConstants.LEFT);
        principal.addActionListener(e -> accionPrincipal());
        JPanel botonCaja = new JPanel(new GridBagLayout());
        botonCaja.setOpaque(false);
        botonCaja.add(principal);
        pie.add(botonCaja, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);

        siguiente();
    }

    // ------------------------------------------------------------- flujo

    private void siguiente() {
        verificado = false;
        if (modo == Modo.PRACTICA) {
            if (cola.isEmpty()) {
                terminarPractica();
                return;
            }
            actual = cola.peekFirst();
            contador.setText(Math.min(resueltas + 1, total) + " / " + total);
            mostrarEjercicio(actual, falladas.contains(actual.getId()) ? "Repaso · inténtalo otra vez" : null);
        } else {
            actual = preguntas.get(indiceExamen);
            contador.setText((indiceExamen + 1) + " / " + total);
            barra.setValor((double) indiceExamen / total);
            mostrarEjercicio(actual, "Pregunta " + (indiceExamen + 1) + " de " + total);
        }
    }

    private void mostrarEjercicio(Ejercicio e, String nota) {
        vista = VistaEjercicio.crear(e, this::alCambiarRespuesta, azar);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 18));
        tarjeta.relleno(22, 24, 24, 24);
        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        Iconos.Tipo icono = switch (e.getTipo()) {
            case OPCION -> Iconos.Tipo.CHECK;
            case CODIGO -> Iconos.Tipo.CODIGO;
            case FRASE -> Iconos.Tipo.LAPIZ;
        };
        chips.add(new Chip(e.getTipo().getEtiqueta().toUpperCase(), icono, Tema.MORADO_CLARO, Tema.PANEL_2));
        if (nota != null) {
            chips.add(new Chip(nota, Iconos.Tipo.INFO, Tema.AVISO, Tema.PANEL_2));
        }
        cabecera.add(chips);
        cabecera.add(Box.createVerticalStrut(14));
        JEditorPane enunciado = Textos.rico(e.getEnunciado(), 19f, Font.BOLD, Tema.TEXTO);
        cabecera.add(enunciado);
        if (!e.getPista().isBlank() && modo == Modo.PRACTICA) {
            cabecera.add(Box.createVerticalStrut(8));
            JLabel pista = Textos.etiqueta(" ", 13f, Font.PLAIN, Tema.AVISO);
            Boton verPista = new Boton("Ver pista", Iconos.Tipo.INFO, Boton.Estilo.FANTASMA).compacto();
            verPista.addActionListener(ev -> {
                pista.setText("Pista: " + e.getPista());
                verPista.setVisible(false);
            });
            JPanel filaPista = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            filaPista.setOpaque(false);
            filaPista.setAlignmentX(Component.LEFT_ALIGNMENT);
            filaPista.add(verPista);
            filaPista.add(pista);
            cabecera.add(filaPista);
        }
        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(vista, BorderLayout.CENTER);

        PanelScroll contenido = new PanelScroll(new BorderLayout());
        contenido.setBorder(new EmptyBorder(0, 0, 4, 8));
        contenido.add(tarjeta, BorderLayout.NORTH);
        centro.removeAll();
        centro.add(PanelScroll.envolver(contenido), BorderLayout.CENTER);
        centro.revalidate();
        centro.repaint();

        pie.fondo(Tema.PANEL).borde(Tema.BORDE);
        retro.removeAll();
        String guia = switch (e.getTipo()) {
            case OPCION -> "Elige una opción (también puedes usar las teclas 1-4).";
            case CODIGO -> "Completa los espacios del código.";
            case FRASE -> "Completa la frase con las palabras del banco.";
        };
        if (modo == Modo.EXAMEN) {
            guia = "Examen: verás tu nota al final. " + guia;
        }
        retro.add(Textos.etiqueta(guia, 13.5f, Font.PLAIN, Tema.TEXTO_2), BorderLayout.CENTER);
        retro.revalidate();
        if (modo == Modo.PRACTICA) {
            configurarBoton("Verificar", Iconos.Tipo.CHECK, Boton.Estilo.PRIMARIO);
        } else {
            boolean ultima = indiceExamen == total - 1;
            configurarBoton(ultima ? "Entregar examen" : "Siguiente", ultima ? Iconos.Tipo.BIRRETE : Iconos.Tipo.FLECHA_DER,
                    Boton.Estilo.PRIMARIO);
        }
        principal.setEnabled(false);
        SwingUtilities.invokeLater(() -> {
            if (getRootPane() != null) {
                getRootPane().setDefaultButton(principal);
            }
            vista.enfocar();
        });
    }

    private void configurarBoton(String texto, Iconos.Tipo icono, Boton.Estilo estilo) {
        principal.setText(texto);
        principal.setEstilo(estilo);
        principal.setIcon(Iconos.de(icono, 18, Color.WHITE));
        principal.setDisabledIcon(Iconos.de(icono, 18, Tema.TEXTO_3));
    }

    private void alCambiarRespuesta() {
        principal.setEnabled(verificado || (vista != null && vista.estaRespondido()));
    }

    private void accionPrincipal() {
        if (!principal.isEnabled()) {
            return;
        }
        if (modo == Modo.PRACTICA) {
            if (!verificado) {
                verificar();
            } else {
                siguiente();
            }
        } else {
            respuestasExamen.add(vista.respuestas());
            indiceExamen++;
            if (indiceExamen >= total) {
                entregar();
            } else {
                siguiente();
            }
        }
    }

    private void verificar() {
        ProgresoServicio.ResultadoPractica r;
        try {
            r = v.getProgreso().verificarPractica(v.usuario(), unidad, actual, vista.respuestas());
        } catch (AccesoDenegadoException ex) {
            v.avisarBloqueo(ex.getMessage());
            return;
        }
        v.guardar();
        verificado = true;
        vista.mostrarResultado(r.correcta());
        cola.pollFirst();
        retro.removeAll();
        if (r.correcta()) {
            resueltas++;
            if (!falladas.contains(actual.getId())) {
                aciertosPrimera++;
            }
            barra.setValor((double) resueltas / total);
            pie.fondo(new Color(0x0F2E27)).borde(Tema.alfa(Tema.EXITO, 160));
            retro.add(new InsigniaIcono(Iconos.Tipo.CHECK, Tema.EXITO, 44), BorderLayout.WEST);
            JPanel textos = columna();
            textos.add(Textos.etiqueta(elegir("¡Correcto!", "¡Excelente!", "¡Muy bien!", "¡Así se hace!"),
                    18f, Font.BOLD, Tema.EXITO));
            if (!actual.getExplicacion().isBlank()) {
                textos.add(Box.createVerticalStrut(4));
                textos.add(Textos.rico(actual.getExplicacion(), 13.5f, Font.PLAIN, Tema.TEXTO));
            }
            textos.add(Box.createVerticalStrut(4));
            JLabel premio = Textos.etiqueta("+1 croqueta para tu gato" + (r.primeraVez() ? "  ·  +10 puntos" : ""),
                    12.5f, Font.BOLD, Tema.AVISO);
            premio.setIcon(Iconos.de(Iconos.Tipo.PESCADO, 15, Tema.AVISO));
            textos.add(premio);
            retro.add(textos, BorderLayout.CENTER);
            configurarBoton("Continuar", Iconos.Tipo.FLECHA_DER, Boton.Estilo.EXITO);
        } else {
            falladas.add(actual.getId());
            cola.addLast(actual);
            pie.fondo(new Color(0x34161C)).borde(Tema.alfa(Tema.ERROR, 160));
            retro.add(new InsigniaIcono(Iconos.Tipo.CERRAR, Tema.ERROR, 44), BorderLayout.WEST);
            JPanel textos = columna();
            textos.add(Textos.etiqueta("Incorrecto", 18f, Font.BOLD, Tema.ERROR));
            textos.add(Box.createVerticalStrut(4));
            String correcta = actual.getTipo() == TipoEjercicio.CODIGO
                    ? "`" + actual.respuestaCorrectaTexto() + "`" : actual.respuestaCorrectaTexto();
            textos.add(Textos.rico("**Respuesta correcta:** " + correcta, 13.5f, Font.PLAIN, Tema.TEXTO));
            if (!actual.getExplicacion().isBlank()) {
                textos.add(Box.createVerticalStrut(4));
                textos.add(Textos.rico(actual.getExplicacion(), 13.5f, Font.PLAIN, Tema.TEXTO_2));
            }
            textos.add(Box.createVerticalStrut(4));
            textos.add(Textos.etiqueta("Lo repetirás al final de la práctica.", 12.5f, Font.PLAIN, Tema.TEXTO_3));
            retro.add(textos, BorderLayout.CENTER);
            configurarBoton("Entendido", Iconos.Tipo.FLECHA_DER, Boton.Estilo.PRIMARIO);
        }
        principal.setEnabled(true);
        retro.revalidate();
        retro.repaint();
        principal.requestFocusInWindow();
    }

    private void terminarPractica() {
        barra.setValor(1);
        contador.setText(total + " / " + total);
        ProgresoServicio p = v.getProgreso();
        boolean puedeExamen = p.puedePresentarExamen(v.usuario(), unidad);
        boolean aprobada = p.estaAprobada(v.usuario(), unidad);

        Tarjeta t = new Tarjeta(new BorderLayout(0, 16)).degradado(new Color(0x1C2A3F), Tema.PANEL);
        t.relleno(34, 34, 30, 34);
        JPanel c = columna();
        InsigniaIcono trofeo = new InsigniaIcono(Iconos.Tipo.TROFEO, Tema.AVISO, 72);
        trofeo.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(trofeo);
        c.add(Box.createVerticalStrut(14));
        c.add(centrado(Textos.etiqueta("¡Práctica completada!", 26f, Font.BOLD, Tema.TEXTO)));
        c.add(Box.createVerticalStrut(6));
        c.add(centrado(Textos.etiqueta("Acertaste " + aciertosPrimera + " de " + total + " a la primera.", 15f,
                Font.PLAIN, Tema.TEXTO_2)));
        c.add(Box.createVerticalStrut(4));
        c.add(centrado(Textos.etiqueta("Tu gato ganó " + total + " croquetas en esta sesión.", 14f, Font.PLAIN,
                Tema.AVISO)));
        c.add(Box.createVerticalStrut(22));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botones.setOpaque(false);
        Boton volver = new Boton("Volver a la unidad", Iconos.Tipo.FLECHA_IZQ, Boton.Estilo.SECUNDARIO);
        volver.addActionListener(e -> v.irUnidad(unidad));
        botones.add(volver);
        Boton siguientePaso;
        if (puedeExamen) {
            siguientePaso = new Boton(aprobada ? "Repetir examen" : "Presentar examen", Iconos.Tipo.BIRRETE,
                    Boton.Estilo.PRIMARIO);
            siguientePaso.addActionListener(e -> v.irExamen(unidad));
        } else {
            siguientePaso = new Boton("Leer la materia que falta", Iconos.Tipo.LIBRO, Boton.Estilo.PRIMARIO);
            siguientePaso.addActionListener(e -> v.irUnidad(unidad));
        }
        botones.add(siguientePaso);
        botones.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(botones);
        t.add(c, BorderLayout.CENTER);

        JPanel envoltura = new JPanel(new GridBagLayout());
        envoltura.setOpaque(false);
        envoltura.add(t);
        centro.removeAll();
        centro.add(envoltura, BorderLayout.CENTER);
        centro.revalidate();
        centro.repaint();
        pie.setVisible(false);
        SwingUtilities.invokeLater(() -> {
            if (getRootPane() != null) {
                getRootPane().setDefaultButton(siguientePaso);
            }
        });
    }

    private void entregar() {
        barra.setValor(1);
        try {
            ProgresoServicio.ResultadoExamen r = v.getProgreso().corregirExamen(v.usuario(), unidad, respuestasExamen);
            v.guardar();
            v.irResultado(r);
        } catch (AccesoDenegadoException ex) {
            v.avisarBloqueo(ex.getMessage());
            v.irUnidad(unidad);
        }
    }

    private void salir() {
        if (modo == Modo.EXAMEN && indiceExamen < total) {
            boolean ok = Dialogos.confirmar(this, "¿Salir del examen?",
                    "Si sales ahora se pierden las respuestas de este intento (no cuenta como intento).",
                    "Salir", "Seguir con el examen");
            if (!ok) {
                return;
            }
        }
        v.irUnidad(unidad);
    }

    // ------------------------------------------------------------- utilidades

    private static JPanel columna() {
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    private static JComponent centrado(JLabel l) {
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private String elegir(String... opciones) {
        return opciones[azar.nextInt(opciones.length)];
    }
}

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Leccion;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.FilaClickable;
import ec.edu.uta.aulalogica.vista.componentes.InsigniaIcono;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Optional;

/** Detalle de una unidad: objetivos y los 3 pasos (materia, práctica, examen final). */
public class PanelUnidad extends JPanel {

    public PanelUnidad(VentanaPrincipal v, Unidad unidad) {
        super(new BorderLayout());
        setOpaque(false);
        Usuario u = v.usuario();
        ProgresoServicio p = v.getProgreso();

        PanelScroll col = new PanelScroll(null);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(new EmptyBorder(0, 0, 10, 8));

        Boton volver = new Boton("Unidades", Iconos.Tipo.FLECHA_IZQ, Boton.Estilo.FANTASMA).compacto();
        volver.addActionListener(e -> v.irUnidades());
        JPanel filaVolver = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaVolver.setOpaque(false);
        filaVolver.add(volver);
        agregar(col, filaVolver, 8);

        // ---------- cabecera de la unidad
        Tarjeta cabecera = new Tarjeta(new BorderLayout(0, 12)).degradado(new Color(0x261D52), new Color(0x17203F));
        cabecera.relleno(22, 24, 22, 24);
        JPanel arriba = columna();
        boolean aprobada = p.estaAprobada(u, unidad);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(new Chip(unidad.etiqueta().toUpperCase(), Iconos.Tipo.CAMINO, Tema.MORADO_CLARO, Tema.PANEL_2));
        if (aprobada) {
            chips.add(new Chip("Aprobada", Iconos.Tipo.CHECK, Tema.EXITO, Tema.PANEL_2));
        }
        arriba.add(chips);
        arriba.add(Box.createVerticalStrut(10));
        JTextArea titulo = Textos.parrafo(unidad.getTitulo(), 25f, Tema.TEXTO);
        titulo.setFont(Tema.fuente(Font.BOLD, 25f));
        arriba.add(titulo);
        if (!unidad.getDescripcion().isBlank()) {
            arriba.add(Box.createVerticalStrut(6));
            arriba.add(Textos.rico(unidad.getDescripcion(), 14f, Font.PLAIN, Tema.TEXTO_2));
        }
        cabecera.add(arriba, BorderLayout.NORTH);
        if (!unidad.getObjetivos().isEmpty()) {
            JPanel objetivos = columna();
            objetivos.add(Textos.antetitulo("Al terminar podrás", Tema.MORADO_CLARO));
            objetivos.add(Box.createVerticalStrut(6));
            StringBuilder sb = new StringBuilder();
            for (String o : unidad.getObjetivos()) {
                sb.append("- ").append(o).append('\n');
            }
            objetivos.add(Textos.rico(sb.toString(), 13.5f, Font.PLAIN, Tema.TEXTO));
            cabecera.add(objetivos, BorderLayout.CENTER);
        }
        JPanel progreso = new JPanel(new BorderLayout(12, 0));
        progreso.setOpaque(false);
        double avance = p.porcentajeUnidad(u, unidad);
        progreso.add(new BarraProgreso(avance, 10), BorderLayout.CENTER);
        progreso.add(Textos.etiqueta(Math.round(avance * 100) + " %", 13f, Font.BOLD, Tema.TEXTO), BorderLayout.EAST);
        cabecera.add(progreso, BorderLayout.SOUTH);
        agregar(col, cabecera, 18);

        // ---------- paso 1: materia
        int leidas = p.leccionesLeidas(u, unidad);
        int totalLecciones = unidad.getLecciones().size();
        Tarjeta materia = paso(1, "Materia", leidas + " de " + totalLecciones + " lecciones leídas",
                leidas == totalLecciones);
        JPanel lista = columna();
        for (int i = 0; i < totalLecciones; i++) {
            Leccion l = unidad.getLecciones().get(i);
            boolean leida = p.leccionLeida(u, l);
            final int indice = i;
            FilaClickable fila = new FilaClickable(new BorderLayout(12, 0), () -> v.irLeccion(unidad, indice));
            fila.setBorder(new EmptyBorder(9, 10, 9, 12));
            fila.add(new InsigniaIcono(leida ? Iconos.Tipo.CHECK : Iconos.Tipo.LIBRO,
                    leida ? Tema.EXITO : Tema.MORADO_CLARO, 32), BorderLayout.WEST);
            JPanel textos = columna();
            textos.add(Textos.etiqueta("Lección " + (i + 1), 11.5f, Font.BOLD, Tema.TEXTO_3));
            textos.add(Textos.etiqueta(l.titulo(), 14.5f, Font.PLAIN, Tema.TEXTO));
            fila.add(textos, BorderLayout.CENTER);
            JLabel accion = Textos.etiqueta(leida ? "Repasar" : "Leer", 13f, Font.BOLD,
                    leida ? Tema.TEXTO_2 : Tema.MORADO_CLARO);
            accion.setIcon(Iconos.de(Iconos.Tipo.FLECHA_DER, 16, leida ? Tema.TEXTO_2 : Tema.MORADO_CLARO));
            accion.setHorizontalTextPosition(SwingConstants.LEFT);
            fila.add(accion, BorderLayout.EAST);
            fila.activar();
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);
            lista.add(fila);
        }
        materia.add(lista, BorderLayout.CENTER);
        agregar(col, materia, 14);

        // ---------- paso 2: práctica
        int resueltos = p.ejerciciosResueltos(u, unidad);
        int totalPractica = unidad.getPractica().size();
        boolean practicaLista = resueltos == totalPractica;
        Tarjeta practica = paso(2, "Práctica", resueltos + " de " + totalPractica + " ejercicios resueltos",
                practicaLista);
        JPanel cuerpoPractica = new JPanel(new BorderLayout(16, 0));
        cuerpoPractica.setOpaque(false);
        JPanel textoPractica = columna();
        textoPractica.add(Textos.rico("Ejercicios de **opción múltiple**, **completar código** y **completar la frase**. "
                + "Si fallas uno, se repite al final hasta que lo resuelvas. Cada acierto le da una croqueta a tu gato.",
                13.5f, Font.PLAIN, Tema.TEXTO_2));
        textoPractica.add(Box.createVerticalStrut(10));
        BarraProgreso barraPractica = new BarraProgreso((double) resueltos / Math.max(1, totalPractica), 8)
                .colores(Tema.EXITO_OSCURO, Tema.EXITO);
        barraPractica.setAlignmentX(Component.LEFT_ALIGNMENT);
        textoPractica.add(barraPractica);
        cuerpoPractica.add(textoPractica, BorderLayout.CENTER);
        Boton practicar = new Boton(practicaLista ? "Repasar práctica" : (resueltos > 0 ? "Continuar práctica" : "Practicar"),
                Iconos.Tipo.LAPIZ, practicaLista ? Boton.Estilo.SECUNDARIO : Boton.Estilo.PRIMARIO);
        practicar.addActionListener(e -> v.irPractica(unidad));
        cuerpoPractica.add(centrar(practicar), BorderLayout.EAST);
        practica.add(cuerpoPractica, BorderLayout.CENTER);
        agregar(col, practica, 14);

        // ---------- paso 3: examen final
        boolean materiaLista = leidas == totalLecciones;
        boolean puede = p.puedePresentarExamen(u, unidad);
        Optional<Integer> mejor = p.mejorNota(u, unidad);
        Tarjeta examen = paso(3, "Examen final", unidad.getExamen().size() + " preguntas · nota mínima "
                + ProgresoServicio.NOTA_MINIMA + " %", aprobada);
        JPanel cuerpoExamen = new JPanel(new BorderLayout(16, 0));
        cuerpoExamen.setOpaque(false);
        JPanel requisitos = columna();
        requisitos.add(requisito("Leer todas las lecciones", materiaLista));
        requisitos.add(Box.createVerticalStrut(6));
        requisitos.add(requisito("Resolver todos los ejercicios de práctica", practicaLista));
        requisitos.add(Box.createVerticalStrut(10));
        String historial = mejor.isPresent()
                ? "Mejor nota: " + mejor.get() + " %  ·  Intentos: " + p.intentos(u, unidad)
                : "Puedes repetir el examen las veces que necesites; se guarda tu mejor nota.";
        requisitos.add(Textos.etiqueta(historial, 12.5f, Font.PLAIN, Tema.TEXTO_2));
        cuerpoExamen.add(requisitos, BorderLayout.CENTER);
        Boton presentar = new Boton(aprobada ? "Repetir examen" : "Presentar examen", Iconos.Tipo.BIRRETE,
                aprobada ? Boton.Estilo.SECUNDARIO : Boton.Estilo.PRIMARIO);
        presentar.setEnabled(puede);
        if (!puede) {
            presentar.setToolTipText("Primero completa la materia y la práctica.");
        }
        presentar.addActionListener(e -> v.irExamen(unidad));
        cuerpoExamen.add(centrar(presentar), BorderLayout.EAST);
        examen.add(cuerpoExamen, BorderLayout.CENTER);
        agregar(col, examen, 10);

        add(PanelScroll.envolver(col), BorderLayout.CENTER);
    }

    private static JPanel columna() {
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    private static void agregar(JPanel col, JComponent c, int espacio) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(c);
        col.add(Box.createVerticalStrut(espacio));
    }

    private static JPanel centrar(JComponent c) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    private static Tarjeta paso(int numero, String titulo, String detalle, boolean completo) {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 14));
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setOpaque(false);
        JLabel circulo = new JLabel(String.valueOf(numero), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(java.awt.Graphics g0) {
                java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
                Tema.suavizar(g);
                if (completo) {
                    g.setPaint(new java.awt.GradientPaint(0, 0, Tema.EXITO_OSCURO, getWidth(), getHeight(), Tema.EXITO));
                } else {
                    g.setPaint(Tema.degradado(0, 0, getWidth(), getHeight()));
                }
                g.fill(new java.awt.geom.Ellipse2D.Float(0, 0, getWidth() - 1, getHeight() - 1));
                g.dispose();
                super.paintComponent(g0);
            }
        };
        circulo.setFont(Tema.fuente(Font.BOLD, 15f));
        circulo.setForeground(Color.WHITE);
        circulo.setPreferredSize(new java.awt.Dimension(34, 34));
        if (completo) {
            circulo.setText("");
            circulo.setIcon(Iconos.de(Iconos.Tipo.CHECK, 18, Color.WHITE));
        }
        cab.add(circulo, BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Textos.etiqueta("Paso " + numero + " · " + titulo, 17f, Font.BOLD, Tema.TEXTO));
        textos.add(Textos.etiqueta(detalle, 12.5f, Font.PLAIN, completo ? Tema.EXITO : Tema.TEXTO_2));
        cab.add(textos, BorderLayout.CENTER);
        t.add(cab, BorderLayout.NORTH);
        return t;
    }

    private static JLabel requisito(String texto, boolean cumplido) {
        JLabel l = Textos.etiqueta(texto, 13.5f, Font.PLAIN, cumplido ? Tema.TEXTO : Tema.TEXTO_2);
        l.setIcon(Iconos.de(cumplido ? Iconos.Tipo.CHECK : Iconos.Tipo.CANDADO, 16,
                cumplido ? Tema.EXITO : Tema.TEXTO_3));
        l.setIconTextGap(8);
        return l;
    }
}

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.controlador.AppControlador;
import ec.edu.uta.aulalogica.modelo.Logro;
import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.Unidad;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.AccesoDenegadoException;
import ec.edu.uta.aulalogica.servicio.BusEventos;
import ec.edu.uta.aulalogica.servicio.GatoServicio;
import ec.edu.uta.aulalogica.servicio.ProgresoServicio;
import ec.edu.uta.aulalogica.servicio.Sesion;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.Confeti;
import ec.edu.uta.aulalogica.vista.componentes.Dialogos;
import ec.edu.uta.aulalogica.vista.componentes.ItemMenu;
import ec.edu.uta.aulalogica.vista.componentes.Logo;
import ec.edu.uta.aulalogica.vista.componentes.Notificador;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.gato.GatoAnimado;
import ec.edu.uta.aulalogica.vista.gato.PanelGatoLateral;
import ec.edu.uta.aulalogica.vista.gato.PanelMiGato;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ventana principal: encabezado arriba, menú a la IZQUIERDA, contenido en el centro
 * y el gato siempre visible a la derecha.
 */
public class VentanaPrincipal extends JFrame {

    /** Si no hay mouse ni teclado durante este tiempo, el gato se duerme y deja de cansarse. */
    private static final long INACTIVIDAD_MS = 120_000;

    private final AppControlador app;
    private final Sesion sesion;
    private final JPanel contenido = new JPanel(new BorderLayout());
    private final PanelGatoLateral dock;
    private final Notificador notificador;
    private final Map<String, ItemMenu> menu = new LinkedHashMap<>();
    private final JLabel tituloPagina;
    private final Chip chipPuntos;
    private final Chip chipNivel;
    private final Chip chipRacha;
    private final Timer reloj;
    private final AWTEventListener detectorActividad;
    private final Runnable cancelarSuscripcion;
    private volatile long ultimaActividad = System.currentTimeMillis();
    private int segundos;
    private GatoServicio.Animo ultimoAnimo;
    private PanelMiGato panelGato;

    public VentanaPrincipal(AppControlador app, Sesion sesion) {
        super("AulaLógica · Aprende Java");
        this.app = app;
        this.sesion = sesion;
        setIconImage(Logo.imagen(64));
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(960, 560));
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int ancho = Math.min(1340, pantalla.width);
        int alto = Math.min(840, pantalla.height);
        setSize(ancho, alto);
        setLocationRelativeTo(null);
        if (pantalla.width < 1340 || pantalla.height < 840) {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        }

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FONDO);

        // ------------- encabezado
        Usuario u = usuario();
        tituloPagina = Textos.etiqueta("Inicio", 15f, Font.PLAIN, Tema.TEXTO_2);
        chipRacha = new Chip("", Iconos.Tipo.FUEGO, new Color(0xFB923C), Tema.PANEL_2);
        chipRacha.setToolTipText("Racha actual de respuestas correctas seguidas");
        chipPuntos = new Chip("", Iconos.Tipo.ESTRELLA, Tema.AVISO, Tema.PANEL_2);
        chipNivel = new Chip("", Iconos.Tipo.TROFEO, Tema.MORADO_CLARO, Tema.PANEL_2);
        JPanel cabecera = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Tema.FONDO_2);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.BORDE);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        cabecera.setBorder(new EmptyBorder(10, 20, 10, 20));
        cabecera.setPreferredSize(new Dimension(100, 62));
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        izquierda.setOpaque(false);
        izquierda.add(new Logo(34, true));
        JLabel separador = Textos.etiqueta("/", 18f, Font.PLAIN, Tema.BORDE);
        izquierda.add(separador);
        izquierda.add(tituloPagina);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        derecha.setOpaque(false);
        derecha.add(chipRacha);
        derecha.add(chipPuntos);
        derecha.add(chipNivel);
        derecha.add(Box.createHorizontalStrut(6));
        derecha.add(new Avatar(u.iniciales()));
        derecha.add(Textos.etiqueta(u.primerNombre(), 14f, Font.BOLD, Tema.TEXTO));
        cabecera.add(izquierda, BorderLayout.WEST);
        cabecera.add(derecha, BorderLayout.EAST);
        raiz.add(cabecera, BorderLayout.NORTH);

        // ------------- menú lateral izquierdo
        JPanel lateral = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Tema.FONDO_2);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.BORDE);
                g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        lateral.setBorder(new EmptyBorder(20, 14, 18, 14));
        lateral.setPreferredSize(new Dimension(222, 100));
        JPanel opciones = new JPanel();
        opciones.setOpaque(false);
        opciones.setLayout(new BoxLayout(opciones, BoxLayout.Y_AXIS));
        JLabel menuTitulo = Textos.antetitulo("Menú", Tema.TEXTO_3);
        menuTitulo.setBorder(new EmptyBorder(0, 10, 8, 0));
        opciones.add(menuTitulo);
        agregarMenu(opciones, "inicio", "Inicio", Iconos.Tipo.INICIO, this::irInicio);
        agregarMenu(opciones, "unidades", "Unidades", Iconos.Tipo.CAMINO, this::irUnidades);
        agregarMenu(opciones, "gato", "Mi gato", Iconos.Tipo.GATO, this::irGato);
        agregarMenu(opciones, "perfil", "Perfil", Iconos.Tipo.PERFIL, this::irPerfil);
        lateral.add(opciones, BorderLayout.NORTH);
        JPanel pie = new JPanel();
        pie.setOpaque(false);
        pie.setLayout(new BoxLayout(pie, BoxLayout.Y_AXIS));
        ItemMenu salir = new ItemMenu("Cerrar sesión", Iconos.Tipo.SALIR, this::confirmarSalida).acento(Tema.ERROR);
        salir.setAlignmentX(Component.LEFT_ALIGNMENT);
        pie.add(salir);
        pie.add(Box.createVerticalStrut(12));
        JLabel lema = Textos.etiqueta("Aprende • Practica • Avanza", 12f, Font.PLAIN, Tema.TEXTO_3);
        lema.setBorder(new EmptyBorder(0, 12, 0, 0));
        pie.add(lema);
        lateral.add(pie, BorderLayout.SOUTH);
        raiz.add(lateral, BorderLayout.WEST);

        // ------------- contenido central
        contenido.setOpaque(false);
        contenido.setBorder(new EmptyBorder(22, 26, 18, 22));
        raiz.add(contenido, BorderLayout.CENTER);

        // ------------- gato a la derecha
        dock = new PanelGatoLateral(sesion, app.getGatos(), this::guardar);
        raiz.add(dock, BorderLayout.EAST);

        setContentPane(raiz);
        notificador = new Notificador(this);
        notificador.setMargenes(76, 336);

        cancelarSuscripcion = app.getBus().suscribir(this::alEvento);
        detectorActividad = e -> ultimaActividad = System.currentTimeMillis();
        Toolkit.getDefaultToolkit().addAWTEventListener(detectorActividad,
                AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK
                        | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK);
        reloj = new Timer(1000, e -> tic());
        reloj.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
                System.exit(0);
            }
        });
        irInicio();
    }

    private void agregarMenu(JPanel panel, String clave, String texto, Iconos.Tipo icono, Runnable accion) {
        ItemMenu item = new ItemMenu(texto, icono, accion);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.put(clave, item);
        panel.add(item);
        panel.add(Box.createVerticalStrut(4));
    }

    // ------------------------------------------------------------- acceso

    public Sesion getSesion() {
        return sesion;
    }

    public Usuario usuario() {
        return sesion.getUsuario();
    }

    public ProgresoServicio getProgreso() {
        return app.getProgreso();
    }

    public GatoServicio getGatos() {
        return app.getGatos();
    }

    public PanelGatoLateral getDock() {
        return dock;
    }

    public void guardar() {
        if (!sesion.guardar()) {
            notificar("No se pudo guardar", "Revisa que la carpeta del proyecto no sea de solo lectura.",
                    Iconos.Tipo.INFO, Tema.ERROR);
        }
    }

    public void notificar(String titulo, String texto, Iconos.Tipo icono, Color color) {
        notificador.mostrar(titulo, texto, icono, color);
    }

    public void avisarBloqueo(String mensaje) {
        notificar("Unidad bloqueada", mensaje, Iconos.Tipo.CANDADO, Tema.AVISO);
        dock.reaccionar(GatoAnimado.Reaccion.ANIMO);
        dock.decir("¡Primero aprobemos la unidad anterior! Yo te acompaño.");
    }

    // ---------------------------------------------------------- navegación

    private void mostrar(String clave, String titulo, JComponent panel) {
        if (!"gato".equals(clave)) {
            panelGato = null;
        }
        contenido.removeAll();
        contenido.add(panel, BorderLayout.CENTER);
        contenido.revalidate();
        contenido.repaint();
        menu.forEach((k, item) -> item.setSeleccionado(k.equals(clave)));
        tituloPagina.setText(titulo);
        dock.setVisible(!"gato".equals(clave));
        getRootPane().setDefaultButton(null);
        actualizarCabecera();
        SwingUtilities.invokeLater(() -> subirAlInicio(panel));
    }

    /** Cada página nueva empieza mostrando su parte de arriba. */
    private static void subirAlInicio(Component c) {
        if (c instanceof JScrollPane sp) {
            sp.getVerticalScrollBar().setValue(0);
        }
        if (c instanceof java.awt.Container cont) {
            for (Component hijo : cont.getComponents()) {
                subirAlInicio(hijo);
            }
        }
    }

    public void irInicio() {
        mostrar("inicio", "Inicio", new PanelInicio(this));
    }

    public void irUnidades() {
        mostrar("unidades", "Unidades", new PanelMapaUnidades(this));
    }

    private boolean permitida(Unidad u) {
        try {
            getProgreso().exigirDesbloqueada(usuario(), u);
            return true;
        } catch (AccesoDenegadoException e) {
            avisarBloqueo(e.getMessage());
            return false;
        }
    }

    public void irUnidad(Unidad u) {
        if (permitida(u)) {
            mostrar("unidades", u.etiqueta() + " · " + u.getTitulo(), new PanelUnidad(this, u));
        }
    }

    public void irLeccion(Unidad u, int indice) {
        if (permitida(u)) {
            mostrar("unidades", u.etiqueta() + " · Lección " + (indice + 1), new PanelLeccion(this, u, indice));
        }
    }

    public void irPractica(Unidad u) {
        if (permitida(u)) {
            mostrar("unidades", u.etiqueta() + " · Práctica", new PanelSesion(this, u, PanelSesion.Modo.PRACTICA));
        }
    }

    public void irExamen(Unidad u) {
        if (!permitida(u)) {
            return;
        }
        if (!getProgreso().puedePresentarExamen(usuario(), u)) {
            notificar("Examen bloqueado", "Lee todas las lecciones y resuelve toda la práctica primero.",
                    Iconos.Tipo.CANDADO, Tema.AVISO);
            return;
        }
        mostrar("unidades", u.etiqueta() + " · Examen final", new PanelSesion(this, u, PanelSesion.Modo.EXAMEN));
    }

    public void irResultado(ProgresoServicio.ResultadoExamen r) {
        mostrar("unidades", r.unidad().etiqueta() + " · Resultado del examen", new PanelResultadoExamen(this, r));
    }

    public void irGato() {
        panelGato = new PanelMiGato(sesion, getGatos(), this::guardar);
        mostrar("gato", "Mi gato", panelGato);
    }

    public void irPerfil() {
        mostrar("perfil", "Perfil", new PanelPerfil(this));
    }

    private void confirmarSalida() {
        if (Dialogos.confirmar(this, "¿Cerrar sesión?",
                "Tu progreso y tu gato quedan guardados. Mientras la app esté cerrada, tu gato no se cansa.",
                "Cerrar sesión", "Cancelar")) {
            app.cerrarSesion();
        }
    }

    /** Guarda y libera todo (temporizadores, oyentes) antes de cerrar la ventana. */
    public void cerrar() {
        reloj.stop();
        Toolkit.getDefaultToolkit().removeAWTEventListener(detectorActividad);
        cancelarSuscripcion.run();
        guardar();
        dispose();
    }

    // ------------------------------------------------------------- tiempo

    private void tic() {
        Mascota m = usuario().getMascota();
        boolean minimizada = (getExtendedState() & JFrame.ICONIFIED) != 0;
        boolean activo = !minimizada && System.currentTimeMillis() - ultimaActividad < INACTIVIDAD_MS;
        if (activo) {
            getGatos().desgastar(m, 1.0);
        }
        dock.setDormido(!activo);
        dock.actualizar();
        if (panelGato != null) {
            panelGato.setDormido(!activo);
            panelGato.actualizar();
        }
        segundos++;
        if (segundos % 30 == 0) {
            guardar();
        }
        GatoServicio.Animo animo = getGatos().animo(m);
        boolean empeoro = ultimoAnimo != null && animo.ordinal() > ultimoAnimo.ordinal();
        if (empeoro || (activo && segundos % 90 == 0)) {
            // Si se siente peor (o cada cierto tiempo), el gato dice cómo está.
            dock.decir(getGatos().mensajeEstado(m));
        }
        ultimoAnimo = animo;
    }

    // ------------------------------------------------------------ eventos

    private void alEvento(BusEventos.Evento e) {
        switch (e.tipo()) {
            case RESPUESTA_CORRECTA -> {
                dock.reaccionar(GatoAnimado.Reaccion.FELIZ);
                dock.decir(e.mensaje());
            }
            case RESPUESTA_INCORRECTA -> {
                dock.reaccionar(GatoAnimado.Reaccion.ANIMO);
                dock.decir(e.mensaje());
            }
            case LECCION_LEIDA -> {
                dock.reaccionar(GatoAnimado.Reaccion.FELIZ);
                dock.decir("¡Una lección más! Aprendemos juntos.");
            }
            case PRACTICA_COMPLETA -> {
                dock.reaccionar(GatoAnimado.Reaccion.CELEBRAR);
                notificar(e.mensaje(), "Si ya leíste toda la materia, puedes presentar el examen.",
                        Iconos.Tipo.LAPIZ, Tema.EXITO);
            }
            case EXAMEN_APROBADO -> {
                Confeti.lanzar(this);
                dock.reaccionar(GatoAnimado.Reaccion.CELEBRAR);
                dock.decir("¡Lo lograste! Estoy muy orgulloso de ti.");
            }
            case EXAMEN_REPROBADO -> {
                dock.reaccionar(GatoAnimado.Reaccion.ANIMO);
                dock.decir("No pasa nada: repasamos y lo intentamos otra vez.");
            }
            case UNIDAD_DESBLOQUEADA -> notificar("¡Nueva unidad desbloqueada!", e.mensaje(),
                    Iconos.Tipo.CHISPA, Tema.MORADO_CLARO);
            case LOGRO -> {
                Logro l = (Logro) e.dato();
                notificar("Logro: " + l.getTitulo(), l.getDescripcion(), Iconos.Tipo.TROFEO, Tema.AVISO);
            }
            case NIVEL -> notificar("¡Subiste de nivel!", e.mensaje(), Iconos.Tipo.ESTRELLA, Tema.AVISO);
            case PUNTOS -> {
            }
        }
        actualizarCabecera();
        dock.actualizar();
    }

    private void actualizarCabecera() {
        Usuario u = usuario();
        ProgresoServicio p = getProgreso();
        int nivel = p.nivel(u);
        chipPuntos.setText(u.getProgreso().getPuntos() + " pts");
        chipNivel.setText("Nivel " + nivel + " · " + p.nombreNivel(nivel));
        chipRacha.setText(String.valueOf(u.getProgreso().getRachaActual()));
    }

    /** Círculo con las iniciales del usuario. */
    private static final class Avatar extends JComponent {
        private final String iniciales;

        Avatar(String iniciales) {
            this.iniciales = iniciales;
            setPreferredSize(new Dimension(34, 34));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            g.setPaint(Tema.degradado(0, 0, getWidth(), getHeight()));
            g.fill(new Ellipse2D.Float(1, 1, getWidth() - 2, getHeight() - 2));
            g.setColor(Color.WHITE);
            g.setFont(Tema.fuente(Font.BOLD, 13f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(iniciales, (getWidth() - fm.stringWidth(iniciales)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}

package ec.edu.uta.aulalogica.vista.principal;

import ec.edu.uta.aulalogica.modelo.Ejercicio;
import ec.edu.uta.aulalogica.modelo.EjercicioCodigo;
import ec.edu.uta.aulalogica.modelo.EjercicioFrase;
import ec.edu.uta.aulalogica.modelo.EjercicioOpcion;
import ec.edu.uta.aulalogica.modelo.PlantillaHuecos;
import ec.edu.uta.aulalogica.vista.Html;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.componentes.WrapLayout;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Vista de un ejercicio: muestra las opciones o los huecos y recoge la respuesta.
 * La vista NO decide si es correcta; eso lo hace ProgresoServicio.
 */
public abstract class VistaEjercicio extends JPanel {

    protected final Runnable alCambiar;
    protected boolean bloqueado;

    protected VistaEjercicio(Runnable alCambiar) {
        this.alCambiar = alCambiar;
        setOpaque(false);
    }

    public abstract boolean estaRespondido();

    public abstract List<String> respuestas();

    /** Bloquea la edición y colorea según el resultado (solo en la práctica). */
    public abstract void mostrarResultado(boolean correcta);

    public void enfocar() {
    }

    public static VistaEjercicio crear(Ejercicio e, Runnable alCambiar, Random azar) {
        return switch (e.getTipo()) {
            case OPCION -> new VistaOpcion((EjercicioOpcion) e, alCambiar, azar);
            case CODIGO -> new VistaCodigo((EjercicioCodigo) e, alCambiar);
            case FRASE -> new VistaFrase((EjercicioFrase) e, alCambiar, azar);
        };
    }

    private static void propagarMouse(Component c, MouseAdapter m) {
        c.addMouseListener(m);
        if (c instanceof Container cont) {
            for (Component hijo : cont.getComponents()) {
                propagarMouse(hijo, m);
            }
        }
    }

    // ===================================================== opción múltiple

    private static final class VistaOpcion extends VistaEjercicio {
        private final EjercicioOpcion ejercicio;
        private final List<Integer> orden = new ArrayList<>();
        private final List<FilaOpcion> filas = new ArrayList<>();
        private int elegida = -1;

        VistaOpcion(EjercicioOpcion e, Runnable alCambiar, Random azar) {
            super(alCambiar);
            this.ejercicio = e;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            for (int i = 0; i < e.getOpciones().size(); i++) {
                orden.add(i);
            }
            Collections.shuffle(orden, azar);
            for (int k = 0; k < orden.size(); k++) {
                int original = orden.get(k);
                FilaOpcion f = new FilaOpcion((char) ('A' + k), e.getOpciones().get(original), () -> elegir(original));
                f.setAlignmentX(Component.LEFT_ALIGNMENT);
                filas.add(f);
                add(f);
                add(Box.createVerticalStrut(10));
                String tecla1 = String.valueOf(k + 1);
                String tecla2 = String.valueOf((char) ('A' + k));
                for (String tecla : new String[]{tecla1, tecla2}) {
                    getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), "opcion" + k);
                }
                getActionMap().put("opcion" + k, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent ev) {
                        elegir(original);
                    }
                });
            }
        }

        private void elegir(int original) {
            if (bloqueado) {
                return;
            }
            elegida = original;
            for (int k = 0; k < filas.size(); k++) {
                filas.get(k).estado = orden.get(k) == original ? FilaOpcion.ELEGIDA : FilaOpcion.NORMAL;
                filas.get(k).repaint();
            }
            alCambiar.run();
        }

        @Override
        public boolean estaRespondido() {
            return elegida >= 0;
        }

        @Override
        public List<String> respuestas() {
            return List.of(String.valueOf(elegida));
        }

        @Override
        public void mostrarResultado(boolean correcta) {
            bloqueado = true;
            for (int k = 0; k < filas.size(); k++) {
                int original = orden.get(k);
                FilaOpcion f = filas.get(k);
                if (original == ejercicio.getCorrecta()) {
                    f.estado = FilaOpcion.CORRECTA;
                } else if (original == elegida) {
                    f.estado = FilaOpcion.INCORRECTA;
                } else {
                    f.estado = FilaOpcion.APAGADA;
                }
                f.setCursor(Cursor.getDefaultCursor());
                f.repaint();
            }
        }
    }

    /** Una opción (A, B, C, D) que se puede elegir. */
    private static final class FilaOpcion extends JPanel {
        static final int NORMAL = 0;
        static final int ELEGIDA = 1;
        static final int CORRECTA = 2;
        static final int INCORRECTA = 3;
        static final int APAGADA = 4;

        int estado = NORMAL;
        boolean encima;
        private final char letra;

        FilaOpcion(char letra, String texto, Runnable accion) {
            super(new BorderLayout(14, 0));
            this.letra = letra;
            setOpaque(false);
            setBorder(new EmptyBorder(13, 14, 13, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JComponent insignia = new JComponent() {
                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(30, 30);
                }

                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Tema.suavizar(g);
                    Color fondo = switch (estado) {
                        case ELEGIDA -> Tema.MORADO;
                        case CORRECTA -> Tema.EXITO_OSCURO;
                        case INCORRECTA -> new Color(0xDC2626);
                        default -> Tema.PANEL_3;
                    };
                    int y = (getHeight() - 30) / 2;
                    g.setColor(fondo);
                    g.fill(new Ellipse2D.Float(0, y, 30, 30));
                    g.setColor(Color.WHITE);
                    g.setFont(Tema.fuente(Font.BOLD, 13.5f));
                    FontMetrics fm = g.getFontMetrics();
                    String s = String.valueOf(letra);
                    g.drawString(s, (30 - fm.stringWidth(s)) / 2f, y + (30 - fm.getHeight()) / 2f + fm.getAscent());
                    g.dispose();
                }
            };
            JPanel izquierda = new JPanel(new BorderLayout());
            izquierda.setOpaque(false);
            izquierda.add(insignia, BorderLayout.NORTH);
            add(izquierda, BorderLayout.WEST);
            add(Textos.rico(texto, 15f, Font.PLAIN, Tema.TEXTO), BorderLayout.CENTER);
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    accion.run();
                }
            };
            propagarMouse(this, m);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16);
            Color fondo;
            Color borde;
            switch (estado) {
                case ELEGIDA -> {
                    fondo = new Color(0x2B2161);
                    borde = Tema.MORADO;
                }
                case CORRECTA -> {
                    fondo = new Color(0x0F3B30);
                    borde = Tema.EXITO;
                }
                case INCORRECTA -> {
                    fondo = new Color(0x3F1820);
                    borde = Tema.ERROR;
                }
                case APAGADA -> {
                    fondo = Tema.PANEL;
                    borde = Tema.BORDE;
                }
                default -> {
                    fondo = encima ? Tema.PANEL_3 : Tema.PANEL_2;
                    borde = encima ? Tema.alfa(Tema.MORADO, 160) : Tema.BORDE;
                }
            }
            g.setColor(fondo);
            g.fill(forma);
            g.setColor(borde);
            g.setStroke(new BasicStroke(estado == NORMAL ? 1.2f : 2f));
            g.draw(forma);
            g.dispose();
        }
    }

    // ===================================================== completar código

    private static final class VistaCodigo extends VistaEjercicio {
        private final List<CampoHueco> campos = new ArrayList<>();

        VistaCodigo(EjercicioCodigo e, Runnable alCambiar) {
            super(alCambiar);
            setLayout(new BorderLayout());
            JPanel editor = new JPanel() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Tema.suavizar(g);
                    g.setColor(Tema.CODIGO);
                    g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 16, 16));
                    g.setColor(Tema.BORDE);
                    g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1.5f, getHeight() - 1.5f, 16, 16));
                    g.dispose();
                }
            };
            editor.setOpaque(false);
            editor.setLayout(new BoxLayout(editor, BoxLayout.Y_AXIS));
            editor.setBorder(new EmptyBorder(14, 6, 14, 18));
            Font mono = Tema.mono(15.5f);
            int numero = 1;
            DocumentListener oyente = new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent ev) {
                    alCambiar.run();
                }

                @Override
                public void removeUpdate(DocumentEvent ev) {
                    alCambiar.run();
                }

                @Override
                public void changedUpdate(DocumentEvent ev) {
                    alCambiar.run();
                }
            };
            for (List<PlantillaHuecos.Parte> linea : e.getPlantilla().getLineas()) {
                JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                fila.setOpaque(false);
                fila.setAlignmentX(Component.LEFT_ALIGNMENT);
                JLabel num = new JLabel(String.format("%3d", numero++));
                num.setFont(mono);
                num.setForeground(Tema.TEXTO_3);
                num.setBorder(new EmptyBorder(0, 0, 0, 16));
                fila.add(num);
                for (PlantillaHuecos.Parte parte : linea) {
                    if (parte.esHueco()) {
                        CampoHueco c = new CampoHueco(e.getPlantilla().largoMaximo(parte.hueco()), mono);
                        c.getDocument().addDocumentListener(oyente);
                        campos.add(c);
                        fila.add(c);
                    } else {
                        JLabel l = new JLabel("<html>" + Html.resaltarJava(parte.texto(), true) + "</html>");
                        l.setFont(mono);
                        fila.add(l);
                    }
                }
                fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height + 4));
                editor.add(fila);
                editor.add(Box.createVerticalStrut(3));
            }
            JScrollPane sp = PanelScroll.envolver(editor);
            sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            sp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
            add(sp, BorderLayout.CENTER);
            JLabel ayuda = Textos.etiqueta("Escribe en los espacios vacíos. Usa Tab para pasar al siguiente y Enter para verificar.",
                    12.5f, Font.PLAIN, Tema.TEXTO_3);
            ayuda.setBorder(new EmptyBorder(10, 4, 0, 0));
            add(ayuda, BorderLayout.SOUTH);
        }

        @Override
        public boolean estaRespondido() {
            for (CampoHueco c : campos) {
                if (c.getText().isBlank()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public List<String> respuestas() {
            List<String> r = new ArrayList<>();
            for (CampoHueco c : campos) {
                r.add(c.getText());
            }
            return r;
        }

        @Override
        public void mostrarResultado(boolean correcta) {
            bloqueado = true;
            for (CampoHueco c : campos) {
                c.setEditable(false);
                c.resultado = correcta ? 1 : 2;
                c.repaint();
            }
        }

        @Override
        public void enfocar() {
            if (!campos.isEmpty()) {
                campos.get(0).requestFocusInWindow();
            }
        }
    }

    /** Campo de texto para un hueco del código. */
    private static final class CampoHueco extends JTextField {
        int resultado;

        CampoHueco(int largo, Font fuente) {
            super(Math.max(3, largo + 1));
            setFont(fuente);
            setOpaque(false);
            setForeground(Tema.TEXTO);
            setCaretColor(Tema.MORADO_CLARO);
            setSelectionColor(Tema.alfa(Tema.MORADO, 130));
            setSelectedTextColor(Tema.TEXTO);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(3, 6, 3, 6));
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            RoundRectangle2D forma = new RoundRectangle2D.Float(1, 1, getWidth() - 2f, getHeight() - 2f, 8, 8);
            Color fondo = switch (resultado) {
                case 1 -> new Color(0x0F3B30);
                case 2 -> new Color(0x3F1820);
                default -> Tema.PANEL_2;
            };
            Color borde = switch (resultado) {
                case 1 -> Tema.EXITO;
                case 2 -> Tema.ERROR;
                default -> isFocusOwner() ? Tema.MORADO_CLARO : Tema.MORADO;
            };
            g.setColor(fondo);
            g.fill(forma);
            g.setColor(borde);
            if (resultado == 0 && !isFocusOwner() && getText().isEmpty()) {
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                        new float[]{4f, 4f}, 0f));
            } else {
                g.setStroke(new BasicStroke(1.6f));
            }
            g.draw(forma);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ===================================================== completar frase

    private static final class VistaFrase extends VistaEjercicio {
        private final List<HuecoFrase> huecos = new ArrayList<>();
        private final List<ChipPalabra> chips = new ArrayList<>();

        VistaFrase(EjercicioFrase e, Runnable alCambiar, Random azar) {
            super(alCambiar);
            setLayout(new BorderLayout(0, 18));
            Font fuente = Tema.fuente(Font.PLAIN, 18f);
            List<String> banco = e.bancoMezclado(azar);
            FontMetrics fm = getFontMetrics(Tema.fuente(Font.BOLD, 16f));
            int anchoHueco = 60;
            for (String palabra : banco) {
                anchoHueco = Math.max(anchoHueco, fm.stringWidth(palabra) + 34);
            }

            JPanel frase = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 8));
            frase.setOpaque(false);
            WrapLayout.vigilar(frase);
            for (List<PlantillaHuecos.Parte> linea : e.getPlantilla().getLineas()) {
                for (PlantillaHuecos.Parte parte : linea) {
                    if (parte.esHueco()) {
                        HuecoFrase h = new HuecoFrase(anchoHueco, this::devolver);
                        huecos.add(h);
                        frase.add(h);
                    } else {
                        for (String palabra : parte.texto().strip().split("\\s+")) {
                            if (palabra.isEmpty()) {
                                continue;
                            }
                            JLabel l = new JLabel(palabra.replace("`", ""));
                            boolean esCodigo = palabra.startsWith("`") || palabra.endsWith("`");
                            l.setFont(esCodigo ? Tema.mono(17f) : fuente);
                            l.setForeground(esCodigo ? new Color(0xC4B5FD) : Tema.TEXTO);
                            frase.add(l);
                        }
                    }
                }
            }
            add(frase, BorderLayout.NORTH);

            JPanel bancoPanel = new JPanel(new BorderLayout(0, 10));
            bancoPanel.setOpaque(false);
            bancoPanel.add(Textos.etiqueta("Toca las palabras para completar (toca un espacio lleno para quitarla):",
                    12.5f, Font.PLAIN, Tema.TEXTO_3), BorderLayout.NORTH);
            JPanel fichas = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 10));
            fichas.setOpaque(false);
            WrapLayout.vigilar(fichas);
            for (String palabra : banco) {
                ChipPalabra c = new ChipPalabra(palabra, this::colocar);
                chips.add(c);
                fichas.add(c);
            }
            bancoPanel.add(fichas, BorderLayout.CENTER);
            add(bancoPanel, BorderLayout.CENTER);
        }

        private void colocar(ChipPalabra chip) {
            if (bloqueado || chip.usada) {
                return;
            }
            for (HuecoFrase h : huecos) {
                if (h.chip == null) {
                    h.chip = chip;
                    chip.usada = true;
                    h.repaint();
                    chip.repaint();
                    alCambiar.run();
                    return;
                }
            }
        }

        private void devolver(HuecoFrase h) {
            if (bloqueado || h.chip == null) {
                return;
            }
            h.chip.usada = false;
            h.chip.repaint();
            h.chip = null;
            h.repaint();
            alCambiar.run();
        }

        @Override
        public boolean estaRespondido() {
            for (HuecoFrase h : huecos) {
                if (h.chip == null) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public List<String> respuestas() {
            List<String> r = new ArrayList<>();
            for (HuecoFrase h : huecos) {
                r.add(h.chip == null ? "" : h.chip.palabra);
            }
            return r;
        }

        @Override
        public void mostrarResultado(boolean correcta) {
            bloqueado = true;
            for (HuecoFrase h : huecos) {
                h.resultado = correcta ? 1 : 2;
                h.setCursor(Cursor.getDefaultCursor());
                h.repaint();
            }
            for (ChipPalabra c : chips) {
                c.setCursor(Cursor.getDefaultCursor());
            }
        }
    }

    /** Espacio vacío de la frase. */
    private static final class HuecoFrase extends JComponent {
        ChipPalabra chip;
        int resultado;
        private final int ancho;

        HuecoFrase(int ancho, java.util.function.Consumer<HuecoFrase> alQuitar) {
            this.ancho = ancho;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alQuitar.accept(HuecoFrase.this);
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(ancho, 40);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            if (chip == null) {
                g.setColor(Tema.alfa(Tema.MORADO, 40));
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g.setColor(Tema.MORADO);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                        new float[]{5f, 4f}, 0f));
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
            } else {
                Color fondo = resultado == 1 ? new Color(0x0F3B30) : (resultado == 2 ? new Color(0x3F1820) : new Color(0x2B2161));
                Color borde = resultado == 1 ? Tema.EXITO : (resultado == 2 ? Tema.ERROR : Tema.MORADO);
                g.setColor(fondo);
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g.setColor(borde);
                g.setStroke(new BasicStroke(1.8f));
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g.setColor(Tema.TEXTO);
                g.setFont(Tema.fuente(Font.BOLD, 16f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(chip.palabra, (w - fm.stringWidth(chip.palabra)) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
            }
            g.dispose();
        }
    }

    /** Palabra del banco que se puede colocar en un hueco. */
    private static final class ChipPalabra extends JComponent {
        final String palabra;
        boolean usada;
        boolean encima;

        ChipPalabra(String palabra, java.util.function.Consumer<ChipPalabra> alElegir) {
            this.palabra = palabra;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alElegir.accept(ChipPalabra.this);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(Tema.fuente(Font.BOLD, 16f));
            return new Dimension(fm.stringWidth(palabra) + 32, 42);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            if (usada) {
                g.setColor(Tema.PANEL);
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 4, 12, 12));
                g.setColor(Tema.BORDE);
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 4, 12, 12));
            } else {
                g.setColor(new Color(0x15112A));
                g.fill(new RoundRectangle2D.Float(1, 4, w - 2, h - 5, 12, 12));
                g.setColor(encima ? Tema.PANEL_3 : Tema.PANEL_2);
                g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 5, 12, 12));
                g.setColor(encima ? Tema.MORADO : Tema.BORDE);
                g.setStroke(new BasicStroke(1.3f));
                g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 5, 12, 12));
                g.setColor(Tema.TEXTO);
                g.setFont(Tema.fuente(Font.BOLD, 16f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(palabra, (w - fm.stringWidth(palabra)) / 2f, (h - 4 - fm.getHeight()) / 2f + fm.getAscent());
            }
            g.dispose();
        }
    }
}
