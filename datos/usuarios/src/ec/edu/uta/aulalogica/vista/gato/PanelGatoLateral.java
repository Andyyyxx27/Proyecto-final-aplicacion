package ec.edu.uta.aulalogica.vista.gato;

import ec.edu.uta.aulalogica.modelo.Mascota;
import ec.edu.uta.aulalogica.servicio.GatoServicio;
import ec.edu.uta.aulalogica.servicio.Sesion;
import ec.edu.uta.aulalogica.vista.Iconos;
import ec.edu.uta.aulalogica.vista.Tema;
import ec.edu.uta.aulalogica.vista.componentes.BarraProgreso;
import ec.edu.uta.aulalogica.vista.componentes.Boton;
import ec.edu.uta.aulalogica.vista.componentes.Chip;
import ec.edu.uta.aulalogica.vista.componentes.PanelScroll;
import ec.edu.uta.aulalogica.vista.componentes.Tarjeta;
import ec.edu.uta.aulalogica.vista.componentes.Textos;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;

/**
 * El gato siempre visible a la derecha mientras estudias:
 * su vida, sus indicadores y los botones para cuidarlo.
 */
public class PanelGatoLateral extends JPanel {

    private final Sesion sesion;
    private final GatoServicio gatos;
    private final Runnable alGuardar;
    private final GatoAnimado gato;
    private final BurbujaDialogo burbuja = new BurbujaDialogo();
    private final JLabel nombre;
    private final JLabel raza;
    private final Chip animo;
    private final JLabel vidaTexto;
    private final BarraProgreso vida = new BarraProgreso(0, 12);
    private final Indicador comida;
    private final Indicador limpieza;
    private final Indicador carino;
    private final Indicador felicidad;
    private final Boton alimentar;
    private final JLabel croquetas;

    public PanelGatoLateral(Sesion sesion, GatoServicio gatos, Runnable alGuardar) {
        super(new BorderLayout());
        this.sesion = sesion;
        this.gatos = gatos;
        this.alGuardar = alGuardar;
        setOpaque(false);
        setBorder(new EmptyBorder(18, 0, 18, 18));
        setPreferredSize(new Dimension(304, 100));

        Mascota m = mascota();
        gato = new GatoAnimado(gatos.tipoDe(m), this::mascota);
        gato.setAlClic(() -> aplicar(gatos.acariciar(sesion.getUsuario())));
        gato.setToolTipText("Haz clic para acariciarlo");
        gato.setPreferredSize(new Dimension(240, 190));
        gato.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        gato.setAlignmentX(Component.LEFT_ALIGNMENT);

        nombre = Textos.etiqueta(m.getNombre(), 18f, Font.BOLD, Tema.TEXTO);
        raza = Textos.etiqueta(gatos.tipoDe(m).patron().getNombre(), 12f, Font.PLAIN, Tema.TEXTO_2);
        animo = new Chip("", Iconos.Tipo.CORAZON, Tema.ROSA, Tema.PANEL_2);

        JPanel cabecera = new JPanel(new BorderLayout(8, 0));
        cabecera.setOpaque(false);
        JPanel nombres = new JPanel();
        nombres.setOpaque(false);
        nombres.setLayout(new BoxLayout(nombres, BoxLayout.Y_AXIS));
        nombres.add(Textos.antetitulo("Tu compañero", Tema.MORADO_CLARO));
        nombres.add(nombre);
        nombres.add(raza);
        cabecera.add(nombres, BorderLayout.CENTER);
        JPanel chipCaja = new JPanel(new BorderLayout());
        chipCaja.setOpaque(false);
        chipCaja.add(animo, BorderLayout.NORTH);
        cabecera.add(chipCaja, BorderLayout.EAST);
        cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        burbuja.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Vida
        JPanel filaVida = new JPanel(new BorderLayout(6, 0));
        filaVida.setOpaque(false);
        JLabel tituloVida = Textos.etiqueta("Vida", 14f, Font.BOLD, Tema.TEXTO);
        tituloVida.setIcon(Iconos.de(Iconos.Tipo.CORAZON, 16, Tema.ROSA));
        tituloVida.setIconTextGap(6);
        vidaTexto = Textos.etiqueta("", 14f, Font.BOLD, Tema.TEXTO);
        filaVida.add(tituloVida, BorderLayout.WEST);
        filaVida.add(vidaTexto, BorderLayout.EAST);
        filaVida.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaVida.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        vida.setAlignmentX(Component.LEFT_ALIGNMENT);

        comida = new Indicador("Comida", Iconos.Tipo.PESCADO, Tema.AVISO, new Color(0xF59E0B));
        limpieza = new Indicador("Limpieza", Iconos.Tipo.BURBUJAS, Tema.CIAN, Tema.AZUL);
        carino = new Indicador("Cariño", Iconos.Tipo.CORAZON, Tema.ROSA, new Color(0xEC4899));
        felicidad = new Indicador("Felicidad", Iconos.Tipo.OVILLO, Tema.MORADO_CLARO, Tema.MORADO);
        JPanel indicadores = new JPanel(new GridLayout(2, 2, 12, 10));
        indicadores.setOpaque(false);
        indicadores.add(comida);
        indicadores.add(limpieza);
        indicadores.add(carino);
        indicadores.add(felicidad);
        indicadores.setAlignmentX(Component.LEFT_ALIGNMENT);
        indicadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        Boton acariciar = new Boton("Acariciar", Iconos.Tipo.HUELLA, Boton.Estilo.SECUNDARIO).compacto();
        Boton banar = new Boton("Bañar", Iconos.Tipo.BURBUJAS, Boton.Estilo.SECUNDARIO).compacto();
        alimentar = new Boton("Alimentar", Iconos.Tipo.PESCADO, Boton.Estilo.SECUNDARIO).compacto();
        Boton jugar = new Boton("Jugar", Iconos.Tipo.OVILLO, Boton.Estilo.SECUNDARIO).compacto();
        acariciar.addActionListener(e -> aplicar(gatos.acariciar(sesion.getUsuario())));
        banar.addActionListener(e -> aplicar(gatos.banar(sesion.getUsuario())));
        alimentar.addActionListener(e -> aplicar(gatos.alimentar(sesion.getUsuario())));
        jugar.addActionListener(e -> aplicar(gatos.jugar(sesion.getUsuario())));
        acariciar.setToolTipText("+ Cariño (también puedes hacer clic sobre el gato)");
        banar.setToolTipText("+ Limpieza");
        alimentar.setToolTipText("+ Comida (gasta 1 croqueta)");
        jugar.setToolTipText("+ Felicidad");
        JPanel acciones = new JPanel(new GridLayout(2, 2, 8, 8));
        acciones.setOpaque(false);
        acciones.add(acariciar);
        acciones.add(banar);
        acciones.add(alimentar);
        acciones.add(jugar);
        acciones.setAlignmentX(Component.LEFT_ALIGNMENT);
        acciones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        croquetas = Textos.etiqueta("", 12.5f, Font.PLAIN, Tema.TEXTO_2);
        croquetas.setIcon(Iconos.de(Iconos.Tipo.PESCADO, 15, Tema.AVISO));
        croquetas.setIconTextGap(6);

        JPanel contenido = new PanelScroll(null);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.add(cabecera);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(burbuja);
        contenido.add(gato);
        contenido.add(Box.createVerticalStrut(6));
        contenido.add(filaVida);
        contenido.add(Box.createVerticalStrut(6));
        contenido.add(vida);
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(indicadores);
        contenido.add(Box.createVerticalStrut(14));
        contenido.add(acciones);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(croquetas);

        Tarjeta tarjeta = new Tarjeta(new BorderLayout());
        tarjeta.degradado(Tema.PANEL, new Color(0x15122A));
        tarjeta.relleno(16, 16, 16, 12);
        JScrollPane sp = PanelScroll.envolver(contenido);
        tarjeta.add(sp, BorderLayout.CENTER);
        add(tarjeta, BorderLayout.CENTER);

        burbuja.setTexto(gatos.mensajeEstado(m));
        actualizar();
    }

    private Mascota mascota() {
        return sesion.getUsuario().getMascota();
    }

    private void aplicar(GatoServicio.Resultado r) {
        decir(r.mensaje());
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

    /** Refresca nombre, barras y textos con el estado actual del gato. */
    public void actualizar() {
        Mascota m = mascota();
        nombre.setText(m.getNombre());
        GatoServicio.Animo a = gatos.animo(m);
        animo.setText(gatos.nombreAnimo(a));
        animo.setIcon(Iconos.de(Iconos.Tipo.CORAZON, 14, colorAnimo(a)));
        double v = m.vida();
        vidaTexto.setText(String.format(Locale.ROOT, "%.0f %%", v));
        vida.setValor(v / 100.0);
        Color c = Tema.colorSalud(v);
        vida.colores(Tema.oscurecer(c, 0.15), c);
        comida.setValor(m.getComida());
        limpieza.setValor(m.getLimpieza());
        carino.setValor(m.getCarino());
        felicidad.setValor(m.getFelicidad());
        alimentar.setToolTipText("+ Comida (gasta 1 croqueta; tienes " + m.getCroquetas() + ")");
        croquetas.setText(m.getCroquetas() + " croquetas · gana más acertando");
    }

    public static Color colorAnimo(GatoServicio.Animo a) {
        return switch (a) {
            case RADIANTE -> Tema.EXITO;
            case FELIZ -> Tema.ROSA;
            case NORMAL -> Tema.MORADO_CLARO;
            case TRISTE -> Tema.AVISO;
            case MUY_TRISTE -> Tema.ERROR;
        };
    }

    public void decir(String mensaje) {
        burbuja.setTexto(mensaje);
    }

    public void reaccionar(GatoAnimado.Reaccion r) {
        gato.reaccionar(r);
    }

    public void setDormido(boolean dormido) {
        gato.setDormido(dormido);
    }

    /** Un indicador pequeño: ícono, nombre, valor y barra. */
    private static final class Indicador extends JPanel {
        private final BarraProgreso barra = new BarraProgreso(0, 7);
        private final JLabel valor;

        Indicador(String titulo, Iconos.Tipo icono, Color color, Color color2) {
            super(new BorderLayout(0, 5));
            setOpaque(false);
            JPanel fila = new JPanel(new BorderLayout(4, 0));
            fila.setOpaque(false);
            JLabel t = Textos.etiqueta(titulo, 12f, Font.PLAIN, Tema.TEXTO_2);
            t.setIcon(Iconos.de(icono, 14, color));
            t.setIconTextGap(5);
            valor = Textos.etiqueta("", 12f, Font.BOLD, Tema.TEXTO);
            fila.add(t, BorderLayout.CENTER);
            fila.add(valor, BorderLayout.EAST);
            add(fila, BorderLayout.NORTH);
            barra.colores(color2, color);
            add(barra, BorderLayout.CENTER);
        }

        void setValor(double v) {
            valor.setText(String.valueOf((int) Math.round(v)));
            barra.setValor(v / 100.0);
        }
    }
}
