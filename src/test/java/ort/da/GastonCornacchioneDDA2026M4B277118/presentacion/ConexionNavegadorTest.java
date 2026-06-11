package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.UsuarioSesionDTO;

class ConexionNavegadorTest {

    @Test
    void puedeEnviarMensajeSseSinRomper() {
        ConexionNavegador conexion = new ConexionNavegador();
        conexion.conectar();

        assertTrue(conexion.estaConectada());
        assertDoesNotThrow(() -> conexion.enviar(new MensajeSSE(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR,
                new UsuarioSesionDTO("j1", "Usuario Jugador", "Jugador"))));

        conexion.cerrar();
        assertFalse(conexion.estaConectada());
    }
}
