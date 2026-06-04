package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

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

public class ApuestaServicio {

    private final UsuarioServicio usuarioServicio = new UsuarioServicio();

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
        validarApuestaEnCurso(apuestaEnCurso);
        return new ConfirmacionApuestaDTO(apuestaEnCurso.getId(), apuestaEnCurso.getCarrera().getNombre(),
                apuestaEnCurso.getParticipacion().getNumero(), apuestaEnCurso.getParticipacion().getCaballo().getNombre(),
                apuestaEnCurso.getModalidad().getNombre(), apuestaEnCurso.getMonto(), apuestaEnCurso.calcularCosto(),
                apuestaEnCurso.calcularPagoPotencial());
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
        if (carrerasApostables.isEmpty()) {
            throw new NegocioException("No hay carreras abiertas");
        }
        List<ApuestaJugadorDTO> apuestas = apuestasOrdenadas(jugador);
        double totalApostado = jugador.getApuestas().stream().mapToDouble(Apuesta::calcularCosto).sum();
        double totalGanado = jugador.getApuestas().stream()
                .filter(apuesta -> apuesta.getPago() != null)
                .mapToDouble(apuesta -> apuesta.getPago().getImporte().doubleValue())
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
                .flatMap(jornada -> jornada.getCarreras().stream())
                .filter(Carrera::admiteApuestas)
                .map(CarreraApostableDTO::new)
                .toList();
    }

    private List<ApuestaJugadorDTO> apuestasOrdenadas(Jugador jugador) {
        return jugador.getApuestas().stream()
                .sorted(Comparator.comparing(Apuesta::getFechaHora).reversed())
                .map(ApuestaJugadorDTO::new)
                .toList();
    }
}
