package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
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
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    protected Usuario getUsuarioActual() {
        return sesion.requerirUsuarioActual();
    }

    protected Administrador requerirAdministradorActual() {
        Usuario usuario = sesion.getUsuarioActual()
                .orElseThrow(() -> new NegocioException("Acceso denegado"));
        if (!(usuario instanceof Administrador administrador)) {
            throw new NegocioException("Acceso denegado");
        }
        return administrador;
    }

    protected void enviarSSE(String comando, Object datos) {
        sesion.getConexionNavegador()
                .ifPresent(conexion -> conexion.enviar(new MensajeSSE(comando, datos)));
    }
}
