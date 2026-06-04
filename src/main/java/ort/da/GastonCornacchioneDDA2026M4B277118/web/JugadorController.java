package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterConfirmarApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterLoginJugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterTableroJugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.RespuestaRest;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.VistaRest;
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
        return vista.getRespuesta();
    }

    @GetMapping("/tablero")
    public RespuestaRest tablero(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroJugador presenter = new PresenterTableroJugador(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.cargarTablero();
        return vista.getRespuesta();
    }

    @PostMapping("/apuesta/iniciar")
    public RespuestaRest iniciarApuesta(@RequestBody IniciarApuestaRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroJugador presenter = new PresenterTableroJugador(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.iniciarApuesta(request.getIdCarrera(), request.getNumeroParticipante(),
                request.getNombreModalidad(), request.getMonto());
        return vista.getRespuesta();
    }

    @GetMapping("/apuesta/confirmacion")
    public RespuestaRest confirmacion(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterConfirmarApuesta presenter = new PresenterConfirmarApuesta(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.cargarConfirmacion();
        return vista.getRespuesta();
    }

    @PostMapping("/apuesta/confirmar")
    public RespuestaRest confirmarApuesta(@RequestBody ConfirmarApuestaRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterConfirmarApuesta presenter = new PresenterConfirmarApuesta(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.confirmar(request.getContrasenia());
        return vista.getRespuesta();
    }

    @PostMapping("/apuesta/descartar")
    public RespuestaRest descartarApuesta(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterConfirmarApuesta presenter = new PresenterConfirmarApuesta(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.descartar();
        return vista.getRespuesta();
    }

    @PostMapping("/logout")
    public RespuestaRest logout(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroJugador presenter = new PresenterTableroJugador(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session));
        presenter.cerrarSesion();
        sesionManagerWeb.cerrarSesionUsuario(session);
        return vista.getRespuesta();
    }
}
