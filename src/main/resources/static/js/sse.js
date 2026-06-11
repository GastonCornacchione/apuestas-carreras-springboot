(function () {
    let eventSource = null;

    document.addEventListener("DOMContentLoaded", conectar);

    function conectar() {
        if (!window.EventSource) {
            console.warn("Este navegador no soporta Server Sent Events.");
            return;
        }

        eventSource = new EventSource("/sse/conectar");

        eventSource.onmessage = (event) => {
            if (!event.data) {
                return;
            }
            try {
                const mensaje = JSON.parse(event.data);
                if (typeof window.procesarMensajeSSE === "function") {
                    window.procesarMensajeSSE(mensaje);
                }
            } catch (error) {
                console.error("Error al procesar mensaje SSE", { error, data: event.data });
            }
        };

        eventSource.onerror = (error) => {
            console.error("Error de conexion SSE", error);
        };

        window.addEventListener("beforeunload", () => {
            if (eventSource) {
                eventSource.close();
            }
        });
    }
})();
