package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

@RestController
@RequestMapping("/sse")
public class SseController {

    private final SesionManagerWeb sesionManagerWeb;

    public SseController(SesionManagerWeb sesionManagerWeb) {
        this.sesionManagerWeb = sesionManagerWeb;
    }

    @GetMapping(value = "/conectar", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter conectar(HttpSession session) {
        SesionUsuario sesionUsuario = sesionManagerWeb.obtenerSesionUsuario(session);
        return sesionUsuario.obtenerConexionNavegador().conectar();
    }
}
