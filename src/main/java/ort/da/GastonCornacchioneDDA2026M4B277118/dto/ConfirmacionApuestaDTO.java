package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

public class ConfirmacionApuestaDTO {

    private final String id;
    private final int numeroCarrera;
    private final String nombreCarrera;
    private final int numeroParticipante;
    private final String nombreCaballo;
    private final String nombreModalidad;
    private final Double dividendoActual;
    private final double monto;
    private final double costo;
    private final Double posiblePago;

    public ConfirmacionApuestaDTO(String id, String nombreCarrera, int numeroParticipante,
            String nombreCaballo, String nombreModalidad, double monto, double costo, Double posiblePago) {
        this(id, 0, nombreCarrera, numeroParticipante, nombreCaballo, nombreModalidad, 0d, monto, costo,
                posiblePago);
    }

    public ConfirmacionApuestaDTO(String id, int numeroCarrera, String nombreCarrera, int numeroParticipante,
            String nombreCaballo, String nombreModalidad, Double dividendoActual, double monto, double costo,
            Double posiblePago) {
        this.id = id;
        this.numeroCarrera = numeroCarrera;
        this.nombreCarrera = nombreCarrera;
        this.numeroParticipante = numeroParticipante;
        this.nombreCaballo = nombreCaballo;
        this.nombreModalidad = nombreModalidad;
        this.dividendoActual = dividendoActual;
        this.monto = monto;
        this.costo = costo;
        this.posiblePago = posiblePago;
    }

    public String getId() {
        return id;
    }

    public int getNumeroCarrera() {
        return numeroCarrera;
    }

    public String getNombreCarrera() {
        return nombreCarrera;
    }

    public int getNumeroParticipante() {
        return numeroParticipante;
    }

    public String getNombreCaballo() {
        return nombreCaballo;
    }

    public String getNombreModalidad() {
        return nombreModalidad;
    }

    public Double getDividendoActual() {
        return dividendoActual;
    }

    public double getMonto() {
        return monto;
    }

    public double getCosto() {
        return costo;
    }

    public Double getPosiblePago() {
        return posiblePago;
    }
}
