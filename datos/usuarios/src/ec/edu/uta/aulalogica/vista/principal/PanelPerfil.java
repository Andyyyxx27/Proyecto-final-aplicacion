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
