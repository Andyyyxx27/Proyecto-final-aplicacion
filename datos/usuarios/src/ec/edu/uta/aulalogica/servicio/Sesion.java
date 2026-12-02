package ec.edu.uta.aulalogica.servicio;

import ec.edu.uta.aulalogica.modelo.Usuario;
import ec.edu.uta.aulalogica.repositorio.UsuarioRepositorio;

import java.io.IOException;

/** La sesión abierta: el usuario conectado y cómo guardar sus datos. */
public class Sesion {

    private final Usuario usuario;
    private final UsuarioRepositorio repositorio;

    public Sesion(Usuario usuario, UsuarioRepositorio repositorio) {
        this.usuario = usuario;
        this.repositorio = repositorio;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    /** Guarda el progreso y el gato. Devuelve false si hubo un error de disco. */
    public boolean guardar() {
        try {
            repositorio.guardar(usuario);
            return true;
        } catch (IOException e) {
            System.err.println("No se pudo guardar el progreso: " + e.getMessage());
            return false;
        }
    }
}
