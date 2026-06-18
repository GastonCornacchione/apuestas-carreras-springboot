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
    void adminGestionCarreraMuestraFactorSinColumnaDeValidez() throws IOException {
        String js = leerScript("src/main/resources/static/js/admin-gestion-carrera.js");

        assertTrue(js.contains("formatearDividendo(participacion.factorDividendo)"));
        assertFalse(js.contains("participacion.dividendoValido ?"));
    }

    @Test
    void adminGestionCarreraActualizaEstadoAlProcesarSse() throws IOException {
        String js = leerScript("src/main/resources/static/js/admin-gestion-carrera.js");

        assertTrue(js.contains("CommandDispatcher.registerView(\"GestionCarreraAdmin\""));
        assertTrue(js.contains("ACTUALIZAR_GESTION_CARRERA: (carrera)"));
        assertTrue(js.contains("renderGestionCarrera(carrera)"));
        assertTrue(js.contains("estado.textContent = carrera.estado || \"-\""));
        assertTrue(js.contains("estado.className = `status-badge ${claseEstado(carrera.estado)}`"));
    }

    @Test
    void adminTableroMuestraAdministradorConEstiloClaroEnHeader() throws IOException {
        String html = leerScript("src/main/resources/static/admin-tablero.html");
        String css = leerScript("src/main/resources/static/css/styles.css");

        assertTrue(html.contains("class=\"admin-session\""));
        assertTrue(html.contains("id=\"nombre-administrador\""));
        assertFalse(html.contains("class=\"player-name\""));
        assertTrue(css.contains(".admin-session"));
        assertFalse(css.contains(".admin-session {\n    display: grid;\n    justify-items: end;\n    gap: 4px;\n    border: 1px solid #263443"));
    }

    @Test
    void commandDispatcherExponeApiDeVistasYProcesaComandos() throws IOException {
        String js = leerScript("src/main/resources/static/js/CommandDispatcher.js");
        String admin = leerScript("src/main/resources/static/js/admin-tablero.js");
        String sse = leerScript("src/main/resources/static/js/SSECommandDispatcher.js");

        assertTrue(js.contains("registerView"));
        assertTrue(js.contains("startView"));
        assertTrue(js.contains("submit"));
        assertTrue(js.contains("processCommands"));
        assertTrue(admin.contains("CommandDispatcher.registerView(\"TableroAdmin\""));
        assertTrue(admin.contains("CommandDispatcher.submit(\"/admin/tablero\", {}, \"GET\")"));
        assertTrue(sse.contains("this.commandDispatcher.processCommands(JSON.parse(event.data))"));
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
