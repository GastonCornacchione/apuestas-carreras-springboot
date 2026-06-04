package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import java.time.LocalDateTime;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class CarreraApostableDTO {

    private final String id;
    private final String nombre;
    private final LocalDateTime fechaHora;
    private final String estado;
    private final double totalApostado;
    private final List<ParticipacionDTO> participaciones;

    public CarreraApostableDTO(Carrera carrera) {
        this.id = carrera.getId();
        this.nombre = carrera.getNombre();
        this.fechaHora = carrera.getFechaHora();
        this.estado = carrera.getEstado().getNombre();
        this.totalApostado = carrera.calcularTotalApostado();
        this.participaciones = carrera.getParticipaciones().stream()
                .map(ParticipacionDTO::new)
                .toList();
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

    public double getTotalApostado() {
        return totalApostado;
    }

    public List<ParticipacionDTO> getParticipaciones() {
        return participaciones;
    }
}
