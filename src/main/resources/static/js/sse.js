(function () {
    let conexion = null;

    document.addEventListener("DOMContentLoaded", conectar);

    function conectar() {
        if (!window.EventSource || !window.SSECommandDispatcher || !window.CommandDispatcher) {
            return;
        }

        conexion = new SSECommandDispatcher("/sse/conectar", CommandDispatcher);

        window.addEventListener("beforeunload", () => {
            if (conexion) {
                conexion.disconnect();
            }
        });
    }
})();
