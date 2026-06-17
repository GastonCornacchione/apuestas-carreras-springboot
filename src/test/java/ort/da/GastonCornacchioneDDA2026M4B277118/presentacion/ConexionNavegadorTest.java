package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

class ConexionNavegadorTest {

    @Test
    void reconexionSseMantieneUnaConexionActivaYNoSeAfectaPorCierreTardio() {
        ConexionNavegador conexion = new ConexionNavegador();
        SseEmitter anterior = conexion.conectar();
        SseEmitter actual = conexion.conectar();

        conexion.limpiarSiActual(anterior);

        assertTrue(conexion.estaConectada());

        conexion.limpiarSiActual(actual);

        assertFalse(conexion.estaConectada());
    }
}
