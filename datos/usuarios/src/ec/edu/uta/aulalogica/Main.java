package ec.edu.uta.aulalogica;

import ec.edu.uta.aulalogica.controlador.AppControlador;
import ec.edu.uta.aulalogica.vista.Tema;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de AulaLógica.
 * En VS Code: abre este archivo y pulsa "Run" (o F5).
 * En la terminal (PowerShell), desde la carpeta del proyecto:
 *   javac -encoding UTF-8 -d out -sourcepath src src/ec/edu/uta/aulalogica/Main.java
 *   java -cp out ec.edu.uta.aulalogica.Main
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new AppControlador().iniciar();
        });
    }
}
