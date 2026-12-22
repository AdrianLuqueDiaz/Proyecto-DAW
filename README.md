# BitHub Arcade

Web de minijuegos para aprender las bases de la programación. Cada usuario tiene un saldo de bytes que gana o pierde según cómo juega, y con ese saldo se hace la clasificación.

Es el proyecto final de DAW (Desarrollo de Aplicaciones Web), hecho en equipo.

**Probar la web:** https://bithub-arcade.vercel.app

Se puede entrar con el botón de invitado, sin registrarse. El servidor es gratuito y se duerme cuando no se usa, así que la primera entrada puede tardar un minuto o más.

![Pantalla de inicio](capturas/home.png)

## Juegos

- **Logic Slots**: encontrar las parejas de cartas y responder una pregunta por cada una.
- **Code-Jack 21**: un blackjack con trozos de código, sin pasarse de 21.
- **DeciBit**: pasar un número decimal a binario en 10 segundos.
- **CodeLink**: colocar la línea que falta en un trozo de código.

| Logic Slots | CodeLink |
| --- | --- |
| ![Logic Slots](capturas/memory.png) | ![CodeLink](capturas/logiclink.png) |

También hay un panel de administración para añadir y borrar preguntas y cartas, y ver las estadísticas de cada juego.

## Tecnologías

- **Frontend**: Vue 3, TypeScript, Pinia y Vue Router. Publicado en Vercel.
- **Backend**: Java 21, Spring Boot, Spring Security y JPA. Publicado en Render con Docker.
- **Base de datos**: MySQL.

## Usuarios y permisos

- Las contraseñas se guardan cifradas con BCrypt.
- Al iniciar sesión el backend devuelve un token que caduca a los 7 días. El frontend lo manda en cada petición.
- Cada usuario solo puede cambiar su propio saldo.
- Solo el administrador puede añadir o borrar contenido y ver las estadísticas.

Cosa pendiente: los puntos de cada partida se calculan en el navegador. El backend pone un máximo por partida, pero lo correcto sería calcularlos en el servidor.

## Arrancarlo en local

Hace falta Java 21, Node 22 (22.12 o superior) y una base de datos MySQL vacía. Las tablas y los datos iniciales se crean solos al arrancar.

Backend, con estas variables de entorno:

| Variable | Qué es |
| --- | --- |
| `DB_URL` | por ejemplo `jdbc:mysql://localhost:3306/bithub` |
| `DB_USER` | usuario de MySQL |
| `DB_PASSWORD` | contraseña de MySQL |
| `ADMIN_PASSWORD` | contraseña del usuario `admin` (opcional, sin ella no se crea) |

```
cd backend
./mvnw spring-boot:run
```

Frontend, con un archivo `frontend/.env.local` que tenga `VITE_API_URL=http://localhost:8080/api`:

```
cd frontend
npm install
npm run dev
```

La web queda en http://localhost:5173.
