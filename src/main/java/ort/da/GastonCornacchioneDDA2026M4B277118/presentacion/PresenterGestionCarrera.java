package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public class PresenterGestionCarrera extends Presenter implements Observador {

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
            fachada.abrirCarrera(sesion.requerirCarreraSeleccionada());
            cargarCarrera();
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void cerrarCarrera() {
        try {
            requerirAdministradorActual();
            fachada.cerrarCarrera(sesion.requerirCarreraSeleccionada());
            cargarCarrera();
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    public void finalizarCarrera(int numeroParticipanteGanador) {
        try {
            requerirAdministradorActual();
            fachada.finalizarCarrera(sesion.requerirCarreraSeleccionada(), numeroParticipanteGanador);
            cargarCarrera();
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @Override
    public void actualizar(Object evento) {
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
