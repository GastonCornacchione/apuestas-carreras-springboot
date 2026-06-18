package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.Command;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterConfirmarApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterLoginJugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterTableroJugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.RespuestaRest;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.VistaRest;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.ConfirmarApuestaRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.IniciarApuestaRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.JugadorLoginRequest;

@RestController
@RequestMapping("/jugador")
public class JugadorController {

    private final Fachada fachada;
    private final SesionManagerWeb sesionManagerWeb;

    public JugadorController(Fachada fachada, SesionManagerWeb sesionManagerWeb) {
        this.fachada = fachada;
        this.sesionManagerWeb = sesionManagerWeb;
    }

    @PostMapping("/login")
    public RespuestaRest login(@RequestBody JugadorLoginRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterLoginJugador presenter = new PresenterLoginJugador(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.login(request.getNombreUsuario(), request.getContrasenia());
        return navegarSiOk(vista.getRespuesta(), "jugador-tablero.html", "login-error");
    }

    @GetMapping("/tablero")
    public RespuestaRest tablero(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroJugador presenter = presenterTableroJugador(vista, session);
        presenter.cargarTablero();
        return responder(vista.getRespuesta(), "mostrar_tablero_jugador", "tablero-error");
    }

    @PostMapping("/apuesta/iniciar")
    public RespuestaRest iniciarApuesta(@RequestBody IniciarApuestaRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroJugador presenter = presenterTableroJugador(vista, session);
        presenter.iniciarApuesta(request.getIdCarrera(), request.getNumeroParticipante(),
                request.getNombreModalidad(), request.getMonto());
        return navegarSiOk(vista.getRespuesta(), "jugador-confirmar-apuesta.html", "tablero-error");
    }

    @GetMapping("/apuesta/confirmacion")
    public RespuestaRest confirmacion(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterConfirmarApuesta presenter = presenterConfirmarApuesta(vista, session);
        presenter.cargarConfirmacion();
        return responder(vista.getRespuesta(), "mostrar_confirmacion_apuesta", "confirmacion-error");
    }

    @PostMapping("/apuesta/confirmar")
    public RespuestaRest confirmarApuesta(@RequestBody ConfirmarApuestaRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterConfirmarApuesta presenter = presenterConfirmarApuesta(vista, session);
        presenter.confirmar(request.getContrasenia());
        return navegarSiOk(vista.getRespuesta(), "jugador-tablero.html", "confirmacion-error");
    }

    @PostMapping("/apuesta/descartar")
    public RespuestaRest descartarApuesta(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterConfirmarApuesta presenter = presenterConfirmarApuesta(vista, session);
        presenter.descartar();
        return navegarSiOk(vista.getRespuesta(), "jugador-tablero.html", "confirmacion-error");
    }

    @PostMapping("/logout")
    public RespuestaRest logout(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroJugador presenter = presenterTableroJugador(vista, session);
        presenter.cerrarSesion();
        sesionManagerWeb.cerrarSesionUsuario(session);
        return navegarSiOk(vista.getRespuesta(), "jugador-login.html", "tablero-error");
    }

    private PresenterTableroJugador presenterTableroJugador(VistaRest vista, HttpSession session) {
        SesionUsuario sesion = sesionManagerWeb.obtenerSesionUsuario(session);
        return sesion.registrarSuscripcionObservador(SesionUsuario.PRESENTER_TABLERO_JUGADOR,
                new PresenterTableroJugador(fachada, vista, sesion));
    }

    private PresenterConfirmarApuesta presenterConfirmarApuesta(VistaRest vista, HttpSession session) {
        SesionUsuario sesion = sesionManagerWeb.obtenerSesionUsuario(session);
        return sesion.registrarSuscripcionObservador(SesionUsuario.PRESENTER_CONFIRMAR_APUESTA,
                new PresenterConfirmarApuesta(fachada, vista, sesion));
    }

    private RespuestaRest responder(RespuestaRest respuesta, String comandoOk, String elementoError) {
        if (respuesta.isOk()) {
            return respuesta.conComandos(List.of(new Command(comandoOk, respuesta.getDatos())));
        }
        return error(respuesta, elementoError);
    }

    private RespuestaRest navegarSiOk(RespuestaRest respuesta, String destino, String elementoError) {
        if (respuesta.isOk()) {
            return respuesta.conComandos(List.of(new Command("navegar", destino)));
        }
        return error(respuesta, elementoError);
    }

    private RespuestaRest error(RespuestaRest respuesta, String elementoError) {
        return respuesta.conComandos(List.of(new Command("mostrar_error", Map.of(
                "elementId", elementoError,
                "mensaje", mensajeError(respuesta)))));
    }

    private String mensajeError(RespuestaRest respuesta) {
        return respuesta.getMensaje() != null ? respuesta.getMensaje() : "Ocurrio un error";
    }
}
