package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

class ParticipacionDtoTest {

    private static final double DELTA = 0.0001;

    @Test
    void dtoInformaFactorNullCuandoLaParticipacionTodaviaNoTieneApuestas() {
        Escenario escenario = crearCarreraAbiertaSinApuestas();

        ParticipacionDTO dto = new ParticipacionDTO(escenario.primera());

        assertNull(dto.getFactorDividendo());
        assertFalse(dto.isDividendoValido());
        assertEquals(0, dto.getCantidadApuestas());
        assertEquals(0, dto.getTotalApostado(), DELTA);
    }

    @Test
    void dtoMantieneFactorNullParaCaballoSinApuestasLuegoDeApuestasEnOtrosCaballos() {
        Escenario escenario = crearCarreraAbiertaSinApuestas();

        escenario.carrera().registrarApuesta(crearApuesta("A1", escenario.carrera(), escenario.primera(), "J1", 100));

        ParticipacionDTO dto = new ParticipacionDTO(escenario.segunda());

        assertNull(dto.getFactorDividendo());
        assertFalse(dto.isDividendoValido());
    }

    @Test
    void dtoInformaFactorCalculadoAunqueElDividendoSeaInvalido() {
        Escenario escenario = crearCarreraConApuestasDesbalanceadas();

        ParticipacionDTO dto = new ParticipacionDTO(escenario.primera());

        assertNotNull(dto.getFactorDividendo());
        assertEquals(0.99, dto.getFactorDividendo(), DELTA);
        assertFalse(dto.isDividendoValido());
        assertEquals(1, dto.getCantidadApuestas());
        assertEquals(10000, dto.getTotalApostado(), DELTA);
    }

    @Test
    void dtoInformaFactorCalculadoCuandoElDividendoEsValido() {
        Escenario escenario = crearCarreraConApuestasDesbalanceadas();

        ParticipacionDTO dto = new ParticipacionDTO(escenario.segunda());

        assertNotNull(dto.getFactorDividendo());
        assertEquals(9.9, dto.getFactorDividendo(), DELTA);
        assertTrue(dto.isDividendoValido());
        assertEquals(1, dto.getCantidadApuestas());
        assertEquals(1000, dto.getTotalApostado(), DELTA);
    }

    @Test
    void dtoInformaFactorParaTodasLasParticipacionesConApuestas() {
        Escenario escenario = crearCarreraConApuestasDesbalanceadas();

        ParticipacionDTO primera = new ParticipacionDTO(escenario.primera());
        ParticipacionDTO segunda = new ParticipacionDTO(escenario.segunda());

        assertNotNull(primera.getFactorDividendo());
        assertNotNull(segunda.getFactorDividendo());
    }

    private Escenario crearCarreraConApuestasDesbalanceadas() {
        Escenario escenario = crearCarreraAbiertaSinApuestas();

        escenario.carrera().registrarApuesta(crearApuesta("A1", escenario.carrera(), escenario.primera(), "J1", 10000));
        escenario.carrera().registrarApuesta(crearApuesta("A2", escenario.carrera(), escenario.segunda(), "J2", 1000));

        return escenario;
    }

    private Escenario crearCarreraAbiertaSinApuestas() {
        Carrera carrera = new Carrera("C1", "Gran Premio", LocalDateTime.now().plusHours(1));
        carrera.definirPorcentajeComision(0.10);
        Participacion primera = new Participacion(1, new Caballo("CAB1", "Relampago"));
        Participacion segunda = new Participacion(2, new Caballo("CAB2", "Centella"));
        ModalidadSimple modalidad = new ModalidadSimple();

        carrera.agregarParticipacion(primera);
        carrera.agregarParticipacion(segunda);
        carrera.agregarDividendo(primera, new Dividendo(modalidad, BigDecimal.ZERO));
        carrera.agregarDividendo(segunda, new Dividendo(modalidad, BigDecimal.ZERO));
        carrera.abrir();

        return new Escenario(carrera, primera, segunda);
    }

    private Apuesta crearApuesta(String id, Carrera carrera, Participacion participacion, String idJugador,
            double monto) {
        Jugador jugador = new Jugador(idJugador, "jugador" + idJugador, "Jugador " + idJugador,
                BigDecimal.valueOf(20000));
        return new Apuesta(id, jugador, carrera, participacion, new ModalidadSimple(), BigDecimal.valueOf(monto),
                LocalDateTime.now());
    }

    private record Escenario(Carrera carrera, Participacion primera, Participacion segunda) {
    }
}
