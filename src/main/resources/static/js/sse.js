(function () {
    let eventSource = null;

    document.addEventListener("DOMContentLoaded", conectar);

    function conectar() {
        if (!window.EventSource) {
            console.warn("Este navegador no soporta Server Sent Events.");
            return;
        }

        eventSource = new EventSource("/sse/conectar", { withCredentials: true });

        eventSource.onopen = () => {
            console.info("SSE conectado");
        };

        eventSource.onmessage = (event) => {
            if (!event.data) {
                return;
            }
            try {
                const mensaje = JSON.parse(event.data);
                console.info("SSE mensaje recibido", mensaje);
                if (typeof window.procesarMensajeSSE === "function") {
                    window.procesarMensajeSSE(mensaje);
                }
            } catch (error) {
                console.error("Error al procesar mensaje SSE", { error, data: event.data });
            }
        };

        eventSource.onerror = (error) => {
            console.error("SSE error", error);
        };

        window.addEventListener("beforeunload", () => {
            if (eventSource) {
                eventSource.close();
            }
        });
    }
})();
