(function () {
    const vistas = new Map();
    let vistaActual = null;

    class ViewConfig {
        constructor(nombre, acciones) {
            this.nombre = nombre;
            this.acciones = acciones || {};
        }
    }

    function registerView(nombre, acciones) {
        const vista = new ViewConfig(nombre, acciones);
        vistas.set(nombre, vista);
        return vista;
    }

    function startView(viewConfig) {
        vistaActual = viewConfig;
        return vistaActual;
    }

    function finishView(viewConfig) {
        if (vistaActual === viewConfig) {
            vistaActual = null;
        }
    }

    async function submit(url, body = {}, method = "POST") {
        const respuesta = await command(method, url, method.toUpperCase() === "GET" ? null : body);
        processCommands(respuesta);
        return respuesta;
    }

    function processCommands(respuesta) {
        obtenerCommands(respuesta).forEach(ejecutarCommand);
    }

    function obtenerCommands(respuesta) {
        if (!respuesta) {
            return [];
        }
        if (Array.isArray(respuesta.commands)) {
            return respuesta.commands;
        }
        if (respuesta.comando) {
            return [{
                id: respuesta.comando,
                parametro: respuesta.datos
            }];
        }
        if (typeof respuesta.ok === "boolean" && !respuesta.ok) {
            return [{
                id: "mostrar_error",
                parametro: {
                    mensaje: respuesta.mensaje
                }
            }];
        }
        return [];
    }

    function ejecutarCommand(commandConfig) {
        if (!commandConfig || !commandConfig.id) {
            return;
        }
        const parametro = commandConfig.parametro;
        const accionVista = vistaActual && vistaActual.acciones
            ? vistaActual.acciones[commandConfig.id]
            : null;

        if (typeof accionVista === "function") {
            accionVista(parametro);
            return;
        }

        const accionGlobal = accionesGlobales[commandConfig.id];
        if (typeof accionGlobal === "function") {
            accionGlobal(parametro);
        }
    }

    const accionesGlobales = {
        navegar(destino) {
            if (destino) {
                window.location.href = destino;
            }
        },
        mostrar_error(parametro) {
            if (parametro && parametro.elementId) {
                mostrarError(parametro.elementId, parametro.mensaje);
            }
        },
        limpiar_error(elementId) {
            limpiarError(elementId);
        }
    };

    async function command(method, url, body) {
        const options = {
            method,
            credentials: "same-origin",
            headers: {
                "Accept": "application/json"
            }
        };

        if (body !== undefined && body !== null) {
            options.headers["Content-Type"] = "application/json";
            options.body = JSON.stringify(body);
        }

        let response;
        try {
            response = await fetch(url, options);
        } catch (error) {
            console.error("Error de fetch", { method, url, error });
            return {
                ok: false,
                datos: null,
                mensaje: "No se pudo conectar con el servidor"
            };
        }

        try {
            const payload = await parseResponse(response);

            if (!response.ok) {
                return {
                    ok: false,
                    datos: payload && payload.datos ? payload.datos : null,
                    mensaje: obtenerMensajeError(payload, response)
                };
            }

            if (payload && typeof payload.ok === "boolean") {
                return payload;
            }

            return {
                ok: true,
                datos: payload,
                mensaje: null
            };
        } catch (error) {
            console.error("Error al procesar la respuesta", { method, url, error });
            return {
                ok: false,
                datos: null,
                mensaje: "No se pudo procesar la respuesta del servidor"
            };
        }
    }

    async function parseResponse(response) {
        const contentType = response.headers.get("content-type") || "";
        const text = await response.text();
        if (!text) {
            return null;
        }

        if (contentType.includes("application/json")) {
            return JSON.parse(text);
        }

        return {
            ok: response.ok,
            datos: text,
            mensaje: text
        };
    }

    function obtenerMensajeError(payload, response) {
        if (payload) {
            return payload.mensaje || payload.message || payload.error || `Error ${response.status}`;
        }
        return `Error ${response.status}`;
    }

    function mostrarError(elementId, mensaje) {
        const element = document.getElementById(elementId);
        if (!element) {
            return;
        }
        element.textContent = mensaje || "Ocurrio un error";
        element.classList.remove("hidden");
    }

    function limpiarError(elementId) {
        const element = document.getElementById(elementId);
        if (!element) {
            return;
        }
        element.textContent = "";
        element.classList.add("hidden");
    }

    function formatearMoneda(valor) {
        if (valor === null || valor === undefined || valor === "") {
            return "-";
        }
        const numero = Number(valor || 0);
        return new Intl.NumberFormat("es-UY", {
            style: "currency",
            currency: "UYU",
            maximumFractionDigits: 0
        }).format(numero);
    }

    function formatearFechaHora(valor) {
        if (!valor) {
            return "-";
        }
        const fecha = parsearFecha(valor);
        if (!fecha) {
            return String(valor);
        }
        return new Intl.DateTimeFormat("es-UY", {
            dateStyle: "short",
            timeStyle: "short"
        }).format(fecha);
    }

    function formatearFecha(valor) {
        if (!valor) {
            return "-";
        }
        const fecha = parsearFecha(valor);
        if (!fecha) {
            return String(valor);
        }
        return new Intl.DateTimeFormat("es-UY", {
            weekday: "long",
            day: "2-digit",
            month: "long",
            year: "numeric"
        }).format(fecha);
    }

    function formatearHora(valor) {
        if (!valor) {
            return "-";
        }
        const texto = String(valor);
        if (!texto.includes("T")) {
            return texto.substring(0, 5);
        }
        const fecha = parsearFecha(texto);
        if (!fecha) {
            return texto;
        }
        return new Intl.DateTimeFormat("es-UY", {
            hour: "2-digit",
            minute: "2-digit"
        }).format(fecha);
    }

    function parsearFecha(valor) {
        if (valor instanceof Date) {
            return valor;
        }

        const texto = String(valor);
        if (/^\d{4}-\d{2}-\d{2}$/.test(texto)) {
            const partes = texto.split("-").map(Number);
            return new Date(partes[0], partes[1] - 1, partes[2]);
        }

        const fecha = new Date(texto);
        return Number.isNaN(fecha.getTime()) ? null : fecha;
    }

    window.CommandDispatcher = {
        registerView,
        startView,
        finishView,
        submit,
        processCommands,
        command,
        mostrarError,
        limpiarError,
        formatearMoneda,
        formatearFechaHora,
        formatearFecha,
        formatearHora
    };
})();
