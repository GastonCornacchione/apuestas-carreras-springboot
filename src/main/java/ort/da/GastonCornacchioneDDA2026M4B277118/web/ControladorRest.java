package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import java.util.Collection;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ErrorVistaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.Command;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.RespuestaRest;

public abstract class ControladorRest {

    protected RespuestaRest responder(RespuestaRest respuesta, String comandoOk, String elementoError) {
        return responder(respuesta, List.of(comando(comandoOk, respuesta.getDatos())), elementoError);
    }

    protected RespuestaRest responder(RespuestaRest respuesta, Collection<Command> comandosOk,
            String elementoError) {
        if (respuesta.isOk()) {
            return respuesta.conComandos(comandosOk);
        }
        return error(respuesta, elementoError);
    }

    protected RespuestaRest navegarSiOk(RespuestaRest respuesta, String destino, String elementoError) {
        return responder(respuesta, List.of(comando("navegar", destino)), elementoError);
    }

    protected Command comando(String id, Object parametro) {
        return new Command(id, parametro);
    }

    protected List<Command> comandos(Command... comandos) {
        return List.of(comandos);
    }

    private RespuestaRest error(RespuestaRest respuesta, String elementoError) {
        return respuesta.conComandos(List.of(comando("mostrar_error",
                new ErrorVistaDTO(elementoError, mensajeError(respuesta)))));
    }

    private String mensajeError(RespuestaRest respuesta) {
        return respuesta.getMensaje() != null ? respuesta.getMensaje() : "Ocurrio un error";
    }
}
