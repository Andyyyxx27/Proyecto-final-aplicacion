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
