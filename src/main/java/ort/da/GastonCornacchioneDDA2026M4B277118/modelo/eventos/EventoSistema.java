package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos;

public class EventoSistema {

    public static final String CARRERA_ABIERTA = "CARRERA_ABIERTA";
    public static final String CARRERA_CERRADA = "CARRERA_CERRADA";
    public static final String CARRERA_FINALIZADA = "CARRERA_FINALIZADA";
    public static final String APUESTA_REGISTRADA = "APUESTA_REGISTRADA";
    public static final String DIVIDENDOS_ACTUALIZADOS = "DIVIDENDOS_ACTUALIZADOS";
    public static final String SALDO_ACTUALIZADO = "SALDO_ACTUALIZADO";
    public static final String PAGO_REALIZADO = "PAGO_REALIZADO";
    public static final String JORNADA_ACTUALIZADA = "JORNADA_ACTUALIZADA";

    private final String nombre;
    private final Object origen;

    public EventoSistema(String nombre, Object origen) {
        this.nombre = nombre;
        this.origen = origen;
    }

    public boolean es(String nombre) {
        return this.nombre.equals(nombre);
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return nombre;
    }

    public Object getOrigen() {
        return origen;
    }
}
