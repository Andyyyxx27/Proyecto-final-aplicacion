package ec.edu.uta.aulalogica.servicio;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Canal de avisos entre la lógica y la interfaz.
 * Los servicios publican lo que pasó (ej. "respuesta correcta") y las vistas
 * se suscriben para reaccionar (el gato salta, aparece una notificación, etc.).
 */
public class BusEventos {

    public enum Tipo {
        LECCION_LEIDA,
        RESPUESTA_CORRECTA,
        RESPUESTA_INCORRECTA,
        PRACTICA_COMPLETA,
        EXAMEN_APROBADO,
        EXAMEN_REPROBADO,
        UNIDAD_DESBLOQUEADA,
        LOGRO,
        PUNTOS,
        NIVEL
    }

    /** Un aviso: qué pasó, un mensaje para mostrar y un dato opcional. */
    public record Evento(Tipo tipo, String mensaje, Object dato) {
    }

    private final List<Consumer<Evento>> oyentes = new CopyOnWriteArrayList<>();

    /** Suscribe un oyente. Devuelve una acción para cancelar la suscripción. */
    public Runnable suscribir(Consumer<Evento> oyente) {
        oyentes.add(oyente);
        return () -> oyentes.remove(oyente);
    }

    public void publicar(Tipo tipo, String mensaje, Object dato) {
        Evento e = new Evento(tipo, mensaje, dato);
        for (Consumer<Evento> o : oyentes) {
            o.accept(e);
        }
    }
}
