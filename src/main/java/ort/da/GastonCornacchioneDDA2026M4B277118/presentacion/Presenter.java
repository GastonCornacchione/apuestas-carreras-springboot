package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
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

    protected Usuario getUsuarioActual() {
        return sesion.requerirUsuarioActual();
    }
}
