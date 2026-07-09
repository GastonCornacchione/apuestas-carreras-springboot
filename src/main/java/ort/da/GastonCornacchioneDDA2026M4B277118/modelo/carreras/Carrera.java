package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Pago;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados.EstadoCarreraDefinida;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.EventoSistema;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observable;

public class Carrera extends Observable {

    private final String id;
    private final String nombre;
    private final LocalDateTime fechaHora;
    private EstadoCarrera estado;
    private Participacion ganador;
    private LocalDateTime fechaHoraFinalizacion;
    private final List<Participacion> participaciones = new ArrayList<>();
    private final List<Dividendo> dividendos = new ArrayList<>();
    private final List<Dividendo> dividendosFinales = new ArrayList<>();
    private final List<Apuesta> apuestas = new ArrayList<>();
    private final List<Pago> pagos = new ArrayList<>();
    private double porcentajeComision;

    public Carrera(String id, String nombre, LocalDateTime fechaHora) {
        this.id = id;
        this.nombre = nombre;
        this.fechaHora = fechaHora;
        this.estado = new EstadoCarreraDefinida();
    }

    public void agregarParticipacion(Participacion participacion) {
        participaciones.add(participacion);
    }

    public void agregarDividendo(Dividendo dividendo) {
        dividendos.add(dividendo);
        actualizarEstadoPorDividendos();
    }

    public void agregarDividendo(Participacion participacion, Dividendo dividendo) {
        participacion.asignarDividendo(dividendo);
        agregarDividendo(dividendo);
    }

    public Apuesta registrarApuesta(Apuesta apuesta) {
        validarApuesta(apuesta);
        apuesta.getJugador().debitar(apuesta.calcularCosto());
        agregarApuesta(apuesta);
        recalcularDividendos();
        actualizarEstadoPorDividendos();
        notificarEvento(EventoSistema.APUESTA_REGISTRADA);
        return apuesta;
    }

    public void marcarDividendoValido(Dividendo dividendo) {
        dividendo.marcarValido();
        actualizarEstadoPorDividendos();
    }

    public void marcarDividendoInvalido(Dividendo dividendo) {
        dividendo.marcarInvalido();
        actualizarEstadoPorDividendos();
    }

    public void abrir() {
        estado = estado.abrir(this);
        actualizarEstadoPorDividendos();
        notificarEvento(EventoSistema.CARRERA_ABIERTA);
    }

    public void cerrar() {
        estado = estado.cerrar(this);
        notificarEvento(EventoSistema.CARRERA_CERRADA);
    }

    public void finalizar(Participacion ganador) {
        estado = estado.finalizar(this, ganador);
        liquidarApuestasGanadoras();
        notificarEvento(EventoSistema.CARRERA_FINALIZADA);
    }

    public boolean permiteApuestas() {
        return estado.permiteApuestas();
    }

    public boolean admiteApuestas() {
        return permiteApuestas();
    }

    public boolean estaFinalizada() {
        return estado.estaFinalizada();
    }

    public boolean tieneTodosLosDividendosValidos() {
        return !dividendos.isEmpty() && dividendos.stream().allMatch(Dividendo::esValido);
    }

    public boolean tieneAlgunDividendoInvalido() {
        return dividendos.stream().anyMatch(dividendo -> !dividendo.esValido());
    }

    public void fijarDividendosFinales() {
        dividendosFinales.clear();
        dividendosFinales.addAll(dividendos.stream().map(Dividendo::copiar).toList());
        participaciones.forEach(Participacion::fijarDividendoFinal);
    }

    public void recalcularDividendos() {
        double totalApostado = calcularTotalApostado();
        double comision = calcularTotalComisiones();
        participaciones.forEach(participacion -> participacion.recalcularDividendo(totalApostado, comision));
        notificarEvento(EventoSistema.DIVIDENDOS_ACTUALIZADOS);
    }

    public double calcularTotalApostado() {
        return apuestas.stream().mapToDouble(Apuesta::getMonto).sum();
    }

    public double calcularTotalPagado() {
        return pagos.stream().mapToDouble(pago -> pago.getImporte().doubleValue()).sum();
    }

    public double calcularTotalComisiones() {
        return calcularTotalApostado() * porcentajeComision;
    }

    public double calcularBalance() {
        return calcularTotalApostado() - calcularTotalPagado();
    }

    public void definirComision(double comision) {
        this.porcentajeComision = comision;
    }

    public void definirPorcentajeComision(double porcentajeComision) {
        this.porcentajeComision = porcentajeComision;
    }

    public void asignarGanador(Participacion ganador) {
        this.ganador = ganador;
    }

    public void asignarFechaHoraFinalizacion(LocalDateTime fechaHoraFinalizacion) {
        this.fechaHoraFinalizacion = fechaHoraFinalizacion;
    }

    private void actualizarEstadoPorDividendos() {
        estado = estado.actualizarPorDividendos(this);
    }

    private void validarApuesta(Apuesta apuesta) {
        validarMonto(apuesta);
        validarPermiteApuestas();
        validarDividendo(apuesta);
        validarSaldo(apuesta);
    }

    private void validarMonto(Apuesta apuesta) {
        if (apuesta.getMonto() < 1) {
            throw new NegocioException("Monto inválido");
        }
    }

    private void validarPermiteApuestas() {
        if (!permiteApuestas()) {
            throw new NegocioException("Esta carrera ya no recibe apuestas");
        }
    }

    private void validarSaldo(Apuesta apuesta) {
        if (!apuesta.getJugador().tieneSaldoSuficiente(apuesta.calcularCosto())) {
            throw new NegocioException("Saldo insuficiente");
        }
    }

    private void validarDividendo(Apuesta apuesta) {
        apuesta.getParticipacion().validarDividendoDefinido();
    }

    private void agregarApuesta(Apuesta apuesta) {
        apuestas.add(apuesta);
        apuesta.getParticipacion().registrarApuesta(apuesta);
        apuesta.getJugador().agregarApuesta(apuesta);
    }

    private void liquidarApuestasGanadoras() {
        apuestas.stream().filter(Apuesta::esGanadora).forEach(this::pagar);
    }

    private void pagar(Apuesta apuesta) {
        Pago pago = crearPago(apuesta);
        apuesta.asociarPago(pago);
        apuesta.getJugador().acreditar(pago.getImporte().doubleValue());
        pagos.add(pago);
        notificar(new EventoSistema(EventoSistema.PAGO_REALIZADO, pago));
    }

    private Pago crearPago(Apuesta apuesta) {
        String idPago = "P" + (pagos.size() + 1);
        return new Pago(idPago, apuesta, BigDecimal.valueOf(apuesta.calcularPago()), LocalDateTime.now());
    }

    private void notificarEvento(String nombre) {
        notificar(new EventoSistema(nombre, this));
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoCarrera getEstado() {
        return estado;
    }

    public String getNombreEstado() {
        return estado.getNombre();
    }

    public Participacion getGanador() {
        return ganador;
    }

    public LocalDateTime getFechaHoraFinalizacion() {
        return fechaHoraFinalizacion;
    }

    public List<Participacion> getParticipaciones() {
        return List.copyOf(participaciones);
    }

    public int getCantidadParticipaciones() {
        return participaciones.size();
    }

    public List<Dividendo> getDividendos() {
        return List.copyOf(dividendos);
    }

    public List<Dividendo> getDividendosFinales() {
        return List.copyOf(dividendosFinales);
    }

    public List<Apuesta> getApuestas() {
        return List.copyOf(apuestas);
    }

    public List<Pago> getPagos() {
        return List.copyOf(pagos);
    }

    public double getComision() {
        return calcularTotalComisiones();
    }

    public double getPorcentajeComision() {
        return porcentajeComision;
    }
}
