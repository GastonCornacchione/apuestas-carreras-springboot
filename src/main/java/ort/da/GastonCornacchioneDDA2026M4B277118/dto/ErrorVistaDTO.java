package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

public class ErrorVistaDTO {

    private final String elementId;
    private final String mensaje;

    public ErrorVistaDTO(String elementId, String mensaje) {
        this.elementId = elementId;
        this.mensaje = mensaje;
    }

    public String getElementId() {
        return elementId;
    }

    public String getMensaje() {
        return mensaje;
    }
}
