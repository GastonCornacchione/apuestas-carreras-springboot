package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

class ObserverEventosTest {

    @Test
    void observadorRecibeEventoAlAbrirCarrera() {
        Carrera carrera = crearCarreraDefinida();
        ObservadorPrueba observador = new ObservadorPrueba();
        carrera.agregarObservador(observador);

        carrera.abrir();

        assertTrue(observador.recibio(EventoSistema.CARRERA_ABIERTA));
    }

    @Test
    void observadorRecibeEventoAlRegistrarApuesta() {
        Carrera carrera = crearCarreraAbierta();
        ObservadorPrueba observador = new ObservadorPrueba();
        carrera.agregarObservador(observador);

        carrera.registrarApuesta(crearApuesta("A1", carrera, carrera.getParticipaciones().getFirst(),
                crearJugador("J1"), 100));

        assertTrue(observador.recibio(EventoSistema.APUESTA_REGISTRADA));
    }

    @Test
    void observadorRecibeEventoAlRecalcularDividendos() {
        Carrera carrera = crearCarreraAbierta();
        ObservadorPrueba observador = new ObservadorPrueba();
        carrera.agregarObservador(observador);

        carrera.recalcularDividendos();

        assertTrue(observador.recibio(EventoSistema.DIVIDENDOS_ACTUALIZADOS));
    }

    @Test
    void observadorRecibeEventoAlCambiarSaldo() {
        Jugador jugador = crearJugador("J1");
        ObservadorPrueba observador = new ObservadorPrueba();
        jugador.agregarObservador(observador);

        jugador.debitar(100);

        assertTrue(observador.recibio(EventoSistema.SALDO_ACTUALIZADO));
    }

    @Test
    void observadorRecibeEventoAlPagarApuestaGanadora() {
        Carrera carrera = crearCarreraConApuestas();
        ObservadorPrueba observador = new ObservadorPrueba();
        carrera.agregarObservador(observador);

        carrera.cerrar();
        observador.limpiar();
        carrera.finalizar(carrera.getParticipaciones().getFirst());

        assertTrue(observador.recibio(EventoSistema.PAGO_REALIZADO));
    }

    @Test
    void quitarObservadorHaceQueDejeDeRecibirEventos() {
        Carrera carrera = crearCarreraDefinida();
        ObservadorPrueba observador = new ObservadorPrueba();

        carrera.agregarObservador(observador);
        carrera.quitarObservador(observador);
        carrera.abrir();

        assertFalse(observador.recibio(EventoSistema.CARRERA_ABIERTA));
    }

    private Carrera crearCarreraConApuestas() {
        Carrera carrera = crearCarreraAbierta();
        Participacion primera = carrera.getParticipaciones().getFirst();
        Participacion segunda = carrera.getParticipaciones().get(1);

        carrera.registrarApuesta(crearApuesta("A1", carrera, primera, crearJugador("J1"), 100));
        carrera.registrarApuesta(crearApuesta("A2", carrera, segunda, crearJugador("J2"), 100));

        return carrera;
    }

    private Carrera crearCarreraAbierta() {
        Carrera carrera = crearCarreraDefinida();
        carrera.abrir();
        return carrera;
    }

    private Carrera crearCarreraDefinida() {
        Carrera carrera = new Carrera("C1", "Primera carrera", LocalDateTime.now().plusHours(1));
        Participacion primera = new Participacion(1, new Caballo("CAB1", "Relampago"));
        Participacion segunda = new Participacion(2, new Caballo("CAB2", "Centella"));

        carrera.agregarParticipacion(primera);
        carrera.agregarParticipacion(segunda);
        carrera.agregarDividendo(primera, new Dividendo(new ModalidadSimple(), BigDecimal.ZERO));
        carrera.agregarDividendo(segunda, new Dividendo(new ModalidadSimple(), BigDecimal.ZERO));

        return carrera;
    }

    private Apuesta crearApuesta(String id, Carrera carrera, Participacion participacion,
            Jugador jugador, double monto) {
        return new Apuesta(id, jugador, carrera, participacion, new ModalidadSimple(),
                BigDecimal.valueOf(monto), LocalDateTime.now());
    }

    private Jugador crearJugador(String id) {
        return new Jugador(id, "jugador" + id, "Jugador " + id, BigDecimal.valueOf(1000));
    }

    private static class ObservadorPrueba implements Observador {

        private final List<Object> eventos = new ArrayList<>();

        @Override
        public void actualizar(Object evento) {
            eventos.add(evento);
        }

        boolean recibio(String nombre) {
            return eventos.stream()
                    .filter(EventoSistema.class::isInstance)
                    .map(EventoSistema.class::cast)
                    .anyMatch(evento -> evento.es(nombre));
        }

        void limpiar() {
            eventos.clear();
        }
    }
}
