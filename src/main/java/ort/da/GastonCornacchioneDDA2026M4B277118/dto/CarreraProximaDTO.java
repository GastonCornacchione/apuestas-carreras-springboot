package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDateTime;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class CarreraProximaDTO {

    private final int numero;
    private final String id;
    private final String nombre;
    private final LocalDateTime fechaHora;
    private final String estado;
    private final int cantidadCaballos;
    private final double totalApostado;
    private final int cantidadApuestas;
    private final List<ParticipacionDTO> participaciones;

    public CarreraProximaDTO(Carrera carrera) {
        this(0, carrera);
    }

    public CarreraProximaDTO(int numero, Carrera carrera) {
        this.numero = numero;
        this.id = carrera.getId();
        this.nombre = carrera.getNombre();
        this.fechaHora = carrera.getFechaHora();
        this.estado = carrera.getEstado().getNombre();
        this.cantidadCaballos = carrera.getParticipaciones().size();
        this.totalApostado = carrera.calcularTotalApostado();
        this.cantidadApuestas = carrera.getApuestas().size();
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

    public int getCantidadCaballos() {
        return cantidadCaballos;
    }

    public double getTotalApostado() {
        return totalApostado;
    }

    public int getCantidadApuestas() {
        return cantidadApuestas;
    }

    public List<ParticipacionDTO> getParticipaciones() {
        return participaciones;
    }
}
