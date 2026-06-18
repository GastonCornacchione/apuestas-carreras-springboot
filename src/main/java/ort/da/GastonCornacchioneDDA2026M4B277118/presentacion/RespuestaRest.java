package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import java.util.Collection;
import java.util.List;

public class RespuestaRest {

    private final boolean ok;
    private final Object datos;
    private final String mensaje;
    private final Collection<Command> commands;

    public RespuestaRest(boolean ok, Object datos, String mensaje) {
        this(ok, datos, mensaje, List.of());
    }

    public RespuestaRest(boolean ok, Object datos, String mensaje, Collection<Command> commands) {
        this.ok = ok;
        this.datos = datos;
        this.mensaje = mensaje;
        this.commands = List.copyOf(commands);
    }

    public boolean isOk() {
        return ok;
    }

    public Object getDatos() {
        return datos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Collection<Command> getCommands() {
        return commands;
    }

    public RespuestaRest conComandos(Collection<Command> commands) {
        return new RespuestaRest(ok, datos, mensaje, commands);
    }
}
