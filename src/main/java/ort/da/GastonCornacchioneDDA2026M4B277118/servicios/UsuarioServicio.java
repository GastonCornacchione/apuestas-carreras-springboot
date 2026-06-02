package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

public class UsuarioServicio {

    public Administrador crearAdministrador(String id, String nombreUsuario, String nombreCompleto) {
        return new Administrador(id, nombreUsuario, nombreCompleto);
    }

    public Jugador crearJugador(String id, String nombreUsuario, String nombreCompleto, BigDecimal saldoInicial) {
        return new Jugador(id, nombreUsuario, nombreCompleto, saldoInicial);
    }
}
