document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("confirmar-apuesta-form").addEventListener("submit", confirmarApuesta);
    document.getElementById("descartar-btn").addEventListener("click", descartarApuesta);
    cargarConfirmacion();
});

window.procesarMensajeSSE = function (mensaje) {
    if (mensaje && mensaje.comando === "ACTUALIZAR_CONFIRMACION_APUESTA") {
        CommandDispatcher.limpiarError("confirmacion-error");
        renderConfirmacion(mensaje.datos);
    }
};

async function cargarConfirmacion() {
    CommandDispatcher.limpiarError("confirmacion-error");
    const respuesta = await CommandDispatcher.command("GET", "/jugador/apuesta/confirmacion");

    if (!respuesta.ok) {
        CommandDispatcher.mostrarError("confirmacion-error", respuesta.mensaje);
        renderConfirmacionVacia();
        return;
    }

    renderConfirmacion(respuesta.datos);
}

async function confirmarApuesta(event) {
    event.preventDefault();
    CommandDispatcher.limpiarError("confirmacion-error");

    const respuesta = await CommandDispatcher.command("POST", "/jugador/apuesta/confirmar", {
        contrasenia: document.getElementById("contrasenia").value
    });

    if (respuesta.ok) {
        window.location.href = "jugador-tablero.html";
        return;
    }

    CommandDispatcher.mostrarError("confirmacion-error", respuesta.mensaje);
}

async function descartarApuesta() {
    CommandDispatcher.limpiarError("confirmacion-error");
    const respuesta = await CommandDispatcher.command("POST", "/jugador/apuesta/descartar");

    if (respuesta.ok) {
        window.location.href = "jugador-tablero.html";
        return;
    }

    CommandDispatcher.mostrarError("confirmacion-error", respuesta.mensaje);
}

function renderConfirmacion(confirmacion) {
    document.getElementById("numero-carrera").textContent = confirmacion.numeroCarrera || "-";
    document.getElementById("nombre-carrera").textContent = confirmacion.nombreCarrera || "-";
    document.getElementById("numero-caballo").textContent = confirmacion.numeroParticipante || "-";
    document.getElementById("nombre-caballo").textContent = confirmacion.nombreCaballo || "-";
    document.getElementById("dividendo-actual").textContent = formatearDividendo(confirmacion.dividendoActual);
    document.getElementById("monto-apostado").textContent = CommandDispatcher.formatearMoneda(confirmacion.monto);
    document.getElementById("modalidad").textContent = confirmacion.nombreModalidad || "-";
    document.getElementById("costo").textContent = CommandDispatcher.formatearMoneda(confirmacion.costo);
    document.getElementById("posible-pago").textContent = CommandDispatcher.formatearMoneda(confirmacion.posiblePago);
}

function renderConfirmacionVacia() {
    document.getElementById("numero-carrera").textContent = "-";
    document.getElementById("nombre-carrera").textContent = "-";
    document.getElementById("numero-caballo").textContent = "-";
    document.getElementById("nombre-caballo").textContent = "-";
    document.getElementById("dividendo-actual").textContent = "-";
    document.getElementById("monto-apostado").textContent = CommandDispatcher.formatearMoneda(0);
    document.getElementById("modalidad").textContent = "-";
    document.getElementById("costo").textContent = CommandDispatcher.formatearMoneda(0);
    document.getElementById("posible-pago").textContent = CommandDispatcher.formatearMoneda(0);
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
