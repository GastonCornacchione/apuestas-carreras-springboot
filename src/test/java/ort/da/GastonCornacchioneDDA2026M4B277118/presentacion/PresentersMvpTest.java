package ort.da.GastonCornacchioneDDA2026M4B277118.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ort.da.GastonCornacchioneDDA2026M4B277118.dto.ConfirmacionApuestaDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.GestionCarreraDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.TableroAdministradorDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.dto.UsuarioSesionDTO;
import ort.da.GastonCornacchioneDDA2026M4B277118.fachada.Fachada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.Jornada;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.apuestas.Apuesta;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Caballo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Carrera;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Dividendo;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.carreras.Participacion;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.modalidades.ModalidadSimple;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Administrador;
import ort.da.GastonCornacchioneDDA2026M4B277118.modelo.usuarios.Jugador;
import ort.da.GastonCornacchioneDDA2026M4B277118.servicios.SesionUsuario;

class PresentersMvpTest {

    @Test
    void presenterLoginAdminGuardaUsuarioEnSesion() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Administrador administrador = fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok");

        new PresenterLoginAdmin(fachada, vista, sesion).login("admin", "ok");

        assertSame(administrador, sesion.requerirUsuarioActual());
        assertInstanceOf(UsuarioSesionDTO.class, vista.ultimoDato);
        UsuarioSesionDTO dto = (UsuarioSesionDTO) vista.ultimoDato;
        assertEquals("admin", dto.getNombreUsuario());
        assertEquals("Admin Uno", dto.getNombreCompleto());
        assertEquals("Administrador", dto.getRol());
    }

    @Test
    void presenterLoginJugadorGuardaUsuarioEnSesion() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));

        new PresenterLoginJugador(fachada, vista, sesion).login("jugador", "ok");

        assertSame(jugador, sesion.requerirUsuarioActual());
        assertInstanceOf(UsuarioSesionDTO.class, vista.ultimoDato);
        UsuarioSesionDTO dto = (UsuarioSesionDTO) vista.ultimoDato;
        assertEquals("jugador", dto.getNombreUsuario());
        assertEquals("Jugador Uno", dto.getNombreCompleto());
        assertEquals("Jugador", dto.getRol());
    }

    @Test
    void presenterTableroAdminCargaTablero() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Administrador administrador = fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok");
        sesion.iniciar(administrador);
        fachada.crearJornada("J1", "Jornada", LocalDate.now());

        new PresenterTableroAdmin(fachada, vista, sesion).cargarTablero();

        assertInstanceOf(TableroAdministradorDTO.class, vista.ultimoDato);
        assertEquals(administrador.getNombreCompleto(),
                ((TableroAdministradorDTO) vista.ultimoDato).getNombreAdministrador());
        assertTrue(sesion.getJornadaSeleccionada().isPresent());
    }

    @Test
    void presenterTableroAdminAvanzarYRetrocederConUnaSolaJornadaNoRompe() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        PresenterTableroAdmin presenter = new PresenterTableroAdmin(fachada, vista, sesion);

        presenter.cargarTablero();
        presenter.avanzarJornada();
        presenter.retrocederJornada();

        assertNull(vista.ultimoError);
        assertSame(jornada, sesion.requerirJornadaSeleccionada());
        assertInstanceOf(TableroAdministradorDTO.class, vista.ultimoDato);
    }

    @Test
    void presenterGestionCarreraAbreCierraYFinalizaDelegandoEnFachada() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenario(fachada);
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));
        sesion.setCarreraSeleccionada(escenario.carrera());
        PresenterGestionCarrera presenter = new PresenterGestionCarrera(fachada, vista, sesion);

        presenter.abrirCarrera();
        assertTrue(escenario.carrera().permiteApuestas());

        fachada.crearApuesta("A1", escenario.jugador(), escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.primera()), BigDecimal.valueOf(100));
        fachada.crearApuesta("A2", escenario.otroJugador(), escenario.carrera(), new ModalidadSimple(),
                List.of(escenario.segunda()), BigDecimal.valueOf(100));
        presenter.cerrarCarrera();
        assertFalse(escenario.carrera().permiteApuestas());

        presenter.finalizarCarrera(1);
        assertTrue(escenario.carrera().estaFinalizada());
        assertInstanceOf(GestionCarreraDTO.class, vista.ultimoDato);
    }

    @Test
    void presenterGestionCarreraFinalizarSinGanadorDaMensajeDeLetra() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenario(fachada);
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));
        sesion.setCarreraSeleccionada(escenario.carrera());

        new PresenterGestionCarrera(fachada, vista, sesion).finalizarCarrera(null);

        assertEquals("Debe indicar el caballo ganador de la carrera", vista.ultimoError);
    }

    @Test
    void presenterGestionCarreraFinalizarConCeroDaMensajeDeLetra() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenario(fachada);
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));
        sesion.setCarreraSeleccionada(escenario.carrera());

        new PresenterGestionCarrera(fachada, vista, sesion).finalizarCarrera(0);

        assertEquals("Debe indicar el caballo ganador de la carrera", vista.ultimoError);
    }

    @Test
    void presenterGestionCarreraFinalizarCarreraNoCerradaMantieneMensajeDeEstado() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenario(fachada);
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));
        sesion.setCarreraSeleccionada(escenario.carrera());

        new PresenterGestionCarrera(fachada, vista, sesion).finalizarCarrera(1);

        assertEquals("No se puede finalizar esta carrera", vista.ultimoError);
    }

    @Test
    void presenterTableroJugadorIniciaApuestaYGuardaApuestaEnCursoEnSesion() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenarioAbierto(fachada);
        sesion.iniciar(escenario.jugador());

        new PresenterTableroJugador(fachada, vista, sesion).iniciarApuesta(escenario.carrera().getId(), 1, "Simple",
                100);

        assertTrue(sesion.getApuestaEnCurso().isPresent());
        assertSame(escenario.carrera(), sesion.requerirApuestaEnCurso().getCarrera());
        assertInstanceOf(ConfirmacionApuestaDTO.class, vista.ultimoDato);
    }

    @Test
    void presenterTableroJugadorSeleccionaCarreraPorIdAunqueCambieListaApostable() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        Jornada jornadaActual = fachada.crearJornada("JA", "Jornada actual", LocalDate.now());
        Jornada jornadaFutura = fachada.crearJornada("JF", "Jornada futura", LocalDate.now().plusDays(1));
        Carrera carreraActual = crearCarreraBasica(fachada, jornadaActual, "C-ACTUAL");
        Carrera carreraFutura = crearCarreraBasica(fachada, jornadaFutura, "C-FUTURA");
        fachada.abrirCarrera(carreraFutura);
        sesion.iniciar(jugador);
        PresenterTableroJugador presenter = new PresenterTableroJugador(fachada, vista, sesion);

        presenter.cargarTablero();
        fachada.abrirCarrera(carreraActual);
        presenter.iniciarApuesta(carreraFutura.getId(), 1, "Simple", 100);

        assertSame(carreraFutura, sesion.requerirApuestaEnCurso().getCarrera());

        sesion.limpiarApuestaEnCurso();
        presenter.iniciarApuesta(carreraActual.getId(), 1, "Simple", 100);

        assertSame(carreraActual, sesion.requerirApuestaEnCurso().getCarrera());
    }

    @Test
    void presenterConfirmarApuestaConfirmaYLimpiaApuestaEnCurso() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenarioAbierto(fachada);
        sesion.iniciar(escenario.jugador());
        Apuesta apuesta = fachada.prepararApuesta(escenario.jugador(), escenario.carrera(), 1, "Simple", 100);
        sesion.setApuestaEnCurso(apuesta);

        new PresenterConfirmarApuesta(fachada, vista, sesion).confirmar("ok");

        assertTrue(sesion.getApuestaEnCurso().isEmpty());
        assertEquals(1, escenario.carrera().getApuestas().size());
    }

    @Test
    void presenterConfirmarApuestaDescartaYLimpiaApuestaEnCurso() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenarioAbierto(fachada);
        Apuesta apuesta = fachada.prepararApuesta(escenario.jugador(), escenario.carrera(), 1, "Simple", 100);
        sesion.setApuestaEnCurso(apuesta);

        new PresenterConfirmarApuesta(fachada, vista, sesion).descartar();

        assertTrue(sesion.getApuestaEnCurso().isEmpty());
        assertEquals(0, escenario.carrera().getApuestas().size());
    }

    @Test
    void presenterQueObservaCarreraRecibeEventoYActualizaVista() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenario(fachada);
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));
        sesion.setCarreraSeleccionada(escenario.carrera());
        PresenterGestionCarrera presenter = new PresenterGestionCarrera(fachada, vista, sesion);

        presenter.cargarCarrera();
        int muestrasIniciales = vista.muestras;
        fachada.abrirCarrera(escenario.carrera());

        assertTrue(vista.muestras > muestrasIniciales);
    }

    @Test
    void presenterQueObservaJugadorRecibeEventoDeSaldoYActualizaVista() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        Escenario escenario = crearEscenarioAbierto(fachada);
        sesion.iniciar(escenario.jugador());
        PresenterTableroJugador presenter = new PresenterTableroJugador(fachada, vista, sesion);

        presenter.cargarTablero();
        int muestrasIniciales = vista.muestras;
        escenario.jugador().acreditar(10);

        assertTrue(vista.muestras > muestrasIniciales);
    }

    @Test
    void vistaRecibeMostrarErrorCuandoFachadaLanzaNegocioException() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        sesion.iniciar(fachada.registrarAdministrador("A1", "admin", "Admin Uno", "ok"));

        new PresenterTableroAdmin(fachada, vista, sesion).cargarTablero();

        assertEquals("No hay jornadas definidas en el sistema", vista.ultimoError);
    }

    @Test
    void presenterTableroAdminSinAdministradorEnSesionDaAccesoDenegado() {
        Fachada fachada = ort.da.GastonCornacchioneDDA2026M4B277118.TestFachadas.nueva();
        SesionUsuario sesion = new SesionUsuario();
        VistaPrueba vista = new VistaPrueba();
        fachada.crearJornada("J1", "Jornada", LocalDate.now());

        new PresenterTableroAdmin(fachada, vista, sesion).cargarTablero();

        assertEquals("Acceso denegado", vista.ultimoError);
    }

    private Escenario crearEscenarioAbierto(Fachada fachada) {
        Escenario escenario = crearEscenario(fachada);
        fachada.abrirCarrera(escenario.carrera());
        return escenario;
    }

    private Escenario crearEscenario(Fachada fachada) {
        Jornada jornada = fachada.crearJornada("J1", "Jornada", LocalDate.now());
        Jugador jugador = fachada.registrarJugador("J1", "jugador", "Jugador Uno", "ok",
                BigDecimal.valueOf(1000));
        Jugador otroJugador = fachada.registrarJugador("J2", "otro", "Jugador Dos", "ok",
                BigDecimal.valueOf(1000));
        Carrera carrera = fachada.crearCarrera(jornada, "C1", "Carrera 1", LocalDateTime.now().plusHours(1));
        Caballo caballoUno = fachada.crearCaballo("CAB1", "Caballo Uno");
        Caballo caballoDos = fachada.crearCaballo("CAB2", "Caballo Dos");
        Participacion primera = fachada.agregarParticipacion(carrera, 1, caballoUno);
        Participacion segunda = fachada.agregarParticipacion(carrera, 2, caballoDos);
        Dividendo dividendoPrimera = fachada.agregarDividendo(carrera, primera, new ModalidadSimple(),
                BigDecimal.ZERO);
        Dividendo dividendoSegunda = fachada.agregarDividendo(carrera, segunda, new ModalidadSimple(),
                BigDecimal.ZERO);
        return new Escenario(jornada, carrera, primera, segunda, dividendoPrimera, dividendoSegunda,
                jugador, otroJugador);
    }

    private Carrera crearCarreraBasica(Fachada fachada, Jornada jornada, String id) {
        Carrera carrera = fachada.crearCarrera(jornada, id, "Carrera " + id, LocalDateTime.now().plusHours(1));
        Caballo caballoUno = fachada.crearCaballo("CAB-" + id + "-1", "Caballo " + id + " 1");
        Caballo caballoDos = fachada.crearCaballo("CAB-" + id + "-2", "Caballo " + id + " 2");
        Participacion primera = fachada.agregarParticipacion(carrera, 1, caballoUno);
        Participacion segunda = fachada.agregarParticipacion(carrera, 2, caballoDos);
        fachada.agregarDividendo(carrera, primera, new ModalidadSimple(), BigDecimal.ZERO);
        fachada.agregarDividendo(carrera, segunda, new ModalidadSimple(), BigDecimal.ZERO);
        return carrera;
    }

    private static class VistaPrueba implements Vista {

        private Object ultimoDato;
        private String ultimoError;
        private int muestras;

        @Override
        public void mostrar(Object datos) {
            ultimoDato = datos;
            muestras++;
        }

        @Override
        public void mostrarError(String mensaje) {
            ultimoError = mensaje;
        }
    }

    private record Escenario(Jornada jornada, Carrera carrera, Participacion primera, Participacion segunda,
            Dividendo dividendoPrimera, Dividendo dividendoSegunda, Jugador jugador, Jugador otroJugador) {
    }
}
