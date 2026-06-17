package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.AdminLoginRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.IniciarApuestaRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.JugadorLoginRequest;
import ort.da.GastonCornacchioneDDA2026M4B277118.web.dto.ConfirmarApuestaRequest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class WebLayerTest {

        private MockMvc mockMvc;

        @Autowired
        private org.springframework.web.context.WebApplicationContext wac;

    @Autowired
    private Fachada fachada;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
                // build MockMvc from web application context to avoid AutoConfigureMockMvc
                this.mockMvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(wac).build();

        // preparar datos mínimos: jornada, carrera abierta, participante y dividendo
        var j = fachada.crearJornada("J1", "Jornada 1", LocalDate.now());
        var c = fachada.crearCarrera(j, "C1", "Carrera 1", LocalDateTime.now().plusHours(1));
        var cab = fachada.crearCaballo("H1", "Rayo");
        var participacion = fachada.agregarParticipacion(c, 1, cab);
        var simple = fachada.getModalidades().stream()
                .filter(m -> m.getNombre().equalsIgnoreCase("Simple"))
                .findFirst()
                .orElseThrow();
        fachada.agregarDividendo(c, participacion, simple, BigDecimal.valueOf(2.0));
        fachada.abrirCarrera(c);
    }

    @Test
    void adminLoginSuccess() throws Exception {
        fachada.registrarAdministrador("A1", "admin", "Administrador", "secret");
        AdminLoginRequest req = new AdminLoginRequest();
        req.setNombreUsuario("admin");
        req.setContrasenia("secret");

        mockMvc.perform(post("/admin/login").contentType("application/json")
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreUsuario").value("admin"));
    }

    @Test
    void adminLoginFailure() throws Exception {
        fachada.registrarAdministrador("A2", "admin2", "Administrador2", "secret2");
        AdminLoginRequest req = new AdminLoginRequest();
        req.setNombreUsuario("admin2");
        req.setContrasenia("wrong");

        mockMvc.perform(post("/admin/login").contentType("application/json")
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false));
    }

    @Test
    void jugadorLoginAndTableroAndIniciarApuestaAndConfirmarIncorrecta() throws Exception {
        // registrar jugador con contraseña y saldo
        fachada.registrarJugador("U1", "jugador1", "Jugador Uno", "p1", BigDecimal.valueOf(1000));

        // login
        JugadorLoginRequest login = new JugadorLoginRequest();
        login.setNombreUsuario("jugador1");
        login.setContrasenia("p1");

        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/jugador/login").session(session).contentType("application/json")
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        // tablero
        mockMvc.perform(get("/jugador/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        // iniciar apuesta
        IniciarApuestaRequest iniciar = new IniciarApuestaRequest();
        iniciar.setIdCarrera("C1");
        iniciar.setNumeroParticipante(1);
        iniciar.setNombreModalidad("Simple");
        iniciar.setMonto(10.0);

        mockMvc.perform(post("/jugador/apuesta/iniciar").session(session).contentType("application/json")
                        .content(objectMapper.writeValueAsString(iniciar)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.id").exists());

        // confirmar con contraseña incorrecta
        ConfirmarApuestaRequest conf = new ConfirmarApuestaRequest();
        conf.setContrasenia("badpass");

        mockMvc.perform(post("/jugador/apuesta/confirmar").session(session).contentType("application/json")
                        .content(objectMapper.writeValueAsString(conf)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false));
    }

    @Test
    void sessionsAreIsolated() throws Exception {
        fachada.registrarJugador("U2", "j1", "J1", "p1", BigDecimal.valueOf(1000));
        fachada.registrarJugador("U3", "j2", "J2", "p2", BigDecimal.valueOf(1000));

        JugadorLoginRequest l1 = new JugadorLoginRequest();
        l1.setNombreUsuario("j1"); l1.setContrasenia("p1");
        JugadorLoginRequest l2 = new JugadorLoginRequest();
        l2.setNombreUsuario("j2"); l2.setContrasenia("p2");

        MockHttpSession s1 = new MockHttpSession();
        MockHttpSession s2 = new MockHttpSession();

        mockMvc.perform(post("/jugador/login").session(s1).contentType("application/json")
                        .content(objectMapper.writeValueAsString(l1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(post("/jugador/login").session(s2).contentType("application/json")
                        .content(objectMapper.writeValueAsString(l2)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true));

        // iniciar apuesta only in s1
        IniciarApuestaRequest iniciar = new IniciarApuestaRequest();
        iniciar.setIdCarrera("C1"); iniciar.setNumeroParticipante(1); iniciar.setNombreModalidad("Simple"); iniciar.setMonto(5.0);

        mockMvc.perform(post("/jugador/apuesta/iniciar").session(s1).contentType("application/json")
                        .content(objectMapper.writeValueAsString(iniciar)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true));

        // s2 should not have apuesta en curso -> confirmacion returns error
        mockMvc.perform(get("/jugador/apuesta/confirmacion").session(s2))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(false));
    }
}
