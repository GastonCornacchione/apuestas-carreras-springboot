package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

@Component
public class SesionManagerWeb {

    public static final String SESION_USUARIO = "SESION_USUARIO";

    public SesionUsuario obtenerSesionUsuario(HttpSession httpSession) {
        SesionUsuario sesionUsuario = (SesionUsuario) httpSession.getAttribute(SESION_USUARIO);
        if (sesionUsuario == null) {
            sesionUsuario = new SesionUsuario();
            httpSession.setAttribute(SESION_USUARIO, sesionUsuario);
        }
        return sesionUsuario;
    }

    public void cerrarSesionUsuario(HttpSession httpSession) {
        httpSession.removeAttribute(SESION_USUARIO);
    }
}
