package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

public class RespuestaRest {

    private final boolean ok;
    private final Object datos;
    private final String mensaje;

    public RespuestaRest(boolean ok, Object datos, String mensaje) {
        this.ok = ok;
        this.datos = datos;
        this.mensaje = mensaje;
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
}
