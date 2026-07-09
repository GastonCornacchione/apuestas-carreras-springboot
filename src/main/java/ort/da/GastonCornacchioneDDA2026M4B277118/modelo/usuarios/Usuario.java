package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observable;

public abstract class Usuario extends Observable {

    private final String id;
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String contrasenia;

    protected Usuario(String id, String nombreUsuario, String nombreCompleto) {
        this(id, nombreUsuario, nombreCompleto, nombreUsuario);
    }

    protected Usuario(String id, String nombreUsuario, String nombreCompleto, String contrasenia) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.contrasenia = contrasenia;
    }

    public boolean tieneContrasenia(String contrasenia) {
        return this.contrasenia != null && contrasenia != null && !contrasenia.isEmpty()
                && this.contrasenia.equals(contrasenia);
    }

    public Administrador comoAdministrador() {
        throw new NegocioException("Acceso denegado");
    }

    public Jugador comoJugador() {
        throw new NegocioException("Acceso denegado");
    }

    public String getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }
}
