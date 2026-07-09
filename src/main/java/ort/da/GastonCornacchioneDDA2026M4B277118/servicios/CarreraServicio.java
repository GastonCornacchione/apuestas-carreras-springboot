package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;

@Component
public class CarreraServicio {

    public Carrera crearCarrera(String id, String nombre, LocalDateTime fechaHora) {
        return new Carrera(id, nombre, fechaHora);
    }

    public Carrera crearCarrera(String id, String nombre, LocalDateTime fechaHora, double porcentajeComision) {
        Carrera carrera = crearCarrera(id, nombre, fechaHora);
        carrera.definirPorcentajeComision(porcentajeComision);
        return carrera;
    }

    public Caballo crearCaballo(String id, String nombre) {
        return new Caballo(id, nombre);
    }

    public Participacion agregarParticipacion(Carrera carrera, int numero, Caballo caballo) {
        Participacion participacion = new Participacion(numero, caballo);
        carrera.agregarParticipacion(participacion);
        return participacion;
    }

    public Dividendo agregarDividendo(Carrera carrera, ModalidadApuesta modalidad, BigDecimal factor) {
        Dividendo dividendo = new Dividendo(modalidad, factor);
        carrera.agregarDividendo(dividendo);
        return dividendo;
    }

    public Dividendo agregarDividendo(Carrera carrera, Participacion participacion,
            ModalidadApuesta modalidad, BigDecimal factor) {
        Dividendo dividendo = new Dividendo(modalidad, factor);
        carrera.agregarDividendo(participacion, dividendo);
        return dividendo;
    }

    public void abrirCarrera(Carrera carrera) {
        carrera.abrir();
    }

    public void cerrarCarrera(Carrera carrera) {
        carrera.cerrar();
    }

    public void finalizarCarrera(Carrera carrera, Participacion ganador) {
        carrera.finalizar(ganador);
    }

    public void finalizarCarrera(Carrera carrera, Integer numeroParticipanteGanador) {
        validarGanadorIndicado(numeroParticipanteGanador);
        finalizarCarrera(carrera, buscarParticipacionPorNumero(carrera, numeroParticipanteGanador));
    }

    public Participacion buscarParticipacionPorNumero(Carrera carrera, int numero) {
        return carrera.getParticipaciones().stream()
                .filter(participacion -> participacion.getNumero() == numero)
                .findFirst()
                .orElseThrow(() -> new NegocioException("No existe participante con ese numero"));
    }

    private void validarGanadorIndicado(Integer numeroParticipanteGanador) {
        if (numeroParticipanteGanador == null || numeroParticipanteGanador < 1) {
            throw new NegocioException("Debe indicar el caballo ganador de la carrera");
        }
    }

    public GestionCarreraDTO construirGestionCarrera(Carrera carrera) {
        return new GestionCarreraDTO(carrera);
    }

    public GestionCarreraDTO construirGestionCarrera(Carrera carrera, int numeroCarrera) {
        return new GestionCarreraDTO(numeroCarrera, carrera);
    }

    public void marcarDividendoValido(Carrera carrera, Dividendo dividendo) {
        carrera.marcarDividendoValido(dividendo);
    }

    public void marcarDividendoInvalido(Carrera carrera, Dividendo dividendo) {
        carrera.marcarDividendoInvalido(dividendo);
    }
}
