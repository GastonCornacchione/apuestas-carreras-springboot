package ort.da.GastonCornacchioneDDA2026M4B277118.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class Jornada {

    private final String id;
    private final String nombre;
    private final LocalDate fecha;
    private final List<Carrera> carreras = new ArrayList<>();

    public Jornada(String id, String nombre, LocalDate fecha) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
    }

    public void agregarCarrera(Carrera carrera) {
        carreras.add(carrera);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public List<Carrera> getCarreras() {
        return List.copyOf(carreras);
    }
}
