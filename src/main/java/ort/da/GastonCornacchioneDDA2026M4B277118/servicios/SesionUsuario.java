package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.util.Optional;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;

public class SesionUsuario {

    private Usuario usuarioActual;

    public void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public void cerrar() {
        usuarioActual = null;
    }

    public Optional<Usuario> getUsuarioActual() {
        return Optional.ofNullable(usuarioActual);
    }

    public Usuario requerirUsuarioActual() {
        return getUsuarioActual().orElseThrow(() -> new NegocioException("No hay un usuario con sesion iniciada."));
    }
}
