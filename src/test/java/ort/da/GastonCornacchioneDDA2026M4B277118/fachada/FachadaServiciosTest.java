package ort.da.GastonCornacchioneDDA2026M4B277118.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroJugadorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

class FachadaServiciosTest {

    private static final double DELTA = 0.001;

    @Test
    void loginAdministradorCorrecto() {
        Fachada fachada = new Fachada();
        Administrador administrador = fachada.registrarAdministrador("A1", "admin", "Admin Uno", "secreta");

        Administrador autenticado = fachada.loginAdministrador("admin", "secreta");

        assertSame(administrador, autenticado);
    }

    @Test
    void loginJugadorCorrecto() {
        Fachada fachada = new Fachada();
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "secreta",
                BigDecimal.valueOf(1000));

        Jugador autenticado = fachada.loginJugador("jugador", "secreta");

        assertSame(jugador, autenticado);
    }

    @Test
    void loginIncorrectoDaAccesoDenegado() {
        Fachada fachada = new Fachada();
        fachada.registrarJugador("J1", "jugador", "Jugador Uno", "secreta", BigDecimal.valueOf(1000));

        NegocioException exception = assertThrows(NegocioException.class,
                () -> fachada.loginJugador("jugador", "mal"));

        assertEquals("Acceso denegado", exception.getMessage());
    }

    @Test
    void obtenerJornadaActual() {
        Fachada fachada = new Fachada();
        fachada.crearJornada("J0", "Anterior", LocalDate.now().minusDays(1));
        Jornada jornadaActual = fachada.crearJornada("J1", "Actual", LocalDate.now());
        fachada.crearJornada("J2", "Siguiente", LocalDate.now().plusDays(1));

        assertSame(jornadaActual, fachada.obtenerJornadaActual());
    }

    @Test
    void tableroAdministradorConTotales() {
        Fachada fachada = new Fachada();
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador ganador = fachada.registrarJugador("J1", "ganador", "Jugador Ganador", "ok",
                BigDecimal.valueOf(1000));
        Jugador perdedor = fachada.registrarJugador("J2", "perdedor", "Jugador Perdedor", "ok",
                BigDecimal.valueOf(1000));
        EscenarioCarrera escenario = crearCarreraConDividendos(fachada, jornada, "C1", BigDecimal.ZERO);
        crearCarreraConDividendos(fachada, jornada, "C2", BigDecimal.ZERO);

        fachada.abrirCarrera(escenario.carrera());
        fachada.crearApuesta("A1", ganador, escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.primera()), BigDecimal.valueOf(100));
        fachada.crearApuesta("A2", perdedor, escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.segunda()), BigDecimal.valueOf(100));
        fachada.cerrarCarrera(escenario.carrera());
        fachada.finalizarCarrera(escenario.carrera(), 1);

        TableroAdministradorDTO tablero = fachada.obtenerTableroAdministrador(jornada);

        assertEquals(LocalDate.now(), tablero.getFechaJornada());
        assertEquals(200, tablero.getTotalApostado(), DELTA);
        assertEquals(200, tablero.getTotalPagado(), DELTA);
        assertEquals(0, tablero.getTotalComisiones(), DELTA);
        assertEquals(0, tablero.getBalance(), DELTA);
        assertEquals(2, tablero.getCantidadCarreras());
        assertEquals(1, tablero.getCantidadCarrerasFinalizadas());
        assertEquals(1, tablero.getCantidadCarrerasFaltantes());
        assertEquals(1, tablero.getCarrerasFinalizadas().size());
        assertEquals(1, tablero.getCarrerasProximas().size());
    }

    @Test
    void tableroJugadorConSaldoApuestasYCarrerasApostables() {
        Fachada fachada = new Fachada();
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        EscenarioCarrera escenario = crearCarreraConDividendos(fachada, jornada, "C1", BigDecimal.ZERO);

        fachada.abrirCarrera(escenario.carrera());
        fachada.crearApuesta("A1", jugador, escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.primera()), BigDecimal.valueOf(100));

        TableroJugadorDTO tablero = fachada.obtenerTableroJugador(jugador);

        assertEquals("Jugador Uno", tablero.getNombreCompleto());
        assertEquals(900, tablero.getSaldoActual(), DELTA);
        assertEquals(100, tablero.getTotalApostado(), DELTA);
        assertEquals(0, tablero.getTotalGanado(), DELTA);
        assertEquals(1, tablero.getCarrerasDisponiblesParaApostar().size());
        assertEquals(3, tablero.getModalidadesDisponibles().size());
        assertEquals(1, tablero.getApuestasRealizadas().size());
    }

    @Test
    void iniciarApuestaDevuelveConfirmacionConCostoYPosiblePago() {
        Fachada fachada = new Fachada();
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        EscenarioCarrera escenario = crearCarreraConDividendos(fachada, jornada, "C1", BigDecimal.valueOf(2));

        fachada.marcarDividendoValido(escenario.carrera(), escenario.dividendoPrimera());
        fachada.marcarDividendoValido(escenario.carrera(), escenario.dividendoSegunda());
        fachada.abrirCarrera(escenario.carrera());

        ConfirmacionApuestaDTO confirmacion = fachada.iniciarApuesta(jugador, escenario.carrera(), 1,
                "Simple", 100);

        assertEquals(100, confirmacion.getCosto(), DELTA);
        assertEquals(200, confirmacion.getPosiblePago(), DELTA);
        assertEquals(0, escenario.carrera().getApuestas().size());
    }

    @Test
    void confirmarApuestaSinApuestaEnCursoDaNoHayApuestaEnCurso() {
        Fachada fachada = new Fachada();
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));

        NegocioException exception = assertThrows(NegocioException.class,
                () -> fachada.confirmarApuesta(jugador, null, "ok"));

        assertEquals("No hay apuesta en curso", exception.getMessage());
    }

    @Test
    void confirmarApuestaConContraseniaIncorrectaDaContraseniaIncorrecta() {
        Fachada fachada = new Fachada();
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        EscenarioCarrera escenario = crearCarreraConDividendos(fachada, jornada, "C1", BigDecimal.valueOf(2));
        fachada.marcarDividendoValido(escenario.carrera(), escenario.dividendoPrimera());
        fachada.marcarDividendoValido(escenario.carrera(), escenario.dividendoSegunda());
        fachada.abrirCarrera(escenario.carrera());
        Apuesta apuestaEnCurso = fachada.iniciarApuesta(jugador, escenario.carrera(), 1, "Simple", 100)
                .getApuestaEnCurso();

        NegocioException exception = assertThrows(NegocioException.class,
                () -> fachada.confirmarApuesta(jugador, apuestaEnCurso, "mal"));

        assertEquals("Contraseña incorrecta", exception.getMessage());
        assertEquals(0, escenario.carrera().getApuestas().size());
        assertEquals(1000, jugador.getSaldoDisponible(), DELTA);
    }

    private EscenarioCarrera crearCarreraConDividendos(Fachada fachada, Jornada jornada, String id,
            BigDecimal factorDividendo) {
        Carrera carrera = fachada.crearCarrera(jornada, id, "Carrera " + id, LocalDateTime.now().plusHours(1));
        Caballo caballoUno = fachada.crearCaballo("CAB" + id + "1", "Caballo " + id + " 1");
        Caballo caballoDos = fachada.crearCaballo("CAB" + id + "2", "Caballo " + id + " 2");
        Participacion primera = fachada.agregarParticipacion(carrera, 1, caballoUno);
        Participacion segunda = fachada.agregarParticipacion(carrera, 2, caballoDos);
        Dividendo dividendoPrimera = fachada.agregarDividendo(carrera, primera, new ModalidadSimple(),
                factorDividendo);
        Dividendo dividendoSegunda = fachada.agregarDividendo(carrera, segunda, new ModalidadSimple(),
                factorDividendo);
        return new EscenarioCarrera(carrera, primera, segunda, dividendoPrimera, dividendoSegunda);
    }

    private record EscenarioCarrera(Carrera carrera, Participacion primera, Participacion segunda,
            Dividendo dividendoPrimera, Dividendo dividendoSegunda) {
    }
}
