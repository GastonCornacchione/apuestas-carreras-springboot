# Hipódromo MalaPata: sistema de apuestas a carreras

Aplicación web para gestionar jornadas de carreras de caballos y las apuestas de los jugadores. Los jugadores apuestan en tiempo real y los administradores abren, cierran y liquidan carreras desde un tablero de control.

Es el trabajo obligatorio de **Diseño y Desarrollo de Aplicaciones** (Universidad ORT Uruguay, 2026), hecho de forma individual.

![Tablero del jugador](docs/capturas/02-tablero-jugador.png)

## Qué hace

- **Jugadores:** ven las carreras abiertas, eligen caballo y modalidad, confirman la apuesta con su contraseña y siguen su saldo, el total apostado y lo ganado.
- **Administradores:** recorren las jornadas, gestionan cada carrera (abrir, cerrar, definir ganador, finalizar) y ven totales, comisiones y balance.
- **Tiempo real:** los tableros se actualizan solos con Server-Sent Events cuando cambia una carrera o entra una apuesta.
- **Tres modalidades de apuesta** (Simple, Triple y Super), cada una con su propia regla de costo y de pago según el dividendo.

## Tecnologías

- Java 21 y Spring Boot 4 (Spring MVC, Tomcat embebido)
- Maven con wrapper, Lombok
- Server-Sent Events para las actualizaciones en vivo
- Frontend en HTML, CSS y JavaScript sin frameworks
- JUnit 5 y Spring Boot Test: **114 tests** en 17 clases

## Diseño

El foco del curso era el diseño orientado a objetos, así que el código está organizado en capas y usa varios patrones:

| Capa o patrón | Dónde |
|---|---|
| **MVP** (Model-View-Presenter) | `presentacion/`: un presenter por pantalla, vistas REST desacopladas |
| **Fachada** | `fachada/Fachada.java`: único punto de entrada al dominio |
| **State** | `modelo/estados/`: estados de la carrera (definida, abierta, cerrada, finalizada) |
| **Strategy** | `modelo/modalidades/`: cálculo de costo y pago por modalidad |
| **Observer** | `modelo/eventos/`: el dominio avisa cambios a los presenters, que los empujan por SSE |
| **Command** | `presentacion/Command.java` y `static/js/CommandDispatcher.js`: el servidor le dice a la vista qué actualizar |
| **DTOs** y excepciones de dominio | `dto/`, `web/dto/`, `excepciones/` |

```
src/main/java/.../
├── config/        precarga de datos de ejemplo
├── dto/           objetos que viajan a la vista
├── excepciones/   errores de negocio
├── fachada/       punto de entrada al dominio
├── modelo/        apuestas, carreras, estados, eventos, modalidades, usuarios
├── presentacion/  presenters (MVP)
├── servicios/     lógica de aplicación
└── web/           controladores REST y SSE
```

## Cómo correrlo

Requiere Java 21 o superior.

```bash
./mvnw spring-boot:run      # en Windows: mvnw.cmd spring-boot:run
```

Abrir <http://localhost:8080>. La aplicación arranca con datos de ejemplo:

| Rol | Usuario | Contraseña |
|---|---|---|
| Jugador | `j1` / `j2` | `j1` / `j2` |
| Administrador | `a1` / `a2` | `a1` / `a2` |

Son usuarios de prueba que solo existen en memoria mientras corre la aplicación.

Para correr los tests:

```bash
./mvnw test
```

## Capturas

| Inicio | Tablero del administrador |
|---|---|
| ![Inicio](docs/capturas/01-inicio.png) | ![Tablero del administrador](docs/capturas/03-tablero-admin.png) |

## Autor

Gastón Cornacchione
