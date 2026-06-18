package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.UsuarioSesionDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public abstract class PresenterLogin<T extends Usuario> extends Presenter {

    protected PresenterLogin(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public final void login(String nombreUsuario, String contrasenia) {
        try {
            T usuario = autenticar(nombreUsuario, contrasenia);
            iniciarSesion(usuario);
            vista.mostrar(new UsuarioSesionDTO(usuario.getNombreUsuario(), usuario.getNombreCompleto(), rol()));
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    protected abstract T autenticar(String nombreUsuario, String contrasenia);

    protected void iniciarSesion(T usuario) {
        sesion.iniciar(usuario);
    }

    protected abstract String rol();
}
