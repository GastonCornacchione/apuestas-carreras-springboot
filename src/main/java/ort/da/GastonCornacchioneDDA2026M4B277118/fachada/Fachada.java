package ort.da.GastonCornacchioneDDA2026M4B277118.fachada;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroJugadorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Hipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSuper;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadTriple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.ApuestaServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.CarreraServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.JornadaServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.UsuarioServicio;

@Component
public class Fachada {

    private final Hipodromo hipodromo;
    private final UsuarioServicio usuarioServicio;
    private final JornadaServicio jornadaServicio;
    private final CarreraServicio carreraServicio;
    private final ApuestaServicio apuestaServicio;
    private final List<ModalidadApuesta> modalidades;

    public Fachada() {
        this.hipodromo = new Hipodromo();
        this.usuarioServicio = new UsuarioServicio();
        this.jornadaServicio = new JornadaServicio();
        this.carreraServicio = new CarreraServicio();
        this.apuestaServicio = new ApuestaServicio();
        this.modalidades = new ArrayList<>(List.of(new ModalidadSimple(), new ModalidadTriple(),
                new ModalidadSuper()));
    }

    public Administrador registrarAdministrador(String id, String nombreUsuario, String nombreCompleto) {
        Administrador administrador = usuarioServicio.crearAdministrador(id, nombreUsuario, nombreCompleto);
        hipodromo.agregarUsuario(administrador);
        return administrador;
    }

    public Administrador registrarAdministrador(String id, String nombreUsuario, String nombreCompleto,
            String contrasenia) {
        Administrador administrador = usuarioServicio.crearAdministrador(id, nombreUsuario, nombreCompleto,
                contrasenia);
        hipodromo.agregarUsuario(administrador);
        return administrador;
    }

    public Jugador registrarJugador(String id, String nombreUsuario, String nombreCompleto, BigDecimal saldoInicial) {
        Jugador jugador = usuarioServicio.crearJugador(id, nombreUsuario, nombreCompleto, saldoInicial);
        hipodromo.agregarUsuario(jugador);
        return jugador;
    }

    public Jugador registrarJugador(String id, String nombreUsuario, String nombreCompleto, String contrasenia,
            BigDecimal saldoInicial) {
        Jugador jugador = usuarioServicio.crearJugador(id, nombreUsuario, nombreCompleto, contrasenia, saldoInicial);
        hipodromo.agregarUsuario(jugador);
        return jugador;
    }

    public Administrador loginAdministrador(String nombreUsuario, String contrasenia) {
        return usuarioServicio.autenticarAdministrador(hipodromo.getUsuarios(), nombreUsuario, contrasenia);
    }

    public Jugador loginJugador(String nombreUsuario, String contrasenia) {
        return usuarioServicio.autenticarJugador(hipodromo.getUsuarios(), nombreUsuario, contrasenia);
    }

    public Jornada crearJornada(String id, String nombre, LocalDate fecha) {
        Jornada jornada = jornadaServicio.crearJornada(id, nombre, fecha);
        hipodromo.agregarJornada(jornada);
        return jornada;
    }

    public Carrera crearCarrera(Jornada jornada, String id, String nombre, LocalDateTime fechaHora) {
        Carrera carrera = carreraServicio.crearCarrera(id, nombre, fechaHora);
        carrera.definirPorcentajeComision(hipodromo.getPorcentajeComision());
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
        return jornadaServicio.obtenerJornadaActual(hipodromo.getJornadas());
    }

    public Jornada obtenerJornadaAnterior(Jornada actual) {
        return jornadaServicio.obtenerJornadaAnterior(hipodromo.getJornadas(), actual);
    }

    public Jornada obtenerJornadaSiguiente(Jornada actual) {
        return jornadaServicio.obtenerJornadaSiguiente(hipodromo.getJornadas(), actual);
    }

    public TableroJugadorDTO obtenerTableroJugador(Jugador jugador) {
        return apuestaServicio.construirTableroJugador(jugador, hipodromo.getJornadas(), modalidades);
    }

    public GestionCarreraDTO obtenerGestionCarrera(Carrera carrera) {
        return carreraServicio.construirGestionCarrera(carrera, buscarNumeroCarrera(carrera));
    }

    public Carrera buscarCarreraPorNumero(Jornada jornada, int numeroCarrera) {
        if (jornada == null || numeroCarrera < 1 || numeroCarrera > jornada.getCarreras().size()) {
            throw new NegocioException("No hay carrera seleccionada");
        }
        return jornada.getCarreras().get(numeroCarrera - 1);
    }

    public List<Carrera> obtenerCarrerasApostables() {
        List<Carrera> carrerasApostables = hipodromo.getJornadas().stream()
                .flatMap(jornada -> jornada.getCarreras().stream())
                .filter(Carrera::admiteApuestas)
                .toList();
        if (carrerasApostables.isEmpty()) {
            throw new NegocioException("No hay carreras abiertas");
        }
        return carrerasApostables;
    }

    public Carrera buscarCarreraApostablePorNumero(int numeroCarrera) {
        List<Carrera> carrerasApostables = obtenerCarrerasApostables();
        if (numeroCarrera < 1 || numeroCarrera > carrerasApostables.size()) {
            throw new NegocioException("No hay carrera seleccionada");
        }
        return carrerasApostables.get(numeroCarrera - 1);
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

    public Hipodromo getHipodromo() {
        return hipodromo;
    }

    public List<Usuario> getUsuarios() {
        return hipodromo.getUsuarios();
    }

    public List<Jornada> getJornadas() {
        return hipodromo.getJornadas();
    }

    public List<ModalidadApuesta> getModalidades() {
        return List.copyOf(modalidades);
    }

    public void definirPorcentajeComision(double porcentajeComision) {
        hipodromo.definirPorcentajeComision(porcentajeComision);
    }

    public void agregarModalidad(ModalidadApuesta modalidad) {
        modalidades.add(modalidad);
    }

    private ModalidadApuesta buscarModalidadPorNombre(String nombreModalidad) {
        return modalidades.stream()
                .filter(modalidad -> modalidad.getNombre().equalsIgnoreCase(nombreModalidad))
                .findFirst()
                .orElseThrow(() -> new NegocioException("No existe modalidad con ese nombre"));
    }

    private int buscarNumeroCarrera(Carrera carrera) {
        return hipodromo.getJornadas().stream()
                .filter(jornada -> jornada.getCarreras().contains(carrera))
                .mapToInt(jornada -> jornada.getCarreras().indexOf(carrera) + 1)
                .findFirst()
                .orElse(0);
    }
}
