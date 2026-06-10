package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class ModalidadTriple extends ModalidadApuesta {

    public ModalidadTriple() {
        super("Triple");
    }

    @Override
    public int cantidadParticipacionesRequeridas() {
        return 1;
    }

    @Override
    public double calcularCosto(Apuesta apuesta) {
        return apuesta.getMonto() * 1.5;
    }

    @Override
    public double calcularPago(Apuesta apuesta) {
        return apuesta.getMonto() * dividendoFinal(apuesta) * multiplicador(apuesta);
    }

    @Override
    public double calcularPagoPotencial(Apuesta apuesta) {
        return apuesta.getMonto() * dividendoActual(apuesta) * multiplicador(apuesta);
    }

    private double multiplicador(Apuesta apuesta) {
        return apuesta.getParticipacion().calcularTotalApostado() < 100000 ? 2 : 3;
    }

    private double dividendoFinal(Apuesta apuesta) {
        return apuesta.getParticipacion().obtenerFactorDividendoFinal();
    }

    private double dividendoActual(Apuesta apuesta) {
        return apuesta.getParticipacion().obtenerFactorDividendoActual();
    }
}
