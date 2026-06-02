package ort.da.GastonCornacchioneDDA2026M4B277118.fachada;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Hipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.ApuestaServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.CarreraServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.JornadaServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.UsuarioServicio;

public class Fachada {

    private final Hipodromo hipodromo;
    private final UsuarioServicio usuarioServicio;
    private final JornadaServicio jornadaServicio;
    private final CarreraServicio carreraServicio;
    private final ApuestaServicio apuestaServicio;
    private final SesionUsuario sesionUsuario;

    public Fachada() {
        this.hipodromo = new Hipodromo();
        this.usuarioServicio = new UsuarioServicio();
        this.jornadaServicio = new JornadaServicio();
        this.carreraServicio = new CarreraServicio();
        this.apuestaServicio = new ApuestaServicio();
        this.sesionUsuario = new SesionUsuario();
    }

    public Administrador registrarAdministrador(String id, String nombreUsuario, String nombreCompleto) {
        Administrador administrador = usuarioServicio.crearAdministrador(id, nombreUsuario, nombreCompleto);
        hipodromo.agregarUsuario(administrador);
        return administrador;
    }

    public Jugador registrarJugador(String id, String nombreUsuario, String nombreCompleto, BigDecimal saldoInicial) {
        Jugador jugador = usuarioServicio.crearJugador(id, nombreUsuario, nombreCompleto, saldoInicial);
        hipodromo.agregarUsuario(jugador);
        return jugador;
    }

    public Jornada crearJornada(String id, String nombre, LocalDate fecha) {
        Jornada jornada = jornadaServicio.crearJornada(id, nombre, fecha);
        hipodromo.agregarJornada(jornada);
        return jornada;
    }

    public Carrera crearCarrera(Jornada jornada, String id, String nombre, LocalDateTime fechaHora) {
        Carrera carrera = carreraServicio.crearCarrera(id, nombre, fechaHora);
        jornadaServicio.agregarCarrera(jornada, carrera);
        return carrera;
    }

    public Caballo crearCaballo(String id, String nombre) {
        return carreraServicio.crearCaballo(id, nombre);
    }

    public Participacion agregarParticipacion(Carrera carrera, int numero, Caballo caballo) {
        return carreraServicio.agregarParticipacion(carrera, numero, caballo);
    }

    public Dividendo agregarDividendo(Carrera carrera, ModalidadApuesta modalidad, BigDecimal factor) {
        return carreraServicio.agregarDividendo(carrera, modalidad, factor);
    }

    public Dividendo agregarDividendo(Carrera carrera, Participacion participacion,
            ModalidadApuesta modalidad, BigDecimal factor) {
        return carreraServicio.agregarDividendo(carrera, participacion, modalidad, factor);
    }

    public void abrirCarrera(Carrera carrera) {
        carreraServicio.abrir(carrera);
    }

    public void cerrarCarrera(Carrera carrera) {
        carreraServicio.cerrar(carrera);
    }

    public void finalizarCarrera(Carrera carrera, Participacion ganador) {
        carreraServicio.finalizar(carrera, ganador);
    }

    public void marcarDividendoValido(Carrera carrera, Dividendo dividendo) {
        carreraServicio.marcarDividendoValido(carrera, dividendo);
    }

    public void marcarDividendoInvalido(Carrera carrera, Dividendo dividendo) {
        carreraServicio.marcarDividendoInvalido(carrera, dividendo);
    }

    public Apuesta crearApuesta(String id, Jugador jugador, Carrera carrera, ModalidadApuesta modalidad,
            List<Participacion> selecciones, BigDecimal importe) {
        return apuestaServicio.crearApuesta(id, jugador, carrera, modalidad, selecciones, importe);
    }

    public void iniciarSesion(Usuario usuario) {
        sesionUsuario.iniciar(usuario);
    }

    public void cerrarSesion() {
        sesionUsuario.cerrar();
    }

    public Usuario requerirUsuarioActual() {
        return sesionUsuario.requerirUsuarioActual();
    }

    public Hipodromo getHipodromo() {
        return hipodromo;
    }

    public List<Usuario> getUsuarios() {
        return hipodromo.getUsuarios();
    }

    public List<Jornada> getJornadas() {
        return hipodromo.getJornadas();
    }
}
