package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class FrontendDividendosRenderingTest {

    @Test
    void jugadorTableroMuestraFactorInvalidoComoValorVisible() throws IOException {
        String js = leerScript("src/main/resources/static/js/jugador-tablero.js");
        String normalizado = js.replace("\r\n", "\n");

        assertTrue(js.contains("participacion.factorDividendo === null || participacion.factorDividendo === undefined"));
        assertTrue(js.contains("(No v\u00e1lido)"));
        assertFalse(normalizado.contains("if (!participacion.dividendoValido) {\n        return \"S/E\";\n    }"));
    }

    @Test
    void adminGestionCarreraMuestraFactorYValidezPorSeparado() throws IOException {
        String js = leerScript("src/main/resources/static/js/admin-gestion-carrera.js");

        assertTrue(js.contains("formatearDividendo(participacion.factorDividendo)"));
        assertTrue(js.contains("participacion.dividendoValido ?"));
    }

    @Test
    void jugadorTableroUsaIdCarreraComoValorDelSelect() throws IOException {
        String js = leerScript("src/main/resources/static/js/jugador-tablero.js");

        assertTrue(js.contains("opcion(obtenerIdCarrera(carrera), textoCarrera(carrera))"));
        assertTrue(js.contains("idCarrera: document.getElementById(\"carrera-select\").value"));
        assertFalse(js.contains("opcion(carrera.numero"));
        assertFalse(js.contains("idCarrera: Number(document.getElementById(\"carrera-select\").value"));
    }

    private String leerScript(String ruta) throws IOException {
        return Files.readString(Path.of(ruta), StandardCharsets.UTF_8);
    }
}
