package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class ApuestaJugadorDTO {

    private final String id;
    private final LocalDate fecha;
    private final int numeroCarrera;
    private final String nombreCarrera;
    private final LocalDateTime fechaHora;
    private final int numeroParticipante;
    private final String nombreCaballo;
    private final String modalidad;
    private final double monto;
    private final double costo;
    private final Double montoCobrado;
    private final Double dividendoFinal;
    private final String estatus;
    private final boolean ganadora;

    public ApuestaJugadorDTO(LocalDate fecha, int numeroCarrera, Apuesta apuesta, String estatus) {
        this.id = apuesta.getId();
        this.fecha = fecha;
        this.numeroCarrera = numeroCarrera;
        this.nombreCarrera = apuesta.getNombreCarrera();
        this.fechaHora = apuesta.getFechaHora();
        this.numeroParticipante = apuesta.getNumeroParticipante();
        this.nombreCaballo = apuesta.getNombreCaballo();
        this.modalidad = apuesta.getNombreModalidad();
        this.monto = apuesta.getMonto();
        this.costo = apuesta.calcularCosto();
        this.montoCobrado = apuesta.getMontoCobrado();
        this.dividendoFinal = apuesta.getFactorDividendoFinal();
        this.estatus = estatus;
        this.ganadora = apuesta.estaFinalizada() && apuesta.esGanadora();
    }

    public String getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getNumeroCarrera() {
        return numeroCarrera;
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

    public Double getMontoCobrado() {
        return montoCobrado;
    }

    public Double getDividendoFinal() {
        return dividendoFinal;
    }

    public String getEstatus() {
        return estatus;
    }

    public boolean isGanadora() {
        return ganadora;
    }
}
