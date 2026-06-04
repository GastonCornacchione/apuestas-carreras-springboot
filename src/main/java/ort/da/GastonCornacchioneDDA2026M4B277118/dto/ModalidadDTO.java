package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;

public class ModalidadDTO {

    private final String nombre;
    private final int cantidadParticipacionesRequeridas;

    public ModalidadDTO(ModalidadApuesta modalidad) {
        this.nombre = modalidad.getNombre();
        this.cantidadParticipacionesRequeridas = modalidad.cantidadParticipacionesRequeridas();
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidadParticipacionesRequeridas() {
        return cantidadParticipacionesRequeridas;
    }
}
