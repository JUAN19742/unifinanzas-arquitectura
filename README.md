# UniFinanzas

**Integrante:** Juan Sebastián Rueda Vilatuña
**NRC:** 1462
**Proyecto:** UniFinanzas — finanzas personales para estudiantes universitarios
**URL desplegada:** _(no aplica — se corre localmente con Docker Compose)_

---

## Cómo levantar todo

```bash
cp .env.example .env
# Edita .env con tus valores reales de Cognito (ver sección Cognito abajo)
docker compose up --build
```

Un solo comando levanta: las dos bases PostgreSQL, pgAdmin, los dos microservicios, y nginx como único punto de entrada. Nada manual antes — `docker compose ps` debería mostrar todo en estado `healthy` en un par de minutos.

**Puerto de host:** `8080` (nginx). Si choca con otro proyecto corriendo en tu máquina, cámbialo en `docker-compose.yml` (sección `nginx.ports`).

### Si ya lo corriste antes de este último cambio de esquema

`Contribution` es una **entidad débil**: una fila solo tiene sentido junto con una `Goal` Y una `Transaction` al mismo tiempo — nunca crea dinero nuevo, solo destina parte de una transacción de **ingreso que ya existe** hacia una meta (ver la sección "Cómo funcionan las contribuciones" más abajo). Hibernate no puede agregar una columna `NOT NULL` con llave foránea a una tabla que ya tiene filas. Si ya tenías datos de una corrida anterior (por ejemplo, si tu tabla `contributions` todavía no tiene la columna `transaction_id`):

```bash
docker compose down
docker volume rm ae_2026_01_rueda_1462_unifinanzas_postgres_finance_data
docker compose up --build
```

(el nombre exacto del volumen puede variar un poco según el nombre de tu carpeta — confírmalo con `docker volume ls` si el comando de arriba no lo encuentra)

---

## Diagrama de arquitectura

```mermaid
flowchart TB
    Client["Cliente (Postman / app)"]

    subgraph Docker["docker compose"]
        direction TB
        Nginx["nginx :8080\n(único puerto publicado)"]

        subgraph Users["users :8081 (expose only)"]
            UsersApp["Spring Boot\nResource Server"]
        end

        subgraph Finance["unifinanzas :8082 (expose only)"]
            FinanceApp["Spring Boot\nResource Server"]
        end

        PgUsers[("postgres-users\n(expose only)")]
        PgFinance[("postgres-finance\n(expose only)")]
        PgAdmin["pgAdmin :5050\n(publicado, herramienta de operación)"]
    end

    Cognito["AWS Cognito\n(User Pool + JWKS)"]

    Client -- "1. login (fuera de este backend)" --> Cognito
    Client -- "2. Authorization: Bearer <token>" --> Nginx
    Nginx -- "/users/*, /admin/*" --> UsersApp
    Nginx -- "/finance/*" --> FinanceApp
    UsersApp -- valida firma via JWKS --> Cognito
    FinanceApp -- valida firma via JWKS --> Cognito
    UsersApp --> PgUsers
    FinanceApp --> PgFinance
    PgAdmin -.-> PgUsers
    PgAdmin -.-> PgFinance
```

**Decisiones clave:**
- **nginx es el único puerto expuesto** para la API — `users` y `unifinanzas` usan `expose:`, no son alcanzables saltándose el gateway.
- **Base de datos por microservicio** — cada uno con su propio Postgres, sin cruces ni claves foráneas entre dominios.
- **Cognito emite y firma el token; ninguno de los dos microservicios tiene endpoint de login propio** — ambos son Resource Servers puros, validan contra el JWKS público.
- **El rol viene de los Grupos de Cognito** (`ADMIN` / `STUDENT`), leído directo del claim `cognito:groups` del token — ningún microservicio le pregunta al otro quién es administrador.

---

## Cómo funcionan las contribuciones

Aportar a una meta **no crea dinero nuevo** — destina parte de una transacción de **ingreso que ya registraste** hacia esa meta. `Contribution` es una entidad débil: una fila solo tiene sentido junto con una `Goal` Y una `Transaction` específicas, nunca por sí sola.

```json
PATCH /finance/goals/{id}/contribute
{
  "transactionId": 5,
  "amount": 100.00
}
```

**Validaciones, en este orden:**
1. La meta existe, es tuya, y no está borrada lógicamente
2. La meta no está `COMPLETED`
3. El monto pedido no puede superar lo que falta para llegar a la meta (`targetAmount - currentAmount`) — nunca se puede "pasar" del objetivo (`ContributionExceedsGoalTargetException`, 400)
4. La transacción (`transactionId`) existe y no está borrada
5. La transacción es tuya (`TransactionNotOwnedException`, 403, si no)
6. La transacción es de tipo `INCOME` — una `EXPENSE` no puede "financiar" nada (`TransactionNotIncomeException`, 400)
7. El monto pedido, sumado a todo lo que ya se haya aportado antes usando esa misma transacción, no puede superar el monto total de la transacción (`InsufficientTransactionAmountException`, 400) — así una transacción de $200 no se puede "gastar" dos veces repartiéndola entre varias metas por más de lo que vale

Cada meta devuelve además un campo **`remainingAmount`** (`targetAmount - currentAmount`) — así el cliente no tiene que calcularlo, y con la validación del punto 3 ese número nunca es negativo.

Ejemplo: una meta de $1000 con $200 ya aportados tiene `remainingAmount: 800`. Un intento de aportar $1000 de una sola vez se rechaza (solo faltan 800) — pero sí puedes aportar hasta $800, en una o varias veces, usando una o varias transacciones de ingreso.

## Estructura del repositorio

```
ae_2026_01_rueda_1462_unifinanzas/
├── users/              -> perfil de usuario, administración (puerto 8081)
├── unifinanzas/         -> transacciones, metas de ahorro (puerto 8082)
├── nginx/               -> configuración del gateway
├── pgadmin/              -> conexiones pre-registradas del explorador de BD
├── postman/              -> colección + environment
├── docker-compose.yml
├── .env.example
└── README.md
```

Dentro de cada microservicio: `controller/ → service/ → repository/`, con `dto/` en la frontera y `entity/` como modelo de persistencia — arquitectura en capas, dependencias apuntando hacia adentro.

---

## AWS Cognito

| Dato | Valor |
|---|---|
| Región | `us-east-1` |
| User Pool | (ver tu `.env`) |
| App Client | público, sin secret |
| Grupos | `ADMIN`, `STUDENT` — el nombre del grupo se usa literalmente como rol (`ROLE_ADMIN`, `ROLE_STUDENT`) |
| Mapeo grupo → rol | Directo: el nombre del grupo de Cognito **es** el rol. No hay tabla de mapeo intermedia. |

Configuración por variables de entorno (`AWS_COGNITO_USER_POOL_ID`, `AWS_COGNITO_CLIENT_ID`, `AWS_COGNITO_REGION`), nunca hardcodeadas — ver `.env.example`. Ambos microservicios resuelven el **mismo** issuer (`https://cognito-idp.<region>.amazonaws.com/<user-pool-id>`), así que un token válido para uno es válido para el otro.

**El backend nunca emite tokens.** El cliente se autentica directo contra Cognito (Hosted UI, SDK, o el flujo OAuth2 configurado en la colección de Postman) y manda el `access_token` resultante en cada petición.

---

**Cómo se implementa** (código, no configuración manual por endpoint):
- `timestamp`, `LEVEL` y `<servicio>` los pone el patrón de Logback (`%d`, `%-5level`, `${spring.application.name}`) — nunca se escriben a mano.
- `sub` sale del **MDC**, puesto por `SubMdcFilter` justo después de que el JWT se valida — disponible en cualquier log de la capa de negocio durante esa petición.
- **Toda petición deja rastro de entrada y salida**, sin excepción, incluidas las rechazadas con 401/403: `RequestLoggingFilter` corre **antes** que Spring Security (registrado con `HIGHEST_PRECEDENCE`), así que ninguna petición se escapa sin loguear.
- Eventos de negocio (`transaction.created`, `goal.completed`, `user.status.updated`, etc.) se loguean una sola vez en el `service`, nunca repetidos en el controller.
- SQL con parámetros: `logging.level.org.hibernate.SQL=DEBUG` + `org.hibernate.orm.jdbc.bind=TRACE`, activo en ambos servicios.
- Motor de Postgres: `log_statement=all` en las dos bases (ver `docker-compose.yml`, sección `command` de cada `postgres-*`).
- Auditoría de las entidades principales: los eventos `*.updated` incluyen explícitamente los valores anteriores y nuevos (ej. `previousAmount=... newAmount=...`).

**Ver en vivo:**
```bash
docker compose logs -f          # todo
docker compose logs -f unifinanzas   # solo un servicio
```

---

## Explorador de base de datos

`http://localhost:5050` → `admin@unifinanzas.com` / `admin123`. Las dos conexiones (`users-db`, `unifinanzas-db`) ya vienen **pre-registradas** (`pgadmin/servers.json`, montado como volumen) — al conectar por primera vez, pgAdmin pide la contraseña de esa base una sola vez (`changeme` para ambas) y la recuerda.

---

## Postman

Importa **los dos archivos**: `postman/UniFinanzas.postman_collection.json` (la colección) y `postman/UniFinanzas.postman_environment.json` (el environment, con `baseUrl`). Selecciona el environment "UniFinanzas — Local" en el dropdown de arriba a la derecha de Postman antes de correr nada.

5 carpetas: **Users Service**, **Transactions**, **Goals**, **Contributions**, y **Error & Authorization Cases** (401, 403, 404, 400 — con aserciones `pm.test` en cada request confirmando el código de respuesta). Todas las peticiones apuntan a nginx (`{{baseUrl}}`), nunca a los puertos internos.

**Nota honesta:** no existe un caso 409 natural en este dominio (no hay ningún campo único susceptible a duplicados como un correo de registro), así que ese código no está cubierto — se documenta aquí en vez de simularlo artificialmente.

## Tests

```bash
./gradlew test          # ambos módulos
./gradlew :users:test
./gradlew :unifinanzas:test
```

Las pruebas usan **H2 en memoria** (solo para tests — la app real siempre corre sobre PostgreSQL, ver arriba) y un `JwtDecoder` de prueba que evita cualquier llamada de red real a Cognito (`TestJwtDecoderConfig`). Los tokens se simulan con `SecurityMockMvcRequestPostProcessors.jwt()`.

**Qué cubre cada capa:**
- **Services** (`TransactionServiceTest`, `GoalServiceTest`, `UserServiceTest`) — casos válidos y de error, con los repositorios simulados (mocks)
- **Mappers** — que cada campo se traduzca correctamente de entity a DTO
- **`CognitoJwtAuthenticationConverter`** — que el rol se arme bien a partir del claim `cognito:groups`
- **`CognitoAdminService`** — que las llamadas a AWS se hagan bien, y que un fallo de AWS no tumbe la operación (degradación controlada)
- **Controllers** — que cada endpoint delegue correctamente al service con los parámetros correctos
- **`SecurityIntegrationTest`** (en ambos servicios) — la cadena real de Spring Security, no simulada: confirma 401 sin token, 403 con rol insuficiente, y 200 con el rol correcto

**Cobertura:** se mide con el coverage del propio IDE (IntelliJ: *Run with Coverage*), tal como pide la rúbrica. Se excluyen de la medición: clases de configuración (`*Config.kt`), la clase `*Application.kt`, DTOs sin lógica, y las entidades (sin comportamiento propio más allá de contener datos).
