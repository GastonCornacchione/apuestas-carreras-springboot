package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import java.util.function.BiConsumer;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public class PresenterLoginAdmin extends PresenterLogin<Administrador> {

    private final BiConsumer<SesionUsuario, Administrador> inicioSesionAdministrador;

    public PresenterLoginAdmin(Fachada fachada, Vista vista, SesionUsuario sesion) {
        this(fachada, vista, sesion, SesionUsuario::iniciar);
    }

    public PresenterLoginAdmin(Fachada fachada, Vista vista, SesionUsuario sesion,
            BiConsumer<SesionUsuario, Administrador> inicioSesionAdministrador) {
        super(fachada, vista, sesion);
        this.inicioSesionAdministrador = inicioSesionAdministrador;
    }

    @Override
    protected Administrador autenticar(String nombreUsuario, String contrasenia) {
        return fachada.loginAdministrador(nombreUsuario, contrasenia);
    }

    @Override
    protected void iniciarSesion(Administrador administrador) {
        inicioSesionAdministrador.accept(sesion, administrador);
    }

    @Override
    protected String rol() {
        return "Administrador";
    }
}
