package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.time.LocalDate;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class JornadaServicio {

    public Jornada crearJornada(String id, String nombre, LocalDate fecha) {
        return new Jornada(id, nombre, fecha);
    }

    public void agregarCarrera(Jornada jornada, Carrera carrera) {
        jornada.agregarCarrera(carrera);
    }
}
