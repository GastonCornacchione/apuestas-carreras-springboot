package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import java.io.IOException;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;

/**
 * Mantiene la conexion SSE activa de una sesion de usuario.
 * Si el navegador reconecta, la nueva conexion reemplaza a la anterior.
 */
public class ConexionNavegador {

    private static final long TIMEOUT_MS = 30 * 60 * 1000L;

    private SseEmitter emitter;

    public synchronized SseEmitter conectar() {
        cerrar();
        emitter = new SseEmitter(TIMEOUT_MS);
        SseEmitter actual = emitter;
        emitter.onCompletion(() -> limpiarSiActual(actual));
        emitter.onTimeout(() -> limpiarSiActual(actual));
        emitter.onError(error -> limpiarSiActual(actual));
        return emitter;
    }

    public synchronized void enviar(MensajeSSE mensaje) {
        if (emitter == null) {
            return;
        }
        try {
            emitter.send(SseEmitter.event().data(mensaje));
        } catch (IOException | IllegalStateException e) {
            cerrar();
        }
    }

    public synchronized void cerrar() {
        if (emitter == null) {
            return;
        }
        SseEmitter actual = emitter;
        limpiarSiActual(actual);
        try {
            actual.complete();
        } catch (IllegalStateException ignored) {
            // La conexion ya estaba cerrada por el contenedor.
        }
    }

    public synchronized boolean estaConectada() {
        return emitter != null;
    }

    synchronized void limpiarSiActual(SseEmitter actual) {
        if (emitter == actual) {
            emitter = null;
        }
    }
}
