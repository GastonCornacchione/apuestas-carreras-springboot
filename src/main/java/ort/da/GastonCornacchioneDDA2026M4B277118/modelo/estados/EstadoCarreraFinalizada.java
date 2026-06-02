package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados;

public class EstadoCarreraFinalizada extends EstadoCarrera {

    public EstadoCarreraFinalizada() {
        super("Finalizada");
    }

    @Override
    public boolean estaFinalizada() {
        return true;
    }
}
