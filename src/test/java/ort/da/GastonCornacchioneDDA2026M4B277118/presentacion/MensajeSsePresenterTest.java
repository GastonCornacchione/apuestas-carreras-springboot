package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Hipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Pago;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

class MensajeSsePresenterTest {

    @Test
    void presenterEnviaMensajeSseConDtoPlano() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        ConexionCaptura conexion = new ConexionCaptura();
        sesion.setConexionNavegador(conexion);
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin", "ok"));
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Carrera carrera = fachada.crearCarrera(jornada, "C1", "Carrera", LocalDateTime.now().plusHours(1));

        new PresenterTableroAdmin(fachada, new VistaPrueba(), sesion).cargarTablero();
        fachada.abrirCarrera(carrera);

        assertNotNull(conexion.ultimoMensaje);
        assertEquals(MensajeSSE.ACTUALIZAR_TABLERO_ADMIN, conexion.ultimoMensaje.getComando());
        assertInstanceOf(TableroAdministradorDTO.class, conexion.ultimoMensaje.getDatos());
        assertFalse(esEntidadDominio(conexion.ultimoMensaje.getDatos()));
    }

    private boolean esEntidadDominio(Object objeto) {
        return objeto instanceof Hipodromo
                || objeto instanceof Jornada
                || objeto instanceof Carrera
                || objeto instanceof Participacion
                || objeto instanceof Apuesta
                || objeto instanceof Jugador
                || objeto instanceof Administrador
                || objeto instanceof Usuario
                || objeto instanceof Pago
                || objeto instanceof Dividendo
                || objeto instanceof Caballo;
    }

    private static class ConexionCaptura extends ConexionNavegador {

        private MensajeSSE ultimoMensaje;

        @Override
        public void enviar(MensajeSSE mensaje) {
            ultimoMensaje = mensaje;
        }
    }

    private static class VistaPrueba implements Vista {

        @Override
        public void mostrar(Object datos) {
        }

        @Override
        public void mostrarError(String mensaje) {
        }
    }
}
