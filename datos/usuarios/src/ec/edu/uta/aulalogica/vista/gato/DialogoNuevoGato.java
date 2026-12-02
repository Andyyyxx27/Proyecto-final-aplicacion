package ec.edu.uta.aulalogica.vista.gato;

import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.modelo.TipoGato;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;

/** Ventana que presenta al gato que le tocó al usuario recién registrado. */
public final class DialogoNuevoGato {

    private DialogoNuevoGato() {
    }

    public static void mostrar(Window padre, String nombreUsuario, Mascota mascota, TipoGato tipo, int totalGatos) {
        JDialog d = new JDialog(padre, JDialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);

        Tarjeta t = new Tarjeta(new BorderLayout(0, 12)).degradado(new Color(0x1E1840), Tema.PANEL).radio(4);
        t.relleno(24, 28, 22, 28);

        JPanel arriba = new JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        JLabel saludo = Textos.etiqueta("¡Bienvenido, " + nombreUsuario + "!", 15f, Font.PLAIN, Tema.MORADO_CLARO);
        saludo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titulo = Textos.etiqueta("Te tocó un compañero", 24f, Font.BOLD, Tema.TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        arriba.add(saludo);
        arriba.add(Box.createVerticalStrut(4));
        arriba.add(titulo);
        t.add(arriba, BorderLayout.NORTH);

        GatoAnimado gato = new GatoAnimado(tipo, () -> mascota);
        gato.setPreferredSize(new Dimension(300, 260));
        t.add(gato, BorderLayout.CENTER);

        JPanel abajo = new JPanel();
        abajo.setOpaque(false);
        abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
        JLabel nombre = Textos.etiqueta(mascota.getNombre(), 30f, Font.BOLD, Tema.TEXTO);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        nombre.setHorizontalAlignment(SwingConstants.CENTER);
        abajo.add(nombre);
        abajo.add(Box.createVerticalStrut(8));
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        chips.setOpaque(false);
        chips.add(new Chip(tipo.patron().getNombre(), Iconos.Tipo.GATO, Tema.MORADO_CLARO, Tema.PANEL_2));
        chips.add(new Chip("1 de " + totalGatos + " gatos posibles", Iconos.Tipo.CHISPA, Tema.AVISO, Tema.PANEL_2));
        chips.setAlignmentX(Component.CENTER_ALIGNMENT);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        abajo.add(chips);
        abajo.add(Box.createVerticalStrut(12));
        JTextArea texto = Textos.parrafo(tipo.descripcion() + " Cuídalo mientras estudias: responde bien para "
                + "ganar croquetas, acarícialo, báñalo y juega con él.", 14f, Tema.TEXTO_2);
        texto.setSize(380, 1000);
        texto.setAlignmentX(Component.CENTER_ALIGNMENT);
        abajo.add(texto);
        abajo.add(Box.createVerticalStrut(16));
        Boton empezar = new Boton("¡Empezar a aprender!", Iconos.Tipo.FLECHA_DER, Boton.Estilo.PRIMARIO);
        empezar.setHorizontalTextPosition(SwingConstants.LEFT);
        empezar.setAlignmentX(Component.CENTER_ALIGNMENT);
        empezar.addActionListener(e -> d.dispose());
        abajo.add(empezar);
        t.add(abajo, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.PANEL);
        raiz.setBorder(BorderFactory.createLineBorder(Tema.alfa(Tema.MORADO, 180)));
        raiz.add(t);
        d.setContentPane(raiz);
        d.getRootPane().setDefaultButton(empezar);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setSize(460, 620);
        d.setLocationRelativeTo(padre);
        Timer inicio = new Timer(350, e -> gato.reaccionar(GatoAnimado.Reaccion.CELEBRAR));
        inicio.setRepeats(false);
        inicio.start();
        d.setVisible(true);
    }
}
