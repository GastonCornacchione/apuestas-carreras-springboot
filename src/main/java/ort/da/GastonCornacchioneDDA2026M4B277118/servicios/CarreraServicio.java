package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;

public class CarreraServicio {

    public Carrera crearCarrera(String id, String nombre, LocalDateTime fechaHora) {
        return new Carrera(id, nombre, fechaHora);
    }

    public Caballo crearCaballo(String id, String nombre) {
        return new Caballo(id, nombre);
    }

    public Participacion agregarParticipacion(Carrera carrera, int numero, Caballo caballo) {
        Participacion participacion = new Participacion(numero, caballo);
        carrera.agregarParticipacion(participacion);
        return participacion;
    }

    public Dividendo agregarDividendo(Carrera carrera, ModalidadApuesta modalidad, BigDecimal factor) {
        Dividendo dividendo = new Dividendo(modalidad, factor);
        carrera.agregarDividendo(dividendo);
        return dividendo;
    }

    public Dividendo agregarDividendo(Carrera carrera, Participacion participacion,
            ModalidadApuesta modalidad, BigDecimal factor) {
        Dividendo dividendo = new Dividendo(modalidad, factor);
        carrera.agregarDividendo(participacion, dividendo);
        return dividendo;
    }

    public void abrir(Carrera carrera) {
        carrera.abrir();
    }

    public void cerrar(Carrera carrera) {
        carrera.cerrar();
    }

    public void finalizar(Carrera carrera, Participacion ganador) {
        carrera.finalizar(ganador);
    }

    public void marcarDividendoValido(Carrera carrera, Dividendo dividendo) {
        carrera.marcarDividendoValido(dividendo);
    }

    public void marcarDividendoInvalido(Carrera carrera, Dividendo dividendo) {
        carrera.marcarDividendoInvalido(dividendo);
    }
}
