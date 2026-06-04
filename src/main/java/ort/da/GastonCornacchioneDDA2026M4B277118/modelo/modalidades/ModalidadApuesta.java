package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public abstract class ModalidadApuesta {

    private final String nombre;

    protected ModalidadApuesta(String nombre) {
        this.nombre = nombre;
    }

    public abstract int cantidadParticipacionesRequeridas();

    public abstract double calcularCosto(Apuesta apuesta);

    public abstract double calcularPago(Apuesta apuesta);

    public abstract double calcularPagoPotencial(Apuesta apuesta);

    public String getNombre() {
        return nombre;
    }
}
