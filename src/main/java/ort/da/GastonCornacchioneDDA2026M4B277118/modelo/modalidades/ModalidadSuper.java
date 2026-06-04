package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class ModalidadSuper extends ModalidadApuesta {

    public ModalidadSuper() {
        super("Super");
    }

    @Override
    public int cantidadParticipacionesRequeridas() {
        return 4;
    }

    @Override
    public double calcularCosto(Apuesta apuesta) {
        return apuesta.getMonto() * 2;
    }

    @Override
    public double calcularPago(Apuesta apuesta) {
        double dividendoFinal = apuesta.getParticipacion().obtenerFactorDividendoFinal();
        return apuesta.getMonto() * dividendoFinal * multiplicador(dividendoFinal);
    }

    @Override
    public double calcularPagoPotencial(Apuesta apuesta) {
        double dividendoActual = apuesta.getParticipacion().obtenerFactorDividendoActual();
        return apuesta.getMonto() * dividendoActual * multiplicador(dividendoActual);
    }

    private double multiplicador(double dividendoFinal) {
        return dividendoFinal >= 2 ? 3 : 4;
    }
}
