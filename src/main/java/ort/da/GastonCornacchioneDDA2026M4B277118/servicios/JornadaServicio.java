package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Component;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.CarreraFinalizadaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.CarreraProximaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

@Component
public class JornadaServicio {

    public Jornada crearJornada(String id, String nombre, LocalDate fecha) {
        return new Jornada(id, nombre, fecha);
    }

    public void agregarCarrera(Jornada jornada, Carrera carrera) {
        jornada.agregarCarrera(carrera);
    }

    public Jornada obtenerJornadaActual(List<Jornada> jornadas) {
        List<Jornada> jornadasOrdenadas = ordenarJornadas(jornadas);
        LocalDate hoy = LocalDate.now();
        return jornadasOrdenadas.stream()
                .filter(jornada -> jornada.getFecha().isEqual(hoy))
                .findFirst()
                .or(() -> jornadasOrdenadas.stream()
                        .filter(jornada -> jornada.getFecha().isBefore(hoy))
                        .reduce((anterior, jornada) -> jornada))
                .orElseThrow(() -> new NegocioException("No hay jornadas definidas en el sistema"));
    }

    public Jornada obtenerJornadaAnterior(List<Jornada> jornadas, Jornada actual) {
        List<Jornada> jornadasOrdenadas = ordenarJornadas(jornadas);
        Jornada jornadaActual = actual != null ? actual : obtenerJornadaActual(jornadasOrdenadas);
        int indiceActual = jornadasOrdenadas.indexOf(jornadaActual);
        return indiceActual > 0 ? jornadasOrdenadas.get(indiceActual - 1) : null;
    }

    public Jornada obtenerJornadaSiguiente(List<Jornada> jornadas, Jornada actual) {
        List<Jornada> jornadasOrdenadas = ordenarJornadas(jornadas);
        Jornada jornadaActual = actual != null ? actual : obtenerJornadaActual(jornadasOrdenadas);
        int indiceActual = jornadasOrdenadas.indexOf(jornadaActual);
        return indiceActual >= 0 && indiceActual < jornadasOrdenadas.size() - 1
                ? jornadasOrdenadas.get(indiceActual + 1)
                : null;
    }

    public TableroAdministradorDTO construirTableroAdministrador(Jornada jornada) {
        if (jornada == null) {
            throw new NegocioException("No hay jornadas definidas en el sistema");
        }
        List<Carrera> carreras = jornada.getCarreras();
        double totalApostado = carreras.stream().mapToDouble(Carrera::calcularTotalApostado).sum();
        double totalPagado = carreras.stream().mapToDouble(Carrera::calcularTotalPagado).sum();
        double totalComisiones = carreras.stream().mapToDouble(Carrera::calcularTotalComisiones).sum();
        double balance = carreras.stream().mapToDouble(Carrera::calcularBalance).sum();
        List<CarreraFinalizadaDTO> carrerasFinalizadas = carrerasFinalizadas(carreras);
        List<CarreraProximaDTO> carrerasProximas = carrerasProximas(carreras);

        return new TableroAdministradorDTO(jornada.getFecha(), totalApostado, totalPagado,
                totalComisiones, balance, carreras.size(), carrerasFinalizadas.size(), carrerasProximas.size(),
                carrerasFinalizadas, carrerasProximas);
    }

    private List<Jornada> ordenarJornadas(List<Jornada> jornadas) {
        if (jornadas == null || jornadas.isEmpty()) {
            throw new NegocioException("No hay jornadas definidas en el sistema");
        }
        return jornadas.stream()
                .sorted(Comparator.comparing(Jornada::getFecha))
                .toList();
    }

    private List<CarreraFinalizadaDTO> carrerasFinalizadas(List<Carrera> carreras) {
        return IntStream.range(0, carreras.size())
                .filter(indice -> carreras.get(indice).estaFinalizada())
                .mapToObj(indice -> new CarreraFinalizadaDTO(indice + 1, carreras.get(indice)))
                .sorted(Comparator.comparingInt(CarreraFinalizadaDTO::getNumero).reversed())
                .toList();
    }

    private List<CarreraProximaDTO> carrerasProximas(List<Carrera> carreras) {
        return IntStream.range(0, carreras.size())
                .filter(indice -> !carreras.get(indice).estaFinalizada())
                .mapToObj(indice -> new CarreraProximaDTO(indice + 1, carreras.get(indice)))
                .toList();
    }
}
