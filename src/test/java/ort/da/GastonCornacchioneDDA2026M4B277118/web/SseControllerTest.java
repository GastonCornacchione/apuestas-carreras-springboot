package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.ConexionNavegador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SseControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private SesionManagerWeb sesionManagerWeb;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void conectarDevuelveTextEventStream() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/sse/conectar")
                .session(session)
                .accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(status().isOk())
                .andExpect(request().asyncStarted())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM));

        sesionManagerWeb.cerrarSesionUsuario(session);
    }

    @Test
    void logoutCierraConexionSse() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/admin/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("a1", "a1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        SesionUsuario sesionUsuario = sesionManagerWeb.obtenerSesionUsuario(session);
        ConexionNavegador conexion = sesionUsuario.obtenerConexionNavegador();
        conexion.conectar();

        mockMvc.perform(post("/admin/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        org.junit.jupiter.api.Assertions.assertFalse(conexion.estaConectada());
    }

    private String login(String nombreUsuario, String contrasenia) {
        return """
                {"nombreUsuario":"%s","contrasenia":"%s"}
                """.formatted(nombreUsuario, contrasenia);
    }
}
