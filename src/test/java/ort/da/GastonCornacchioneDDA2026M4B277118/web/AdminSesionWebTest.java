package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AdminSesionWebTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void adminSinSesionNoAccedeATableroNiGestion() throws Exception {
        mockMvc.perform(get("/admin/tablero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));

        mockMvc.perform(get("/admin/carrera"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));
    }

    @Test
    void adminDuplicadoNoPuedeLoguearseSimultaneamentePeroOtroAdminSi() throws Exception {
        MockHttpSession primeraSesion = new MockHttpSession();
        MockHttpSession segundaSesion = new MockHttpSession();

        mockMvc.perform(post("/admin/login")
                .session(primeraSesion)
                .contentType("application/json")
                .content(login("a1", "a1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(post("/admin/login")
                .session(segundaSesion)
                .contentType("application/json")
                .content(login("a1", "a1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"));

        mockMvc.perform(post("/admin/login")
                .session(segundaSesion)
                .contentType("application/json")
                .content(login("a2", "a2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    private String login(String nombreUsuario, String contrasenia) {
        return """
                {"nombreUsuario":"%s","contrasenia":"%s"}
                """.formatted(nombreUsuario, contrasenia);
    }
}
