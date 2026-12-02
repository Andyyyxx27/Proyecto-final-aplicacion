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
