package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras;

import java.math.BigDecimal;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;

public class Dividendo {

    private final ModalidadApuesta modalidad;
    private BigDecimal factor;
    private boolean valido;

    public Dividendo(ModalidadApuesta modalidad, BigDecimal factor) {
        this(modalidad, factor, false);
    }

    private Dividendo(ModalidadApuesta modalidad, BigDecimal factor, boolean valido) {
        this.modalidad = modalidad;
        this.factor = BigDecimal.ZERO.equals(factor) ? null : factor;
        this.valido = valido;
    }

    public void marcarValido() {
        valido = true;
    }

    public void marcarInvalido() {
        valido = false;
    }

    public void recalcular(double factor, boolean valido) {
        this.factor = BigDecimal.valueOf(factor);
        this.valido = valido;
    }

    public void limpiarFactor() {
        factor = null;
        valido = false;
    }

    public Dividendo copiar() {
        return new Dividendo(modalidad, factor, valido);
    }

    public ModalidadApuesta getModalidad() {
        return modalidad;
    }

    public BigDecimal getFactor() {
        return factor;
    }

    public boolean esValido() {
        return factor != null && valido;
    }
}
