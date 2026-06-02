package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;

public class ApuestaServicio {

    public Apuesta crearApuesta(String id, Jugador jugador, Carrera carrera, ModalidadApuesta modalidad,
            List<Participacion> selecciones, BigDecimal importe) {
        Apuesta apuesta = new Apuesta(id, jugador, carrera, modalidad, selecciones, importe, LocalDateTime.now());
        return carrera.registrarApuesta(apuesta);
    }
}
