package ec.edu.uta.aulalogica.vista.acceso;

import ec.edu.uta.aulalogica.controlador.AppControlador;
import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.TipoGato;
import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.servicio.AuthServicio;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.CajaEntrada;
import ec.edu.uta.aulalogica.vista.componentes.CampoTexto;
import ec.edu.uta.aulalogica.vista.componentes.Logo;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;
import ec.edu.uta.aulalogica.vista.gato.GatoAnimado;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Ventana de inicio de sesión y registro. */
public class VentanaAcceso extends JFrame {

    private final AppControlador app;
    private final JPanel formularios = new JPanel(new BorderLayout());
    private JPanel panelLogin;
    private JPanel panelRegistro;

    private Campo loginUsuario;
    private Campo loginClave;
    private JLabel loginError;
    private Boton botonEntrar;

    private final Map<String, Campo> registro = new LinkedHashMap<>();
    private JLabel registroError;
    private Boton botonRegistrar;

    public VentanaAcceso(AppControlador app) {
        super("AulaLógica · Iniciar sesión");
        this.app = app;
        setIconImage(Logo.imagen(64));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        java.awt.Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1040, pantalla.width), Math.min(680, pantalla.height));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new GridLayout(1, 2));
        raiz.setBackground(Tema.FONDO);
        raiz.add(new PanelMarca(app.getCatalogo().todos()));

        formularios.setOpaque(false);
        panelLogin = crearLogin();
        panelRegistro = crearRegistro();
        JPanel centrado = new Centrado();
        centrado.add(formularios);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(Tema.FONDO);
        derecha.add(PanelScroll.envolver(centrado), BorderLayout.CENTER);
        raiz.add(derecha);
        setContentPane(raiz);
        mostrarLogin();
    }

    // ------------------------------------------------------------- login

    private JPanel crearLogin() {
        Tarjeta t = new Tarjeta(new BorderLayout());
        t.relleno(30, 32, 28, 32);
        JPanel c = columna();
        c.add(Textos.antetitulo("Bienvenido de nuevo", Tema.MORADO_CLARO));
        c.add(Box.createVerticalStrut(6));
        c.add(Textos.etiqueta("Iniciar sesión", 26f, Font.BOLD, Tema.TEXTO));
        c.add(Box.createVerticalStrut(4));
        c.add(Textos.subtitulo("Tu gato te está esperando."));
        c.add(Box.createVerticalStrut(22));
        loginUsuario = new Campo("Usuario o correo", CampoTexto.texto("ej. ana_perez"), false);
        loginClave = new Campo("Contraseña", CampoTexto.clave("Tu contraseña"), true);
        c.add(loginUsuario);
        c.add(Box.createVerticalStrut(6));
        c.add(loginClave);
        loginError = Textos.etiqueta(" ", 13f, Font.BOLD, Tema.ERROR);
        c.add(loginError);
        c.add(Box.createVerticalStrut(12));
        botonEntrar = new Boton("Entrar", Iconos.Tipo.FLECHA_DER, Boton.Estilo.PRIMARIO);
        botonEntrar.setHorizontalTextPosition(JButton.LEFT);
        ancho(botonEntrar);
        botonEntrar.addActionListener(e -> entrar());
        c.add(botonEntrar);
        c.add(Box.createVerticalStrut(16));
        c.add(enlace("¿No tienes cuenta? ", "Crea una aquí", this::mostrarRegistro));
        t.add(c, BorderLayout.CENTER);
        return envolver(t);
    }

    private void entrar() {
        String usuario = loginUsuario.texto();
        char[] clave = ((JPasswordField) loginClave.campo).getPassword();
        loginUsuario.error(null);
        loginClave.error(null);
        if (usuario.isBlank() || clave.length == 0) {
            loginError.setText("Escribe tu usuario y tu contraseña.");
            loginUsuario.caja.setError(usuario.isBlank());
            loginClave.caja.setError(clave.length == 0);
            return;
        }
        botonEntrar.setEnabled(false);
        botonEntrar.setText("Entrando...");
        loginError.setText(" ");
        new SwingWorker<Optional<Usuario>, Void>() {
            @Override
            protected Optional<Usuario> doInBackground() {
                return app.getAuth().iniciarSesion(usuario, clave);
            }

            @Override
            protected void done() {
                botonEntrar.setEnabled(true);
                botonEntrar.setText("Entrar");
                try {
                    Optional<Usuario> u = get();
                    if (u.isPresent()) {
                        app.sesionIniciada(u.get(), false);
                    } else {
                        loginError.setText("Usuario o contraseña incorrectos.");
                        loginUsuario.caja.setError(true);
                        loginClave.caja.setError(true);
                        ((JPasswordField) loginClave.campo).setText("");
                        loginClave.campo.requestFocusInWindow();
                    }
                } catch (Exception ex) {
                    loginError.setText("Ocurrió un error: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // ---------------------------------------------------------- registro

    private JPanel crearRegistro() {
        Tarjeta t = new Tarjeta(new BorderLayout());
        t.relleno(22, 32, 20, 32);
        JPanel c = columna();
        c.add(Textos.antetitulo("Nueva cuenta", Tema.MORADO_CLARO));
        c.add(Box.createVerticalStrut(4));
        c.add(Textos.etiqueta("Crear cuenta", 24f, Font.BOLD, Tema.TEXTO));
        c.add(Box.createVerticalStrut(10));
        registro.put("nombre", new Campo("Nombre completo", CampoTexto.texto("ej. Ana Pérez"), false));
        registro.put("usuario", new Campo("Nombre de usuario", CampoTexto.texto("ej. ana_perez"), false));
        registro.put("correo", new Campo("Correo", CampoTexto.texto("ej. ana@correo.com"), false));
        registro.put("clave", new Campo("Contraseña", CampoTexto.clave("Mínimo 8, con letras y números"), true));
        registro.put("confirmacion", new Campo("Confirmar contraseña", CampoTexto.clave("Repite tu contraseña"), true));
        for (Campo campo : registro.values()) {
            c.add(campo);
        }
        registroError = Textos.etiqueta(" ", 13f, Font.BOLD, Tema.ERROR);
        c.add(registroError);
        c.add(Box.createVerticalStrut(6));
        botonRegistrar = new Boton("Crear cuenta y conocer a mi gato", Iconos.Tipo.GATO, Boton.Estilo.PRIMARIO);
        ancho(botonRegistrar);
        botonRegistrar.addActionListener(e -> registrar());
        c.add(botonRegistrar);
        c.add(Box.createVerticalStrut(12));
        c.add(enlace("¿Ya tienes cuenta? ", "Inicia sesión", this::mostrarLogin));
        t.add(c, BorderLayout.CENTER);
        return envolver(t);
    }

    private void registrar() {
        for (Campo campo : registro.values()) {
            campo.error(null);
        }
        registroError.setText(" ");
        String nombre = registro.get("nombre").texto();
        String usuario = registro.get("usuario").texto();
        String correo = registro.get("correo").texto();
        char[] clave = ((JPasswordField) registro.get("clave").campo).getPassword();
        char[] confirmacion = ((JPasswordField) registro.get("confirmacion").campo).getPassword();
        botonRegistrar.setEnabled(false);
        botonRegistrar.setText("Creando cuenta...");
        new SwingWorker<AuthServicio.Registro, Void>() {
            @Override
            protected AuthServicio.Registro doInBackground() {
                return app.getAuth().registrar(nombre, usuario, correo, clave, confirmacion);
            }

            @Override
            protected void done() {
                botonRegistrar.setEnabled(true);
                botonRegistrar.setText("Crear cuenta y conocer a mi gato");
                try {
                    AuthServicio.Registro r = get();
                    if (r.exitoso()) {
                        app.sesionIniciada(r.getUsuario(), true);
                        return;
                    }
                    for (Map.Entry<String, String> e : r.getErrores().entrySet()) {
                        Campo campo = registro.get(e.getKey());
                        if (campo != null) {
                            campo.error(e.getValue());
                        } else {
                            registroError.setText(e.getValue());
                        }
                    }
                    for (Campo campo : registro.values()) {
                        if (campo.tieneError()) {
                            campo.campo.requestFocusInWindow();
                            break;
                        }
                    }
                } catch (Exception ex) {
                    registroError.setText("Ocurrió un error: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------ navegación

    private void mostrarFormulario(JPanel panel) {
        formularios.removeAll();
        formularios.add(panel, BorderLayout.CENTER);
        formularios.revalidate();
        formularios.repaint();
    }

    private void mostrarLogin() {
        mostrarFormulario(panelLogin);
        setTitle("AulaLógica · Iniciar sesión");
        getRootPane().setDefaultButton(botonEntrar);
        SwingUtilities.invokeLater(() -> loginUsuario.campo.requestFocusInWindow());
    }

    private void mostrarRegistro() {
        mostrarFormulario(panelRegistro);
        setTitle("AulaLógica · Crear cuenta");
        getRootPane().setDefaultButton(botonRegistrar);
        SwingUtilities.invokeLater(() -> registro.get("nombre").campo.requestFocusInWindow());
    }

    // ------------------------------------------------------------- utilidades

    private static JPanel columna() {
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        return c;
    }

    private static void ancho(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        c.setPreferredSize(new Dimension(344, 46));
    }

    private static JPanel envolver(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    private static JPanel enlace(String texto, String enlace, Runnable accion) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        fila.add(Textos.etiqueta(texto, 13.5f, Font.PLAIN, Tema.TEXTO_2));
        JLabel link = Textos.etiqueta(enlace, 13.5f, Font.BOLD, Tema.MORADO_CLARO);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                accion.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                link.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setForeground(Tema.MORADO_CLARO);
            }
        });
        fila.add(link);
        return fila;
    }

    /** Un campo del formulario: etiqueta, caja y mensaje de error. */
    private static final class Campo extends JPanel {
        final JTextComponent campo;
        final CajaEntrada caja;
        final JLabel error;

        Campo(String etiqueta, JTextComponent campo, boolean esClave) {
            this.campo = campo;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel l = Textos.etiqueta(etiqueta, 12.5f, Font.BOLD, Tema.TEXTO_2);
            add(l);
            add(Box.createVerticalStrut(5));
            JComponent derecha = null;
            if (esClave) {
                JPasswordField pf = (JPasswordField) campo;
                JLabel ojo = new JLabel(Iconos.de(Iconos.Tipo.OJO, 18, Tema.TEXTO_3));
                ojo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                ojo.setToolTipText("Mostrar u ocultar la contraseña");
                ojo.setBorder(new EmptyBorder(0, 4, 0, 6));
                ojo.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        boolean oculto = pf.getEchoChar() != 0;
                        pf.setEchoChar(oculto ? (char) 0 : '•');
                        ojo.setIcon(Iconos.de(oculto ? Iconos.Tipo.OJO_TACHADO : Iconos.Tipo.OJO, 18, Tema.TEXTO_3));
                    }
                });
                derecha = ojo;
            }
            caja = new CajaEntrada(campo, derecha);
            caja.setAlignmentX(Component.LEFT_ALIGNMENT);
            caja.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            caja.setPreferredSize(new Dimension(344, 42));
            add(caja);
            error = Textos.etiqueta(" ", 11.5f, Font.PLAIN, Tema.ERROR);
            error.setBorder(new EmptyBorder(2, 2, 3, 0));
            add(error);
            campo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                private void limpiar() {
                    if (tieneError()) {
                        error(null);
                    }
                }

                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    limpiar();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    limpiar();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    limpiar();
                }
            });
        }

        String texto() {
            return campo instanceof JTextField tf ? tf.getText() : "";
        }

        boolean tieneError() {
            return !error.getText().isBlank();
        }

        void error(String mensaje) {
            error.setText(mensaje == null ? " " : mensaje);
            caja.setError(mensaje != null);
        }
    }

    /** Panel izquierdo: marca, lema y un desfile de los gatos que pueden tocarte. */
    private static final class PanelMarca extends JPanel {
        private final List<TipoGato> tipos;
        private int indice;
        private final GatoAnimado gato;
        private final JLabel nombreGato;
        private final Timer carrusel;

        PanelMarca(List<TipoGato> tipos) {
            super(new BorderLayout());
            this.tipos = tipos;
            setBorder(new EmptyBorder(34, 40, 30, 40));
            JPanel arriba = new JPanel();
            arriba.setOpaque(false);
            arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
            Logo logo = new Logo(40, true);
            logo.setAlignmentX(Component.LEFT_ALIGNMENT);
            arriba.add(logo);
            arriba.add(Box.createVerticalStrut(28));
            arriba.add(Textos.etiqueta("Aprende Java", 34f, Font.BOLD, Tema.TEXTO));
            arriba.add(Textos.etiqueta("junto a tu gato", 34f, Font.BOLD, Tema.MORADO_CLARO));
            arriba.add(Box.createVerticalStrut(10));
            arriba.add(Textos.etiqueta("Aprende  •  Practica  •  Avanza", 15f, Font.PLAIN, Tema.TEXTO_2));
            add(arriba, BorderLayout.NORTH);

            Mascota demo = new Mascota(tipos.get(0).id(), tipos.get(0).nombre());
            demo.setComida(95);
            demo.setLimpieza(95);
            demo.setCarino(95);
            demo.setFelicidad(95);
            gato = new GatoAnimado(tipos.get(0), () -> demo);
            gato.setMostrarNecesidades(false);
            add(gato, BorderLayout.CENTER);

            JPanel abajo = new JPanel();
            abajo.setOpaque(false);
            abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
            nombreGato = Textos.etiqueta("", 15f, Font.BOLD, Tema.TEXTO);
            nombreGato.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel nota = Textos.etiqueta("Al registrarte te tocará uno de estos " + tipos.size() + " gatos al azar.",
                    13f, Font.PLAIN, Tema.TEXTO_2);
            nota.setAlignmentX(Component.CENTER_ALIGNMENT);
            abajo.add(nombreGato);
            abajo.add(Box.createVerticalStrut(4));
            abajo.add(nota);
            add(abajo, BorderLayout.SOUTH);
            actualizarNombre();

            carrusel = new Timer(3200, e -> {
                indice = (indice + 1) % tipos.size();
                gato.setTipo(tipos.get(indice));
                gato.reaccionar(GatoAnimado.Reaccion.SALUDO);
                actualizarNombre();
            });
        }

        private void actualizarNombre() {
            TipoGato t = tipos.get(indice);
            nombreGato.setText(t.nombre() + "  ·  " + t.patron().getNombre());
        }

        @Override
        public void addNotify() {
            super.addNotify();
            carrusel.start();
        }

        @Override
        public void removeNotify() {
            carrusel.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth();
            int h = getHeight();
            g.setPaint(new GradientPaint(0, 0, new Color(0x1A1336), w, h, new Color(0x0F1838)));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.85, h * 0.12), w * 0.5f,
                    new float[]{0f, 1f}, new Color[]{Tema.alfa(Tema.MORADO, 70), Tema.alfa(Tema.MORADO, 0)}));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.1, h * 0.95), w * 0.55f,
                    new float[]{0f, 1f}, new Color[]{Tema.alfa(Tema.AZUL, 60), Tema.alfa(Tema.AZUL, 0)}));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(255, 255, 255, 40));
            double[][] puntos = {{0.82, 0.32, 4}, {0.92, 0.5, 3}, {0.12, 0.45, 3}, {0.7, 0.88, 4}, {0.3, 0.62, 2.5}};
            for (double[] p : puntos) {
                g.fill(Iconos.destello(w * p[0], h * p[1], p[2] * 2));
            }
            g.dispose();
        }
    }

    /** Panel que centra el formulario y permite desplazarse si la ventana es pequeña. */
    private static final class Centrado extends JPanel implements javax.swing.Scrollable {
        Centrado() {
            super(new GridBagLayout());
            setOpaque(false);
            setBorder(new EmptyBorder(16, 16, 16, 16));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return r.height - 40;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof javax.swing.JViewport v && getPreferredSize().height <= v.getHeight();
        }
    }
}
