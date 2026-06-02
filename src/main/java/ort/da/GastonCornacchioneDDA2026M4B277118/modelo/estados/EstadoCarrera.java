package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;

public abstract class EstadoCarrera {

    private final String nombre;

    protected EstadoCarrera(String nombre) {
        this.nombre = nombre;
    }

    public EstadoCarrera abrir(Carrera carrera) {
        throw new NegocioException("No se puede abrir esta carrera.");
    }

    public EstadoCarrera cerrar(Carrera carrera) {
        throw new NegocioException("No es posible cerrar esta carrera");
    }

    public EstadoCarrera finalizar(Carrera carrera, Participacion ganador) {
        throw new NegocioException("No se puede finalizar esta carrera");
    }

    public EstadoCarrera actualizarPorDividendos(Carrera carrera) {
        return this;
    }

    public boolean permiteApuestas() {
        return false;
    }

    public boolean admiteApuestas() {
        return permiteApuestas();
    }

    public boolean estaFinalizada() {
        return false;
    }

    public String getNombre() {
        return nombre;
    }
}
