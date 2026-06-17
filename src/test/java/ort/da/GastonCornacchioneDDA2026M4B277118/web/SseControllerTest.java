package ort.da.GastonCornacchioneDDA2026M4B277118.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.MensajeSSE;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroJugadorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Hipodromo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Pago;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadApuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Usuario;
import ort.da.GastonCornacchioneDDA2026M4B277118.presentacion.ConexionNavegador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SseControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private SesionManagerWeb sesionManagerWeb;

    @Autowired
    private Fachada fachada;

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
    void conectarYLuegoCargarTableroAdminDejaPresenterObservandoJornada() throws Exception {
        MockHttpSession session = new MockHttpSession();
        loginAdmin(session);

        mockMvc.perform(get("/sse/conectar")
                .session(session)
                .accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(status().isOk())
                .andExpect(request().asyncStarted());

        mockMvc.perform(get("/admin/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertEquals(1, fachada.obtenerJornadaActual().getObservadores().size());
        sesionManagerWeb.cerrarSesionUsuario(session);
    }

    @Test
    void jugadorConfirmaApuestaYEmiteSseParaTableroAdminYJugador() throws Exception {
        Carrera carrera = abrirPrimeraCarreraActual();
        MockHttpSession adminSession = new MockHttpSession();
        MockHttpSession jugadorSession = new MockHttpSession();
        ConexionCaptura conexionAdmin = new ConexionCaptura();
        ConexionCaptura conexionJugador = new ConexionCaptura();

        loginAdmin(adminSession);
        sesionManagerWeb.obtenerSesionUsuario(adminSession).setConexionNavegador(conexionAdmin);
        mockMvc.perform(get("/admin/tablero").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        loginJugador(jugadorSession);
        sesionManagerWeb.obtenerSesionUsuario(jugadorSession).setConexionNavegador(conexionJugador);
        mockMvc.perform(get("/jugador/tablero").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        iniciarApuesta(jugadorSession);
        confirmarApuesta(jugadorSession);

        assertTrue(conexionAdmin.tieneMensaje(MensajeSSE.ACTUALIZAR_TABLERO_ADMIN));
        assertTrue(conexionJugador.tieneMensaje(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR));
        assertTrue(conexionAdmin.datosDe(MensajeSSE.ACTUALIZAR_TABLERO_ADMIN) instanceof TableroAdministradorDTO);
        assertTrue(conexionJugador.datosDe(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR) instanceof TableroJugadorDTO);
        assertFalse(conexionAdmin.contieneEntidadDominio());
        assertFalse(conexionJugador.contieneEntidadDominio());
        assertEquals(1, carrera.getApuestas().size());
    }

    @Test
    void adminGestionCarreraRecibeSseCuandoJugadorApuestaEnEsaCarrera() throws Exception {
        Carrera carrera = abrirPrimeraCarreraActual();
        MockHttpSession adminSession = new MockHttpSession();
        MockHttpSession jugadorSession = new MockHttpSession();
        ConexionCaptura conexionAdmin = new ConexionCaptura();

        loginAdmin(adminSession);
        sesionManagerWeb.obtenerSesionUsuario(adminSession).setConexionNavegador(conexionAdmin);
        mockMvc.perform(get("/admin/tablero").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        seleccionarCarrera(adminSession, 1);
        mockMvc.perform(get("/admin/carrera").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        loginJugador(jugadorSession);
        mockMvc.perform(get("/jugador/tablero").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        iniciarApuesta(jugadorSession);
        confirmarApuesta(jugadorSession);

        esperarMensaje(conexionAdmin, MensajeSSE.ACTUALIZAR_GESTION_CARRERA);
        assertTrue(conexionAdmin.datosDe(MensajeSSE.ACTUALIZAR_GESTION_CARRERA) instanceof GestionCarreraDTO);
        GestionCarreraDTO gestion = (GestionCarreraDTO) conexionAdmin
                .datosDe(MensajeSSE.ACTUALIZAR_GESTION_CARRERA);
        assertEquals(100, gestion.getTotalApostado(), 0.001);
        assertFalse(gestion.getParticipaciones().isEmpty());
        assertEquals(1, gestion.getParticipaciones().getFirst().getCantidadApuestas());
        assertEquals(100, gestion.getParticipaciones().getFirst().getTotalApostado(), 0.001);
        assertTrue(gestion.getParticipaciones().getFirst().getFactorDividendo() > 0);
        assertFalse(conexionAdmin.contieneEntidadDominio());
        assertEquals(1, carrera.getApuestas().size());
    }

    @Test
    void adminGestionCarreraRecibeSseConEstadoEstableCuandoApuestaCompletaDividendosValidos() throws Exception {
        Carrera carrera = abrirPrimeraCarreraActual();
        ModalidadApuesta simple = fachada.getModalidades().stream()
                .filter(modalidad -> modalidad.getNombre().equalsIgnoreCase("Simple"))
                .findFirst()
                .orElseThrow();
        Jugador jugadorPrevio = fachada.loginJugador("j2", "j2");
        fachada.crearApuesta("A-PREV-ESTABLE", jugadorPrevio, carrera, simple,
                List.of(carrera.getParticipaciones().get(1)), BigDecimal.valueOf(100));
        MockHttpSession adminSession = new MockHttpSession();
        MockHttpSession jugadorSession = new MockHttpSession();
        ConexionCaptura conexionAdmin = new ConexionCaptura();

        loginAdmin(adminSession);
        sesionManagerWeb.obtenerSesionUsuario(adminSession).setConexionNavegador(conexionAdmin);
        mockMvc.perform(get("/admin/tablero").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        seleccionarCarrera(adminSession, 1);
        mockMvc.perform(get("/admin/carrera").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        loginJugador(jugadorSession);
        mockMvc.perform(get("/jugador/tablero").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        iniciarApuesta(jugadorSession);
        confirmarApuesta(jugadorSession);

        esperarMensaje(conexionAdmin, MensajeSSE.ACTUALIZAR_GESTION_CARRERA);
        GestionCarreraDTO gestion = (GestionCarreraDTO) conexionAdmin
                .datosDe(MensajeSSE.ACTUALIZAR_GESTION_CARRERA);
        assertEquals("Estable", gestion.getEstado());
        assertEquals(200, gestion.getTotalApostado(), 0.001);
        assertTrue(gestion.getParticipaciones().stream()
                .allMatch(participacion -> participacion.getCantidadApuestas() == 1));
    }

    @Test
    void jugadorTableroRecibeSseCuandoAdminAbreCarrera() throws Exception {
        MockHttpSession jugadorSession = new MockHttpSession();
        MockHttpSession adminSession = new MockHttpSession();
        ConexionCaptura conexionJugador = new ConexionCaptura();

        loginJugador(jugadorSession);
        sesionManagerWeb.obtenerSesionUsuario(jugadorSession).setConexionNavegador(conexionJugador);
        mockMvc.perform(get("/jugador/tablero").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        loginAdmin(adminSession);
        mockMvc.perform(get("/admin/tablero").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        seleccionarCarrera(adminSession, 1);
        mockMvc.perform(post("/admin/carrera/abrir").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertTrue(conexionJugador.tieneMensaje(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR));
        TableroJugadorDTO tablero = (TableroJugadorDTO) conexionJugador
                .datosDe(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR);
        assertFalse(tablero.getCarrerasDisponiblesParaApostar().isEmpty());
        assertFalse(conexionJugador.contieneEntidadDominio());
    }

    @Test
    void jugadorTableroRecibeSseCuandoAdminCierraYFinalizaCarrera() throws Exception {
        Carrera carrera = abrirPrimeraCarreraActual();
        marcarDividendosValidos(carrera);
        MockHttpSession jugadorSession = new MockHttpSession();
        MockHttpSession adminSession = new MockHttpSession();
        ConexionCaptura conexionJugador = new ConexionCaptura();

        loginJugador(jugadorSession);
        sesionManagerWeb.obtenerSesionUsuario(jugadorSession).setConexionNavegador(conexionJugador);
        mockMvc.perform(get("/jugador/tablero").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        loginAdmin(adminSession);
        mockMvc.perform(get("/admin/tablero").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        seleccionarCarrera(adminSession, 1);
        mockMvc.perform(get("/admin/carrera").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        conexionJugador.limpiar();
        mockMvc.perform(post("/admin/carrera/cerrar").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertTrue(conexionJugador.tieneMensaje(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR));

        conexionJugador.limpiar();
        mockMvc.perform(post("/admin/carrera/finalizar")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"numeroParticipanteGanador":1}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertTrue(conexionJugador.tieneMensaje(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR));
        assertTrue(conexionJugador.datosDe(MensajeSSE.ACTUALIZAR_TABLERO_JUGADOR) instanceof TableroJugadorDTO);
        assertFalse(conexionJugador.contieneEntidadDominio());
    }

    @Test
    void confirmacionApuestaRecibeSseCuandoCambianDividendosDeLaCarrera() throws Exception {
        Carrera carrera = abrirPrimeraCarreraActual();
        MockHttpSession jugadorSession = new MockHttpSession();
        ConexionCaptura conexionJugador = new ConexionCaptura();

        loginJugador(jugadorSession);
        sesionManagerWeb.obtenerSesionUsuario(jugadorSession).setConexionNavegador(conexionJugador);
        mockMvc.perform(get("/jugador/tablero").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        iniciarApuesta(jugadorSession);
        mockMvc.perform(get("/jugador/apuesta/confirmacion").session(jugadorSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        conexionJugador.limpiar();
        Jugador segundoJugador = fachada.loginJugador("j2", "j2");
        ModalidadApuesta simple = fachada.getModalidades().stream()
                .filter(modalidad -> modalidad.getNombre().equalsIgnoreCase("Simple"))
                .findFirst()
                .orElseThrow();
        fachada.crearApuesta("A-externa", segundoJugador, carrera, simple,
                List.of(carrera.getParticipaciones().getFirst()), java.math.BigDecimal.valueOf(100));

        assertTrue(conexionJugador.tieneMensaje(MensajeSSE.ACTUALIZAR_CONFIRMACION_APUESTA));
        assertTrue(conexionJugador.datosDe(MensajeSSE.ACTUALIZAR_CONFIRMACION_APUESTA)
                instanceof ConfirmacionApuestaDTO);
        assertFalse(conexionJugador.contieneEntidadDominio());
    }

    @Test
    void cargarTableroAdminVariasVecesNoDuplicaObservadores() throws Exception {
        MockHttpSession session = new MockHttpSession();
        loginAdmin(session);

        mockMvc.perform(get("/admin/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
        mockMvc.perform(get("/admin/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertEquals(1, fachada.obtenerJornadaActual().getObservadores().size());
    }

    @Test
    void cambiarCarreraEnGestionDesuscribeCarreraAnterior() throws Exception {
        MockHttpSession session = new MockHttpSession();
        loginAdmin(session);
        mockMvc.perform(get("/admin/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        Jornada actual = fachada.obtenerJornadaActual();
        Carrera primera = actual.getCarreras().get(0);
        Carrera segunda = actual.getCarreras().get(1);
        int observadoresBasePrimera = primera.getObservadores().size();
        int observadoresBaseSegunda = segunda.getObservadores().size();

        seleccionarCarrera(session, 1);
        mockMvc.perform(get("/admin/carrera").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertEquals(observadoresBasePrimera + 1, primera.getObservadores().size());

        seleccionarCarrera(session, 2);
        mockMvc.perform(get("/admin/carrera").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertEquals(observadoresBasePrimera, primera.getObservadores().size());
        assertEquals(observadoresBaseSegunda + 1, segunda.getObservadores().size());
    }

    @Test
    void logoutCierraConexionSse() throws Exception {
        MockHttpSession session = new MockHttpSession();

        loginAdmin(session);
        mockMvc.perform(get("/admin/tablero").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        SesionUsuario sesionUsuario = sesionManagerWeb.obtenerSesionUsuario(session);
        ConexionNavegador conexion = sesionUsuario.obtenerConexionNavegador();
        conexion.conectar();
        Jornada actual = fachada.obtenerJornadaActual();
        assertEquals(1, actual.getObservadores().size());

        mockMvc.perform(post("/admin/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        assertFalse(conexion.estaConectada());
        assertEquals(0, actual.getObservadores().size());
    }

    private Carrera abrirPrimeraCarreraActual() {
        Carrera carrera = fachada.obtenerJornadaActual().getCarreras().getFirst();
        if (!carrera.admiteApuestas()) {
            fachada.abrirCarrera(carrera);
        }
        return carrera;
    }

    private void marcarDividendosValidos(Carrera carrera) {
        ModalidadApuesta simple = fachada.getModalidades().stream()
                .filter(modalidad -> modalidad.getNombre().equalsIgnoreCase("Simple"))
                .findFirst()
                .orElseThrow();
        carrera.getParticipaciones().stream()
                .filter(participacion -> participacion.calcularCantidadApuestas() == 0)
                .forEach(participacion -> {
                    Jugador jugador = fachada.registrarJugador("J-SSE-" + carrera.getId() + "-"
                            + participacion.getNumero(),
                            "jugador-sse-" + carrera.getId() + "-" + participacion.getNumero(),
                            "Jugador SSE " + participacion.getNumero(), "ok", BigDecimal.valueOf(1000));
                    fachada.crearApuesta("A-SSE-" + carrera.getId() + "-" + participacion.getNumero(),
                            jugador, carrera, simple, List.of(participacion), BigDecimal.valueOf(100));
                });
    }

    private void loginAdmin(MockHttpSession session) throws Exception {
        mockMvc.perform(post("/admin/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("a1", "a1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    private void loginJugador(MockHttpSession session) throws Exception {
        mockMvc.perform(post("/jugador/login")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("j1", "j1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    private void iniciarApuesta(MockHttpSession session) throws Exception {
        String idCarrera = fachada.obtenerCarrerasApostables().getFirst().getId();
        mockMvc.perform(post("/jugador/apuesta/iniciar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"idCarrera":"%s","numeroParticipante":1,"nombreModalidad":"Simple","monto":100}
                        """.formatted(idCarrera)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    private void confirmarApuesta(MockHttpSession session) throws Exception {
        mockMvc.perform(post("/jugador/apuesta/confirmar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"contrasenia":"j1"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    private void seleccionarCarrera(MockHttpSession session, int idCarrera) throws Exception {
        mockMvc.perform(post("/admin/carrera/seleccionar")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"idCarrera":%d}
                        """.formatted(idCarrera)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    private void esperarMensaje(ConexionCaptura conexion, String comando) throws InterruptedException {
        long limite = System.currentTimeMillis() + 1000;
        while (!conexion.tieneMensaje(comando) && System.currentTimeMillis() < limite) {
            Thread.sleep(20);
        }
        assertTrue(conexion.tieneMensaje(comando));
    }

    private String login(String nombreUsuario, String contrasenia) {
        return """
                {"nombreUsuario":"%s","contrasenia":"%s"}
                """.formatted(nombreUsuario, contrasenia);
    }

    private static class ConexionCaptura extends ConexionNavegador {

        private final List<MensajeSSE> mensajes = Collections.synchronizedList(new ArrayList<>());

        @Override
        public void enviar(MensajeSSE mensaje) {
            mensajes.add(mensaje);
        }

        private boolean tieneMensaje(String comando) {
            synchronized (mensajes) {
                return mensajes.stream().anyMatch(mensaje -> mensaje.getComando().equals(comando));
            }
        }

        private Object datosDe(String comando) {
            synchronized (mensajes) {
                return mensajes.stream()
                        .filter(mensaje -> mensaje.getComando().equals(comando))
                        .reduce((anterior, actual) -> actual)
                        .map(MensajeSSE::getDatos)
                        .orElse(null);
            }
        }

        private void limpiar() {
            synchronized (mensajes) {
                mensajes.clear();
            }
        }

        private boolean contieneEntidadDominio() {
            synchronized (mensajes) {
                return mensajes.stream()
                        .map(MensajeSSE::getDatos)
                        .anyMatch(this::esEntidadDominio);
            }
        }

        private boolean esEntidadDominio(Object objeto) {
            return objeto instanceof Hipodromo
                    || objeto instanceof Jornada
                    || objeto instanceof Carrera
                    || objeto instanceof Participacion
                    || objeto instanceof Apuesta
                    || objeto instanceof Jugador
                    || objeto instanceof Administrador
                    || objeto instanceof Usuario
                    || objeto instanceof Pago
                    || objeto instanceof Dividendo
                    || objeto instanceof Caballo;
        }
    }
}
