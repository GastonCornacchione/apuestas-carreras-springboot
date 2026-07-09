package ort.da.GastonCornacchioneDDA2026M4B277118;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.ApuestaServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.CarreraServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.JornadaServicio;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.ServicioHipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.UsuarioServicio;

public final class TestFachadas {

    private TestFachadas() {
    }

    public static Fachada nueva() {
        UsuarioServicio usuarioServicio = new UsuarioServicio();
        return new Fachada(usuarioServicio, new JornadaServicio(), new CarreraServicio(),
                new ApuestaServicio(usuarioServicio), new ServicioHipodromo());
    }
}
