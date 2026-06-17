package ort.da.GastonCornacchioneDDA2026M4B277118.fachada;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroJugadorDTO;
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
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.ServicioHipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.UsuarioServicio;

@Component
public class Fachada {

    private final UsuarioServicio usuarioServicio;
    private final JornadaServicio jornadaServicio;
    private final CarreraServicio carreraServicio;
    private final ApuestaServicio apuestaServicio;
    private final ServicioHipodromo hipodromoServicio;

    public Fachada() {
        this.usuarioServicio = new UsuarioServicio();
        this.jornadaServicio = new JornadaServicio();
        this.carreraServicio = new CarreraServicio();
        this.apuestaServicio = new ApuestaServicio();
        this.hipodromoServicio = new ServicioHipodromo();
    }

    public Administrador registrarAdministrador(String id, String nombreUsuario, String nombreCompleto) {
        Administrador administrador = usuarioServicio.crearAdministrador(id, nombreUsuario, nombreCompleto);
        hipodromoServicio.agregarUsuario(administrador);
        return administrador;
    }

    public Administrador registrarAdministrador(String id, String nombreUsuario, String nombreCompleto,
            String contrasenia) {
        Administrador administrador = usuarioServicio.crearAdministrador(id, nombreUsuario, nombreCompleto,
                contrasenia);
        hipodromoServicio.agregarUsuario(administrador);
        return administrador;
    }

    public Jugador registrarJugador(String id, String nombreUsuario, String nombreCompleto, BigDecimal saldoInicial) {
        Jugador jugador = usuarioServicio.crearJugador(id, nombreUsuario, nombreCompleto, saldoInicial);
        hipodromoServicio.agregarUsuario(jugador);
        return jugador;
    }

    public Jugador registrarJugador(String id, String nombreUsuario, String nombreCompleto, String contrasenia,
            BigDecimal saldoInicial) {
        Jugador jugador = usuarioServicio.crearJugador(id, nombreUsuario, nombreCompleto, contrasenia, saldoInicial);
        hipodromoServicio.agregarUsuario(jugador);
        return jugador;
    }

    public Administrador loginAdministrador(String nombreUsuario, String contrasenia) {
        return usuarioServicio.autenticarAdministrador(hipodromoServicio.getUsuarios(), nombreUsuario, contrasenia);
    }

    public Jugador loginJugador(String nombreUsuario, String contrasenia) {
        return usuarioServicio.autenticarJugador(hipodromoServicio.getUsuarios(), nombreUsuario, contrasenia);
    }

    public Jornada crearJornada(String id, String nombre, LocalDate fecha) {
        Jornada jornada = jornadaServicio.crearJornada(id, nombre, fecha);
        hipodromoServicio.agregarJornada(jornada);
        return jornada;
    }

    public Carrera crearCarrera(Jornada jornada, String id, String nombre, LocalDateTime fechaHora) {
        Carrera carrera = carreraServicio.crearCarrera(id, nombre, fechaHora);
        carrera.definirPorcentajeComision(hipodromoServicio.getPorcentajeComision());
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

    public TableroAdministradorDTO obtenerTableroAdministrador(Jornada jornadaSeleccionada) {
        Jornada jornada = jornadaSeleccionada != null ? jornadaSeleccionada : obtenerJornadaActual();
        return jornadaServicio.construirTableroAdministrador(jornada);
    }

    public Jornada obtenerJornadaActual() {
        return jornadaServicio.obtenerJornadaActual(hipodromoServicio.getJornadas());
    }

    public Jornada obtenerJornadaAnterior(Jornada actual) {
        return jornadaServicio.obtenerJornadaAnterior(hipodromoServicio.getJornadas(), actual);
    }

    public Jornada obtenerJornadaSiguiente(Jornada actual) {
        return jornadaServicio.obtenerJornadaSiguiente(hipodromoServicio.getJornadas(), actual);
    }

    public TableroJugadorDTO obtenerTableroJugador(Jugador jugador) {
        return apuestaServicio.construirTableroJugador(jugador, hipodromoServicio.getJornadas(),
                hipodromoServicio.getModalidades());
    }

    public GestionCarreraDTO obtenerGestionCarrera(Carrera carrera) {
        return carreraServicio.construirGestionCarrera(carrera, buscarNumeroCarrera(carrera));
    }

    public Carrera buscarCarreraPorNumero(Jornada jornada, int numeroCarrera) {
        return hipodromoServicio.buscarCarrera(jornada, numeroCarrera);
    }

    public List<Carrera> obtenerCarrerasApostables() {
        return hipodromoServicio.obtenerCarrerasApostables();
    }

    public List<Carrera> obtenerCarrerasNoFinalizadas() {
        return hipodromoServicio.obtenerCarrerasNoFinalizadas();
    }

    public Carrera buscarCarreraApostablePorNumero(int numeroCarrera) {
        return hipodromoServicio.buscarCarreraApostablePorNumero(numeroCarrera);
    }

    public Carrera buscarCarreraApostablePorId(String idCarrera) {
        return hipodromoServicio.buscarCarreraApostablePorId(idCarrera);
    }

    public void abrirCarrera(Carrera carrera) {
        carreraServicio.abrirCarrera(carrera);
    }

    public void cerrarCarrera(Carrera carrera) {
        carreraServicio.cerrarCarrera(carrera);
    }

    public void finalizarCarrera(Carrera carrera, Participacion ganador) {
        carreraServicio.finalizarCarrera(carrera, ganador);
    }

    public void finalizarCarrera(Carrera carrera, int numeroParticipanteGanador) {
        Participacion ganador = carreraServicio.buscarParticipacionPorNumero(carrera, numeroParticipanteGanador);
        carreraServicio.finalizarCarrera(carrera, ganador);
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

    public ConfirmacionApuestaDTO iniciarApuesta(Jugador jugador, Carrera carrera, int numeroParticipante,
            String nombreModalidad, double monto) {
        return construirConfirmacionApuesta(prepararApuesta(jugador, carrera, numeroParticipante, nombreModalidad,
                monto));
    }

    public Apuesta prepararApuesta(Jugador jugador, Carrera carrera, int numeroParticipante,
            String nombreModalidad, double monto) {
        Participacion participacion = carreraServicio.buscarParticipacionPorNumero(carrera, numeroParticipante);
        ModalidadApuesta modalidad = buscarModalidadPorNombre(nombreModalidad);
        return apuestaServicio.prepararApuesta(jugador, carrera, participacion, modalidad, monto);
    }

    public ConfirmacionApuestaDTO construirConfirmacionApuesta(Apuesta apuestaEnCurso) {
        return apuestaServicio.construirConfirmacionApuesta(apuestaEnCurso,
                buscarNumeroCarrera(apuestaEnCurso.getCarrera()));
    }

    public void confirmarApuesta(Jugador jugador, Apuesta apuestaEnCurso, String contrasenia) {
        apuestaServicio.confirmarApuesta(jugador, apuestaEnCurso, contrasenia);
    }

    public void cancelarApuesta(Apuesta apuestaEnCurso) {
        apuestaServicio.cancelarApuesta(apuestaEnCurso);
    }

    public List<Usuario> getUsuarios() {
        return hipodromoServicio.getUsuarios();
    }

    public List<Jornada> getJornadas() {
        return hipodromoServicio.getJornadas();
    }

    public List<ModalidadApuesta> getModalidades() {
        return hipodromoServicio.getModalidades();
    }

    public void definirPorcentajeComision(double porcentajeComision) {
        hipodromoServicio.definirPorcentajeComision(porcentajeComision);
    }

    public double getPorcentajeComision() {
        return hipodromoServicio.getPorcentajeComision();
    }

    public double calcularComision(double totalApostado) {
        return hipodromoServicio.calcularComision(totalApostado);
    }

    public void agregarModalidad(ModalidadApuesta modalidad) {
        hipodromoServicio.agregarModalidad(modalidad);
    }

    private ModalidadApuesta buscarModalidadPorNombre(String nombreModalidad) {
        return hipodromoServicio.buscarModalidad(nombreModalidad);
    }

    private int buscarNumeroCarrera(Carrera carrera) {
        return hipodromoServicio.buscarNumeroCarrera(carrera);
    }
}
