package ort.da.GastonCornacchioneDDA2026M4B277118.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Hipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterConfirmarApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterGestionCarrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterLoginAdmin;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterLoginJugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterTableroAdmin;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterTableroJugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.ServicioHipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.AdminController;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.JugadorController;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.SseController;

class DisenoReglasNegocioTest {

    private static final double DELTA = 0.001;

    @Test
    void comisionDelDiezPorCientoAfectaElDividendo() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador jugadorUno = fachada.registrarJugador("J1", "jugador1", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        Jugador jugadorDos = fachada.registrarJugador("J2", "jugador2", "Jugador Dos", "ok",
                BigDecimal.valueOf(1000));
        Escenario escenario = crearCarreraConDividendos(fachada, jornada);

        fachada.abrirCarrera(escenario.carrera());
        fachada.crearApuesta("A1", jugadorUno, escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.primera()), BigDecimal.valueOf(100));
        fachada.crearApuesta("A2", jugadorDos, escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.segunda()), BigDecimal.valueOf(100));

        assertEquals(0.10, fachada.getPorcentajeComision(), DELTA);
        assertEquals(20, escenario.carrera().calcularTotalComisiones(), DELTA);
        assertEquals(1.8, escenario.primera().getDividendo().getFactor().doubleValue(), DELTA);
        assertEquals(1.8, escenario.segunda().getDividendo().getFactor().doubleValue(), DELTA);
    }

    @Test
    void fachadaNoGuardaSesionUsuarioComoEstadoInterno() {
        for (Field field : Fachada.class.getDeclaredFields()) {
            assertFalse(SesionUsuario.class.equals(field.getType()));
        }
    }

    @Test
    void fachadaNoTieneAtributoDeTipoHipodromo() {
        for (Field field : Fachada.class.getDeclaredFields()) {
            assertFalse(Hipodromo.class.equals(field.getType()));
        }
    }

    @Test
    void fachadaDelegaAccesoRaizEnServicioHipodromo() {
        boolean tieneServicioHipodromo = List.of(Fachada.class.getDeclaredFields()).stream()
                .anyMatch(field -> ServicioHipodromo.class.equals(field.getType()));

        assertTrue(tieneServicioHipodromo);
    }

    @Test
    void controllersYPresentersNoDependenDirectamenteDeHipodromo() {
        List<Class<?>> clasesPresentacion = List.of(AdminController.class, JugadorController.class,
                SseController.class, PresenterLoginAdmin.class, PresenterLoginJugador.class,
                PresenterTableroAdmin.class, PresenterGestionCarrera.class, PresenterTableroJugador.class,
                PresenterConfirmarApuesta.class);

        clasesPresentacion.forEach(this::assertNoUsaHipodromoDirectamente);
    }

    @Test
    void loginConContraseniaNullOVaciaDaAccesoDenegadoSinRomper() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok", BigDecimal.valueOf(1000));

        NegocioException conNull = assertThrows(NegocioException.class,
                () -> fachada.loginJugador("jugador", null));
        NegocioException conVacia = assertThrows(NegocioException.class,
                () -> fachada.loginJugador("jugador", ""));

        assertEquals("Acceso denegado", conNull.getMessage());
        assertEquals("Acceso denegado", conVacia.getMessage());
    }

    @Test
    void confirmarApuestaConContraseniaNullOVaciaDaContraseniaIncorrectaSinRomper() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        Escenario escenario = crearCarreraConDividendos(fachada, jornada);
        fachada.abrirCarrera(escenario.carrera());
        Apuesta apuestaConNull = fachada.prepararApuesta(jugador, escenario.carrera(), 1, "Simple", 100);
        Apuesta apuestaConVacia = fachada.prepararApuesta(jugador, escenario.carrera(), 1, "Simple", 100);

        NegocioException conNull = assertThrows(NegocioException.class,
                () -> fachada.confirmarApuesta(jugador, apuestaConNull, null));
        NegocioException conVacia = assertThrows(NegocioException.class,
                () -> fachada.confirmarApuesta(jugador, apuestaConVacia, ""));

        assertEquals("Contraseña incorrecta", conNull.getMessage());
        assertEquals("Contraseña incorrecta", conVacia.getMessage());
        assertEquals(0, escenario.carrera().getApuestas().size());
    }

    @Test
    void noSePuedeApostarAUnaParticipacionSinDividendo() {
        Carrera carrera = new Carrera("C1", "Carrera", LocalDateTime.now().plusHours(1));
        Jugador jugador = new Jugador("J1", "jugador", "Jugador Uno", "ok", BigDecimal.valueOf(1000));
        Participacion participacion = new Participacion(1, new Caballo("CAB1", "Caballo Uno"));
        carrera.agregarParticipacion(participacion);
        carrera.abrir();
        Apuesta apuesta = new Apuesta("A1", jugador, carrera, participacion, new ModalidadSimple(),
                BigDecimal.valueOf(100), LocalDateTime.now());

        NegocioException exception = assertThrows(NegocioException.class,
                () -> carrera.registrarApuesta(apuesta));

        assertEquals("No hay dividendo definido para la participacion.", exception.getMessage());
        assertEquals(1000, jugador.getSaldoDisponible(), DELTA);
        assertEquals(0, carrera.getApuestas().size());
    }

    private Escenario crearCarreraConDividendos(Fachada fachada, Jornada jornada) {
        Carrera carrera = fachada.crearCarrera(jornada, "C1", "Carrera 1", LocalDateTime.now().plusHours(1));
        Participacion primera = fachada.agregarParticipacion(carrera, 1,
                fachada.crearCaballo("CAB1", "Caballo Uno"));
        Participacion segunda = fachada.agregarParticipacion(carrera, 2,
                fachada.crearCaballo("CAB2", "Caballo Dos"));
        Dividendo dividendoPrimera = fachada.agregarDividendo(carrera, primera, new ModalidadSimple(),
                BigDecimal.ZERO);
        Dividendo dividendoSegunda = fachada.agregarDividendo(carrera, segunda, new ModalidadSimple(),
                BigDecimal.ZERO);
        return new Escenario(carrera, primera, segunda, dividendoPrimera, dividendoSegunda);
    }

    private record Escenario(Carrera carrera, Participacion primera, Participacion segunda,
            Dividendo dividendoPrimera, Dividendo dividendoSegunda) {
    }

    private void assertNoUsaHipodromoDirectamente(Class<?> clase) {
        for (Field field : clase.getDeclaredFields()) {
            assertFalse(Hipodromo.class.equals(field.getType()), clase.getSimpleName());
        }
        for (Constructor<?> constructor : clase.getDeclaredConstructors()) {
            for (Class<?> parametro : constructor.getParameterTypes()) {
                assertFalse(Hipodromo.class.equals(parametro), clase.getSimpleName());
            }
        }
        for (Method method : clase.getDeclaredMethods()) {
            assertFalse(Hipodromo.class.equals(method.getReturnType()), clase.getSimpleName());
            for (Class<?> parametro : method.getParameterTypes()) {
                assertFalse(Hipodromo.class.equals(parametro), clase.getSimpleName());
            }
        }
    }
}
