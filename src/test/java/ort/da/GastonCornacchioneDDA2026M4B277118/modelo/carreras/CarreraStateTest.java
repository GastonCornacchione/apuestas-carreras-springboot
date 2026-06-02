package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarreraAbierta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarreraCerrada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarreraEstable;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarreraFinalizada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

class CarreraStateTest {

    @Test
    void definidaPuedeAbrirse() {
        Carrera carrera = crearCarrera();

        assertFalse(carrera.permiteApuestas());

        carrera.abrir();

        assertInstanceOf(EstadoCarreraAbierta.class, carrera.getEstado());
        assertTrue(carrera.permiteApuestas());
        assertFalse(carrera.estaFinalizada());
    }

    @Test
    void abiertaPasaAEstableCuandoTodosLosDividendosSonValidos() {
        Carrera carrera = carreraEstable();

        assertInstanceOf(EstadoCarreraEstable.class, carrera.getEstado());
        assertTrue(carrera.permiteApuestas());
    }

    @Test
    void estableVuelveAAbiertaCuandoUnDividendoQuedaInvalido() {
        Carrera carrera = carreraEstable();
        Dividendo dividendo = carrera.getDividendos().getFirst();

        carrera.marcarDividendoInvalido(dividendo);

        assertInstanceOf(EstadoCarreraAbierta.class, carrera.getEstado());
        assertTrue(carrera.permiteApuestas());
    }

    @Test
    void soloEstablePuedeCerrarYFijaDividendosFinales() {
        Carrera carrera = carreraEstable();

        carrera.cerrar();

        assertInstanceOf(EstadoCarreraCerrada.class, carrera.getEstado());
        assertFalse(carrera.permiteApuestas());
        assertEquals(2, carrera.getDividendosFinales().size());
        assertTrue(carrera.getDividendosFinales().getFirst().esValido());
    }

    @Test
    void abiertaNoPuedeCerrarse() {
        Carrera carrera = crearCarrera();
        carrera.abrir();

        NegocioException exception = assertThrows(NegocioException.class, carrera::cerrar);

        assertEquals("No es posible cerrar esta carrera", exception.getMessage());
    }

    @Test
    void cerradaPuedeFinalizarseAsignandoGanadorYFecha() {
        Carrera carrera = carreraEstable();
        Participacion ganador = carrera.getParticipaciones().getFirst();

        carrera.cerrar();
        carrera.finalizar(ganador);

        assertInstanceOf(EstadoCarreraFinalizada.class, carrera.getEstado());
        assertTrue(carrera.estaFinalizada());
        assertSame(ganador, carrera.getGanador());
        assertNotNull(carrera.getFechaHoraFinalizacion());
    }

    @Test
    void cerradaNoPuedeFinalizarSinGanador() {
        Carrera carrera = carreraEstable();
        carrera.cerrar();

        NegocioException exception = assertThrows(NegocioException.class, () -> carrera.finalizar(null));

        assertEquals("Debe indicar el caballo ganador de la carrera", exception.getMessage());
    }

    @Test
    void finalizadaNoPuedeAbrirseCerrarseNiFinalizarseNuevamente() {
        Carrera carrera = carreraEstable();
        carrera.cerrar();
        carrera.finalizar(carrera.getParticipaciones().getFirst());

        NegocioException abrir = assertThrows(NegocioException.class, carrera::abrir);
        NegocioException cerrar = assertThrows(NegocioException.class, carrera::cerrar);
        NegocioException finalizar = assertThrows(NegocioException.class, () -> carrera.finalizar(crearParticipacion()));

        assertEquals("No se puede abrir esta carrera.", abrir.getMessage());
        assertEquals("No es posible cerrar esta carrera", cerrar.getMessage());
        assertEquals("No se puede finalizar esta carrera", finalizar.getMessage());
    }

    private Carrera carreraEstable() {
        Carrera carrera = crearCarrera();
        Participacion primera = crearParticipacion(1);
        Participacion segunda = crearParticipacion(2);

        carrera.agregarParticipacion(primera);
        carrera.agregarParticipacion(segunda);
        carrera.agregarDividendo(primera, crearDividendo());
        carrera.agregarDividendo(segunda, crearDividendo());
        carrera.abrir();
        carrera.registrarApuesta(crearApuesta("A1", carrera, primera, 100));
        carrera.registrarApuesta(crearApuesta("A2", carrera, segunda, 100));
        return carrera;
    }

    private Carrera crearCarrera() {
        return new Carrera("C1", "Primera carrera", LocalDateTime.now().plusHours(1));
    }

    private Dividendo crearDividendo() {
        return new Dividendo(new ModalidadSimple(), BigDecimal.ZERO);
    }

    private Apuesta crearApuesta(String id, Carrera carrera, Participacion participacion, double monto) {
        Jugador jugador = new Jugador(id + "-J", "jugador" + id, "Jugador " + id, BigDecimal.valueOf(1000));
        return new Apuesta(id, jugador, carrera, participacion, new ModalidadSimple(),
                BigDecimal.valueOf(monto), LocalDateTime.now());
    }

    private Participacion crearParticipacion() {
        return crearParticipacion(1);
    }

    private Participacion crearParticipacion(int numero) {
        return new Participacion(numero, new Caballo("CAB" + numero, "Caballo " + numero));
    }
}
