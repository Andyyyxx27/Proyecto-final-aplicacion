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
