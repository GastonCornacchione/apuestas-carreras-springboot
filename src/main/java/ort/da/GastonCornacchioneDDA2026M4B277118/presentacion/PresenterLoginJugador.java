package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

public class PresenterLoginJugador extends PresenterLogin<Jugador> {

    public PresenterLoginJugador(Fachada fachada, Vista vista, SesionUsuario sesion) {
        super(fachada, vista, sesion);
    }

    @Override
    protected Jugador autenticar(String nombreUsuario, String contrasenia) {
        return fachada.loginJugador(nombreUsuario, contrasenia);
    }

    @Override
    protected String rol() {
        return "Jugador";
    }
}
