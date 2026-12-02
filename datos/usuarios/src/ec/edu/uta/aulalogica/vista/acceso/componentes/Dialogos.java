package ec.edu.uta.aulalogica.vista.componentes;

import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicReference;

/** Ventanas de diálogo oscuras, con el estilo de la aplicación. */
public final class Dialogos {

    private Dialogos() {
    }

    public static boolean confirmar(Component padre, String titulo, String mensaje, String textoSi, String textoNo) {
        AtomicReference<Boolean> resultado = new AtomicReference<>(false);
        JDialog d = crear(padre);
        Boton si = new Boton(textoSi, Boton.Estilo.PRIMARIO);
        Boton no = new Boton(textoNo, Boton.Estilo.SECUNDARIO);
        si.addActionListener(e -> {
            resultado.set(true);
            d.dispose();
        });
        no.addActionListener(e -> d.dispose());
        montar(d, Iconos.Tipo.INFO, Tema.MORADO_CLARO, titulo, mensaje, null, no, si);
        d.getRootPane().setDefaultButton(si);
        d.setVisible(true);
        return resultado.get();
    }

    public static void informar(Component padre, String titulo, String mensaje) {
        JDialog d = crear(padre);
        Boton ok = new Boton("Entendido", Boton.Estilo.PRIMARIO);
        ok.addActionListener(e -> d.dispose());
        montar(d, Iconos.Tipo.INFO, Tema.MORADO_CLARO, titulo, mensaje, null, ok);
        d.getRootPane().setDefaultButton(ok);
        d.setVisible(true);
    }

    public static void advertir(Component padre, String titulo, String mensaje) {
        JDialog d = crear(padre);
        Boton ok = new Boton("Entendido", Boton.Estilo.PRIMARIO);
        ok.addActionListener(e -> d.dispose());
        montar(d, Iconos.Tipo.INFO, Tema.AVISO, titulo, mensaje, null, ok);
        d.getRootPane().setDefaultButton(ok);
        d.setVisible(true);
    }

    /** Pide un texto corto. Devuelve null si se cancela. */
    public static String pedirTexto(Component padre, String titulo, String mensaje, String inicial, int maximo) {
        AtomicReference<String> resultado = new AtomicReference<>(null);
        JDialog d = crear(padre);
        JTextField campo = CampoTexto.texto(null);
        campo.setText(inicial);
        CajaEntrada caja = new CajaEntrada(campo, null);
        JLabel error = Textos.etiqueta(" ", 12f, Font.PLAIN, Tema.ERROR);
        JPanel bloque = new JPanel(new BorderLayout(0, 6));
        bloque.setOpaque(false);
        bloque.add(caja, BorderLayout.CENTER);
        bloque.add(error, BorderLayout.SOUTH);
        Boton ok = new Boton("Guardar", Boton.Estilo.PRIMARIO);
        Boton cancelar = new Boton("Cancelar", Boton.Estilo.SECUNDARIO);
        ok.addActionListener(e -> {
            String t = campo.getText().strip();
            if (t.isEmpty() || t.length() > maximo) {
                error.setText("Escribe entre 1 y " + maximo + " caracteres.");
                caja.setError(true);
                return;
            }
            resultado.set(t);
            d.dispose();
        });
        cancelar.addActionListener(e -> d.dispose());
        montar(d, Iconos.Tipo.LAPIZ, Tema.MORADO_CLARO, titulo, mensaje, bloque, cancelar, ok);
        d.getRootPane().setDefaultButton(ok);
        SwingUtilities.invokeLater(() -> {
            campo.requestFocusInWindow();
            campo.selectAll();
        });
        d.setVisible(true);
        return resultado.get();
    }

    private static JDialog crear(Component padre) {
        Window w = padre == null ? null
                : (padre instanceof Window win ? win : SwingUtilities.getWindowAncestor(padre));
        JDialog d = new JDialog(w, JDialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    private static void montar(JDialog d, Iconos.Tipo icono, Color color, String titulo, String mensaje,
                               JComponent extra, Boton... botones) {
        Tarjeta t = new Tarjeta(new BorderLayout(0, 14)).fondo(Tema.PANEL).borde(Tema.alfa(color, 140)).radio(4);
        t.relleno(22, 24, 20, 24);
        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setOpaque(false);
        JLabel ico = new JLabel(Iconos.de(icono, 24, color));
        cabecera.add(ico, BorderLayout.WEST);
        cabecera.add(Textos.etiqueta(titulo, 17f, Font.BOLD, Tema.TEXTO), BorderLayout.CENTER);
        t.add(cabecera, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JTextArea texto = Textos.parrafo(mensaje, 14f, Tema.TEXTO_2);
        texto.setSize(406, 2000); // así calcula bien la altura con salto de línea
        centro.add(texto);
        if (extra != null) {
            centro.add(Box.createVerticalStrut(12));
            extra.setAlignmentX(Component.LEFT_ALIGNMENT);
            centro.add(extra);
        }
        t.add(centro, BorderLayout.CENTER);

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        fila.setOpaque(false);
        for (Boton b : botones) {
            fila.add(b);
        }
        t.add(fila, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.PANEL);
        raiz.setBorder(BorderFactory.createLineBorder(Tema.alfa(color, 160)));
        raiz.add(t);
        d.setContentPane(raiz);
        d.pack();
        d.setSize(new Dimension(460, d.getHeight()));
        d.setLocationRelativeTo(d.getOwner());
    }
}
