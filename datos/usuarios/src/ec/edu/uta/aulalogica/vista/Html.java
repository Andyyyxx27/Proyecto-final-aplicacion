package ec.edu.uta.aulalogica.vista;

import ec.edu.uta.aulalogica.modelo.Bloque;
import ec.edu.uta.aulalogica.modelo.Leccion;

import java.awt.Color;
import java.util.Set;

/**
 * Convierte el texto de la materia en HTML para mostrarlo en Swing.
 * Marcas que entiende el texto:
 *   `codigo`      -> código en línea
 *   **negrita**   -> negrita
 *   - elemento    -> lista con viñetas
 * Además resalta la sintaxis de Java en los bloques de código.
 */
public final class Html {

    private static final Set<String> PALABRAS_CLAVE = Set.of(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
            "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
            "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
            "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
            "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
            "volatile", "while", "var", "record", "yield", "sealed", "permits", "true", "false", "null");

    private static final String C_CLAVE = "#C792EA";
    private static final String C_TIPO = "#82AAFF";
    private static final String C_TEXTO = "#C3E88D";
    private static final String C_NUMERO = "#F78C6C";
    private static final String C_COMENTARIO = "#7A74A3";
    private static final String C_METODO = "#FFCB6B";
    private static final String C_ANOTACION = "#F07178";
    private static final String C_NORMAL = "#E6E1FF";

    private Html() {
    }

    public static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static String escapar(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Aplica las marcas en línea (`código` y **negrita**) a un texto ya escapado. */
    public static String enLinea(String texto) {
        String s = escapar(texto);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            int tick = s.indexOf('`', i);
            if (tick < 0) {
                sb.append(negritas(s.substring(i)));
                break;
            }
            int cierre = s.indexOf('`', tick + 1);
            if (cierre < 0) {
                sb.append(negritas(s.substring(i)));
                break;
            }
            sb.append(negritas(s.substring(i, tick)));
            sb.append("<font face=\"").append(Tema.FAMILIA_MONO).append("\" color=\"#C4B5FD\">")
                    .append(s, tick + 1, cierre).append("</font>");
            i = cierre + 1;
        }
        return sb.toString();
    }

    private static String negritas(String s) {
        return s.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
    }

    /** Texto con párrafos (separados por línea en blanco) y viñetas ("- "). */
    public static String parrafos(String texto) {
        StringBuilder sb = new StringBuilder();
        boolean enLista = false;
        StringBuilder parrafo = new StringBuilder();
        for (String linea : texto.split("\n", -1)) {
            String l = linea.strip();
            if (l.startsWith("- ")) {
                if (parrafo.length() > 0) {
                    sb.append("<p>").append(enLinea(parrafo.toString())).append("</p>");
                    parrafo.setLength(0);
                }
                if (!enLista) {
                    sb.append("<ul>");
                    enLista = true;
                }
                sb.append("<li>").append(enLinea(l.substring(2))).append("</li>");
            } else if (l.isEmpty()) {
                if (enLista) {
                    sb.append("</ul>");
                    enLista = false;
                }
                if (parrafo.length() > 0) {
                    sb.append("<p>").append(enLinea(parrafo.toString())).append("</p>");
                    parrafo.setLength(0);
                }
            } else {
                if (enLista) {
                    sb.append("</ul>");
                    enLista = false;
                }
                if (parrafo.length() > 0) {
                    parrafo.append(' ');
                }
                parrafo.append(l);
            }
        }
        if (enLista) {
            sb.append("</ul>");
        }
        if (parrafo.length() > 0) {
            sb.append("<p>").append(enLinea(parrafo.toString())).append("</p>");
        }
        return sb.toString();
    }

    /** Hoja de estilos para los textos largos (lecciones). */
    public static String estilos(int tamano) {
        return "body { font-family: " + Tema.FAMILIA + "; font-size: " + tamano + "pt; color: "
                + hex(Tema.TEXTO) + "; margin: 0; }"
                + "p { margin-top: 0; margin-bottom: 10px; }"
                + "ul { margin-top: 0; margin-bottom: 10px; margin-left: 22px; }"
                + "li { margin-bottom: 5px; }"
                + "b { color: #FFFFFF; }"
                + "h2 { font-size: " + (tamano + 5) + "pt; color: #FFFFFF; margin-top: 4px; margin-bottom: 8px; }"
                + "pre { font-family: " + Tema.FAMILIA_MONO + "; font-size: " + (tamano - 1) + "pt; margin: 0; color: "
                + C_NORMAL + "; }";
    }

    /** Documento HTML completo con el estilo del tema. */
    public static String documento(String cuerpo, int tamano) {
        return "<html><head><style type=\"text/css\">" + estilos(tamano) + "</style></head><body>"
                + cuerpo + "</body></html>";
    }

    /** Bloque de código con fondo oscuro, números de línea y colores. */
    public static String bloqueCodigo(String codigo) {
        String[] lineas = codigo.split("\n", -1);
        StringBuilder numeros = new StringBuilder();
        for (int i = 1; i <= lineas.length; i++) {
            numeros.append(i).append(i < lineas.length ? "\n" : "");
        }
        return "<table width=\"100%\" cellspacing=\"0\" cellpadding=\"1\" bgcolor=\"" + hex(Tema.BORDE) + "\"><tr><td>"
                + "<table width=\"100%\" cellspacing=\"0\" cellpadding=\"12\" bgcolor=\"" + hex(Tema.CODIGO) + "\"><tr>"
                + "<td width=\"18\" valign=\"top\"><pre><font color=\"" + hex(Tema.TEXTO_3) + "\">" + numeros
                + "</font></pre></td>"
                + "<td valign=\"top\"><pre>" + resaltarJava(codigo, false) + "</pre></td>"
                + "</tr></table></td></tr></table><br>";
    }

    /** Nota destacada (consejo o advertencia). */
    public static String bloqueNota(String texto) {
        return "<table width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" bgcolor=\"" + hex(Tema.MORADO) + "\"><tr>"
                + "<td width=\"4\"></td><td>"
                + "<table width=\"100%\" cellspacing=\"0\" cellpadding=\"12\" bgcolor=\"#1E1840\"><tr><td>"
                + "<font color=\"" + hex(Tema.MORADO_CLARO) + "\"><b>Importante</b></font><br>"
                + parrafos(texto).replace("<p>", "").replace("</p>", "<br>")
                + "</td></tr></table></td></tr></table><br>";
    }

    /** HTML completo de una lección. */
    public static String leccion(Leccion leccion) {
        StringBuilder sb = new StringBuilder();
        for (Bloque b : leccion.bloques()) {
            switch (b.tipo()) {
                case TEXTO -> sb.append(parrafos(b.contenido()));
                case CODIGO -> sb.append(bloqueCodigo(b.contenido()));
                case NOTA -> sb.append(bloqueNota(b.contenido()));
            }
        }
        return documento(sb.toString(), 14);
    }

    /**
     * Resalta la sintaxis de Java. Si nbsp es true, cambia los espacios por &amp;nbsp;
     * (necesario en etiquetas JLabel, donde los espacios seguidos se juntan).
     */
    public static String resaltarJava(String codigo, boolean nbsp) {
        StringBuilder out = new StringBuilder();
        int n = codigo.length();
        int i = 0;
        while (i < n) {
            char c = codigo.charAt(i);
            if (c == '/' && i + 1 < n && codigo.charAt(i + 1) == '/') {
                int fin = codigo.indexOf('\n', i);
                fin = fin < 0 ? n : fin;
                color(out, C_COMENTARIO, codigo.substring(i, fin), nbsp);
                i = fin;
            } else if (c == '/' && i + 1 < n && codigo.charAt(i + 1) == '*') {
                int fin = codigo.indexOf("*/", i + 2);
                fin = fin < 0 ? n : fin + 2;
                color(out, C_COMENTARIO, codigo.substring(i, fin), nbsp);
                i = fin;
            } else if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < n && codigo.charAt(j) != c && codigo.charAt(j) != '\n') {
                    if (codigo.charAt(j) == '\\') {
                        j++;
                    }
                    j++;
                }
                j = Math.min(j + 1, n);
                color(out, C_TEXTO, codigo.substring(i, j), nbsp);
                i = j;
            } else if (Character.isDigit(c)) {
                int j = i;
                while (j < n && (Character.isLetterOrDigit(codigo.charAt(j)) || codigo.charAt(j) == '.'
                        || codigo.charAt(j) == '_')) {
                    j++;
                }
                color(out, C_NUMERO, codigo.substring(i, j), nbsp);
                i = j;
            } else if (c == '@' && i + 1 < n && Character.isJavaIdentifierStart(codigo.charAt(i + 1))) {
                int j = i + 1;
                while (j < n && Character.isJavaIdentifierPart(codigo.charAt(j))) {
                    j++;
                }
                color(out, C_ANOTACION, codigo.substring(i, j), nbsp);
                i = j;
            } else if (Character.isJavaIdentifierStart(c)) {
                int j = i;
                while (j < n && Character.isJavaIdentifierPart(codigo.charAt(j))) {
                    j++;
                }
                String palabra = codigo.substring(i, j);
                int k = j;
                while (k < n && codigo.charAt(k) == ' ') {
                    k++;
                }
                if (PALABRAS_CLAVE.contains(palabra)) {
                    color(out, C_CLAVE, palabra, nbsp);
                } else if (Character.isUpperCase(palabra.charAt(0))) {
                    color(out, C_TIPO, palabra, nbsp);
                } else if (k < n && codigo.charAt(k) == '(') {
                    color(out, C_METODO, palabra, nbsp);
                } else {
                    color(out, C_NORMAL, palabra, nbsp);
                }
                i = j;
            } else {
                int j = i;
                while (j < n) {
                    char d = codigo.charAt(j);
                    if (Character.isJavaIdentifierStart(d) || Character.isDigit(d) || d == '"' || d == '\''
                            || d == '@' || (d == '/' && j + 1 < n && (codigo.charAt(j + 1) == '/'
                            || codigo.charAt(j + 1) == '*'))) {
                        break;
                    }
                    j++;
                }
                if (j == i) {
                    j = i + 1;
                }
                color(out, C_NORMAL, codigo.substring(i, j), nbsp);
                i = j;
            }
        }
        return out.toString();
    }

    /**
     * Envuelve el texto en una etiqueta de color. Los saltos de línea se dejan FUERA de las
     * etiquetas: el lector HTML de Swing ignora un salto pegado a una etiqueta de cierre.
     */
    private static void color(StringBuilder out, String color, String texto, boolean nbsp) {
        String[] lineas = texto.split("\n", -1);
        for (int i = 0; i < lineas.length; i++) {
            if (i > 0) {
                out.append('\n');
            }
            if (lineas[i].isEmpty()) {
                continue;
            }
            String t = escapar(lineas[i]);
            if (nbsp) {
                t = t.replace(" ", "&nbsp;");
            }
            out.append("<font color=\"").append(color).append("\">").append(t).append("</font>");
        }
    }
}
