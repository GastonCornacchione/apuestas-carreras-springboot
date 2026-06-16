package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;

@Component
public class SesionManagerWeb {

    public static final String SESION_USUARIO = "SESION_USUARIO";
    private final Map<String, String> administradoresActivos = new ConcurrentHashMap<>();

    public SesionUsuario obtenerSesionUsuario(HttpSession httpSession) {
        SesionUsuario sesionUsuario = (SesionUsuario) httpSession.getAttribute(SESION_USUARIO);
        if (sesionUsuario == null) {
            sesionUsuario = new SesionUsuario();
            httpSession.setAttribute(SESION_USUARIO, sesionUsuario);
        }
        return sesionUsuario;
    }

    public void iniciarSesionAdministrador(HttpSession httpSession, Administrador administrador) {
        SesionUsuario sesionUsuario = obtenerSesionUsuario(httpSession);
        String idAdministrador = administrador.getId();
        String idSesion = httpSession.getId();
        String sesionActiva = administradoresActivos.putIfAbsent(idAdministrador, idSesion);
        if (sesionActiva != null && !sesionActiva.equals(idSesion)) {
            throw new NegocioException("Acceso denegado");
        }
        liberarAdministradorAnteriorDeSesion(sesionUsuario, idSesion, idAdministrador);
        sesionUsuario.iniciar(administrador);
    }

    public void cerrarSesionUsuario(HttpSession httpSession) {
        // Primero, eliminar cualquier mapeo de administradores asociado a esta id de sesión
        liberarAdministradoresDeSesion(httpSession.getId());

        // Intentar también eliminar el mapeo por id de administrador si la sesión contiene uno.
        SesionUsuario sesionUsuario = (SesionUsuario) httpSession.getAttribute(SESION_USUARIO);
        if (sesionUsuario != null) {
            sesionUsuario.getUsuarioActual()
                    .filter(Administrador.class::isInstance)
                    .map(Administrador.class::cast)
                    .ifPresent(administrador -> administradoresActivos.remove(administrador.getId()));
            sesionUsuario.cerrar();
        }

        httpSession.removeAttribute(SESION_USUARIO);
    }


    private void liberarAdministradorAnteriorDeSesion(SesionUsuario sesionUsuario, String idSesion,
            String nuevoIdAdministrador) {
        sesionUsuario.getUsuarioActual()
                .filter(Administrador.class::isInstance)
                .map(Administrador.class::cast)
                .filter(administrador -> !administrador.getId().equals(nuevoIdAdministrador))
                .ifPresent(administrador -> administradoresActivos.remove(administrador.getId(), idSesion));
    }

    private void liberarAdministradoresDeSesion(String idSesion) {
        administradoresActivos.entrySet().removeIf(entrada -> entrada.getValue().equals(idSesion));
    }
}
