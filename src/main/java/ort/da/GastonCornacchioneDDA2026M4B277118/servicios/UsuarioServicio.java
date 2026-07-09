package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;

@Component
public class UsuarioServicio {

    public Administrador crearAdministrador(String id, String nombreUsuario, String nombreCompleto) {
        return new Administrador(id, nombreUsuario, nombreCompleto);
    }

    public Administrador crearAdministrador(String id, String nombreUsuario, String nombreCompleto,
            String contrasenia) {
        return new Administrador(id, nombreUsuario, nombreCompleto, contrasenia);
    }

    public Jugador crearJugador(String id, String nombreUsuario, String nombreCompleto, BigDecimal saldoInicial) {
        return new Jugador(id, nombreUsuario, nombreCompleto, saldoInicial);
    }

    public Jugador crearJugador(String id, String nombreUsuario, String nombreCompleto,
            String contrasenia, BigDecimal saldoInicial) {
        return new Jugador(id, nombreUsuario, nombreCompleto, contrasenia, saldoInicial);
    }

    public Administrador autenticarAdministrador(List<Usuario> usuarios, String nombreUsuario, String contrasenia) {
        return autenticar(usuarios, nombreUsuario, contrasenia, Administrador.class);
    }

    public Jugador autenticarJugador(List<Usuario> usuarios, String nombreUsuario, String contrasenia) {
        return autenticar(usuarios, nombreUsuario, contrasenia, Jugador.class);
    }

    public void validarContrasenia(Usuario usuario, String contrasenia) {
        if (usuario == null || !usuario.tieneContrasenia(contrasenia)) {
            throw new NegocioException("Contraseña incorrecta");
        }
    }

    private <T extends Usuario> T autenticar(List<Usuario> usuarios, String nombreUsuario, String contrasenia,
            Class<T> tipoUsuario) {
        return usuarios.stream()
                .filter(tipoUsuario::isInstance)
                .map(tipoUsuario::cast)
                .filter(usuario -> coincideNombreUsuario(usuario, nombreUsuario))
                .filter(usuario -> usuario.tieneContrasenia(contrasenia))
                .findFirst()
                .orElseThrow(() -> new NegocioException("Acceso denegado"));
    }

    private boolean coincideNombreUsuario(Usuario usuario, String nombreUsuario) {
        return nombreUsuario != null && nombreUsuario.equals(usuario.getNombreUsuario());
    }
}
