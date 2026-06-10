package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDateTime;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class GestionCarreraDTO {

    private final int numero;
    private final String id;
    private final String nombre;
    private final LocalDateTime fechaHora;
    private final String estado;
    private final boolean admiteApuestas;
    private final boolean finalizada;
    private final double totalApostado;
    private final double totalPagado;
    private final double totalComisiones;
    private final double balance;
    private final List<ParticipacionDTO> participaciones;

    public GestionCarreraDTO(Carrera carrera) {
        this(0, carrera);
    }

    public GestionCarreraDTO(int numero, Carrera carrera) {
        this.numero = numero;
        this.id = carrera.getId();
        this.nombre = carrera.getNombre();
        this.fechaHora = carrera.getFechaHora();
        this.estado = carrera.getEstado().getNombre();
        this.admiteApuestas = carrera.admiteApuestas();
        this.finalizada = carrera.estaFinalizada();
        this.totalApostado = carrera.calcularTotalApostado();
        this.totalPagado = carrera.calcularTotalPagado();
        this.totalComisiones = carrera.calcularTotalComisiones();
        this.balance = carrera.calcularBalance();
        this.participaciones = carrera.getParticipaciones().stream()
                .map(ParticipacionDTO::new)
                .toList();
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

    public String getEstado() {
        return estado;
    }

    public boolean isAdmiteApuestas() {
        return admiteApuestas;
    }

    public boolean isFinalizada() {
        return finalizada;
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

    public List<ParticipacionDTO> getParticipaciones() {
        return participaciones;
    }
}
