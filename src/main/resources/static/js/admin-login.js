document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("admin-login-form");
    const nombreUsuario = document.getElementById("nombreUsuario");
    const contrasenia = document.getElementById("contrasenia");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        CommandDispatcher.limpiarError("login-error");

        const respuesta = await CommandDispatcher.command("POST", "/admin/login", {
            nombreUsuario: nombreUsuario.value,
            contrasenia: contrasenia.value
        });

        if (respuesta.ok) {
            window.location.href = "admin-tablero.html";
            return;
        }

        CommandDispatcher.mostrarError("login-error", respuesta.mensaje);
    });
});
