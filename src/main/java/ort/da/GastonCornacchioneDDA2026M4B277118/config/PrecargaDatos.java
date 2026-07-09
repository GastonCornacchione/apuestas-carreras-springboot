package ort.da.GastonCornacchioneDDA2026M4B277118.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

@Component
public class PrecargaDatos implements CommandLineRunner {

    private final Fachada fachada;

    public PrecargaDatos(Fachada fachada) {
        this.fachada = fachada;
    }

    @Override
    public void run(String... args) {
        if (!fachada.getUsuarios().isEmpty() || !fachada.getJornadas().isEmpty()) {
            return;
        }
        fachada.definirPorcentajeComision(0.10);
        cargarUsuarios();
        cargarCarreras();
    }

    private void cargarUsuarios() {
        fachada.registrarAdministrador("A1", "a1", "Usuario Administrador", "a1");
        fachada.registrarAdministrador("A2", "a2", "Segundo Administrador", "a2");
        fachada.registrarJugador("J1", "j1", "Usuario Jugador", "j1", BigDecimal.valueOf(2000));
        fachada.registrarJugador("J2", "j2", "Segundo Jugador", "j2", BigDecimal.valueOf(100000));
    }

    private void cargarCarreras() {
        LocalDate hoy = LocalDate.now();
        Jornada jornadaActual = fachada.crearJornada("J-HOY", "Jornada actual", hoy);
        Jornada jornadaAnterior = fachada.crearJornada("J-ANT", "Jornada anterior", hoy.minusWeeks(1));
        Jornada jornadaFutura = fachada.crearJornada("J-FUT", "Jornada futura", hoy.plusWeeks(1));

        for (int i = 1; i <= 3; i++) {
            crearCarreraDefinida(jornadaActual, "C-HOY-" + i, "Carrera actual " + i,
                    hoy.atTime(LocalTime.of(14 + i, 0)));
        }

        Jugador apostador = fachada.loginJugador("j2", "j2");
        for (int i = 1; i <= 2; i++) {
            Carrera carrera = crearCarreraDefinida(jornadaAnterior, "C-ANT-" + i, "Carrera anterior " + i,
                    hoy.minusWeeks(1).atTime(LocalTime.of(15 + i, 0)));
            cerrarCarreraConApuestas(carrera, apostador);
        }

        crearCarreraDefinida(jornadaFutura, "C-FUT-1", "Carrera futura 1",
                hoy.plusWeeks(1).atTime(LocalTime.of(16, 0)));
    }

    private Carrera crearCarreraDefinida(Jornada jornada, String id, String nombre, LocalDateTime fechaHora) {
        Carrera carrera = fachada.crearCarrera(jornada, id, nombre, fechaHora);
        Caballo primerCaballo = fachada.crearCaballo(id + "-CAB-1", "Caballo " + id + " 1");
        Caballo segundoCaballo = fachada.crearCaballo(id + "-CAB-2", "Caballo " + id + " 2");
        Participacion primera = fachada.agregarParticipacion(carrera, 1, primerCaballo);
        Participacion segunda = fachada.agregarParticipacion(carrera, 2, segundoCaballo);
        ModalidadApuesta simple = modalidadSimple();
        fachada.agregarDividendo(carrera, primera, simple, BigDecimal.ZERO);
        fachada.agregarDividendo(carrera, segunda, simple, BigDecimal.ZERO);
        return carrera;
    }

    private void cerrarCarreraConApuestas(Carrera carrera, Jugador apostador) {
        fachada.abrirCarrera(carrera);
        fachada.crearApuesta(carrera.getId() + "-A1", apostador, carrera, modalidadSimple(),
                List.of(carrera.getParticipaciones().get(0)), BigDecimal.valueOf(100));
        fachada.crearApuesta(carrera.getId() + "-A2", apostador, carrera, modalidadSimple(),
                List.of(carrera.getParticipaciones().get(1)), BigDecimal.valueOf(100));
        fachada.cerrarCarrera(carrera);
    }

    private ModalidadApuesta modalidadSimple() {
        return fachada.getModalidades().stream()
                .filter(modalidad -> modalidad.getNombre().equalsIgnoreCase("Simple"))
                .findFirst()
                .orElseThrow(() -> new NegocioException("No existe modalidad con ese nombre"));
    }
}
