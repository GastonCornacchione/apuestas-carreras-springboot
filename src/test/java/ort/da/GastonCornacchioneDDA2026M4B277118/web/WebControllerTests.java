package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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

import com.fasterxml.jackson.databind.ObjectMapper;

import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class WebControllerTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private Fachada fachada;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setupDomain() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        fachada.registrarAdministrador("admin-1", "admin", "Admin Uno", "password");
        fachada.registrarJugador("jugador-1", "jugador", "Jugador Uno", "password", BigDecimal.valueOf(1000));
        fachada.registrarJugador("jugador-2", "jugador2", "Jugador Dos", "password2", BigDecimal.valueOf(1000));

        Jornada jornada = fachada.crearJornada("j1", "Jornada Uno", LocalDate.now());
        Carrera carrera = fachada.crearCarrera(jornada, "c1", "Gran Premio", LocalDateTime.now().plusDays(1));
        Caballo caballo1 = fachada.crearCaballo("cab1", "Rayo");
        Caballo caballo2 = fachada.crearCaballo("cab2", "Trueno");
        var p1 = fachada.agregarParticipacion(carrera, 1, caballo1);
        var p2 = fachada.agregarParticipacion(carrera, 2, caballo2);
        var simple = fachada.getModalidades().stream().filter(m -> m.getNombre().equalsIgnoreCase("Simple")).findFirst().orElse(null);
        if (simple != null) {
            fachada.agregarDividendo(carrera, p1, simple, BigDecimal.valueOf(2.0));
            fachada.agregarDividendo(carrera, p2, simple, BigDecimal.valueOf(3.0));
        }
        fachada.abrirCarrera(carrera);
    }

    @Test
    void loginAdministradorCorrecto() throws Exception {
        String payload = objectMapper.writeValueAsString(new AdminLoginPayload("admin", "password"));

        mockMvc.perform(post("/admin/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreUsuario").value("admin"))
                .andExpect(jsonPath("$.datos.nombreCompleto").value("Admin Uno"))
                .andExpect(jsonPath("$.datos.rol").value("Administrador"))
                .andExpect(jsonPath("$.datos.observadores").doesNotExist())
                .andExpect(jsonPath("$.commands[0].id").value("navegar"))
                .andExpect(jsonPath("$.commands[0].parametro").value("admin-tablero.html"));
    }

    @Test
    void loginAdministradorIncorrecto() throws Exception {
        String payload = objectMapper.writeValueAsString(new AdminLoginPayload("admin", "wrong"));

        mockMvc.perform(post("/admin/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value("Acceso denegado"))
                .andExpect(jsonPath("$.commands[0].id").value("mostrar_error"))
                .andExpect(jsonPath("$.commands[0].parametro.elementId").value("login-error"));
    }

    @Test
    void loginJugadorCorrecto() throws Exception {
        String payload = objectMapper.writeValueAsString(new JugadorLoginPayload("jugador", "password"));

        mockMvc.perform(post("/jugador/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreUsuario").value("jugador"))
                .andExpect(jsonPath("$.datos.nombreCompleto").value("Jugador Uno"))
                .andExpect(jsonPath("$.datos.rol").value("Jugador"))
                .andExpect(jsonPath("$.datos.observadores").doesNotExist())
                .andExpect(jsonPath("$.datos.apuestas").doesNotExist())
                .andExpect(jsonPath("$.commands[0].id").value("navegar"))
                .andExpect(jsonPath("$.commands[0].parametro").value("jugador-tablero.html"));
    }

    @Test
    void seleccionarCarreraYConsultarGestionDevuelvenDtoPlano() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String loginPayload = objectMapper.writeValueAsString(new AdminLoginPayload("admin", "password"));

        mockMvc.perform(post("/admin/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(get("/admin/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        String seleccionarPayload = objectMapper.writeValueAsString(new SeleccionCarreraRequestPayload(1));

        mockMvc.perform(post("/admin/carrera/seleccionar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(seleccionarPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.numero").exists())
                .andExpect(jsonPath("$.datos.participaciones[0].numero").exists())
                .andExpect(jsonPath("$.datos.participaciones[0].nombreCaballo").exists())
                .andExpect(jsonPath("$.datos.participaciones[0].caballo").doesNotExist());

        mockMvc.perform(get("/admin/carrera").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.numero").exists())
                .andExpect(jsonPath("$.datos.participaciones[0].nombreCaballo").exists())
                .andExpect(jsonPath("$.datos.participaciones[0].caballo").doesNotExist());
    }

    @Test
    void tableroJugadorLuegoDeLogin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String loginPayload = objectMapper.writeValueAsString(new JugadorLoginPayload("jugador", "password"));

        mockMvc.perform(post("/jugador/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(get("/jugador/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreCompleto").value("Jugador Uno"))
                .andExpect(jsonPath("$.datos.carrerasDisponiblesParaApostar[0].idCarrera").value("c1"));
    }

    @Test
    void iniciarApuestaLuegoDeLogin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String loginPayload = objectMapper.writeValueAsString(new JugadorLoginPayload("jugador", "password"));

        mockMvc.perform(post("/jugador/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        String apuestaPayload = objectMapper.writeValueAsString(new IniciarApuestaPayload("c1", 1, "Simple", 100));

        mockMvc.perform(post("/jugador/apuesta/iniciar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(apuestaPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreCarrera").value("Gran Premio"))
                .andExpect(jsonPath("$.datos.costo").value(100.0))
                .andExpect(jsonPath("$.datos.carrera").doesNotExist())
                .andExpect(jsonPath("$.datos.jugador").doesNotExist());

        mockMvc.perform(get("/jugador/apuesta/confirmacion").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.numeroCarrera").value(1))
                .andExpect(jsonPath("$.datos.nombreCarrera").value("Gran Premio"))
                .andExpect(jsonPath("$.datos.apuesta").doesNotExist())
                .andExpect(jsonPath("$.datos.carrera").doesNotExist());
    }

    @Test
    void confirmarApuestaConContraseniaIncorrecta() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String loginPayload = objectMapper.writeValueAsString(new JugadorLoginPayload("jugador", "password"));

        mockMvc.perform(post("/jugador/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        String apuestaPayload = objectMapper.writeValueAsString(new IniciarApuestaPayload("c1", 1, "Simple", 100));

        mockMvc.perform(post("/jugador/apuesta/iniciar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(apuestaPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        String confirmPayload = objectMapper.writeValueAsString(new ConfirmarApuestaPayload("incorrecta"));

        mockMvc.perform(post("/jugador/apuesta/confirmar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(confirmPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value("Contraseña incorrecta"));
    }

    @Test
    void loginDeDosSesionesDistintasNoComparteSesionUsuario() throws Exception {
        MockHttpSession session1 = new MockHttpSession();
        MockHttpSession session2 = new MockHttpSession();

        String login1 = objectMapper.writeValueAsString(new JugadorLoginPayload("jugador", "password"));
        String login2 = objectMapper.writeValueAsString(new JugadorLoginPayload("jugador2", "password2"));

        mockMvc.perform(post("/jugador/login")
                .session(session1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(login1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(post("/jugador/login")
                .session(session2)
                .contentType(MediaType.APPLICATION_JSON)
                .content(login2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(get("/jugador/tablero").session(session1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreCompleto").value("Jugador Uno"));

        mockMvc.perform(get("/jugador/tablero").session(session2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.datos.nombreCompleto").value("Jugador Dos"));
    }

    private static class AdminLoginPayload {
        public String nombreUsuario;
        public String contrasenia;

        AdminLoginPayload(String nombreUsuario, String contrasenia) {
            this.nombreUsuario = nombreUsuario;
            this.contrasenia = contrasenia;
        }
    }

    private static class JugadorLoginPayload {
        public String nombreUsuario;
        public String contrasenia;

        JugadorLoginPayload(String nombreUsuario, String contrasenia) {
            this.nombreUsuario = nombreUsuario;
            this.contrasenia = contrasenia;
        }
    }

    private static class IniciarApuestaPayload {
        public String idCarrera;
        public int numeroParticipante;
        public String nombreModalidad;
        public double monto;

        IniciarApuestaPayload(String idCarrera, int numeroParticipante, String nombreModalidad, double monto) {
            this.idCarrera = idCarrera;
            this.numeroParticipante = numeroParticipante;
            this.nombreModalidad = nombreModalidad;
            this.monto = monto;
        }
    }

    private static class ConfirmarApuestaPayload {
        public String contrasenia;

        ConfirmarApuestaPayload(String contrasenia) {
            this.contrasenia = contrasenia;
        }
    }

    private static class SeleccionCarreraRequestPayload {
        public int idCarrera;

        SeleccionCarreraRequestPayload(int idCarrera) {
            this.idCarrera = idCarrera;
        }
    }
}
