package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class ModalidadSimple extends ModalidadApuesta {

    public ModalidadSimple() {
        super("Simple");
    }

    @Override
    public int cantidadParticipacionesRequeridas() {
        return 1;
    }

    @Override
    public double calcularCosto(Apuesta apuesta) {
        return apuesta.getMonto();
    }

    @Override
    public double calcularPago(Apuesta apuesta) {
        return apuesta.getMonto() * apuesta.getParticipacion().obtenerFactorDividendoFinal();
    }

    @Override
    public double calcularPagoPotencial(Apuesta apuesta) {
        return apuesta.getMonto() * apuesta.getParticipacion().obtenerFactorDividendoActual();
    }
}
