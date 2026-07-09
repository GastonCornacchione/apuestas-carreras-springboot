package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public abstract class Presenter {

    protected final Fachada fachada;
    protected final Vista vista;
    protected final SesionUsuario sesion;

    protected Presenter(Fachada fachada, Vista vista, SesionUsuario sesion) {
        this.fachada = fachada;
        this.vista = vista;
        this.sesion = sesion;
    }

    protected void mostrarError(Exception e) {
        vista.mostrarError(e.getMessage());
    }

    protected void ejecutarCasoUso(Runnable accion) {
        try {
            accion.run();
        } catch (NegocioException e) {
            mostrarError(e);
        }
    }

    protected Administrador requerirAdministradorActual() {
        return sesion.getUsuarioActual()
                .orElseThrow(() -> new NegocioException("Acceso denegado"))
                .comoAdministrador();
    }

    protected Jugador requerirJugadorActual() {
        return sesion.getUsuarioActual()
                .orElseThrow(() -> new NegocioException("Acceso denegado"))
                .comoJugador();
    }

    protected void enviarSSE(String comando, Object datos) {
        sesion.getConexionNavegador()
                .ifPresent(conexion -> conexion.enviar(new MensajeSSE(comando, datos)));
    }
}
