package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.EventoSistema;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SuscripcionObservador;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class PresenterGestionCarrera extends Presenter implements Observador, SuscripcionObservador {

    private Carrera carreraObservada;

    public PresenterGestionCarrera(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void cargarCarrera() {
        try {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void abrirCarrera() {
        try {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            fachada.abrirCarrera(carrera);
            cargarCarrera();
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void cerrarCarrera() {
        try {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            fachada.cerrarCarrera(carrera);
            cargarCarrera();
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void finalizarCarrera(Integer numeroParticipanteGanador) {
        try {
            requerirAdministradorActual();
            validarGanadorIndicado(numeroParticipanteGanador);
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            fachada.finalizarCarrera(carrera, numeroParticipanteGanador);
            cargarCarrera();
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void validarGanadorIndicado(Integer numeroParticipanteGanador) {
        if (numeroParticipanteGanador == null || numeroParticipanteGanador < 1) {
            throw new NegocioException("Debe indicar el caballo ganador de la carrera");
        }
    }

    @Override
    public void actualizar(Object evento) {
        if (requiereActualizacionDiferida(evento)) {
            enviarActualizacionDiferida();
            return;
        }
        enviarActualizacionGestion();
    }

    private boolean requiereActualizacionDiferida(Object evento) {
        return evento instanceof EventoSistema eventoSistema
                && (eventoSistema.es(EventoSistema.APUESTA_REGISTRADA)
                        || eventoSistema.es(EventoSistema.DIVIDENDOS_ACTUALIZADOS));
    }

    private void enviarActualizacionDiferida() {
        CompletableFuture.runAsync(this::enviarActualizacionGestion,
                CompletableFuture.delayedExecutor(25, TimeUnit.MILLISECONDS));
    }

    private void enviarActualizacionGestion() {
        try {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            GestionCarreraDTO gestion = fachada.obtenerGestionCarrera(carrera);
            vista.mostrar(gestion);
            enviarSSE(MensajeSSE.ACTUALIZAR_GESTION_CARRERA, gestion);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @Override
    public void cerrar() {
        if (carreraObservada != null) {
            carreraObservada.quitarObservador(this);
            carreraObservada = null;
        }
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
}
