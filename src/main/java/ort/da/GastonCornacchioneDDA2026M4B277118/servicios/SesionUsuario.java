package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionBindingListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.ConexionNavegador;

public class SesionUsuario implements HttpSessionBindingListener {

    public static final String PRESENTER_TABLERO_ADMIN = "PRESENTER_TABLERO_ADMIN";
    public static final String PRESENTER_GESTION_CARRERA = "PRESENTER_GESTION_CARRERA";
    public static final String PRESENTER_TABLERO_JUGADOR = "PRESENTER_TABLERO_JUGADOR";
    public static final String PRESENTER_CONFIRMAR_APUESTA = "PRESENTER_CONFIRMAR_APUESTA";

    private Usuario usuarioActual;
    private Apuesta apuestaEnCurso;
    private Jornada jornadaSeleccionada;
    private Carrera carreraSeleccionada;
    private ConexionNavegador conexionNavegador;
    private final Map<String, SuscripcionObservador> suscripcionesObservadores = new HashMap<>();

    public void iniciar(Usuario usuario) {
        cerrarSuscripcionesObservadores();
        usuarioActual = usuario;
    }

    public void cerrar() {
        cerrarSuscripcionesObservadores();
        cerrarConexionNavegador();
        usuarioActual = null;
        apuestaEnCurso = null;
        jornadaSeleccionada = null;
        carreraSeleccionada = null;
    }

    public Optional<Usuario> getUsuarioActual() {
        return Optional.ofNullable(usuarioActual);
    }

    public Usuario requerirUsuarioActual() {
        return getUsuarioActual().orElseThrow(() -> new NegocioException("No hay un usuario con sesion iniciada."));
    }

    public Optional<Apuesta> getApuestaEnCurso() {
        return Optional.ofNullable(apuestaEnCurso);
    }

    public Apuesta requerirApuestaEnCurso() {
        return getApuestaEnCurso().orElseThrow(() -> new NegocioException("No hay apuesta en curso"));
    }

    public void setApuestaEnCurso(Apuesta apuestaEnCurso) {
        this.apuestaEnCurso = apuestaEnCurso;
    }

    public void limpiarApuestaEnCurso() {
        apuestaEnCurso = null;
    }

    public Optional<Jornada> getJornadaSeleccionada() {
        return Optional.ofNullable(jornadaSeleccionada);
    }

    public Jornada requerirJornadaSeleccionada() {
        return getJornadaSeleccionada()
                .orElseThrow(() -> new NegocioException("No hay jornadas definidas en el sistema"));
    }

    public void setJornadaSeleccionada(Jornada jornadaSeleccionada) {
        this.jornadaSeleccionada = jornadaSeleccionada;
    }

    public Optional<Carrera> getCarreraSeleccionada() {
        return Optional.ofNullable(carreraSeleccionada);
    }

    public Carrera requerirCarreraSeleccionada() {
        return getCarreraSeleccionada()
                .orElseThrow(() -> new NegocioException("No hay carrera seleccionada"));
    }

    public void setCarreraSeleccionada(Carrera carreraSeleccionada) {
        this.carreraSeleccionada = carreraSeleccionada;
    }

    public Optional<ConexionNavegador> getConexionNavegador() {
        return Optional.ofNullable(conexionNavegador);
    }

    public ConexionNavegador obtenerConexionNavegador() {
        if (conexionNavegador == null) {
            conexionNavegador = new ConexionNavegador();
        }
        return conexionNavegador;
    }

    public void setConexionNavegador(ConexionNavegador conexionNavegador) {
        cerrarConexionNavegador();
        this.conexionNavegador = conexionNavegador;
    }

    public void cerrarConexionNavegador() {
        if (conexionNavegador != null) {
            conexionNavegador.cerrar();
            conexionNavegador = null;
        }
    }

    public <T extends SuscripcionObservador> T registrarSuscripcionObservador(String clave, T suscripcion) {
        SuscripcionObservador anterior = suscripcionesObservadores.put(clave, suscripcion);
        if (anterior != null && anterior != suscripcion) {
            anterior.cerrar();
        }
        return suscripcion;
    }

    public void cerrarSuscripcionObservador(String clave) {
        SuscripcionObservador suscripcion = suscripcionesObservadores.remove(clave);
        if (suscripcion != null) {
            suscripcion.cerrar();
        }
    }

    public void cerrarSuscripcionesObservadores() {
        suscripcionesObservadores.values().forEach(SuscripcionObservador::cerrar);
        suscripcionesObservadores.clear();
    }

    @Override
    public void valueUnbound(HttpSessionBindingEvent event) {
        cerrar();
    }
}
