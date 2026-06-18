package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SuscripcionObservador;

public class PresenterTableroAdmin extends Presenter implements Observador, SuscripcionObservador {

    private Jornada jornadaObservada;

    public PresenterTableroAdmin(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void cargarTablero() {
        ejecutarCasoUso(() -> {
            Administrador administrador = requerirAdministradorActual();
            Jornada jornada = sesion.getJornadaSeleccionada().orElseGet(fachada::obtenerJornadaActual);
            sesion.setJornadaSeleccionada(jornada);
            observarJornada(jornada);
            vista.mostrar(tableroConAdministrador(jornada, administrador));
        });
    }

    public void avanzarJornada() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Jornada actual = sesion.getJornadaSeleccionada().orElseGet(fachada::obtenerJornadaActual);
            Jornada siguiente = fachada.obtenerJornadaSiguiente(actual);
            if (siguiente != null) {
                sesion.setJornadaSeleccionada(siguiente);
            }
            cargarTablero();
        });
    }

    public void retrocederJornada() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Jornada actual = sesion.getJornadaSeleccionada().orElseGet(fachada::obtenerJornadaActual);
            Jornada anterior = fachada.obtenerJornadaAnterior(actual);
            if (anterior != null) {
                sesion.setJornadaSeleccionada(anterior);
            }
            cargarTablero();
        });
    }

    public void seleccionarCarrera(int idCarrera) {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Jornada jornada = sesion.requerirJornadaSeleccionada();
            observarJornada(jornada);
            Carrera carrera = fachada.buscarCarreraPorNumero(jornada, idCarrera);
            sesion.setCarreraSeleccionada(carrera);
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        });
    }

    public void cargarCarreraSeleccionada() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        });
    }

    public void abrirCarrera() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            fachada.abrirCarrera(carrera);
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        });
    }

    public void cerrarCarrera() {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            fachada.cerrarCarrera(carrera);
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        });
    }

    public void finalizarCarrera(int numeroParticipanteGanador) {
        ejecutarCasoUso(() -> {
            requerirAdministradorActual();
            Carrera carrera = sesion.requerirCarreraSeleccionada();
            fachada.finalizarCarrera(carrera, numeroParticipanteGanador);
            vista.mostrar(fachada.obtenerGestionCarrera(carrera));
        });
    }

    public void logout() {
        ejecutarCasoUso(() -> {
            sesion.cerrar();
            vista.mostrar(null);
        });
    }

    @Override
    public void actualizar(Object evento) {
        try {
            Administrador administrador = requerirAdministradorActual();
            Jornada jornada = sesion.getJornadaSeleccionada().orElseGet(fachada::obtenerJornadaActual);
            TableroAdministradorDTO tablero = tableroConAdministrador(jornada, administrador);
            vista.mostrar(tablero);
            enviarSSE(MensajeSSE.ACTUALIZAR_TABLERO_ADMIN, tablero);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @Override
    public void cerrar() {
        if (jornadaObservada != null) {
            jornadaObservada.quitarObservador(this);
            jornadaObservada = null;
        }
    }

    private void observarJornada(Jornada jornada) {
        if (jornadaObservada == jornada) {
            return;
        }
        if (jornadaObservada != null) {
            jornadaObservada.quitarObservador(this);
        }
        jornadaObservada = jornada;
        jornadaObservada.agregarObservador(this);
    }

    private TableroAdministradorDTO tableroConAdministrador(Jornada jornada, Administrador administrador) {
        return fachada.obtenerTableroAdministrador(jornada)
                .conNombreAdministrador(administrador.getNombreCompleto());
    }
}
