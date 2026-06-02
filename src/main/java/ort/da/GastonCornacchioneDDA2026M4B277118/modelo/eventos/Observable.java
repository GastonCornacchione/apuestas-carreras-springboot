package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {

    private final List<Observador> observadores = new ArrayList<>();

    public void agregarObservador(Observador observador) {
        observadores.add(observador);
    }

    public void quitarObservador(Observador observador) {
        observadores.remove(observador);
    }

    protected void notificar(Object evento) {
        List.copyOf(observadores).forEach(observador -> observador.actualizar(evento));
    }

    public List<Observador> getObservadores() {
        return List.copyOf(observadores);
    }
}
