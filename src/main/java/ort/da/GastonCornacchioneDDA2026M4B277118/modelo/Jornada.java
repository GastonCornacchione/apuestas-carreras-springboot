package ort.da.GastonCornacchioneDDA2026M4B277118.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.EventoSistema;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observable;

public class Jornada extends Observable {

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
        carrera.agregarObservador(evento -> notificarJornadaActualizada());
        notificarJornadaActualizada();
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

    private void notificarJornadaActualizada() {
        notificar(new EventoSistema(EventoSistema.JORNADA_ACTUALIZADA, this));
    }
}
