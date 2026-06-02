package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observable;

public abstract class Usuario extends Observable {

    private final String id;
    private final String nombreUsuario;
    private final String nombreCompleto;

    protected Usuario(String id, String nombreUsuario, String nombreCompleto) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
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
