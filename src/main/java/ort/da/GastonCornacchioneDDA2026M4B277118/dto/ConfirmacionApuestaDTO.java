package ort.da.GastonCornacchioneDDA2026M4B277118.dto;

public class ConfirmacionApuestaDTO {

    private final String id;
    private final String nombreCarrera;
    private final int numeroParticipante;
    private final String nombreCaballo;
    private final String nombreModalidad;
    private final double monto;
    private final double costo;
    private final double posiblePago;

    public ConfirmacionApuestaDTO(String id, String nombreCarrera, int numeroParticipante,
            String nombreCaballo, String nombreModalidad, double monto, double costo, double posiblePago) {
        this.id = id;
        this.nombreCarrera = nombreCarrera;
        this.numeroParticipante = numeroParticipante;
        this.nombreCaballo = nombreCaballo;
        this.nombreModalidad = nombreModalidad;
        this.monto = monto;
        this.costo = costo;
        this.posiblePago = posiblePago;
    }

    public String getId() {
        return id;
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

    public double getMonto() {
        return monto;
    }

    public double getCosto() {
        return costo;
    }

    public double getPosiblePago() {
        return posiblePago;
    }
}
