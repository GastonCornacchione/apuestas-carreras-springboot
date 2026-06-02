package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pago {

    private final String id;
    private final Apuesta apuesta;
    private final BigDecimal importe;
    private final LocalDateTime fechaHora;

    public Pago(String id, Apuesta apuesta, BigDecimal importe, LocalDateTime fechaHora) {
        this.id = id;
        this.apuesta = apuesta;
        this.importe = importe;
        this.fechaHora = fechaHora;
    }

    public String getId() {
        return id;
    }

    public Apuesta getApuesta() {
        return apuesta;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
