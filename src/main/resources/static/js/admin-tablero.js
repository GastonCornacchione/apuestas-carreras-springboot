document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("jornada-anterior-btn").addEventListener("click", () => cambiarJornada("/admin/jornada/anterior"));
    document.getElementById("jornada-siguiente-btn").addEventListener("click", () => cambiarJornada("/admin/jornada/siguiente"));
    document.getElementById("logout-btn").addEventListener("click", cerrarSesion);
    cargarTablero();
});

window.procesarMensajeSSE = function (mensaje) {
    if (mensaje && mensaje.comando === "ACTUALIZAR_TABLERO_ADMIN") {
        CommandDispatcher.limpiarError("tablero-error");
        renderTablero(mensaje.datos);
    }
};

async function cargarTablero() {
    CommandDispatcher.limpiarError("tablero-error");
    const respuesta = await CommandDispatcher.command("GET", "/admin/tablero");
    manejarRespuestaTablero(respuesta);
}

async function cambiarJornada(url) {
    CommandDispatcher.limpiarError("tablero-error");
    const respuesta = await CommandDispatcher.command("POST", url);
    manejarRespuestaTablero(respuesta);
}

async function cerrarSesion() {
    CommandDispatcher.limpiarError("tablero-error");
    const respuesta = await CommandDispatcher.command("POST", "/admin/logout");
    if (respuesta.ok) {
        sessionStorage.removeItem("adminCarreraSeleccionada");
        window.location.href = "admin-login.html";
        return;
    }
    mostrarErrorTablero(respuesta.mensaje);
}

function manejarRespuestaTablero(respuesta) {
    if (!respuesta.ok) {
        mostrarErrorTablero(respuesta.mensaje);
        return;
    }
    renderTablero(respuesta.datos);
}

function renderTablero(tablero) {
    document.getElementById("nombre-administrador").textContent = tablero.nombreAdministrador || "-";
    document.getElementById("fecha-jornada").textContent = CommandDispatcher.formatearFecha(tablero.fechaJornada || tablero.fecha);
    document.getElementById("total-apostado").textContent = CommandDispatcher.formatearMoneda(tablero.totalApostado);
    document.getElementById("total-pagado").textContent = CommandDispatcher.formatearMoneda(tablero.totalPagado);
    document.getElementById("total-comisiones").textContent = CommandDispatcher.formatearMoneda(tablero.totalComisiones);
    document.getElementById("balance-general").textContent = CommandDispatcher.formatearMoneda(tablero.balance);
    document.getElementById("carreras-totales").textContent = tablero.cantidadCarreras || 0;
    document.getElementById("carreras-finalizadas").textContent = tablero.cantidadCarrerasFinalizadas || 0;
    document.getElementById("carreras-faltantes").textContent = tablero.cantidadCarrerasFaltantes || 0;

    renderCarrerasFinalizadas(tablero.carrerasFinalizadas || []);
    renderCarrerasProximas(tablero.carrerasProximas || []);
}

function renderCarrerasFinalizadas(carreras) {
    const tbody = document.getElementById("carreras-finalizadas-body");
    tbody.replaceChildren();
    document.getElementById("finalizadas-count").textContent = `${carreras.length} carreras`;

    if (carreras.length === 0) {
        tbody.appendChild(filaVacia("No hay carreras finalizadas para esta jornada.", 7));
        return;
    }

    carreras.forEach((carrera) => {
        tbody.appendChild(fila([
            carrera.numero,
            CommandDispatcher.formatearHora(carrera.horaFinalizacion || carrera.fechaHoraFinalizacion),
            carrera.cantidadCaballos,
            CommandDispatcher.formatearMoneda(carrera.totalApostado),
            CommandDispatcher.formatearMoneda(carrera.totalPagado),
            carrera.nombreCaballoGanador || carrera.ganador || "-",
            formatearDividendo(carrera.dividendoFinalGanador)
        ]));
    });
}

function renderCarrerasProximas(carreras) {
    const tbody = document.getElementById("carreras-proximas-body");
    tbody.replaceChildren();
    document.getElementById("proximas-count").textContent = `${carreras.length} pendientes`;

    if (carreras.length === 0) {
        tbody.appendChild(filaVacia("No hay próximas carreras para esta jornada.", 6));
        return;
    }

    carreras.forEach((carrera) => {
        const tr = document.createElement("tr");
        agregarCelda(tr, carrera.numero);
        agregarCeldaEstado(tr, carrera.estado);
        agregarCelda(tr, carrera.cantidadCaballos);
        agregarCelda(tr, CommandDispatcher.formatearMoneda(carrera.totalApostado));
        agregarCelda(tr, carrera.cantidadApuestas);

        const accion = document.createElement("td");
        const button = document.createElement("button");
        button.type = "button";
        button.className = "button button-small button-primary";
        button.textContent = "Gestionar";
        button.addEventListener("click", () => gestionarCarrera(carrera.numero));
        accion.appendChild(button);
        tr.appendChild(accion);
        tbody.appendChild(tr);
    });
}

async function gestionarCarrera(numeroCarrera) {
    CommandDispatcher.limpiarError("tablero-error");
    const respuesta = await CommandDispatcher.command("POST", "/admin/carrera/seleccionar", {
        idCarrera: numeroCarrera
    });

    if (respuesta.ok) {
        sessionStorage.setItem("adminCarreraSeleccionada", String(numeroCarrera));
        window.location.href = "admin-gestion-carrera.html";
        return;
    }

    mostrarErrorTablero(respuesta.mensaje);
}

function fila(valores) {
    const tr = document.createElement("tr");
    valores.forEach((valor) => agregarCelda(tr, valor));
    return tr;
}

function filaVacia(mensaje, columnas) {
    const tr = document.createElement("tr");
    const td = document.createElement("td");
    td.colSpan = columnas;
    td.className = "empty-state";
    td.textContent = mensaje;
    tr.appendChild(td);
    return tr;
}

function agregarCelda(tr, valor) {
    const td = document.createElement("td");
    td.textContent = valor === null || valor === undefined || valor === "" ? "-" : valor;
    tr.appendChild(td);
}

function agregarCeldaEstado(tr, estado) {
    const td = document.createElement("td");
    const badge = document.createElement("span");
    badge.className = `status-badge ${claseEstado(estado)}`;
    badge.textContent = estado || "-";
    td.appendChild(badge);
    tr.appendChild(td);
}

function claseEstado(estado) {
    const texto = String(estado || "").toLowerCase();
    if (texto.includes("abierta")) {
        return "status-open";
    }
    if (texto.includes("cerrada")) {
        return "status-closed";
    }
    if (texto.includes("finalizada")) {
        return "status-finished";
    }
    return "status-defined";
}

function formatearDividendo(valor) {
    if (valor === null || valor === undefined) {
        return "-";
    }
    return Number(valor).toLocaleString("es-UY", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

function mostrarErrorTablero(mensaje) {
    CommandDispatcher.mostrarError("tablero-error", mensaje);
}
