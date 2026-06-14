package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroJugadorDTO;
import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SuscripcionObservador;

public class PresenterTableroJugador extends Presenter implements Observador, SuscripcionObservador {

    private Jugador jugadorObservado;
    private final List<Carrera> carrerasObservadas = new ArrayList<>();

    public PresenterTableroJugador(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void cargarTablero() {
        try {
            Jugador jugador = requerirJugador();
            observarJugador(jugador);
            observarCarreras(fachada.obtenerCarrerasNoFinalizadas());
            vista.mostrar(fachada.obtenerTableroJugador(jugador));
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void iniciarApuesta(int idCarrera, int numeroParticipante, String nombreModalidad, double monto) {
        try {
            Jugador jugador = requerirJugador();
            observarJugador(jugador);
            observarCarreras(fachada.obtenerCarrerasNoFinalizadas());
            Carrera carrera = fachada.buscarCarreraApostablePorNumero(idCarrera);
            Apuesta apuestaEnCurso = fachada.prepararApuesta(jugador, carrera, numeroParticipante,
                    nombreModalidad, monto);
            sesion.setCarreraSeleccionada(carrera);
            sesion.setApuestaEnCurso(apuestaEnCurso);
            vista.mostrar(fachada.construirConfirmacionApuesta(apuestaEnCurso));
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void cerrarSesion() {
        cerrar();
        sesion.cerrar();
        vista.mostrar(null);
    }

    @Override
    public void actualizar(Object evento) {
        try {
            Jugador jugador = requerirJugador();
            observarCarreras(fachada.obtenerCarrerasNoFinalizadas());
            TableroJugadorDTO tablero = fachada.obtenerTableroJugador(jugador);
            vista.mostrar(tablero);
            enviarSSE(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR, tablero);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private Jugador requerirJugador() {
        return Jugador.class.cast(getUsuarioActual());
    }

    private void observarJugador(Jugador jugador) {
        if (jugadorObservado == jugador) {
            return;
        }
        if (jugadorObservado != null) {
            jugadorObservado.quitarObservador(this);
        }
        jugadorObservado = jugador;
        jugadorObservado.agregarObservador(this);
    }

    private void observarCarreras(List<Carrera> carreras) {
        carrerasObservadas.stream()
                .filter(carrera -> !carreras.contains(carrera))
                .forEach(carrera -> carrera.quitarObservador(this));
        carreras.stream()
                .filter(carrera -> !carrerasObservadas.contains(carrera))
                .forEach(carrera -> carrera.agregarObservador(this));
        carrerasObservadas.clear();
        carrerasObservadas.addAll(carreras);
    }

    @Override
    public void cerrar() {
        if (jugadorObservado != null) {
            jugadorObservado.quitarObservador(this);
            jugadorObservado = null;
        }
        carrerasObservadas.forEach(carrera -> carrera.quitarObservador(this));
        carrerasObservadas.clear();
    }
}
