package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import java.util.function.BiConsumer;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.UsuarioSesionDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public class PresenterLoginAdmin extends Presenter {

    private final BiConsumer<SesionUsuario, Administrador> inicioSesionAdministrador;

    public PresenterLoginAdmin(Fachada fachada, Vista vista, SesionUsuario sesion) {
        this(fachada, vista, sesion, SesionUsuario::iniciar);
    }

    public PresenterLoginAdmin(Fachada fachada, Vista vista, SesionUsuario sesion,
            BiConsumer<SesionUsuario, Administrador> inicioSesionAdministrador) {
        super(fachada, vista, sesion);
        this.inicioSesionAdministrador = inicioSesionAdministrador;
    }

    public void login(String nombreUsuario, String contrasenia) {
        try {
            Administrador administrador = fachada.loginAdministrador(nombreUsuario, contrasenia);
            inicioSesionAdministrador.accept(sesion, administrador);
            vista.mostrar(new UsuarioSesionDTO(administrador.getNombreUsuario(), administrador.getNombreCompleto(),
                    "Administrador"));
        } catch (Exception e) {
            mostrarError(e);
        }
    }
}
