<div align="center">

# 🍽️ Sazón Pro

### Reservas y administración para restaurantes

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

</div>

---

## 📖 Descripción

**Sazón Pro** tiene un **sitio público** (carta + reserva de mesa) y un **panel** para administrar reservas, clientes, mesas y platos. Reglas de reserva: abierto de martes a domingo de 12:00 a 23:00, cada reserva ocupa la mesa 90 minutos, la mesa debe estar activa, admitir al grupo y no tener otra reserva en ese horario.

Cuatro aplicaciones en **puertos distintos**:

| Parte | Carpeta | Puerto | Tecnología |
|---|---|---|---|
| Back (API + SOAP) | `src/` | **8080** | Spring Boot, Servlets, JDBC |
| Front principal | `frontend/` | **5500** | React + Vite + React Hook Form + Zod |
| Sistema externo (simulador) | `simulador/` | **5600** | HTML + SOAP (otra aplicación) |
| Base de datos | `database/bd.sql` | 3306 | MySQL 8 (`sazon_pro`) |

---

## 🏗️ Arquitectura

Dos caminos de entrada, ambos usan **el mismo `ReservaService`** (las reglas no se duplican):

```text
Front React ──REST/Servlet + JWT──▶ CorsFilter → JwtFilter → XxxServlet → XxxService → JdbcXxxRepository → MySQL
Simulador   ──────── SOAP ───────▶ SoapReservaServlet ────▶ ReservaService ─────────▶ JdbcReservaRepository
```

- **Servlets** (`HttpServlet` + JSON) como única forma de la capa interna, rutas en plural bajo **`/api/v1`**.
- **Package by Feature**: `config`, `controller`, `dto`, `model`, `repository`, `service` por módulo.
- Controller delgado → Service → Repository (interfaz) → JDBC puro con `PreparedStatement`.
- DTO con **Bean Validation** y errores unificados en **`ApiError`**.
- **SOLID**: dependencias por constructor, interfaces en repositorios, `JsonServlet` base sin duplicar código.

```text
src/main/java/edu/uio/sazonpro
├── config/    CorsFilter · JwtFilter · FiltrosConfig
├── shared/    exception (ApiError, ErroresSql…) · security (JwtService) · servlet (JsonServlet) · util (Passwords, Validar, ValidadorDto)
├── usuario/   login (AuthServlet), usuarios en MySQL con hash PBKDF2
├── cliente/ mesa/ plato/ reserva/ cedula/
└── soap/      SoapReservaServlet (WSDL + ConsultarReserva + RegistrarReserva)
frontend/      React (sitio público + panel con login)
simulador/     Sistema externo "ReservaExterna"
database/      bd.sql
docs/          modelo_er.png · insomnia_collection.json
```

---

## 🔐 Seguridad (sesión S30)

| Tema | Implementación |
|---|---|
| Contraseñas | **PBKDF2-HMAC-SHA256**, 210 000 iteraciones, sal aleatoria por usuario (`Passwords.java`). Se guarda `iter:sal:hash`. |
| Autenticación | `POST /api/v1/auth/login` devuelve un **JWT HS256** (8 h). El front lo envía en `Authorization: Bearer …`. |
| 401 | Sin token, token inválido o vencido. |
| 403 | Token válido pero rol insuficiente. |
| Roles | `ADMIN`: todo · `MESERO`: GET/POST/PUT · `CONSULTA`: solo GET. |
| Defensa en profundidad | `JwtFilter` (política por método y rol) **+** `exigirRol(request, "ADMIN")` en cada `doDelete`. |
| Secretos | `JWT_SECRET`, `ADMIN_PASSWORD`, `DB_PASSWORD` en variables de entorno / `.env` (ignorado por Git). |

> MD5 o SHA-256 simples no sirven para contraseñas: son rápidos (fuerza bruta barata) y sin sal dos usuarios con la misma clave tendrían el mismo hash.

---

## 🚀 Cómo levantar todo

**Requisitos:** JDK 25, MySQL 8, Node.js 20+.

1. **Base de datos** (crea `sazon_pro`, tablas y semilla de 5 registros por tabla):
   ```bash
   mysql -uroot -p < database/bd.sql
   ```
2. **Variables de entorno:** el proyecto incluye un `.env` de desarrollo (`root` / `2007`). Para un entorno nuevo copia `.env.example` a `.env` y ajusta los valores. **El `.env` no se sube a Git.**
3. **Back (8080):**
   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run   (o iniciar-backend.bat)
   ```
4. **Front principal (5500):**
   ```bash
   cd frontend && npm install && npm run dev
   ```
   Sitio público: <http://localhost:5500> · Panel: <http://localhost:5500/admin>
5. **Simulador del sistema externo (5600):**
   ```bash
   cd simulador && node server.mjs
   ```
6. **Pruebas:** `./mvnw test` (las de contexto requieren MySQL encendido).

### Usuarios de demostración

| Usuario | Clave | Rol |
|---|---|---|
| `admin` | valor de `ADMIN_PASSWORD` (`Admin#2026` en el `.env` de desarrollo) | ADMIN |
| `mesero`, `carlos` | `Clave#2026` | MESERO |
| `ana`, `lucia` | `Clave#2026` | CONSULTA |

---

## 🔌 API REST (`/api/v1`)

Errores siempre como `ApiError`: `{"status","error","mensaje","errores":{campo:mensaje},"fecha"}`.

| Método | Ruta | Descripción | Rol |
|---|---|---|---|
| `POST` | `/auth/login` | Login → token JWT | público |
| `GET` | `/auth/sesion` · `POST /auth/logout` | Usuario del token · salir | autenticado |
| `GET` | `/platos` · `/mesas?personas=4` | Carta y mesas activas (sitio público) | público |
| `GET` | `/platos?todos=true` · `/mesas?todas=true` | Incluye inactivos (panel) | cualquiera |
| `POST` | `/reservas/publica` | Reserva del sitio público | público |
| `GET/POST` | `/clientes`, `/reservas`, `/mesas`, `/platos` | Listar / crear | GET: todos · POST: ADMIN, MESERO |
| `GET/PUT/DELETE` | `/{recurso}/{id}` | Buscar / editar / eliminar | PUT: ADMIN, MESERO · DELETE: ADMIN |
| `GET` | `/cedulas/{numero}` | Valida cédula ecuatoriana | autenticado |

Códigos: `200` · `201` + `Location` al crear · `204` al eliminar · `400` datos inválidos (con errores por campo) · `401` sin token o token inválido · `403` rol insuficiente · `404` no existe · `409` duplicado o regla violada · `415` no es JSON.

---

## 🛡️ Tres barreras de validación

| Barrera | Dónde | Cómo |
|---|---|---|
| 1. Front | `frontend/src/schemas.js` | React Hook Form + **Zod**: mensaje por campo, **Guardar deshabilitado** mientras haya errores, cédula módulo 10. |
| 2. Back | DTO + `ValidadorDto` | **Bean Validation** (`@NotBlank`, `@Size`, `@Pattern`…) → 400 con `errores` por campo que el front pinta **en el campo** (`setError`). Lo que llega por SOAP pasa por las mismas reglas. |
| 3. Base de datos | `bd.sql` | `UNIQUE`, `CHECK`, `FOREIGN KEY` → el back traduce la violación a **409** (REST) o a un **SOAP Fault**. |

---

## 📡 SOAP con el sistema externo

Se eligió **SOAP 1.1 document/literal** publicado desde un Servlet porque el sistema externo impone un **contrato formal (WSDL)** y la integración se mantiene en la misma pila de Servlets del proyecto, sin duplicar reglas: la operación llama al mismo `ReservaService` que usa el panel.

- WSDL: <http://localhost:8080/ws/reservas?wsdl> (`types`, `message`, `portType`, `binding`, `service`).
- `ConsultarReserva(codigo)` → datos reales de MySQL (fecha, estado, cliente, mesa, personas).
- `RegistrarReserva(fechaHora, personas, clienteId, mesaId)` → crea la reserva con **origen `SOAP`** y devuelve su código; aparece en el panel con la etiqueta SOAP.
- Entrada inválida (Bean Validation, regla de negocio, duplicado, código inexistente) → **SOAP Fault**.
- Solo acepta conexiones desde la propia máquina (simula la red interna con el sistema externo).
- Sobres de ejemplo en `docs/insomnia_collection.json`; pantalla del sistema externo en `simulador/` (puerto 5600).

---

## 🗄️ Base de datos

`database/bd.sql` corre desde cero (6 tablas, semilla ≥ 5 registros por tabla). Modelo en `docs/modelo_er.png`.
`reservas` (principal) se relaciona con `clientes` y `mesas` (FK); `reserva_platos` relaciona reservas y platos. Tipos: `DECIMAL(10,2)` para dinero, `DATETIME`/`TIMESTAMP` para fechas, `snake_case`, `origen` guarda `WEB` o `SOAP`.

---

## 🧪 Pruebas con Insomnia

Importa `docs/insomnia_collection.json`. Haz login como `admin`, copia el `token` al entorno (`token`); el login de `ana` sirve para probar el **403** (`tokenConsulta`). Incluye 201, 400, 401, 403, 404, 409, 204 y SOAP (consultar, registrar, Fault).

---

## 🤝 Convenciones de trabajo

- Ramas: `main` (estable) y `feature/<modulo>`.
- Commits en español: `feat(reserva): validar horario`.
- Declaración de uso de IA en [`IA.md`](IA.md).

---

## ✅ Conclusión

Llevar el tema del P2 (reservas de un restaurante) a un CRUD completo con tres barreras de validación y una integración SOAP me enseñó a separar capas y mantener las reglas en un solo lugar: el mismo `ReservaService` atiende al panel React y al sistema externo. Lo que más me costó fue el contrato SOAP/WSDL, traducir los errores de MySQL a 409 o a un SOAP Fault y entender la diferencia entre 401 y 403 al proteger la API con JWT y roles. También aprendí por qué las contraseñas se guardan con hash y sal (PBKDF2) y no en texto plano. Haría distinto: escribir pruebas automáticas de la API desde el inicio y usar migraciones de base de datos en lugar de un solo script.

<div align="center">

**Proyecto académico — Lenguaje de Programación 2 · Instituto Superior Tecnológico Quito**

</div>
