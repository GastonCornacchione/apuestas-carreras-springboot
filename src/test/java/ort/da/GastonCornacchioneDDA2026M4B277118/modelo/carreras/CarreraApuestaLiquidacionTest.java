package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarreraEstable;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

class CarreraApuestaLiquidacionTest {

    private static final double DELTA = 0.001;

    @Test
    void noPermiteApuestaConMontoMenorA1() {
        Escenario escenario = crearCarreraAbierta();
        Apuesta apuesta = crearApuesta("A1", escenario.carrera(), escenario.primera(),
                crearJugador("J1", 1000), 0.5);

        NegocioException exception = assertThrows(NegocioException.class,
                () -> escenario.carrera().registrarApuesta(apuesta));

        assertEquals("Monto inválido", exception.getMessage());
    }

    @Test
    void noPermiteApuestaSinSaldoSuficiente() {
        Escenario escenario = crearCarreraAbierta();
        Apuesta apuesta = crearApuesta("A1", escenario.carrera(), escenario.primera(),
                crearJugador("J1", 10), 100);

        NegocioException exception = assertThrows(NegocioException.class,
                () -> escenario.carrera().registrarApuesta(apuesta));

        assertEquals("Saldo insuficiente", exception.getMessage());
    }

    @Test
    void noPermiteApuestaEnCarreraDefinida() {
        Escenario escenario = crearCarreraDefinida();
        Apuesta apuesta = crearApuesta("A1", escenario.carrera(), escenario.primera(),
                crearJugador("J1", 1000), 100);

        NegocioException exception = assertThrows(NegocioException.class,
                () -> escenario.carrera().registrarApuesta(apuesta));

        assertEquals("Esta carrera ya no recibe apuestas", exception.getMessage());
    }

    @Test
    void registrarApuestaDescuentaSaldoYRegistraRelaciones() {
        Escenario escenario = crearCarreraAbierta();
        Jugador jugador = crearJugador("J1", 1000);
        Apuesta apuesta = crearApuesta("A1", escenario.carrera(), escenario.primera(), jugador, 100);

        escenario.carrera().registrarApuesta(apuesta);

        assertEquals(900, jugador.getSaldoDisponible(), DELTA);
        assertEquals(1, escenario.carrera().getApuestas().size());
        assertEquals(1, escenario.primera().calcularCantidadApuestas());
        assertEquals(1, jugador.getApuestas().size());
    }

    @Test
    void registrarApuestaRecalculaDividendos() {
        Escenario escenario = crearCarreraAbierta();

        escenario.carrera().registrarApuesta(crearApuesta("A1", escenario.carrera(),
                escenario.primera(), crearJugador("J1", 1000), 100));

        assertEquals(1, escenario.primera().getDividendo().getFactor().doubleValue(), DELTA);
        assertFalse(escenario.primera().getDividendo().esValido());
        assertEquals(0, escenario.segunda().getDividendo().getFactor().doubleValue(), DELTA);
    }

    @Test
    void carreraAbiertaPasaAEstableCuandoTodosLosDividendosSonValidos() {
        CarreraConApuestas escenario = crearCarreraConApuestas();

        assertInstanceOf(EstadoCarreraEstable.class, escenario.carrera().getEstado());
        assertTrue(escenario.primera().getDividendo().esValido());
        assertTrue(escenario.segunda().getDividendo().esValido());
    }

    @Test
    void cerrarCarreraFijaDividendosFinales() {
        CarreraConApuestas escenario = crearCarreraConApuestas();

        escenario.carrera().cerrar();

        assertEquals(2, escenario.carrera().getDividendosFinales().size());
        assertEquals(2, escenario.primera().getDividendoFinal().getFactor().doubleValue(), DELTA);
        assertEquals(2, escenario.segunda().getDividendoFinal().getFactor().doubleValue(), DELTA);
    }

    @Test
    void finalizarCarreraPagaSoloApuestasGanadoras() {
        CarreraConApuestas escenario = crearCarreraConApuestas();

        escenario.carrera().cerrar();
        escenario.carrera().finalizar(escenario.primera());

        assertNotNull(escenario.apuestaGanadora().getPago());
        assertNull(escenario.apuestaPerdedora().getPago());
        assertEquals(1, escenario.carrera().getPagos().size());
    }

    @Test
    void apuestaPerdedoraQuedaSinPago() {
        CarreraConApuestas escenario = crearCarreraConApuestas();

        escenario.carrera().cerrar();
        escenario.carrera().finalizar(escenario.primera());

        assertNull(escenario.apuestaPerdedora().getPago());
    }

    @Test
    void saldoDelJugadorGanadorAumentaAlFinalizar() {
        CarreraConApuestas escenario = crearCarreraConApuestas();

        escenario.carrera().cerrar();
        escenario.carrera().finalizar(escenario.primera());

        assertEquals(1100, escenario.jugadorGanador().getSaldoDisponible(), DELTA);
    }

    @Test
    void noFinalizaCarreraSinGanador() {
        CarreraConApuestas escenario = crearCarreraConApuestas();
        escenario.carrera().cerrar();

        NegocioException exception = assertThrows(NegocioException.class,
                () -> escenario.carrera().finalizar(null));

        assertEquals("Debe indicar el caballo ganador de la carrera", exception.getMessage());
    }

    private CarreraConApuestas crearCarreraConApuestas() {
        Escenario escenario = crearCarreraAbierta();
        Jugador jugadorGanador = crearJugador("J1", 1000);
        Jugador jugadorPerdedor = crearJugador("J2", 1000);
        Apuesta apuestaGanadora = crearApuesta("A1", escenario.carrera(), escenario.primera(), jugadorGanador, 100);
        Apuesta apuestaPerdedora = crearApuesta("A2", escenario.carrera(), escenario.segunda(), jugadorPerdedor, 100);

        escenario.carrera().registrarApuesta(apuestaGanadora);
        escenario.carrera().registrarApuesta(apuestaPerdedora);

        return new CarreraConApuestas(escenario.carrera(), escenario.primera(), escenario.segunda(),
                apuestaGanadora, apuestaPerdedora, jugadorGanador, jugadorPerdedor);
    }

    private Escenario crearCarreraAbierta() {
        Escenario escenario = crearCarreraDefinida();
        escenario.carrera().abrir();
        return escenario;
    }

    private Escenario crearCarreraDefinida() {
        Carrera carrera = new Carrera("C1", "Primera carrera", LocalDateTime.now().plusHours(1));
        Participacion primera = new Participacion(1, new Caballo("CAB1", "Relampago"));
        Participacion segunda = new Participacion(2, new Caballo("CAB2", "Centella"));

        carrera.agregarParticipacion(primera);
        carrera.agregarParticipacion(segunda);
        carrera.agregarDividendo(primera, new Dividendo(new ModalidadSimple(), BigDecimal.ZERO));
        carrera.agregarDividendo(segunda, new Dividendo(new ModalidadSimple(), BigDecimal.ZERO));

        return new Escenario(carrera, primera, segunda);
    }

    private Apuesta crearApuesta(String id, Carrera carrera, Participacion participacion,
            Jugador jugador, double monto) {
        return new Apuesta(id, jugador, carrera, participacion, new ModalidadSimple(),
                BigDecimal.valueOf(monto), LocalDateTime.now());
    }

    private Jugador crearJugador(String id, double saldo) {
        return new Jugador(id, "jugador" + id, "Jugador " + id, BigDecimal.valueOf(saldo));
    }

    private record Escenario(Carrera carrera, Participacion primera, Participacion segunda) {
    }

    private record CarreraConApuestas(Carrera carrera, Participacion primera, Participacion segunda,
            Apuesta apuestaGanadora, Apuesta apuestaPerdedora, Jugador jugadorGanador, Jugador jugadorPerdedor) {
    }
}
