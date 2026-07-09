package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

public class Apuesta {

    private final String id;
    private final Jugador jugador;
    private final Carrera carrera;
    private final Participacion participacion;
    private final ModalidadApuesta modalidad;
    private final BigDecimal importe;
    private final LocalDateTime fechaHora;
    private Pago pago;

    public Apuesta(String id, Jugador jugador, Carrera carrera, ModalidadApuesta modalidad,
            List<Participacion> selecciones, BigDecimal importe, LocalDateTime fechaHora) {
        validarSeleccionUnica(selecciones);
        this.id = id;
        this.jugador = jugador;
        this.carrera = carrera;
        this.participacion = selecciones.getFirst();
        this.modalidad = modalidad;
        this.importe = importe;
        this.fechaHora = fechaHora;
    }

    public Apuesta(String id, Jugador jugador, Carrera carrera, Participacion participacion,
            ModalidadApuesta modalidad, BigDecimal importe, LocalDateTime fechaHora) {
        this(id, jugador, carrera, modalidad, List.of(participacion), importe, fechaHora);
    }

    public void asociarPago(Pago pago) {
        this.pago = pago;
    }

    public double calcularCosto() {
        return modalidad.calcularCosto(this);
    }

    public double calcularPago() {
        return modalidad.calcularPago(this);
    }

    public double calcularPagoPotencial() {
        return modalidad.calcularPagoPotencial(this);
    }

    public boolean esGanadora() {
        return esGanadora(carrera.getGanador());
    }

    public boolean esGanadora(Participacion ganador) {
        return participacion == ganador;
    }

    public boolean estaFinalizada() {
        return carrera.estaFinalizada();
    }

    public String getNombreCarrera() {
        return carrera.getNombre();
    }

    public int getNumeroParticipante() {
        return participacion.getNumero();
    }

    public String getNombreCaballo() {
        return participacion.getCaballo().getNombre();
    }

    public String getNombreModalidad() {
        return modalidad.getNombre();
    }

    public Double getMontoCobrado() {
        return pago != null ? pago.getImporte().doubleValue() : null;
    }

    public Double getFactorDividendoFinal() {
        return participacion.obtenerFactorDividendoFinalSiExiste();
    }

    public String getId() {
        return id;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public Carrera getCarrera() {
        return carrera;
    }

    public ModalidadApuesta getModalidad() {
        return modalidad;
    }

    public Participacion getParticipacion() {
        return participacion;
    }

    public List<Participacion> getSelecciones() {
        return List.of(participacion);
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public double getMonto() {
        return importe.doubleValue();
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public Pago getPago() {
        return pago;
    }

    private void validarSeleccionUnica(List<Participacion> selecciones) {
        if (selecciones == null || selecciones.size() != 1 || selecciones.getFirst() == null) {
            throw new NegocioException("La apuesta debe tener exactamente una participacion");
        }
    }
}
