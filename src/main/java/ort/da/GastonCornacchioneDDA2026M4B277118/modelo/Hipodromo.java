package ort.da.GastonCornacchioneDDA2026M4B277118.modelo;

import java.util.ArrayList;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.eventos.Observable;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;

public class Hipodromo extends Observable {

    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Jornada> jornadas = new ArrayList<>();

    public void agregarUsuario(Usuario usuario) {
        usuarios.add(usuario);
    }

    public void agregarJornada(Jornada jornada) {
        jornadas.add(jornada);
    }

    public List<Usuario> getUsuarios() {
        return List.copyOf(usuarios);
    }

    public List<Jornada> getJornadas() {
        return List.copyOf(jornadas);
    }
}
