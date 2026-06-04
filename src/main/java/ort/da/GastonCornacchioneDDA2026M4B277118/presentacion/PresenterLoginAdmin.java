package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public class PresenterLoginAdmin extends Presenter {

    public PresenterLoginAdmin(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void login(String nombreUsuario, String contrasenia) {
        try {
            Administrador administrador = fachada.loginAdministrador(nombreUsuario, contrasenia);
            sesion.iniciar(administrador);
            vista.mostrar(administrador);
        } catch (Exception e) {
            mostrarError(e);
        }
    }
}
