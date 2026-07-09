package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Component;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ApuestaJugadorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.CarreraApostableDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ModalidadDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroJugadorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

@Component
public class ApuestaServicio {

    private final UsuarioServicio usuarioServicio;

    public ApuestaServicio(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    public Apuesta crearApuesta(String id, Jugador jugador, Carrera carrera, ModalidadApuesta modalidad,
            List<Participacion> selecciones, BigDecimal importe) {
        Apuesta apuesta = new Apuesta(id, jugador, carrera, modalidad, selecciones, importe, LocalDateTime.now());
        return carrera.registrarApuesta(apuesta);
    }

    public Apuesta prepararApuesta(Jugador jugador, Carrera carrera, Participacion participacion,
            ModalidadApuesta modalidad, double monto) {
        return new Apuesta(generarId(carrera), jugador, carrera, participacion,
                modalidad, BigDecimal.valueOf(monto), LocalDateTime.now());
    }

    public ConfirmacionApuestaDTO construirConfirmacionApuesta(Apuesta apuestaEnCurso) {
        return construirConfirmacionApuesta(apuestaEnCurso, 0);
    }

    public ConfirmacionApuestaDTO construirConfirmacionApuesta(Apuesta apuestaEnCurso, int numeroCarrera) {
        validarApuestaEnCurso(apuestaEnCurso);
        Double dividendoActual = apuestaEnCurso.getParticipacion().obtenerFactorDividendoActualSiExiste();
        Double posiblePago = dividendoActual != null ? apuestaEnCurso.calcularPagoPotencial() : null;
        return new ConfirmacionApuestaDTO(apuestaEnCurso.getId(), numeroCarrera,
                apuestaEnCurso.getNombreCarrera(), apuestaEnCurso.getNumeroParticipante(),
                apuestaEnCurso.getNombreCaballo(), apuestaEnCurso.getNombreModalidad(),
                dividendoActual, apuestaEnCurso.getMonto(), apuestaEnCurso.calcularCosto(), posiblePago);
    }

    public ConfirmacionApuestaDTO iniciarApuesta(Jugador jugador, Carrera carrera, Participacion participacion,
            ModalidadApuesta modalidad, double monto) {
        return construirConfirmacionApuesta(prepararApuesta(jugador, carrera, participacion, modalidad, monto));
    }

    public void confirmarApuesta(Jugador jugador, Apuesta apuestaEnCurso, String contrasenia) {
        validarApuestaEnCurso(apuestaEnCurso);
        usuarioServicio.validarContrasenia(jugador, contrasenia);
        apuestaEnCurso.getCarrera().registrarApuesta(apuestaEnCurso);
    }

    public void cancelarApuesta(Apuesta apuestaEnCurso) {
        validarApuestaEnCurso(apuestaEnCurso);
    }

    public TableroJugadorDTO construirTableroJugador(Jugador jugador, List<Jornada> jornadas,
            List<ModalidadApuesta> modalidades) {
        List<CarreraApostableDTO> carrerasApostables = carrerasApostables(jornadas);
        List<ApuestaJugadorDTO> apuestas = apuestasOrdenadas(jugador, jornadas);
        double totalApostado = jugador.getApuestas().stream().mapToDouble(Apuesta::calcularCosto).sum();
        double totalGanado = jugador.getApuestas().stream()
                .map(Apuesta::getMontoCobrado)
                .filter(montoCobrado -> montoCobrado != null)
                .mapToDouble(Double::doubleValue)
                .sum();
        List<ModalidadDTO> modalidadesDisponibles = modalidades.stream()
                .map(ModalidadDTO::new)
                .toList();

        return new TableroJugadorDTO(jugador.getNombreCompleto(), jugador.getSaldoDisponible(),
                totalApostado, totalGanado, carrerasApostables, modalidadesDisponibles, apuestas);
    }

    private String generarId(Carrera carrera) {
        return "A" + (carrera.getApuestas().size() + 1);
    }

    private void validarApuestaEnCurso(Apuesta apuestaEnCurso) {
        if (apuestaEnCurso == null) {
            throw new NegocioException("No hay apuesta en curso");
        }
    }

    private List<CarreraApostableDTO> carrerasApostables(List<Jornada> jornadas) {
        return jornadas.stream()
                .flatMap(jornada -> IntStream.range(0, jornada.getCarreras().size())
                        .mapToObj(indice -> new CarreraConJornada(jornada, indice + 1,
                                jornada.getCarreras().get(indice))))
                .filter(carreraConJornada -> carreraConJornada.carrera().admiteApuestas())
                .map(carreraConJornada -> new CarreraApostableDTO(carreraConJornada.fechaJornada(),
                        carreraConJornada.numero(), carreraConJornada.carrera()))
                .toList();
    }

    private List<ApuestaJugadorDTO> apuestasOrdenadas(Jugador jugador, List<Jornada> jornadas) {
        return jugador.getApuestas().stream()
                .sorted(Comparator.comparing(Apuesta::getFechaHora).reversed())
                .map(apuesta -> new ApuestaJugadorDTO(fechaJornada(jornadas, apuesta.getCarrera()),
                        numeroCarrera(jornadas, apuesta.getCarrera()), apuesta, estatus(apuesta)))
                .toList();
    }

    private String estatus(Apuesta apuesta) {
        return apuesta.estaFinalizada() ? "Finalizada" : "Por correr";
    }

    private LocalDate fechaJornada(List<Jornada> jornadas, Carrera carrera) {
        return jornadas.stream()
                .filter(jornada -> jornada.getCarreras().contains(carrera))
                .map(Jornada::getFecha)
                .findFirst()
                .orElse(carrera.getFechaHora().toLocalDate());
    }

    private int numeroCarrera(List<Jornada> jornadas, Carrera carrera) {
        return jornadas.stream()
                .filter(jornada -> jornada.getCarreras().contains(carrera))
                .mapToInt(jornada -> jornada.getCarreras().indexOf(carrera) + 1)
                .findFirst()
                .orElse(0);
    }

    private record CarreraConJornada(Jornada jornada, int numero, Carrera carrera) {

        private LocalDate fechaJornada() {
            return jornada.getFecha();
        }
    }
}
