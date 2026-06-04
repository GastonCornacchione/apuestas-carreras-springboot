package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

public class VistaRest implements Vista {

    private boolean ok;
    private Object datos;
    private String mensaje;

    @Override
    public void mostrar(Object datos) {
        this.ok = true;
        this.datos = datos;
        this.mensaje = null;
    }

    @Override
    public void mostrarError(String mensaje) {
        this.ok = false;
        this.datos = null;
        this.mensaje = mensaje;
    }

    public RespuestaRest getRespuesta() {
        return new RespuestaRest(ok, datos, mensaje);
    }
}
