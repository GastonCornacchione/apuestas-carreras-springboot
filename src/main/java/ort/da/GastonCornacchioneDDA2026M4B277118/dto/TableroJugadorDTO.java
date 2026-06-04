package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.util.List;

public class TableroJugadorDTO {

    private final String nombreCompleto;
    private final double saldoActual;
    private final double totalApostado;
    private final double totalGanado;
    private final List<CarreraApostableDTO> carrerasDisponiblesParaApostar;
    private final List<ModalidadDTO> modalidadesDisponibles;
    private final List<ApuestaJugadorDTO> apuestasRealizadas;

    public TableroJugadorDTO(String nombreCompleto, double saldoActual, double totalApostado,
            double totalGanado, List<CarreraApostableDTO> carrerasDisponiblesParaApostar,
            List<ModalidadDTO> modalidadesDisponibles, List<ApuestaJugadorDTO> apuestasRealizadas) {
        this.nombreCompleto = nombreCompleto;
        this.saldoActual = saldoActual;
        this.totalApostado = totalApostado;
        this.totalGanado = totalGanado;
        this.carrerasDisponiblesParaApostar = List.copyOf(carrerasDisponiblesParaApostar);
        this.modalidadesDisponibles = List.copyOf(modalidadesDisponibles);
        this.apuestasRealizadas = List.copyOf(apuestasRealizadas);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public double getSaldoActual() {
        return saldoActual;
    }

    public double getTotalApostado() {
        return totalApostado;
    }

    public double getTotalGanado() {
        return totalGanado;
    }

    public List<CarreraApostableDTO> getCarrerasDisponiblesParaApostar() {
        return carrerasDisponiblesParaApostar;
    }

    public List<CarreraApostableDTO> getCarrerasApostables() {
        return carrerasDisponiblesParaApostar;
    }

    public List<ModalidadDTO> getModalidadesDisponibles() {
        return modalidadesDisponibles;
    }

    public List<ApuestaJugadorDTO> getApuestasRealizadas() {
        return apuestasRealizadas;
    }
}
