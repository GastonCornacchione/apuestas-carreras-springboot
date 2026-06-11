document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("abrir-carrera-btn").addEventListener("click", () => ejecutarAccion("/admin/carrera/abrir"));
    document.getElementById("cerrar-carrera-btn").addEventListener("click", () => ejecutarAccion("/admin/carrera/cerrar"));
    document.getElementById("finalizar-carrera-btn").addEventListener("click", finalizarCarrera);
    document.getElementById("volver-tablero-btn").addEventListener("click", () => {
        window.location.href = "admin-tablero.html";
    });
    cargarGestionCarrera();
});

window.procesarMensajeSSE = function (mensaje) {
    if (mensaje && mensaje.comando === "ACTUALIZAR_GESTION_CARRERA") {
        CommandDispatcher.limpiarError("gestion-error");
        renderGestionCarrera(mensaje.datos);
    }
};

async function cargarGestionCarrera() {
    CommandDispatcher.limpiarError("gestion-error");
    const respuesta = await CommandDispatcher.command("GET", "/admin/carrera");

    if (!respuesta.ok) {
        mostrarErrorGestion(respuesta.mensaje);
        renderGestionVacia();
        return;
    }

    renderGestionCarrera(respuesta.datos);
}

async function ejecutarAccion(url) {
    CommandDispatcher.limpiarError("gestion-error");
    const respuesta = await CommandDispatcher.command("POST", url);

    if (!respuesta.ok) {
        mostrarErrorGestion(respuesta.mensaje);
        return;
    }

    await cargarGestionCarrera();
}

async function finalizarCarrera() {
    CommandDispatcher.limpiarError("gestion-error");
    const ganador = document.getElementById("caballo-ganador").value;
    const respuesta = await CommandDispatcher.command("POST", "/admin/carrera/finalizar", {
        numeroParticipanteGanador: Number(ganador || 0)
    });

    if (!respuesta.ok) {
        mostrarErrorGestion(respuesta.mensaje);
        return;
    }

    await cargarGestionCarrera();
}

function renderGestionCarrera(carrera) {
    document.getElementById("carrera-numero").textContent = carrera.numero || sessionStorage.getItem("adminCarreraSeleccionada") || "-";
    document.getElementById("carrera-nombre").textContent = carrera.nombre || "Carrera seleccionada";
    const estado = document.getElementById("carrera-estado");
    estado.textContent = carrera.estado || "-";
    estado.className = `status-badge ${claseEstado(carrera.estado)}`;
    document.getElementById("carrera-total-apostado").textContent = CommandDispatcher.formatearMoneda(carrera.totalApostado);

    renderSelectorGanador(carrera.participaciones || []);
    renderParticipaciones(carrera.participaciones || []);
}

function renderGestionVacia() {
    document.getElementById("carrera-numero").textContent = "-";
    document.getElementById("carrera-nombre").textContent = "Carrera seleccionada";
    const estado = document.getElementById("carrera-estado");
    estado.textContent = "-";
    estado.className = "status-badge";
    document.getElementById("carrera-total-apostado").textContent = CommandDispatcher.formatearMoneda(0);
    renderSelectorGanador([]);
    renderParticipaciones([]);
}

function renderSelectorGanador(participaciones) {
    const select = document.getElementById("caballo-ganador");
    select.replaceChildren();

    const option = document.createElement("option");
    option.value = "";
    option.textContent = "Elegir caballo";
    select.appendChild(option);

    participaciones.forEach((participacion) => {
        const item = document.createElement("option");
        item.value = participacion.numero;
        item.textContent = `${participacion.numero} - ${participacion.nombreCaballo}`;
        select.appendChild(item);
    });
}

function renderParticipaciones(participaciones) {
    const tbody = document.getElementById("participantes-body");
    tbody.replaceChildren();

    if (participaciones.length === 0) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.colSpan = 6;
        td.className = "empty-state";
        td.textContent = "No hay caballos participantes para mostrar.";
        tr.appendChild(td);
        tbody.appendChild(tr);
        return;
    }

    participaciones.forEach((participacion) => {
        const tr = document.createElement("tr");
        agregarCelda(tr, participacion.numero);
        agregarCelda(tr, participacion.nombreCaballo);
        agregarCelda(tr, formatearDividendo(participacion.factorDividendo));
        agregarCelda(tr, CommandDispatcher.formatearMoneda(participacion.totalApostado));
        agregarCelda(tr, participacion.cantidadApuestas);
        agregarCelda(tr, participacion.dividendoValido ? "Sí" : "No");
        tbody.appendChild(tr);
    });
}

function agregarCelda(tr, valor) {
    const td = document.createElement("td");
    td.textContent = valor === null || valor === undefined || valor === "" ? "-" : valor;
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

function mostrarErrorGestion(mensaje) {
    CommandDispatcher.mostrarError("gestion-error", mensaje);
}
