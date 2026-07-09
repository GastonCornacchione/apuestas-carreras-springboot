package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.EventoSistema;

public class Jugador extends Usuario {

    private BigDecimal saldo;
    private final List<Apuesta> apuestas = new ArrayList<>();

    public Jugador(String id, String nombreUsuario, String nombreCompleto, BigDecimal saldoInicial) {
        super(id, nombreUsuario, nombreCompleto);
        this.saldo = saldoInicial;
    }

    public Jugador(String id, String nombreUsuario, String nombreCompleto,
            String contrasenia, BigDecimal saldoInicial) {
        super(id, nombreUsuario, nombreCompleto, contrasenia);
        this.saldo = saldoInicial;
    }

    public void agregarApuesta(Apuesta apuesta) {
        apuestas.add(apuesta);
    }

    public void debitar(double monto) {
        validarSaldoSuficiente(monto);
        saldo = saldo.subtract(BigDecimal.valueOf(monto));
        notificarSaldoActualizado();
    }

    public void acreditar(double monto) {
        saldo = saldo.add(BigDecimal.valueOf(monto));
        notificarSaldoActualizado();
    }

    public boolean tieneSaldoSuficiente(double monto) {
        return saldo.compareTo(BigDecimal.valueOf(monto)) >= 0;
    }

    @Override
    public Jugador comoJugador() {
        return this;
    }

    private void validarSaldoSuficiente(double monto) {
        if (!tieneSaldoSuficiente(monto)) {
            throw new NegocioException("Saldo insuficiente");
        }
    }

    public String getIdJugador() {
        return getId();
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public double getSaldoDisponible() {
        return saldo.doubleValue();
    }

    public List<Apuesta> getApuestas() {
        return List.copyOf(apuestas);
    }

    private void notificarSaldoActualizado() {
        notificar(new EventoSistema(EventoSistema.SALDO_ACTUALIZADO, this));
    }
}
