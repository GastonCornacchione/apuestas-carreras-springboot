package ort.da.GastonCornacchioneDDA2026M4B277118.servicios;

import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.excepciones.NegocioException;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Hipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSuper;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadTriple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;

public class ServicioHipodromo {

    private final Hipodromo hipodromo;
    private final List<ModalidadApuesta> modalidades;

    public ServicioHipodromo() {
        this.hipodromo = new Hipodromo();
        this.modalidades = new ArrayList<>(List.of(new ModalidadSimple(), new ModalidadTriple(),
                new ModalidadSuper()));
    }

    public List<Usuario> getUsuarios() {
        return hipodromo.getUsuarios();
    }

    public List<Jornada> getJornadas() {
        return hipodromo.getJornadas();
    }

    public List<ModalidadApuesta> getModalidades() {
        return List.copyOf(modalidades);
    }

    public void agregarUsuario(Usuario usuario) {
        hipodromo.agregarUsuario(usuario);
    }

    public void agregarJornada(Jornada jornada) {
        hipodromo.agregarJornada(jornada);
    }

    public void agregarModalidad(ModalidadApuesta modalidad) {
        modalidades.add(modalidad);
    }

    public void definirPorcentajeComision(double porcentajeComision) {
        hipodromo.definirPorcentajeComision(porcentajeComision);
    }

    public double getPorcentajeComision() {
        return hipodromo.getPorcentajeComision();
    }

    public double calcularComision(double totalApostado) {
        return hipodromo.calcularComision(totalApostado);
    }

    public Carrera buscarCarrera(Jornada jornada, int numeroCarrera) {
        if (jornada == null || numeroCarrera < 1 || numeroCarrera > jornada.getCarreras().size()) {
            throw new NegocioException("No hay carrera seleccionada");
        }
        return jornada.getCarreras().get(numeroCarrera - 1);
    }

    public Usuario buscarUsuario(String nombreUsuario) {
        return getUsuarios().stream()
                .filter(usuario -> usuario.getNombreUsuario().equals(nombreUsuario))
                .findFirst()
                .orElseThrow(() -> new NegocioException("Acceso denegado"));
    }

    public ModalidadApuesta buscarModalidad(String nombreModalidad) {
        return modalidades.stream()
                .filter(modalidad -> modalidad.getNombre().equalsIgnoreCase(nombreModalidad))
                .findFirst()
                .orElseThrow(() -> new NegocioException("No existe modalidad con ese nombre"));
    }

    public List<Carrera> obtenerCarrerasApostables() {
        List<Carrera> carrerasApostables = getJornadas().stream()
                .flatMap(jornada -> jornada.getCarreras().stream())
                .filter(Carrera::admiteApuestas)
                .toList();
        if (carrerasApostables.isEmpty()) {
            throw new NegocioException("No hay carreras abiertas");
        }
        return carrerasApostables;
    }

    public List<Carrera> obtenerCarrerasNoFinalizadas() {
        return getJornadas().stream()
                .flatMap(jornada -> jornada.getCarreras().stream())
                .filter(carrera -> !carrera.estaFinalizada())
                .toList();
    }

    public Carrera buscarCarreraApostablePorNumero(int numeroCarrera) {
        List<Carrera> carrerasApostables = obtenerCarrerasApostables();
        if (numeroCarrera < 1 || numeroCarrera > carrerasApostables.size()) {
            throw new NegocioException("No hay carrera seleccionada");
        }
        return carrerasApostables.get(numeroCarrera - 1);
    }

    public Carrera buscarCarreraApostablePorId(String idCarrera) {
        if (idCarrera == null || idCarrera.isBlank()) {
            throw new NegocioException("No hay carrera seleccionada");
        }
        return obtenerCarrerasApostables().stream()
                .filter(carrera -> idCarrera.equals(carrera.getId()))
                .findFirst()
                .orElseThrow(() -> new NegocioException("No hay carrera seleccionada"));
    }

    public int buscarNumeroCarrera(Carrera carrera) {
        return getJornadas().stream()
                .filter(jornada -> jornada.getCarreras().contains(carrera))
                .mapToInt(jornada -> jornada.getCarreras().indexOf(carrera) + 1)
                .findFirst()
                .orElse(0);
    }
}
