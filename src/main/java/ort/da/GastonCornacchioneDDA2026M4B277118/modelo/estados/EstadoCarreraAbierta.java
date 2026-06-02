package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class EstadoCarreraAbierta extends EstadoCarrera {

    public EstadoCarreraAbierta() {
        super("Abierta");
    }

    @Override
    public EstadoCarrera actualizarPorDividendos(Carrera carrera) {
        return carrera.tieneTodosLosDividendosValidos() ? new EstadoCarreraEstable() : this;
    }

    @Override
    public boolean permiteApuestas() {
        return true;
    }
}
