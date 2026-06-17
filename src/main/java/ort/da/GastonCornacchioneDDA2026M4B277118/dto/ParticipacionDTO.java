package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;

public class ParticipacionDTO {

    private final int numero;
    private final String nombreCaballo;
    private final double totalApostado;
    private final int cantidadApuestas;
    private final Double factorDividendo;
    private final Double factorDividendoFinal;
    private final boolean dividendoValido;
    private final Integer posicionFinal;

    public ParticipacionDTO(Participacion participacion) {
        Dividendo dividendo = participacion.getDividendo();
        Dividendo dividendoFinal = participacion.getDividendoFinal();
        this.numero = participacion.getNumero();
        this.nombreCaballo = participacion.getCaballo().getNombre();
        this.totalApostado = participacion.calcularTotalApostado();
        this.cantidadApuestas = participacion.calcularCantidadApuestas();
        this.factorDividendo = dividendo != null && dividendo.getFactor() != null
                ? dividendo.getFactor().doubleValue()
                : null;
        this.factorDividendoFinal = dividendoFinal != null && dividendoFinal.getFactor() != null
                ? dividendoFinal.getFactor().doubleValue()
                : null;
        this.dividendoValido = dividendo != null && dividendo.esValido();
        this.posicionFinal = participacion.getPosicionFinal();
    }

    public int getNumero() {
        return numero;
    }

    public String getNombreCaballo() {
        return nombreCaballo;
    }

    public double getTotalApostado() {
        return totalApostado;
    }

    public int getCantidadApuestas() {
        return cantidadApuestas;
    }

    public Double getFactorDividendo() {
        return factorDividendo;
    }

    public Double getFactorDividendoFinal() {
        return factorDividendoFinal;
    }

    public boolean isDividendoValido() {
        return dividendoValido;
    }

    public Integer getPosicionFinal() {
        return posicionFinal;
    }
}
