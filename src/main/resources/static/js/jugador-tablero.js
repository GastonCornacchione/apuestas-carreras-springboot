let tableroActual = {
    carrerasDisponiblesParaApostar: [],
    modalidadesDisponibles: []
};

document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("logout-btn").addEventListener("click", cerrarSesion);
    document.getElementById("apuesta-form").addEventListener("submit", iniciarApuesta);
    document.getElementById("carrera-select").addEventListener("change", actualizarCaballosSeleccionables);
    cargarTablero();
});

window.procesarMensajeSSE = function (mensaje) {
    if (mensaje && mensaje.comando === "ACTUALIZAR_TABLERO_JUGADOR") {
        CommandDispatcher.limpiarError("tablero-error");
        tableroActual = mensaje.datos || tableroActual;
        renderTablero(tableroActual);
    }
};

async function cargarTablero() {
    CommandDispatcher.limpiarError("tablero-error");
    const respuesta = await CommandDispatcher.command("GET", "/jugador/tablero");

    if (!respuesta.ok) {
        mostrarErrorTablero(respuesta.mensaje);
        return;
    }

    tableroActual = respuesta.datos || tableroActual;
    renderTablero(tableroActual);
}

async function cerrarSesion() {
    CommandDispatcher.limpiarError("tablero-error");
    const respuesta = await CommandDispatcher.command("POST", "/jugador/logout");
    if (respuesta.ok) {
        window.location.href = "jugador-login.html";
        return;
    }
    mostrarErrorTablero(respuesta.mensaje);
}

async function iniciarApuesta(event) {
    event.preventDefault();
    CommandDispatcher.limpiarError("tablero-error");

    const respuesta = await CommandDispatcher.command("POST", "/jugador/apuesta/iniciar", {
        idCarrera: document.getElementById("carrera-select").value,
        numeroParticipante: Number(document.getElementById("caballo-select").value || 0),
        nombreModalidad: document.getElementById("modalidad-select").value,
        monto: Number(document.getElementById("monto").value || 0)
    });

    if (respuesta.ok) {
        window.location.href = "jugador-confirmar-apuesta.html";
        return;
    }

    mostrarErrorTablero(respuesta.mensaje);
}

function renderTablero(tablero) {
    document.getElementById("nombre-completo").textContent = tablero.nombreCompleto || "-";
    document.getElementById("saldo-actual").textContent = CommandDispatcher.formatearMoneda(tablero.saldoActual);
    document.getElementById("total-apostado").textContent = CommandDispatcher.formatearMoneda(tablero.totalApostado);
    document.getElementById("total-ganado").textContent = CommandDispatcher.formatearMoneda(tablero.totalGanado);

    const carreras = tablero.carrerasDisponiblesParaApostar || tablero.carrerasApostables || [];
    const modalidades = tablero.modalidadesDisponibles || [];
    renderCarreras(carreras);
    renderModalidades(modalidades);
    renderFormularioApuesta(carreras, modalidades);
    renderApuestas(tablero.apuestasRealizadas || []);
}

function renderCarreras(carreras) {
    const contenedor = document.getElementById("carreras-apostables");
    contenedor.replaceChildren();
    document.getElementById("carreras-count").textContent = `${carreras.length} carreras`;

    if (carreras.length === 0) {
        const vacio = document.createElement("p");
        vacio.className = "empty-panel";
        vacio.textContent = "No hay carreras abiertas";
        contenedor.appendChild(vacio);
        return;
    }

    carreras.forEach((carrera) => {
        const card = document.createElement("article");
        card.className = "player-race-card";
        card.dataset.idCarrera = obtenerIdCarrera(carrera);

        const header = document.createElement("header");
        header.className = "player-race-card-header";

        const number = document.createElement("span");
        number.className = "race-number-mini";
        number.textContent = carrera.numero;

        const title = document.createElement("div");
        const name = document.createElement("h3");
        name.textContent = carrera.nombre || "Carrera";
        const date = document.createElement("p");
        date.textContent = CommandDispatcher.formatearFecha(carrera.fechaJornada || carrera.fecha || carrera.fechaHora);
        title.appendChild(name);
        title.appendChild(date);

        const estado = document.createElement("span");
        estado.className = `status-badge ${claseEstado(carrera.estado)}`;
        estado.textContent = carrera.estado || "-";

        header.appendChild(number);
        header.appendChild(title);
        header.appendChild(estado);
        card.appendChild(header);

        const total = document.createElement("p");
        total.className = "race-card-total";
        total.textContent = `Total apostado: ${CommandDispatcher.formatearMoneda(carrera.totalApostado)}`;
        card.appendChild(total);

        const table = document.createElement("table");
        table.className = "compact-table";
        table.innerHTML = "<thead><tr><th>Número</th><th>Caballo</th><th>Dividendo</th></tr></thead>";
        const tbody = document.createElement("tbody");
        (carrera.participaciones || []).forEach((participacion) => {
            const tr = document.createElement("tr");
            agregarCelda(tr, participacion.numero);
            agregarCelda(tr, participacion.nombreCaballo);
            agregarCelda(tr, formatearDividendoApostable(participacion));
            tbody.appendChild(tr);
        });
        table.appendChild(tbody);
        card.appendChild(table);

        const button = document.createElement("button");
        button.type = "button";
        button.className = "button button-small button-player";
        button.textContent = "Seleccionar";
        button.addEventListener("click", () => seleccionarCarrera(obtenerIdCarrera(carrera)));
        card.appendChild(button);

        contenedor.appendChild(card);
    });
}

function renderModalidades(modalidades) {
    const lista = document.getElementById("modalidades-list");
    lista.replaceChildren();

    if (modalidades.length === 0) {
        const vacio = document.createElement("p");
        vacio.className = "empty-state";
        vacio.textContent = "No hay modalidades disponibles.";
        lista.appendChild(vacio);
        return;
    }

    modalidades.forEach((modalidad) => {
        const item = document.createElement("span");
        item.className = "modalidad-chip";
        item.textContent = modalidad.nombre;
        lista.appendChild(item);
    });
}

function renderFormularioApuesta(carreras, modalidades) {
    const carreraSelect = document.getElementById("carrera-select");
    const modalidadSelect = document.getElementById("modalidad-select");
    const carreraSeleccionada = carreraSelect.value;

    carreraSelect.replaceChildren();
    modalidadSelect.replaceChildren();

    carreraSelect.appendChild(opcion("", "Elegir carrera"));
    carreras.forEach((carrera) => {
        carreraSelect.appendChild(opcion(obtenerIdCarrera(carrera), textoCarrera(carrera)));
    });
    if (carreraSeleccionada && carreras.some((carrera) => obtenerIdCarrera(carrera) === carreraSeleccionada)) {
        carreraSelect.value = carreraSeleccionada;
    }

    modalidadSelect.appendChild(opcion("", "Elegir modalidad"));
    modalidades.forEach((modalidad) => {
        modalidadSelect.appendChild(opcion(modalidad.nombre, modalidad.nombre));
    });

    actualizarCaballosSeleccionables();
}

function actualizarCaballosSeleccionables() {
    const caballoSelect = document.getElementById("caballo-select");
    const idCarrera = document.getElementById("carrera-select").value;
    const carreras = tableroActual.carrerasDisponiblesParaApostar || tableroActual.carrerasApostables || [];
    const carrera = carreras.find((item) => obtenerIdCarrera(item) === idCarrera);

    caballoSelect.replaceChildren();
    caballoSelect.appendChild(opcion("", "Elegir caballo"));

    if (!carrera) {
        return;
    }

    (carrera.participaciones || []).forEach((participacion) => {
        caballoSelect.appendChild(opcion(participacion.numero, `${participacion.numero} - ${participacion.nombreCaballo}`));
    });
}

function seleccionarCarrera(idCarrera) {
    document.getElementById("carrera-select").value = idCarrera;
    actualizarCaballosSeleccionables();
}

function renderApuestas(apuestas) {
    const tbody = document.getElementById("apuestas-body");
    tbody.replaceChildren();

    if (apuestas.length === 0) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.colSpan = 10;
        td.className = "empty-state";
        td.textContent = "No hay apuestas realizadas.";
        tr.appendChild(td);
        tbody.appendChild(tr);
        return;
    }

    apuestas.forEach((apuesta) => {
        const tr = document.createElement("tr");
        agregarCelda(tr, CommandDispatcher.formatearFecha(apuesta.fecha || apuesta.fechaHora));
        agregarCelda(tr, apuesta.numeroCarrera);
        agregarCelda(tr, apuesta.nombreCarrera);
        agregarCelda(tr, apuesta.numeroParticipante);
        agregarCelda(tr, apuesta.nombreCaballo);
        agregarCelda(tr, CommandDispatcher.formatearMoneda(apuesta.monto));
        agregarCelda(tr, apuesta.modalidad);
        agregarCelda(tr, apuesta.montoCobrado === null || apuesta.montoCobrado === undefined ? "-" : CommandDispatcher.formatearMoneda(apuesta.montoCobrado));
        agregarCelda(tr, formatearDividendo(apuesta.dividendoFinal));
        agregarCeldaEstatus(tr, apuesta.estatus);
        tbody.appendChild(tr);
    });
}

function obtenerIdCarrera(carrera) {
    return String(carrera.idCarrera || carrera.id || "");
}

function textoCarrera(carrera) {
    const fecha = CommandDispatcher.formatearFecha(carrera.fechaJornada || carrera.fecha || carrera.fechaHora);
    return `${carrera.numero} - ${fecha} - ${carrera.nombre || "Carrera"}`;
}

function opcion(valor, texto) {
    const option = document.createElement("option");
    option.value = valor;
    option.textContent = texto;
    return option;
}

function agregarCelda(tr, valor) {
    const td = document.createElement("td");
    td.textContent = valor === null || valor === undefined || valor === "" ? "-" : valor;
    tr.appendChild(td);
}

function agregarCeldaEstatus(tr, estatus) {
    const td = document.createElement("td");
    const badge = document.createElement("span");
    badge.className = `status-badge ${estatus === "Finalizada" ? "status-finished" : "status-open"}`;
    badge.textContent = estatus || "-";
    td.appendChild(badge);
    tr.appendChild(td);
}

function formatearDividendoApostable(participacion) {
    if (participacion.factorDividendo === null || participacion.factorDividendo === undefined) {
        return "S/E";
    }
    const valor = formatearDividendo(participacion.factorDividendo);
    return participacion.dividendoValido ? valor : `${valor} (No válido)`;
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

function mostrarErrorTablero(mensaje) {
    CommandDispatcher.mostrarError("tablero-error", mensaje);
}
