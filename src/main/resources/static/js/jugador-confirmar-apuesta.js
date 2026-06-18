document.addEventListener("DOMContentLoaded", () => {
    const vistaConfirmacion = CommandDispatcher.registerView("ConfirmarApuesta", {
        mostrar_confirmacion_apuesta: (confirmacion) => {
            CommandDispatcher.limpiarError("confirmacion-error");
            renderConfirmacion(confirmacion);
        },
        ACTUALIZAR_CONFIRMACION_APUESTA: (confirmacion) => {
            CommandDispatcher.limpiarError("confirmacion-error");
            renderConfirmacion(confirmacion);
        },
        mostrar_error: (parametro) => {
            CommandDispatcher.mostrarError("confirmacion-error", parametro && parametro.mensaje);
            renderConfirmacionVacia();
        }
    });
    CommandDispatcher.startView(vistaConfirmacion);

    document.getElementById("confirmar-apuesta-form").addEventListener("submit", confirmarApuesta);
    document.getElementById("descartar-btn").addEventListener("click", descartarApuesta);
    cargarConfirmacion();
});

function cargarConfirmacion() {
    CommandDispatcher.limpiarError("confirmacion-error");
    CommandDispatcher.submit("/jugador/apuesta/confirmacion", {}, "GET");
}

function confirmarApuesta(event) {
    event.preventDefault();
    CommandDispatcher.limpiarError("confirmacion-error");

    CommandDispatcher.submit("/jugador/apuesta/confirmar", {
        contrasenia: document.getElementById("contrasenia").value
    });
}

function descartarApuesta() {
    CommandDispatcher.limpiarError("confirmacion-error");
    CommandDispatcher.submit("/jugador/apuesta/descartar");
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
