package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class ApuestaJugadorDTO {

    private final String id;
    private final String nombreCarrera;
    private final LocalDateTime fechaHora;
    private final int numeroParticipante;
    private final String nombreCaballo;
    private final String modalidad;
    private final double monto;
    private final double costo;
    private final Double pago;
    private final boolean ganadora;

    public ApuestaJugadorDTO(Apuesta apuesta) {
        this.id = apuesta.getId();
        this.nombreCarrera = apuesta.getCarrera().getNombre();
        this.fechaHora = apuesta.getFechaHora();
        this.numeroParticipante = apuesta.getParticipacion().getNumero();
        this.nombreCaballo = apuesta.getParticipacion().getCaballo().getNombre();
        this.modalidad = apuesta.getModalidad().getNombre();
        this.monto = apuesta.getMonto();
        this.costo = apuesta.calcularCosto();
        this.pago = apuesta.getPago() != null ? apuesta.getPago().getImporte().doubleValue() : null;
        this.ganadora = apuesta.getCarrera().estaFinalizada() && apuesta.esGanadora();
    }

    public String getId() {
        return id;
    }

    public String getNombreCarrera() {
        return nombreCarrera;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public int getNumeroParticipante() {
        return numeroParticipante;
    }

    public String getNombreCaballo() {
        return nombreCaballo;
    }

    public String getModalidad() {
        return modalidad;
    }

    public double getMonto() {
        return monto;
    }

    public double getCosto() {
        return costo;
    }

    public Double getPago() {
        return pago;
    }

    public boolean isGanadora() {
        return ganadora;
    }
}
