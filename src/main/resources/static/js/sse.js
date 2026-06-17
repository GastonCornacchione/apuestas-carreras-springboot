(function () {
    let eventSource = null;

    document.addEventListener("DOMContentLoaded", conectar);

    function conectar() {
        if (!window.EventSource) {
            return;
        }

        eventSource = new EventSource("/sse/conectar", { withCredentials: true });

        eventSource.onmessage = (event) => {
            if (!event.data) {
                return;
            }
            try {
                const mensaje = JSON.parse(event.data);
                if (typeof window.procesarMensajeSSE === "function") {
                    window.procesarMensajeSSE(mensaje);
                }
            } catch {
            }
        };

        window.addEventListener("beforeunload", () => {
            if (eventSource) {
                eventSource.close();
            }
        });
    }
})();
