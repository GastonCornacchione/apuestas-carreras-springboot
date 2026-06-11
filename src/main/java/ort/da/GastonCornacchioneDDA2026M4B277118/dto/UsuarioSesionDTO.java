package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

public class UsuarioSesionDTO {

    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String rol;

    public UsuarioSesionDTO(String nombreUsuario, String nombreCompleto, String rol) {
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getRol() {
        return rol;
    }
}
