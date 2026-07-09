package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SuscripcionObservador;

public class PresenterConfirmarApuesta extends Presenter implements Observador, SuscripcionObservador {

    private Jugador jugadorObservado;
    private Carrera carreraObservada;

    public PresenterConfirmarApuesta(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void cargarConfirmacion() {
        ejecutarCasoUso(() -> {
            Apuesta apuestaEnCurso = sesion.requerirApuestaEnCurso();
            observar(apuestaEnCurso);
            vista.mostrar(fachada.construirConfirmacionApuesta(apuestaEnCurso));
        });
    }

    public void confirmar(String contrasenia) {
        ejecutarCasoUso(() -> {
            Apuesta apuestaEnCurso = sesion.requerirApuestaEnCurso();
            fachada.confirmarApuesta(apuestaEnCurso.getJugador(), apuestaEnCurso, contrasenia);
            sesion.limpiarApuestaEnCurso();
            cerrar();
            sesion.cerrarSuscripcionObservador(SesionUsuario.PRESENTER_CONFIRMAR_APUESTA);
            vista.mostrar(null);
        });
    }

    public void descartar() {
        ejecutarCasoUso(() -> {
            fachada.cancelarApuesta(sesion.requerirApuestaEnCurso());
            sesion.limpiarApuestaEnCurso();
            cerrar();
            sesion.cerrarSuscripcionObservador(SesionUsuario.PRESENTER_CONFIRMAR_APUESTA);
            vista.mostrar(null);
        });
    }

    @Override
    public void actualizar(Object evento) {
        if (sesion.getApuestaEnCurso().isPresent()) {
            try {
                Apuesta apuestaEnCurso = sesion.requerirApuestaEnCurso();
                ConfirmacionApuestaDTO confirmacion = fachada.construirConfirmacionApuesta(apuestaEnCurso);
                vista.mostrar(confirmacion);
                enviarSSE(MensajeSSE.ACTUALIZAR_CONFIRMACION_APUESTA, confirmacion);
            } catch (NegocioException e) {
                mostrarError(e);
            }
        }
    }

    private void observar(Apuesta apuesta) {
        observarJugador(apuesta.getJugador());
        observarCarrera(apuesta.getCarrera());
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

    private void observarCarrera(Carrera carrera) {
        if (carreraObservada == carrera) {
            return;
        }
        if (carreraObservada != null) {
            carreraObservada.quitarObservador(this);
        }
        carreraObservada = carrera;
        carreraObservada.agregarObservador(this);
    }

    @Override
    public void cerrar() {
        if (jugadorObservado != null) {
            jugadorObservado.quitarObservador(this);
            jugadorObservado = null;
        }
        if (carreraObservada != null) {
            carreraObservada.quitarObservador(this);
            carreraObservada = null;
        }
    }
}
