package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios;

public class Administrador extends Usuario {

    public Administrador(String id, String nombreUsuario, String nombreCompleto) {
        super(id, nombreUsuario, nombreCompleto);
    }

    public Administrador(String id, String nombreUsuario, String nombreCompleto, String contrasenia) {
        super(id, nombreUsuario, nombreCompleto, contrasenia);
    }

    @Override
    public Administrador comoAdministrador() {
        return this;
    }
}
