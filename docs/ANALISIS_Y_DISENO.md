# CoWorkHub — Análisis y diseño

Documento de análisis del proyecto final **CoWorkHub**: aplicación web para la gestión de una red de coworking (backend Spring Boot + frontend HTML/CSS/JavaScript + MySQL).

---

## Contenido

1. [Propósito y alcance](#1-propósito-y-alcance)
2. [Actores](#2-actores)
3. [Glosario](#3-glosario)
4. [Casos de uso](#4-casos-de-uso)
5. [Modelo entidad-relación](#5-modelo-entidad-relación)
6. [Ciclo de vida de una reserva](#6-ciclo-de-vida-de-una-reserva)
7. [Reglas de negocio](#7-reglas-de-negocio)
8. [Trazabilidad](#8-trazabilidad)
9. [Supuestos](#9-supuestos)
10. [Arquitectura](#10-arquitectura)

---

## 1. Propósito y alcance

### Propósito

Permitir que un coworking con varias sedes administre sus **salas**, **equipamiento**, **servicios adicionales**, **planes de membresía**, **miembros** y **reservas**, evitando reservas duplicadas, controlando las horas que consume cada miembro, aplicando una regla uniforme de cobro por cancelación y garantizando que cada usuario acceda solo a las funciones y datos que le corresponden según su rol.

### Dentro del alcance

| Área | Incluye |
|---|---|
| Catálogos | CRUD de sedes, salas (con su equipamiento), equipamiento, servicios adicionales y planes |
| Miembros | Registro junto con su cuenta, consulta, listado con filtros, actualización, suspensión, reactivación, eliminación y consumo mensual |
| Disponibilidad | Salas libres de una sede en una fecha y rango horario, con filtros de capacidad y equipamiento |
| Reservas | Creación con servicios y cálculo de costo, consulta, listados, cambios de servicios, confirmación, cancelación con cargo y finalización |
| Seguridad | Login con JWT (60 min), contraseñas con BCrypt, autorización por rol y por dueño del recurso |
| Plataforma | Health check (Actuator), documentación con Swagger UI y `openapi.json` |
| Frontend | Interfaz web en HTML, CSS y JavaScript que consume la API |

### Fuera del alcance

- Pagos reales, facturación o pasarelas de pago (los costos solo se calculan y se guardan).
- Notificaciones por correo, SMS o push.
- Reservas recurrentes (todos los martes, por ejemplo) y listas de espera.
- Varias zonas horarias: todo el sistema opera en `America/Bogota`.
- Renovación de tokens (*refresh tokens*) y recuperación de contraseña.
- Autorregistro de miembros: solo el `ADMIN` o el `RECEPTIONIST` registran miembros.

---

## 2. Actores

| Actor | Tipo | Descripción |
|---|---|---|
| **Visitante** | Humano, sin sesión | Cualquier persona o sistema sin token. Solo accede a login, health check y documentación |
| **ADMIN** | Humano, empleado | Administrador del coworking. Puede hacer todo y es el **único** que crea, modifica o elimina catálogos |
| **RECEPTIONIST** | Humano, empleado | Gestiona los miembros y **todas** las reservas. No modifica catálogos |
| **MEMBER** | Humano, cliente | Miembro del coworking con cuenta. Consulta catálogos y disponibilidad. Crea, ve, modifica y cancela **solo sus** reservas y ve **solo su** consumo |
| **Reloj del sistema** | Sistema | Fuente de la hora actual (`Clock`). Las reglas RN-03 y RN-08 dependen de "ahora" |

Los empleados (`ADMIN` y `RECEPTIONIST`) tienen cuenta, pero **no son miembros**: no tienen plan, no reservan a su nombre y no consumen horas.

---

## 3. Glosario

| Término | Entidad | Definición |
|---|---|---|
| **Sede** | `Location` | Lugar físico del coworking, con ciudad, dirección y horario de apertura y cierre |
| **Sala** | `Room` | Espacio reservable dentro de una sede. Tiene tipo, capacidad, tarifa por hora y puede estar activa o inactiva |
| **Tipo de sala** | `RoomType` | `MEETING_ROOM` (sala de reuniones), `PRIVATE_OFFICE` (oficina privada) o `DESK` (escritorio) |
| **Equipamiento** | `Equipment` | Elemento disponible en una sala (proyector, pizarra, etc.). Una sala tiene varios y un equipamiento está en varias salas |
| **Servicio adicional** | `AdditionalService` | Servicio con costo que se agrega a una reserva (café, catering, impresión...) |
| **Plan de membresía** | `MembershipPlan` | Plan que contrata un miembro: horas incluidas por mes, descuento sobre excedentes y máximo de reservas activas |
| **Miembro** | `Member` | Cliente del coworking que contrata un plan. Es a nombre de quien se hacen las reservas |
| **Cuenta de usuario** | `UserAccount` | Credenciales para iniciar sesión (usuario, contraseña BCrypt y rol). Puede pertenecer a un miembro o a un empleado |
| **Estado del miembro** | `MemberStatus` | `ACTIVE` o `SUSPENDED`. Un miembro suspendido existe, pero no puede reservar |
| **Reserva** | `Booking` | Uso de una sala por un miembro en un rango de tiempo, con asistentes, estado y costos |
| **Detalle de reserva** | `BookingItem` | Servicio adicional agregado a una reserva, con cantidad y precio unitario aplicado |
| **Estado de la reserva** | `BookingStatus` | `PENDING`, `CONFIRMED`, `COMPLETED` o `CANCELLED` |
| **Reserva activa futura** | — | Reserva `PENDING` o `CONFIRMED` cuya hora de inicio todavía no ha llegado (RN-06) |
| **Horas incluidas** | — | Horas que el plan cubre cada mes calendario sin costo de sala |
| **Horas excedentes** | — | Horas reservadas en el mes por encima de las incluidas. Se cobran con descuento |
| **Descuento de excedente** | `overageDiscount` | Porcentaje de descuento sobre la tarifa por hora para las horas excedentes |
| **Costo de sala** | `roomCost` | Horas excedentes × `hourlyRate` × (1 − `overageDiscount`/100) |
| **Costo de servicios** | `servicesCost` | Suma de `quantity` × `appliedUnitPrice` de los detalles |
| **Costo total** | `totalCost` | `roomCost` + `servicesCost` |
| **Precio aplicado** | `appliedUnitPrice` | Precio del servicio vigente al momento de agregarlo. No cambia si luego cambia el precio del catálogo |
| **Cargo por cancelación** | `cancellationFee` | Valor que se cobra al cancelar según la anticipación (RN-08) |
| **Disponibilidad** | — | Conjunto de salas activas de una sede sin reservas `PENDING` o `CONFIRMED` que se crucen con el rango consultado |
| **Solapamiento** | — | Dos rangos se cruzan si uno empieza antes de que el otro termine. Si uno termina justo cuando empieza el otro, **no** se cruzan |
| **JWT** | — | Token firmado que identifica al usuario y su rol. Vence a los 60 minutos |

---

## 4. Casos de uso

### Diagrama

```mermaid
flowchart LR
    V([Visitante])
    A([ADMIN])
    R([RECEPTIONIST])
    M([MEMBER])

    subgraph Plataforma
        CU01[CU-01 Iniciar sesión]
        CU02[CU-02 Consultar perfil]
        CU03[CU-03 Verificar estado]
        CU04[CU-04 Consultar documentación]
    end

    subgraph Catálogos
        CU05[CU-05 Consultar catálogos]
        CU06[CU-06 Gestionar catálogos]
    end

    subgraph Miembros
        CU07[CU-07 Registrar miembro]
        CU08[CU-08 Consultar y listar miembros]
        CU09[CU-09 Actualizar miembro]
        CU10[CU-10 Suspender o reactivar miembro]
        CU11[CU-11 Eliminar miembro]
        CU12[CU-12 Consultar consumo mensual]
    end

    subgraph Reservas
        CU13[CU-13 Consultar disponibilidad]
        CU14[CU-14 Crear reserva]
        CU15[CU-15 Consultar y listar reservas]
        CU16[CU-16 Agregar o quitar servicios]
        CU17[CU-17 Confirmar reserva]
        CU18[CU-18 Cancelar reserva]
        CU19[CU-19 Completar reserva]
    end

    V --> CU01 & CU03 & CU04
    A --> CU02 & CU05 & CU06 & CU07 & CU08 & CU09 & CU10 & CU11 & CU12
    A --> CU13 & CU14 & CU15 & CU16 & CU17 & CU18 & CU19
    R --> CU02 & CU05 & CU07 & CU08 & CU09 & CU10 & CU11 & CU12
    R --> CU13 & CU14 & CU15 & CU16 & CU17 & CU18 & CU19
    M --> CU02 & CU05 & CU08 & CU12 & CU13 & CU14 & CU15 & CU16 & CU18
```

### Listado

| ID | Caso de uso | Actores | RF |
|---|---|---|---|
| CU-01 | Iniciar sesión | Visitante | RF-11 |
| CU-02 | Consultar perfil (usuario, rol y `memberId`) | Todos los autenticados | RF-14 |
| CU-03 | Verificar estado del servicio | Visitante | RF-15 |
| CU-04 | Consultar documentación de la API | Visitante | RF-13 |
| CU-05 | Consultar catálogos | Todos los autenticados | RF-01 |
| CU-06 | Crear, actualizar y eliminar catálogos | ADMIN | RF-01 |
| CU-07 | Registrar miembro con su cuenta | ADMIN, RECEPTIONIST | RF-02 |
| CU-08 | Consultar y listar miembros | ADMIN, RECEPTIONIST, MEMBER (solo el suyo) | RF-02 |
| CU-09 | Actualizar nombre, email y plan de un miembro | ADMIN, RECEPTIONIST | RF-02 |
| CU-10 | Suspender o reactivar un miembro | ADMIN, RECEPTIONIST | RF-02 |
| CU-11 | Eliminar un miembro | ADMIN, RECEPTIONIST | RF-02 |
| CU-12 | Consultar consumo mensual | ADMIN, RECEPTIONIST, MEMBER (solo el suyo) | RF-10 |
| CU-13 | Consultar disponibilidad de salas | Todos los autenticados | RF-03 |
| CU-14 | Crear reserva con servicios | ADMIN, RECEPTIONIST, MEMBER (a su nombre) | RF-04 |
| CU-15 | Consultar y listar reservas | ADMIN, RECEPTIONIST, MEMBER (solo las suyas) | RF-05 |
| CU-16 | Agregar o quitar servicios de una reserva | ADMIN, RECEPTIONIST, MEMBER (solo las suyas) | RF-06 |
| CU-17 | Confirmar reserva | ADMIN, RECEPTIONIST | RF-07 |
| CU-18 | Cancelar reserva | ADMIN, RECEPTIONIST, MEMBER (solo las suyas) | RF-08 |
| CU-19 | Completar reserva | ADMIN, RECEPTIONIST | RF-09 |

### Especificación de los casos principales

#### CU-14 Crear reserva

| Campo | Detalle |
|---|---|
| **Actores** | ADMIN, RECEPTIONIST, MEMBER |
| **Precondición** | El usuario tiene un JWT válido |
| **Entrada** | `roomId`, `memberId` (solo empleados), `startTime`, `endTime`, `attendees`, lista de servicios (`serviceId`, `quantity`) |
| **Postcondición** | Reserva en estado `PENDING` con `roomCost`, `servicesCost` y `totalCost` calculados |

**Flujo principal**

1. El usuario envía la solicitud de reserva.
2. Si es `MEMBER`, el sistema toma el `memberId` de su token. Si es empleado, usa el `memberId` enviado.
3. El sistema bloquea la sala para evitar solicitudes simultáneas.
4. El sistema valida las reglas RN-02, RN-03, RN-04, RN-05, RN-06 y RN-01.
5. El sistema calcula el costo de sala según las horas disponibles del plan en ese mes (RN-07).
6. El sistema agrega los servicios con el precio vigente y calcula el costo de servicios.
7. El sistema guarda la reserva en `PENDING` y responde **201** con la reserva y sus costos.

**Flujos alternativos**

| Condición | Respuesta |
|---|---|
| Datos faltantes o con formato inválido | **400** |
| La sala, el miembro o un servicio no existen | **404** |
| Un `MEMBER` intenta reservar a nombre de otro | **403** |
| Se viola alguna regla RN-01 a RN-06 | **409** con el código de la regla |

#### CU-18 Cancelar reserva

| Campo | Detalle |
|---|---|
| **Actores** | ADMIN, RECEPTIONIST, MEMBER (solo las suyas) |
| **Precondición** | La reserva está en `PENDING` o `CONFIRMED` |
| **Postcondición** | Reserva en `CANCELLED` con su `cancellationFee` |

**Flujo principal**

1. El usuario solicita cancelar la reserva.
2. El sistema calcula la anticipación: tiempo entre "ahora" y `startTime`.
3. Con **24 h o más**: cargo 0 y las horas vuelven al plan.
4. Entre **24 h y 2 h**: cargo del 50 % del `roomCost`.
5. El sistema cambia el estado a `CANCELLED`, guarda el cargo y responde **200**.

**Flujos alternativos**

| Condición | Respuesta |
|---|---|
| Faltan **menos de 2 h**, o la reserva ya empezó | **409** RN-08 |
| La reserva está `COMPLETED` o `CANCELLED` | **409** RN-09 |
| Un `MEMBER` intenta cancelar una reserva ajena | **403** |

#### CU-07 Registrar miembro

| Campo | Detalle |
|---|---|
| **Actores** | ADMIN, RECEPTIONIST |
| **Entrada** | `documentNumber`, `fullName`, `email`, `planId`, `username`, `password` |
| **Postcondición** | Se crean a la vez el `Member` (estado `ACTIVE`) y su `UserAccount` (rol `MEMBER`) |

**Flujos alternativos:** documento, email o usuario repetidos → **409** RN-11. Plan inexistente → **404**.

#### CU-13 Consultar disponibilidad

**Entrada:** `sedeId`, `fecha`, `horaInicio`, `horaFin` y, opcionalmente, `capacidadMinima` y `equipamientoIds`.

**Salida:** salas **activas** de la sede, con capacidad mayor o igual a la mínima, que tengan **todo** el equipamiento pedido y que no tengan reservas `PENDING` o `CONFIRMED` que se crucen con el rango.

---

## 5. Modelo entidad-relación

Las entidades, atributos y tablas se nombran en inglés.

```mermaid
erDiagram
    LOCATIONS ||--o{ ROOMS : "tiene"
    ROOMS }o--o{ EQUIPMENT : "room_equipment"
    MEMBERSHIP_PLANS ||--o{ MEMBERS : "contratan"
    MEMBERS ||--o| USER_ACCOUNTS : "inicia sesión con"
    ROOMS ||--o{ BOOKINGS : "se reserva en"
    MEMBERS ||--o{ BOOKINGS : "hace"
    BOOKINGS ||--o{ BOOKING_ITEMS : "incluye"
    ADDITIONAL_SERVICES ||--o{ BOOKING_ITEMS : "se aplica en"

    LOCATIONS {
        BIGINT id PK
        VARCHAR name
        VARCHAR city
        VARCHAR address
        TIME opening_time
        TIME closing_time
    }
    ROOMS {
        BIGINT id PK
        BIGINT location_id FK
        VARCHAR name "UK con location_id"
        VARCHAR type "RoomType"
        INT capacity
        DECIMAL hourly_rate
        BOOLEAN active
    }
    EQUIPMENT {
        BIGINT id PK
        VARCHAR name UK
    }
    MEMBERSHIP_PLANS {
        BIGINT id PK
        VARCHAR name UK
        INT included_hours_per_month
        DECIMAL overage_discount "porcentaje"
        INT max_active_bookings
    }
    MEMBERS {
        BIGINT id PK
        VARCHAR document_number UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR status "MemberStatus"
        BIGINT plan_id FK
    }
    USER_ACCOUNTS {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password "BCrypt"
        VARCHAR role "Role"
        BIGINT member_id FK "UK, nulo para empleados"
    }
    BOOKINGS {
        BIGINT id PK
        BIGINT room_id FK
        BIGINT member_id FK
        DATETIME start_time
        DATETIME end_time
        INT attendees
        VARCHAR status "BookingStatus"
        DECIMAL room_cost
        DECIMAL services_cost
        DECIMAL total_cost
        DECIMAL cancellation_fee
    }
    ADDITIONAL_SERVICES {
        BIGINT id PK
        VARCHAR name UK
        DECIMAL unit_price
    }
    BOOKING_ITEMS {
        BIGINT id PK
        BIGINT booking_id FK
        BIGINT service_id FK
        INT quantity
        DECIMAL applied_unit_price
    }
```

### Entidades y configuración JPA

| Entidad · tabla | Relaciones | Decisiones JPA |
|---|---|---|
| `Location` · `locations` | 1 → N `Room` | `@OneToMany(mappedBy = "location")`. Dueño de la relación: `Room` |
| `Room` · `rooms` | N → 1 `Location` · N ↔ N `Equipment` | `@ManyToOne(fetch = LAZY)`. `@ManyToMany` con `@JoinTable(name = "room_equipment")`. Restricción única (`location_id`, `name`) |
| `Equipment` · `equipment` | N ↔ N `Room` | Lado inverso: `@ManyToMany(mappedBy = "equipment")` |
| `MembershipPlan` · `membership_plans` | 1 → N `Member` | `@OneToMany(mappedBy = "plan")` |
| `Member` · `members` | N → 1 `MembershipPlan` · 1 ↔ 1 `UserAccount` | `@ManyToOne(fetch = LAZY)` al plan. `@OneToOne(mappedBy = "member")` a la cuenta |
| `UserAccount` · `user_accounts` | 1 ↔ 1 `Member` (opcional) | Dueño de la relación 1↔1: `@OneToOne @JoinColumn(name = "member_id", unique = true)`, nulo para empleados |
| `Booking` · `bookings` | N → 1 `Room` · N → 1 `Member` · 1 → N `BookingItem` | `@ManyToOne(fetch = LAZY)`. `@OneToMany(mappedBy = "booking", cascade = ALL, orphanRemoval = true)` |
| `AdditionalService` · `additional_services` | 1 → N `BookingItem` | `@OneToMany(mappedBy = "service")` |
| `BookingItem` · `booking_items` | N → 1 `Booking` · N → 1 `AdditionalService` | Entidad intermedia. Se crea y se borra solo desde `Booking` (`cascade` + `orphanRemoval`) |

**Criterios generales:**

- Todas las colecciones usan `fetch = LAZY`. Los listados cargan sus relaciones con `@EntityGraph` o `JOIN FETCH` para evitar el problema **N+1**.
- Los montos usan `BigDecimal` con `@Column(precision = 12, scale = 2)`, nunca `double`.
- Las fechas usan `LocalDateTime` y los horarios de sede `LocalTime`.
- Los enums se guardan como texto: `@Enumerated(EnumType.STRING)`.

### Enumeraciones

| Enumeración | Valores |
|---|---|
| `RoomType` | `MEETING_ROOM`, `PRIVATE_OFFICE`, `DESK` |
| `MemberStatus` | `ACTIVE`, `SUSPENDED` |
| `BookingStatus` | `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED` |
| `Role` | `ADMIN`, `RECEPTIONIST`, `MEMBER` |

### Restricciones de unicidad (RN-11)

| Tabla | Columna(s) únicas |
|---|---|
| `members` | `document_number` · `email` |
| `user_accounts` | `username` · `member_id` |
| `rooms` | (`location_id`, `name`) |
| `equipment` | `name` |
| `additional_services` | `name` |
| `membership_plans` | `name` |

---

## 6. Ciclo de vida de una reserva

```mermaid
stateDiagram-v2
    [*] --> PENDING: Crear (RF-04)
    PENDING --> CONFIRMED: Confirmar (RF-07)
    CONFIRMED --> COMPLETED: Completar (RF-09)
    PENDING --> CANCELLED: Cancelar (RF-08)
    CONFIRMED --> CANCELLED: Cancelar (RF-08)
    COMPLETED --> [*]
    CANCELLED --> [*]
```

| Transición | Permitida | Si no |
|---|:-:|---|
| `PENDING → CONFIRMED` | ✅ | — |
| `CONFIRMED → COMPLETED` | ✅ | — |
| `PENDING → CANCELLED` | ✅ | — |
| `CONFIRMED → CANCELLED` | ✅ | — |
| Cualquier otra (ej. `CANCELLED → CONFIRMED`, `PENDING → COMPLETED`) | ❌ | **409** RN-09 |

Solo en `PENDING` se pueden agregar o quitar servicios (RN-10).

---

## 7. Reglas de negocio

| Código | Regla | Cómo se implementa |
|---|---|---|
| **RN-01** | Una sala no puede tener dos reservas `PENDING` o `CONFIRMED` que se crucen, ni con solicitudes simultáneas | Consulta de solapamiento (`start < nuevoFin AND end > nuevoInicio`) **después** de bloquear la fila de la sala con `PESSIMISTIC_WRITE` dentro de la transacción. La segunda solicitud espera al bloqueo y luego detecta el cruce |
| **RN-02** | Duración entre 30 min y 8 h, en múltiplos de 30 min, mismo día | Validación en el servicio con los valores de `BookingPolicy` |
| **RN-03** | Dentro del horario de la sede, futura y con al menos 1 h de anticipación | Comparación con `LocalDateTime.now(clock)` |
| **RN-04** | Sala activa y asistentes ≤ capacidad | Validación en el servicio |
| **RN-05** | Solo reserva un miembro `ACTIVE` | Validación en el servicio |
| **RN-06** | No superar `maxActiveBookings` en reservas activas futuras | Conteo de reservas `PENDING`/`CONFIRMED` del miembro con `startTime` posterior a ahora |
| **RN-07** | Horas incluidas en el mes sin costo; excedentes a `hourlyRate × (1 − overageDiscount)`; servicios a `quantity × unitPrice`; `appliedUnitPrice` guarda el precio vigente | Cálculo en un componente de costos |
| **RN-08** | Cancelación: ≥ 24 h sin cargo y devuelve horas; entre 24 h y 2 h, 50 % del costo de sala; < 2 h o ya empezada, no se puede | Comparación con `Clock` y valores de `BookingPolicy` |
| **RN-09** | Solo las transiciones del diagrama de estados | Método de transición en la entidad o el servicio |
| **RN-10** | Servicios solo se cambian en `PENDING` | Validación antes de modificar los detalles |
| **RN-11** | Únicos: documento, email y usuario del miembro; nombre de sala dentro de su sede; nombres de equipamiento, servicio y plan | Validación previa en el servicio (409) + restricciones `UNIQUE` en la base |
| **RN-12** | No se elimina nada en uso | Consulta de existencia antes de eliminar (409) |
| **RN-13** | Cada rol solo hace lo de la sección 1 | Reglas por ruta en `SecurityConfig` + `@PreAuthorize` para el dueño del recurso |

Toda violación de una regla responde **409** con el cuerpo único `{"error", "codigo", "timestamp"}`, salvo RN-13, que responde **403**.

---

## 8. Trazabilidad

### Requisitos → casos de uso → endpoints → reglas

| RF | Requisito | CU | Endpoints | Reglas |
|---|---|---|---|---|
| RF-01 | CRUD de catálogos | CU-05, CU-06 | `/api/sedes`, `/api/salas`, `/api/equipamientos`, `/api/servicios-adicionales`, `/api/planes` | RN-11, RN-12 |
| RF-02 | Gestión de miembros | CU-07 a CU-11 | `/api/miembros/**` | RN-11, RN-12 |
| RF-03 | Disponibilidad | CU-13 | `GET /api/disponibilidad` | RN-01, RN-04 |
| RF-04 | Crear reserva con costo | CU-14 | `POST /api/reservas` | RN-01 a RN-07 |
| RF-05 | Consultar y listar reservas | CU-15 | `GET /api/reservas`, `GET /api/reservas/{id}` | RN-13 |
| RF-06 | Agregar o quitar servicios | CU-16 | `POST /api/reservas/{id}/servicios`, `DELETE /api/reservas/{id}/servicios/{servicioId}` | RN-07, RN-10 |
| RF-07 | Confirmar reserva | CU-17 | `POST /api/reservas/{id}/confirmar` | RN-09 |
| RF-08 | Cancelar con cargo | CU-18 | `POST /api/reservas/{id}/cancelar` | RN-08, RN-09 |
| RF-09 | Completar reserva | CU-19 | `POST /api/reservas/{id}/completar` | RN-09 |
| RF-10 | Consumo mensual | CU-12 | `GET /api/miembros/{id}/consumo` | RN-07, RN-08 |
| RF-11 | Login con JWT (60 min) | CU-01 | `POST /auth/login` | — |
| RF-12 | JWT obligatorio y permisos | Todos | Todos los no públicos | RN-13 |
| RF-13 | Documentación Swagger | CU-04 | `/doc/swagger-ui.html`, `/v3/api-docs` | — |
| RF-14 | Perfil del usuario | CU-02 | `GET /auth/perfil` | — |
| RF-15 | Estado del servicio | CU-03 | `GET /actuator/health` | — |

### Escenarios de aceptación → reglas

| # | Escenario | Resultado | Regla / RF |
|---|---|---|---|
| 1 | Reservar una sala libre con 2 servicios | 201 con costo | RF-04, RN-07 |
| 2 | Reservar en un horario que se cruza | 409 RN-01 | RN-01 |
| 3 | Reservar de 10:00 a 11:00 cuando otra va de 09:00 a 10:00 | 201 | RN-01 (bordes) |
| 4 | Reservar 45 min, o fuera del horario de la sede | 409 | RN-02, RN-03 |
| 5 | Cancelar con 30 h de anticipación | 200, cargo 0 | RN-08 |
| 6 | Cancelar con 5 h de anticipación | 200, cargo del 50 % | RN-08 |
| 7 | Cancelar con 1 h de anticipación | 409 | RN-08 |
| 8 | Confirmar una reserva cancelada | 409 | RN-09 |
| 9 | Un miembro consulta la reserva de otro | 403 | RN-13 |
| 10 | Endpoint protegido sin token o con token alterado | 401 | RF-12 |
| 11 | Eliminar una sala con reservas futuras | 409 | RN-12 |
| 12 | Crear una sede sin nombre | 400 | Validación |
| 13 | Dos solicitudes simultáneas para la misma sala y horario | Una 201 y la otra 409 | RN-01 (concurrencia) |
| 14 | Listar miembros con `?estado=SUSPENDED` | 200 solo suspendidos | RF-02 |

---

## 9. Supuestos

Decisiones tomadas donde el enunciado no es explícito:

| # | Supuesto |
|---|---|
| S-01 | Todo el sistema trabaja en la zona horaria `America/Bogota`. Los `timestamp` del cuerpo de error se expresan en UTC (`...Z`) |
| S-02 | Dos reservas se cruzan si `inicioA < finB` y `finA > inicioB`. Si una termina exactamente cuando empieza la otra, **no** se cruzan (escenario 3) |
| S-03 | La reserva debe empezar y terminar dentro del horario de la sede: `startTime ≥ openingTime` y `endTime ≤ closingTime` |
| S-04 | Las horas del plan se cuentan por **mes calendario**, según el mes de `startTime` |
| S-05 | Cuentan como horas usadas las reservas `PENDING`, `CONFIRMED` y `COMPLETED` del mes. Las `CANCELLED` con 24 h o más **no** cuentan (se devolvieron las horas). Las canceladas entre 24 h y 2 h **siguen contando**, porque se cobró el cargo |
| S-06 | Al crear una reserva, las horas incluidas disponibles = horas del plan − horas ya usadas en ese mes. Las horas de la nueva reserva que superen ese saldo son excedentes y se cobran (RN-07) |
| S-07 | `overageDiscount` se guarda como porcentaje (ej. `20` = 20 %). `roomCost` = excedente × `hourlyRate` × (1 − `overageDiscount`/100) |
| S-08 | El cargo por cancelación del 50 % se calcula sobre `roomCost` (el costo de la sala), no sobre el `totalCost` |
| S-09 | Un `MEMBER` siempre reserva a su nombre: el `memberId` se toma del token y se ignora cualquier otro enviado. `ADMIN` y `RECEPTIONIST` indican el `memberId` |
| S-10 | Se puede reservar a nombre de un miembro sin cuenta (solo empleados) |
| S-11 | Una reserva activa futura (RN-06) es `PENDING` o `CONFIRMED` con `startTime` posterior a ahora |
| S-12 | En disponibilidad, si se envían varios `equipamientoIds`, la sala debe tener **todos** |
| S-13 | Una sala inactiva no aparece en disponibilidad ni puede reservarse. Sus reservas existentes no cambian |
| S-14 | Agregar un servicio que ya está en la reserva **suma** la cantidad; conserva el `appliedUnitPrice` original |
| S-15 | `PUT /api/miembros/{id}` actualiza nombre, email y plan. El documento no se modifica |
| S-16 | Al eliminar un miembro (sin reservas) también se elimina su cuenta |
| S-17 | Un miembro suspendido puede iniciar sesión y consultar sus datos, pero no puede reservar (RN-05) |
| S-18 | RN-12 para salas y miembros: no se eliminan si tienen **cualquier** reserva (pasada o futura), para conservar el historial y la integridad referencial |
| S-19 | Completar una reserva solo es posible desde `CONFIRMED` (RN-09) |
| S-20 | `DELETE` exitoso responde **200 sin cuerpo**, como indica el enunciado |
| S-21 | El consumo mensual (`?mes=yyyy-MM`) usa el mes actual si no se envía el parámetro |

---

## 10. Arquitectura

### Capas

```mermaid
flowchart TB
    FE[Frontend<br/>HTML · CSS · JavaScript] -->|HTTP + JWT| C
    SW[Swagger UI / Postman / curl] -->|HTTP + JWT| C
    subgraph Backend Spring Boot
        SEC[Seguridad<br/>Filtro JWT · SecurityConfig · @PreAuthorize] --> C
        C[presentation<br/>Controllers · DTO request/response] --> S
        S[business<br/>Servicios interfaz + implementación · reglas RN · @Transactional] --> P
        P[persistence<br/>Entidades JPA · Repositorios]
        EX[GlobalExceptionHandler<br/>@RestControllerAdvice] -.-> C
    end
    P --> DB[(MySQL 8<br/>coworkhub)]
```

### Paquetes

```
com.coworkhub
├── config          → AppConfig (Clock, PasswordEncoder), BookingPolicy, OpenApiConfig, SecurityConfig
├── presentation    → controllers y DTO (records)
├── business        → servicios (interfaz + implementación) y excepciones de negocio
├── persistence     → entidades, enums y repositorios
└── security        → JWT y detalles de usuario
```

| Capa | Responsabilidad | Regla |
|---|---|---|
| `presentation` | Recibir la petición, validar el DTO con `@Valid` y devolver el DTO de salida | Nunca devuelve entidades |
| `business` | Reglas de negocio y transacciones | `@Transactional` en las escrituras; lanza excepciones propias |
| `persistence` | Acceso a datos | Repositorios Spring Data con consultas derivadas y `JOIN FETCH` |
