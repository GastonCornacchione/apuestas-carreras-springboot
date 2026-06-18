(function () {
    class SSECommandDispatcher {
        constructor(url, commandDispatcher, onConnectionClosed) {
            if (!commandDispatcher || typeof commandDispatcher.processCommands !== "function") {
                throw new Error("CommandDispatcher invalido");
            }
            this.url = url;
            this.commandDispatcher = commandDispatcher;
            this.onConnectionClosed = onConnectionClosed;
            this.eventSource = null;
            this.connect();
        }

        connect() {
            if (!window.EventSource) {
                return;
            }
            this.eventSource = new EventSource(this.url, { withCredentials: true });
            this.eventSource.onmessage = (event) => {
                if (!event.data) {
                    return;
                }
                try {
                    this.commandDispatcher.processCommands(JSON.parse(event.data));
                } catch {
                }
            };
            this.eventSource.onerror = (event) => {
                this.disconnect();
                if (typeof this.onConnectionClosed === "function") {
                    this.onConnectionClosed(event);
                }
            };
        }

        disconnect() {
            if (this.eventSource) {
                this.eventSource.close();
                this.eventSource = null;
            }
        }

        isConnected() {
            return this.eventSource !== null && this.eventSource.readyState === EventSource.OPEN;
        }
    }

    window.SSECommandDispatcher = SSECommandDispatcher;
})();
