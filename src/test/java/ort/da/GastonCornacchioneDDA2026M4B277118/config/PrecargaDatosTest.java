package ort.da.GastonCornacchioneDDA2026M4B277118.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PrecargaDatosTest {

    private static final double DELTA = 0.001;

    @Autowired
    private Fachada fachada;

    @Test
    void precargaContieneUsuariosObligatoriosComisionYCarreras() {
        Administrador administrador = fachada.loginAdministrador("a1", "a1");
        Jugador jugador = fachada.loginJugador("j1", "j1");

        assertEquals("Usuario Administrador", administrador.getNombreCompleto());
        assertEquals("Usuario Jugador", jugador.getNombreCompleto());
        assertEquals(2000, jugador.getSaldoDisponible(), DELTA);
        assertEquals(0.10, fachada.getHipodromo().getPorcentajeComision(), DELTA);
        assertEquals(3, fachada.getModalidades().size());

        assertTrue(fachada.getUsuarios().stream().filter(Administrador.class::isInstance).count() >= 2);
        assertTrue(fachada.getUsuarios().stream().filter(Jugador.class::isInstance).count() >= 2);

        Jornada actual = fachada.obtenerJornadaActual();
        Jornada anterior = fachada.obtenerJornadaAnterior(actual);
        Jornada futura = fachada.obtenerJornadaSiguiente(actual);

        assertEquals(LocalDate.now(), actual.getFecha());
        assertEquals(3, actual.getCarreras().size());
        assertTrue(actual.getCarreras().stream().allMatch(carrera -> "Definida".equals(carrera.getEstado().getNombre())));
        assertTrue(actual.getCarreras().stream().allMatch(carrera -> carrera.getApuestas().isEmpty()));

        assertEquals(LocalDate.now().minusWeeks(1), anterior.getFecha());
        assertEquals(2, anterior.getCarreras().size());
        assertTrue(anterior.getCarreras().stream().allMatch(carrera -> "Cerrada".equals(carrera.getEstado().getNombre())));
        assertTrue(anterior.getCarreras().stream().allMatch(this::tieneApuestasParaTodosLosCaballos));

        assertEquals(LocalDate.now().plusWeeks(1), futura.getFecha());
        assertEquals(1, futura.getCarreras().size());
        assertEquals("Definida", futura.getCarreras().getFirst().getEstado().getNombre());
    }

    private boolean tieneApuestasParaTodosLosCaballos(Carrera carrera) {
        return carrera.getParticipaciones().stream()
                .allMatch(participacion -> participacion.calcularCantidadApuestas() > 0);
    }
}
