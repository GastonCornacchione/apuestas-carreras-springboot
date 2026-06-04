package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDate;
import java.util.List;

public class TableroAdministradorDTO {

    private final LocalDate fechaJornada;
    private final double totalApostado;
    private final double totalPagado;
    private final double totalComisiones;
    private final double balance;
    private final int cantidadCarreras;
    private final int cantidadCarrerasFinalizadas;
    private final int cantidadCarrerasFaltantes;
    private final List<CarreraFinalizadaDTO> carrerasFinalizadas;
    private final List<CarreraProximaDTO> carrerasProximas;

    public TableroAdministradorDTO(LocalDate fechaJornada, double totalApostado, double totalPagado,
            double totalComisiones, double balance, int cantidadCarreras, int cantidadCarrerasFinalizadas,
            int cantidadCarrerasFaltantes, List<CarreraFinalizadaDTO> carrerasFinalizadas,
            List<CarreraProximaDTO> carrerasProximas) {
        this.fechaJornada = fechaJornada;
        this.totalApostado = totalApostado;
        this.totalPagado = totalPagado;
        this.totalComisiones = totalComisiones;
        this.balance = balance;
        this.cantidadCarreras = cantidadCarreras;
        this.cantidadCarrerasFinalizadas = cantidadCarrerasFinalizadas;
        this.cantidadCarrerasFaltantes = cantidadCarrerasFaltantes;
        this.carrerasFinalizadas = List.copyOf(carrerasFinalizadas);
        this.carrerasProximas = List.copyOf(carrerasProximas);
    }

    public LocalDate getFechaJornada() {
        return fechaJornada;
    }

    public LocalDate getFecha() {
        return fechaJornada;
    }

    public double getTotalApostado() {
        return totalApostado;
    }

    public double getTotalPagado() {
        return totalPagado;
    }

    public double getTotalComisiones() {
        return totalComisiones;
    }

    public double getBalance() {
        return balance;
    }

    public int getCantidadCarreras() {
        return cantidadCarreras;
    }

    public int getCantidadCarrerasFinalizadas() {
        return cantidadCarrerasFinalizadas;
    }

    public int getCantidadCarrerasFaltantes() {
        return cantidadCarrerasFaltantes;
    }

    public List<CarreraFinalizadaDTO> getCarrerasFinalizadas() {
        return carrerasFinalizadas;
    }

    public List<CarreraProximaDTO> getCarrerasProximas() {
        return carrerasProximas;
    }
}
