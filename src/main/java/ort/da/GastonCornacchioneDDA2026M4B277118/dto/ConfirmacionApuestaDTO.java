package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class ConfirmacionApuestaDTO {

    private final Apuesta apuestaEnCurso;
    private final String nombreCarrera;
    private final int numeroParticipante;
    private final String nombreCaballo;
    private final String nombreModalidad;
    private final double monto;
    private final double costo;
    private final double posiblePago;

    public ConfirmacionApuestaDTO(Apuesta apuestaEnCurso) {
        this.apuestaEnCurso = apuestaEnCurso;
        this.nombreCarrera = apuestaEnCurso.getCarrera().getNombre();
        this.numeroParticipante = apuestaEnCurso.getParticipacion().getNumero();
        this.nombreCaballo = apuestaEnCurso.getParticipacion().getCaballo().getNombre();
        this.nombreModalidad = apuestaEnCurso.getModalidad().getNombre();
        this.monto = apuestaEnCurso.getMonto();
        this.costo = apuestaEnCurso.calcularCosto();
        this.posiblePago = apuestaEnCurso.calcularPagoPotencial();
    }

    public Apuesta getApuestaEnCurso() {
        return apuestaEnCurso;
    }

    public Apuesta getApuesta() {
        return apuestaEnCurso;
    }

    public String getNombreCarrera() {
        return nombreCarrera;
    }

    public int getNumeroParticipante() {
        return numeroParticipante;
    }

    public String getNombreCaballo() {
        return nombreCaballo;
    }

    public String getNombreModalidad() {
        return nombreModalidad;
    }

    public double getMonto() {
        return monto;
    }

    public double getCosto() {
        return costo;
    }

    public double getPosiblePago() {
        return posiblePago;
    }
}
