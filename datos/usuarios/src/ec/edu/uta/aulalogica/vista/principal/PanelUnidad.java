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
