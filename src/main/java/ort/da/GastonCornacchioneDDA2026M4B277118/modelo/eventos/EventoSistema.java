package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos;

import java.time.LocalDateTime;

public class EventoSistema {

    private final String tipo;
    private final Object origen;
    private final String mensaje;
    private final LocalDateTime momento;

    public EventoSistema(String tipo, Object origen, String mensaje, LocalDateTime momento) {
        this.tipo = tipo;
        this.origen = origen;
        this.mensaje = mensaje;
        this.momento = momento;
    }

    public String getTipo() {
        return tipo;
    }

    public Object getOrigen() {
        return origen;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getMomento() {
        return momento;
    }
}
