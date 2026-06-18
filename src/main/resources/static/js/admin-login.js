document.addEventListener("DOMContentLoaded", () => {
    const vistaLogin = CommandDispatcher.registerView("LoginAdmin", {
        mostrar_error: (parametro) => CommandDispatcher.mostrarError(
            (parametro && parametro.elementId) || "login-error",
            parametro && parametro.mensaje)
    });
    CommandDispatcher.startView(vistaLogin);

    const form = document.getElementById("admin-login-form");
    const nombreUsuario = document.getElementById("nombreUsuario");
    const contrasenia = document.getElementById("contrasenia");

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        CommandDispatcher.limpiarError("login-error");
        CommandDispatcher.submit("/admin/login", {
            nombreUsuario: nombreUsuario.value,
            contrasenia: contrasenia.value
        });
    });
});
