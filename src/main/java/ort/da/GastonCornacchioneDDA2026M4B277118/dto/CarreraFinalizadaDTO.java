package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;

public class CarreraFinalizadaDTO {

    private final int numero;
    private final String id;
    private final String nombre;
    private final LocalDateTime fechaHora;
    private final LocalDateTime fechaHoraFinalizacion;
    private final String estado;
    private final Integer numeroGanador;
    private final String nombreCaballoGanador;
    private final double totalApostado;
    private final double totalPagado;
    private final double totalComisiones;
    private final double balance;

    public CarreraFinalizadaDTO(Carrera carrera) {
        this(0, carrera);
    }

    public CarreraFinalizadaDTO(int numero, Carrera carrera) {
        Participacion ganador = carrera.getGanador();
        this.numero = numero;
        this.id = carrera.getId();
        this.nombre = carrera.getNombre();
        this.fechaHora = carrera.getFechaHora();
        this.fechaHoraFinalizacion = carrera.getFechaHoraFinalizacion();
        this.estado = carrera.getEstado().getNombre();
        this.numeroGanador = ganador != null ? ganador.getNumero() : null;
        this.nombreCaballoGanador = ganador != null ? ganador.getCaballo().getNombre() : null;
        this.totalApostado = carrera.calcularTotalApostado();
        this.totalPagado = carrera.calcularTotalPagado();
        this.totalComisiones = carrera.calcularTotalComisiones();
        this.balance = carrera.calcularBalance();
    }

    public int getNumero() {
        return numero;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public LocalDateTime getFechaHoraFinalizacion() {
        return fechaHoraFinalizacion;
    }

    public String getEstado() {
        return estado;
    }

    public Integer getNumeroGanador() {
        return numeroGanador;
    }

    public String getNombreCaballoGanador() {
        return nombreCaballoGanador;
    }

    public String getGanador() {
        return nombreCaballoGanador;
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
}
