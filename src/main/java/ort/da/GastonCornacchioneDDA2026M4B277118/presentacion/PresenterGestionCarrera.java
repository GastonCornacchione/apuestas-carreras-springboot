package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SuscripcionObservador;

public class PresenterGestionCarrera extends Presenter implements Observador, SuscripcionObservador {

    private Carrera carreraObservada;

    public PresenterGestionCarrera(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void cargarCarrera() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        });
    }

    public void abrirCarrera() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            fachada.abrirCarrera(carrera);
            cargarCarrera();
        });
    }

    public void cerrarCarrera() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            fachada.cerrarCarrera(carrera);
            cargarCarrera();
        });
    }

    public void finalizarCarrera(Integer numeroParticipanteGanador) {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            observarCarrera(carrera);
            fachada.finalizarCarrera(carrera, numeroParticipanteGanador);
            cargarCarrera();
        });
    }

    @Override
    public void actualizar(Object evento) {
        enviarActualizacionGestion();
    }

    private void enviarActualizacionGestion() {
        try {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            GestionCarreraDTO gestion = fachada.obtenerGestionCarrera(carrera);
            vista.mostrar(gestion);
            enviarSSE(MensajeSSE.ACTUALIZAR_GESTION_CARRERA, gestion);
        } catch (NegocioException e) {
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
