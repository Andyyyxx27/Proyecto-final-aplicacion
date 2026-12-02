package ec.edu.uta.aulalogica.vista;

import javax.swing.BorderFactory;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Paleta de colores, fuentes y utilidades de dibujo de toda la aplicación. */
public final class Tema {

    // Paleta: morado, azul y negro
    public static final Color FONDO = new Color(0x0A0A12);
    public static final Color FONDO_2 = new Color(0x0E0C1B);
    public static final Color PANEL = new Color(0x171329);
    public static final Color PANEL_2 = new Color(0x201A3A);
    public static final Color PANEL_3 = new Color(0x2A2350);
    public static final Color BORDE = new Color(0x2D2755);
    public static final Color MORADO = new Color(0x8B5CF6);
    public static final Color MORADO_CLARO = new Color(0xB9A4FF);
    public static final Color AZUL = new Color(0x4F7BFF);
    public static final Color TEXTO = new Color(0xECE9FF);
    public static final Color TEXTO_2 = new Color(0x9D98C4);
    public static final Color TEXTO_3 = new Color(0x6C668F);
    public static final Color EXITO = new Color(0x34D399);
    public static final Color EXITO_OSCURO = new Color(0x10B981);
    public static final Color ERROR = new Color(0xF87171);
    public static final Color AVISO = new Color(0xFBBF24);
    public static final Color ROSA = new Color(0xF472B6);
    public static final Color CIAN = new Color(0x38BDF8);
    public static final Color CODIGO = new Color(0x0D0B19);

    public static final String FAMILIA;
    public static final String FAMILIA_MONO;

    static {
        Set<String> disponibles = new HashSet<>();
        try {
            disponibles.addAll(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ROOT)));
        } catch (Exception ignorado) {
            // Sin acceso a las fuentes del sistema: se usan las lógicas de Java.
        }
        FAMILIA = primera(disponibles, Font.SANS_SERIF, "Segoe UI", "Inter", "Roboto", "Noto Sans", "DejaVu Sans");
        FAMILIA_MONO = primera(disponibles, Font.MONOSPACED, "Cascadia Mono", "Consolas", "JetBrains Mono",
                "DejaVu Sans Mono");
    }

    private static final Map<String, Font> CACHE = new HashMap<>();

    private Tema() {
    }

    private static String primera(Set<String> disponibles, String defecto, String... opciones) {
        for (String o : opciones) {
            if (disponibles.contains(o)) {
                return o;
            }
        }
        return defecto;
    }

    public static Font fuente(int estilo, float tamano) {
        return CACHE.computeIfAbsent(FAMILIA + "|" + estilo + "|" + tamano,
                k -> new Font(FAMILIA, estilo, 12).deriveFont(estilo, tamano));
    }

    public static Font mono(float tamano) {
        return CACHE.computeIfAbsent(FAMILIA_MONO + "|m|" + tamano,
                k -> new Font(FAMILIA_MONO, Font.PLAIN, 12).deriveFont(tamano));
    }

    public static GradientPaint degradado(float x1, float y1, float x2, float y2) {
        return new GradientPaint(x1, y1, MORADO, x2, y2, AZUL);
    }

    public static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    // ------------------------------------------------------------ colores

    public static Color alfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alfa)));
    }

    public static Color mezclar(Color a, Color b, double t) {
        double u = Math.max(0, Math.min(1, t));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * u),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * u),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * u),
                (int) Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * u));
    }

    public static Color aclarar(Color c, double t) {
        return mezclar(c, Color.WHITE, t);
    }

    public static Color oscurecer(Color c, double t) {
        return mezclar(c, Color.BLACK, t);
    }

    /** Luminancia aproximada entre 0 (negro) y 1 (blanco). */
    public static double luminancia(Color c) {
        return (0.2126 * c.getRed() + 0.7152 * c.getGreen() + 0.0722 * c.getBlue()) / 255.0;
    }

    /** Color de una barra según su valor: verde, ámbar o rojo. */
    public static Color colorSalud(double valor) {
        if (valor >= 60) {
            return EXITO;
        } else if (valor >= 30) {
            return AVISO;
        }
        return ERROR;
    }

    /** Ajustes globales de Swing para el tema oscuro. Llamar una vez al iniciar. */
    public static void aplicar() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignorado) {
            // Si falla, Swing sigue con su apariencia por defecto.
        }
        Font base = fuente(Font.PLAIN, 13f);
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Label.font", base);
        UIManager.put("Button.font", fuente(Font.BOLD, 14f));
        UIManager.put("Button.disabledText", TEXTO_3);
        UIManager.put("Button.select", PANEL_3);
        UIManager.put("ToolTip.background", PANEL_2);
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("ToolTip.font", base);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("Viewport.background", FONDO);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.background", FONDO);
        UIManager.put("TextField.font", fuente(Font.PLAIN, 14f));
        UIManager.put("PasswordField.font", fuente(Font.PLAIN, 14f));
        UIManager.put("TextArea.font", base);
        UIManager.put("EditorPane.font", base);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Separator.foreground", BORDE);
        ToolTipManager.sharedInstance().setInitialDelay(300);
    }
}
