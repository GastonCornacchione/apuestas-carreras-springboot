package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras;

import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;

public class Participacion {

    private final int numero;
    private final Caballo caballo;
    private final List<Apuesta> apuestas = new ArrayList<>();
    private Dividendo dividendo;
    private Dividendo dividendoFinal;
    private Integer posicionFinal;

    public Participacion(int numero, Caballo caballo) {
        this.numero = numero;
        this.caballo = caballo;
    }

    public void asignarDividendo(Dividendo dividendo) {
        this.dividendo = dividendo;
    }

    public void fijarDividendoFinal() {
        dividendoFinal = requerirDividendo().copiar();
    }

    public void recalcularDividendo(double totalApostadoCarrera, double comision) {
        double totalApostado = calcularTotalApostado();
        if (totalApostado <= 0) {
            requerirDividendo().limpiarFactor();
            return;
        }
        double factor = calcularFactor(totalApostadoCarrera, totalApostado, comision);
        requerirDividendo().recalcular(factor, esDividendoValido(factor));
    }

    public void registrarApuesta(Apuesta apuesta) {
        apuestas.add(apuesta);
    }

    public void registrarPosicionFinal(Integer posicionFinal) {
        this.posicionFinal = posicionFinal;
    }

    public double calcularTotalApostado() {
        return apuestas.stream().mapToDouble(Apuesta::getMonto).sum();
    }

    public int calcularCantidadApuestas() {
        return apuestas.size();
    }

    public double obtenerFactorDividendoFinal() {
        return requerirFactor(requerirDividendoFinal());
    }

    public double obtenerFactorDividendoActual() {
        return requerirFactor(requerirDividendo());
    }

    public Double obtenerFactorDividendoActualSiExiste() {
        Dividendo dividendoActual = dividendo;
        return dividendoActual != null && dividendoActual.getFactor() != null
                ? dividendoActual.getFactor().doubleValue()
                : null;
    }

    public Double obtenerFactorDividendoFinalSiExiste() {
        Dividendo dividendoFinalActual = dividendoFinal;
        return dividendoFinalActual != null && dividendoFinalActual.getFactor() != null
                ? dividendoFinalActual.getFactor().doubleValue()
                : null;
    }

    public void validarDividendoDefinido() {
        requerirDividendo();
    }

    private Dividendo requerirDividendo() {
        if (dividendo == null) {
            throw new NegocioException("No hay dividendo definido para la participacion.");
        }
        return dividendo;
    }

    private double calcularFactor(double totalApostadoCarrera, double totalApostado, double comision) {
        return (totalApostadoCarrera - comision) / totalApostado;
    }

    private boolean esDividendoValido(double factor) {
        return calcularCantidadApuestas() > 0 && factor > 1;
    }

    private Dividendo requerirDividendoFinal() {
        if (dividendoFinal == null) {
            throw new NegocioException("No hay dividendo final fijado para la participacion.");
        }
        return dividendoFinal;
    }

    private double requerirFactor(Dividendo dividendo) {
        if (dividendo.getFactor() == null) {
            throw new NegocioException("No hay dividendo definido para la participacion.");
        }
        return dividendo.getFactor().doubleValue();
    }

    public int getNumero() {
        return numero;
    }

    public Caballo getCaballo() {
        return caballo;
    }

    public Dividendo getDividendo() {
        return dividendo;
    }

    public Dividendo getDividendoFinal() {
        return dividendoFinal;
    }

    public List<Apuesta> getApuestas() {
        return List.copyOf(apuestas);
    }

    public Integer getPosicionFinal() {
        return posicionFinal;
    }
}
