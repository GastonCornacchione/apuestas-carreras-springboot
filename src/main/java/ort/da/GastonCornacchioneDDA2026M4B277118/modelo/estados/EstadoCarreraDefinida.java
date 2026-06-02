package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

public class EstadoCarreraDefinida extends EstadoCarrera {

    public EstadoCarreraDefinida() {
        super("Definida");
    }

    @Override
    public EstadoCarrera abrir(Carrera carrera) {
        return new EstadoCarreraAbierta();
    }
}
