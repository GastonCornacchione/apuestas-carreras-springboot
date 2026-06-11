package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

public class MensajeSSE {

    public static final String ACTUALIZAR_TABLERO_ADMIN = "ACTUALIZAR_TABLERO_ADMIN";
    public static final String ACTUALIZAR_GESTION_CARRERA = "ACTUALIZAR_GESTION_CARRERA";
    public static final String ACTUALIZAR_TABLERO_JUGADOR = "ACTUALIZAR_TABLERO_JUGADOR";
    public static final String ACTUALIZAR_CONFIRMACION_APUESTA = "ACTUALIZAR_CONFIRMACION_APUESTA";

    private final String comando;
    private final Object datos;

    public MensajeSSE(String comando, Object datos) {
        this.comando = comando;
        this.datos = datos;
    }

    public String getComando() {
        return comando;
    }

    public Object getDatos() {
        return datos;
    }
}
