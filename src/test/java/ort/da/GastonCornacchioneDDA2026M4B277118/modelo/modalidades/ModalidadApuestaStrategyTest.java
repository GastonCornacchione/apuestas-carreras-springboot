package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;

class ModalidadApuestaStrategyTest {

    private static final double DELTA = 0.001;

    @Test
    void costoModalidadSimple() {
        Apuesta apuesta = crearApuesta(new ModalidadSimple(), 100, 2);

        assertEquals(100, apuesta.calcularCosto(), DELTA);
    }

    @Test
    void pagoModalidadSimple() {
        Apuesta apuesta = crearApuesta(new ModalidadSimple(), 100, 2.5);

        assertEquals(250, apuesta.calcularPago(), DELTA);
    }

    @Test
    void costoModalidadTriple() {
        Apuesta apuesta = crearApuesta(new ModalidadTriple(), 100, 2);

        assertEquals(150, apuesta.calcularCosto(), DELTA);
    }

    @Test
    void pagoTripleConTotalApostadoMenorA100000() {
        Apuesta apuesta = crearApuesta(new ModalidadTriple(), 100, 2);

        assertEquals(400, apuesta.calcularPago(), DELTA);
    }

    @Test
    void pagoTripleConTotalApostadoMayorOIgualA100000() {
        Escenario escenario = crearEscenario(new ModalidadTriple(), 2);
        crearApuesta(escenario, new ModalidadTriple(), 99900);
        Apuesta apuesta = crearApuesta(escenario, new ModalidadTriple(), 100);

        assertEquals(600, apuesta.calcularPago(), DELTA);
    }

    @Test
    void costoModalidadSuper() {
        Apuesta apuesta = crearApuesta(new ModalidadSuper(), 100, 2);

        assertEquals(200, apuesta.calcularCosto(), DELTA);
    }

    @Test
    void pagoSuperConDividendoFinalMayorOIgualA2() {
        Apuesta apuesta = crearApuesta(new ModalidadSuper(), 100, 2);

        assertEquals(600, apuesta.calcularPago(), DELTA);
    }

    @Test
    void pagoSuperConDividendoFinalMenorA2() {
        Apuesta apuesta = crearApuesta(new ModalidadSuper(), 100, 1.5);

        assertEquals(600, apuesta.calcularPago(), DELTA);
    }

    @Test
    void todasLasModalidadesRequierenUnaParticipacion() {
        assertEquals(1, new ModalidadSimple().cantidadParticipacionesRequeridas());
        assertEquals(1, new ModalidadTriple().cantidadParticipacionesRequeridas());
        assertEquals(1, new ModalidadSuper().cantidadParticipacionesRequeridas());
    }

    @Test
    void modalidadesCoincidenConEjemploOficialConDividendoFinalUnoComaCinco() {
        Apuesta simple = crearApuesta(crearEscenario(new ModalidadSimple(), 1.5), new ModalidadSimple(), 10000);
        Escenario escenarioTriple = crearEscenario(new ModalidadTriple(), 1.5);
        crearApuesta(escenarioTriple, new ModalidadSimple(), 110000);
        Apuesta triple = crearApuesta(escenarioTriple, new ModalidadTriple(), 10000);
        Apuesta superApuesta = crearApuesta(crearEscenario(new ModalidadSuper(), 1.5), new ModalidadSuper(), 10000);

        assertEquals(10000, simple.calcularCosto(), DELTA);
        assertEquals(15000, simple.calcularPago(), DELTA);
        assertEquals(15000, triple.calcularCosto(), DELTA);
        assertEquals(45000, triple.calcularPago(), DELTA);
        assertEquals(20000, superApuesta.calcularCosto(), DELTA);
        assertEquals(60000, superApuesta.calcularPago(), DELTA);
    }

    @Test
    void apuestaConListaDebeTenerExactamenteUnaParticipacion() {
        Escenario escenario = crearEscenario(new ModalidadSimple(), 2);

        NegocioException exception = assertThrows(NegocioException.class,
                () -> new Apuesta("A1", escenario.jugador(), escenario.carrera(), new ModalidadSimple(),
                        List.of(escenario.participacion(), escenario.participacion()), BigDecimal.valueOf(100),
                        LocalDateTime.now()));

        assertEquals("La apuesta debe tener exactamente una participacion", exception.getMessage());
    }

    private Apuesta crearApuesta(ModalidadApuesta modalidad, double monto, double factorDividendo) {
        Escenario escenario = crearEscenario(modalidad, factorDividendo);
        return crearApuesta(escenario, modalidad, monto);
    }

    private Apuesta crearApuesta(Escenario escenario, ModalidadApuesta modalidad, double monto) {
        Apuesta apuesta = new Apuesta("A" + escenario.participacion().calcularCantidadApuestas(),
                escenario.jugador(), escenario.carrera(), escenario.participacion(),
                modalidad, BigDecimal.valueOf(monto), LocalDateTime.now());
        escenario.participacion().registrarApuesta(apuesta);
        return apuesta;
    }

    private Escenario crearEscenario(ModalidadApuesta modalidad, double factorDividendo) {
        Carrera carrera = new Carrera("C1", "Primera carrera", LocalDateTime.now().plusHours(1));
        Participacion participacion = new Participacion(1, new Caballo("CAB1", "Relampago"));
        Dividendo dividendo = new Dividendo(modalidad, BigDecimal.valueOf(factorDividendo));

        carrera.agregarParticipacion(participacion);
        participacion.asignarDividendo(dividendo);
        participacion.fijarDividendoFinal();

        return new Escenario(carrera, participacion,
                new Jugador("J1", "jugador", "Jugador Prueba", BigDecimal.ZERO));
    }

    private record Escenario(Carrera carrera, Participacion participacion, Jugador jugador) {
    }
}
