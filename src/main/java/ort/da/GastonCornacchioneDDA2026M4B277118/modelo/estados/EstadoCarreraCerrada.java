package ort.da.GastonCornacchioneDDA2026M4B277118.modelo.estados;

import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;

public class EstadoCarreraCerrada extends EstadoCarrera {

    public EstadoCarreraCerrada() {
        super("Cerrada");
    }

    @Override
    public EstadoCarrera finalizar(Carrera carrera, Participacion ganador) {
        if (ganador == null) {
            throw new NegocioException("Debe indicar el caballo ganador de la carrera");
        }
        carrera.asignarGanador(ganador);
        carrera.asignarFechaHoraFinalizacion(LocalDateTime.now());
        return new EstadoCarreraFinalizada();
    }
}
