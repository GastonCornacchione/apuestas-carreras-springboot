package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class EstadoCarreraEstable extends EstadoCarrera {

    public EstadoCarreraEstable() {
        super("Estable");
    }

    @Override
    public EstadoCarrera cerrar(Carrera carrera) {
        carrera.fijarDividendosFinales();
        return new EstadoCarreraCerrada();
    }

    @Override
    public EstadoCarrera actualizarPorDividendos(Carrera carrera) {
        return carrera.tieneAlgunDividendoInvalido() ? new EstadoCarreraAbierta() : this;
    }

    @Override
    public boolean permiteApuestas() {
        return true;
    }
}
