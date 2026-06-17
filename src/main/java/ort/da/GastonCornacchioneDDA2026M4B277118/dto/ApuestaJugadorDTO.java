package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;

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

    public ApuestaJugadorDTO(Apuesta apuesta) {
        this(apuesta.getCarrera().getFechaHora().toLocalDate(), 0, apuesta);
    }

    public ApuestaJugadorDTO(LocalDate fecha, int numeroCarrera, Apuesta apuesta) {
        this.id = apuesta.getId();
        this.fecha = fecha;
        this.numeroCarrera = numeroCarrera;
        this.nombreCarrera = apuesta.getCarrera().getNombre();
        this.fechaHora = apuesta.getFechaHora();
        this.numeroParticipante = apuesta.getParticipacion().getNumero();
        this.nombreCaballo = apuesta.getParticipacion().getCaballo().getNombre();
        this.modalidad = apuesta.getModalidad().getNombre();
        this.monto = apuesta.getMonto();
        this.costo = apuesta.calcularCosto();
        this.montoCobrado = apuesta.getPago() != null ? apuesta.getPago().getImporte().doubleValue() : null;
        this.dividendoFinal = obtenerDividendoFinal(apuesta);
        this.estatus = apuesta.getCarrera().estaFinalizada() ? "Finalizada" : "Por correr";
        this.ganadora = apuesta.getCarrera().estaFinalizada() && apuesta.esGanadora();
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

    public Double getPago() {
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

    private Double obtenerDividendoFinal(Apuesta apuesta) {
        Dividendo dividendoFinal = apuesta.getParticipacion().getDividendoFinal();
        return dividendoFinal != null && dividendoFinal.getFactor() != null
                ? dividendoFinal.getFactor().doubleValue()
                : null;
    }
}
