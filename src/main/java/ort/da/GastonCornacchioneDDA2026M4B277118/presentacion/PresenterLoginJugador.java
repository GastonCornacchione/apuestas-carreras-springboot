package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.UsuarioSesionDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public class PresenterLoginJugador extends Presenter {

    public PresenterLoginJugador(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    public void login(String nombreUsuario, String contrasenia) {
        try {
            Jugador jugador = fachada.loginJugador(nombreUsuario, contrasenia);
            sesion.iniciar(jugador);
            vista.mostrar(new UsuarioSesionDTO(jugador.getNombreUsuario(), jugador.getNombreCompleto(), "Jugador"));
        } catch (Exception e) {
            mostrarError(e);
        }
    }
}
