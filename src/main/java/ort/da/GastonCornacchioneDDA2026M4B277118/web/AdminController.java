package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterLoginAdmin;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterGestionCarrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.PresenterTableroAdmin;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.RespuestaRest;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.VistaRest;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.AdminLoginRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.FinalizarCarreraRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.SeleccionCarreraRequest;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final Fachada fachada;
    private final SesionManagerWeb sesionManagerWeb;

    public AdminController(Fachada fachada, SesionManagerWeb sesionManagerWeb) {
        this.fachada = fachada;
        this.sesionManagerWeb = sesionManagerWeb;
    }

    @PostMapping("/login")
    public RespuestaRest login(@RequestBody AdminLoginRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterLoginAdmin presenter = new PresenterLoginAdmin(fachada, vista,
                sesionManagerWeb.obtenerSesionUsuario(session),
                (sesionUsuario, administrador) -> sesionManagerWeb.iniciarSesionAdministrador(session,
                        administrador));
        presenter.login(request.getNombreUsuario(), request.getContrasenia());
        return vista.getRespuesta();
    }

    @GetMapping("/tablero")
    public RespuestaRest tablero(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroAdmin presenter = presenterTableroAdmin(vista, session);
        presenter.cargarTablero();
        return vista.getRespuesta();
    }

    @PostMapping("/jornada/anterior")
    public RespuestaRest jornadaAnterior(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroAdmin presenter = presenterTableroAdmin(vista, session);
        presenter.retrocederJornada();
        return vista.getRespuesta();
    }

    @PostMapping("/jornada/siguiente")
    public RespuestaRest jornadaSiguiente(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroAdmin presenter = presenterTableroAdmin(vista, session);
        presenter.avanzarJornada();
        return vista.getRespuesta();
    }

    @PostMapping("/carrera/seleccionar")
    public RespuestaRest seleccionarCarrera(@RequestBody SeleccionCarreraRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroAdmin presenter = presenterTableroAdmin(vista, session);
        presenter.seleccionarCarrera(request.getIdCarrera());
        return vista.getRespuesta();
    }

    @GetMapping("/carrera")
    public RespuestaRest carrera(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterGestionCarrera presenter = presenterGestionCarrera(vista, session);
        presenter.cargarCarrera();
        return vista.getRespuesta();
    }

    @PostMapping("/carrera/abrir")
    public RespuestaRest abrirCarrera(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterGestionCarrera presenter = presenterGestionCarrera(vista, session);
        presenter.abrirCarrera();
        return vista.getRespuesta();
    }

    @PostMapping("/carrera/cerrar")
    public RespuestaRest cerrarCarrera(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterGestionCarrera presenter = presenterGestionCarrera(vista, session);
        presenter.cerrarCarrera();
        return vista.getRespuesta();
    }

    @PostMapping("/carrera/finalizar")
    public RespuestaRest finalizarCarrera(@RequestBody FinalizarCarreraRequest request, HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterGestionCarrera presenter = presenterGestionCarrera(vista, session);
        presenter.finalizarCarrera(request.getNumeroParticipanteGanador());
        return vista.getRespuesta();
    }

    @PostMapping("/logout")
    public RespuestaRest logout(HttpSession session) {
        VistaRest vista = new VistaRest();
        PresenterTableroAdmin presenter = presenterTableroAdmin(vista, session);
        presenter.logout();
        sesionManagerWeb.cerrarSesionUsuario(session);
        return vista.getRespuesta();
    }

    private PresenterTableroAdmin presenterTableroAdmin(VistaRest vista, HttpSession session) {
        SesionUsuario sesion = sesionManagerWeb.obtenerSesionUsuario(session);
        return sesion.registrarSuscripcionObservador(SesionUsuario.PRESENTER_TABLERO_ADMIN,
                new PresenterTableroAdmin(fachada, vista, sesion));
    }

    private PresenterGestionCarrera presenterGestionCarrera(VistaRest vista, HttpSession session) {
        SesionUsuario sesion = sesionManagerWeb.obtenerSesionUsuario(session);
        return sesion.registrarSuscripcionObservador(SesionUsuario.PRESENTER_GESTION_CARRERA,
                new PresenterGestionCarrera(fachada, vista, sesion));
    }
}
