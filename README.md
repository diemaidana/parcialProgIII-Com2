# Sistema de Gestión de Overbooking y Reservas
* Primer Parcial - C2
* TUP - 2do Año Programación 3 
* UTNMDP - Regional Mar del Plata 
* Profesor: Tec. Mango Eduardo

---

## Objetivo del Proyecto
La aerolínea necesita digitalizar y automatizar su sistema de reservas para optimizar la ocupación de sus aviones mediante una estrategia de overbooking controlado, gestionando además las contingencias de reembolsos y reasignaciones automáticas cuando el sistema se sature.

## Modelo de Datos (DER)

### Entidades y Atributos:
* **pasajeros:** `id` (integer), `nombre_apellido` (varchar), `pasaporte` (varchar), `es_frecuente_vip` (boolean), `activo` (boolean).
* **vuelos:** `id` (integer), `codigo_vuelo` (varchar), `origen` (varchar), `destino` (varchar), `fecha_hora` (datetime), `capacidad_max` (integer), `precio_base` (decimal).
* **reservas:** `id` (integer), `codigo_reserva` (varchar), `fecha_reserva` (date), `monto_abonado` (decimal), `estado` (varchar), `id_pasajero` (integer), `id_vuelo` (integer). 

> **Nota sobre vuelos:** Los vuelos serán provistos como entidad dentro de JPA, así como un archivo `.sql` que inicialice su estado en la base de datos, por lo que no deberán gestionar su CRUD.

> **Estados posibles de la reserva:** Pendiente, Confirmada, Reembolsada y Reasignada.

---

## Requisitos Funcionales

### Gestión de Pasajeros
* Permitir hacer ALTA y BAJA de pasajeros.
* La baja debe ser lógica y no debe permitir dar de baja un pasajero con reservas pendientes.
* Permitir visualizar una lista de los pasajeros, con opción de filtrar por nombre, apellido y/o pasaporte.
* Obtener todos los pasajeros de un vuelo en particular.

### Gestión de Reservas
* **Nueva Reserva:** Para un pasajero y a un vuelo específico (basado en `codigo_vuelo`).
    * El vuelo no debe haber ocurrido aún.
    * Debe validar la capacidad máxima (overbooking).
    * El pasajero debe estar activo.
* **Confirmar Reserva:**
    * Se debe verificar no haber superado la capacidad máxima del vuelo.
    * Si se supera, aplicar lógica de reasignación automática.
    * Retornar la reserva confirmada, la reserva con el nuevo vuelo (reasignación), o un `ReembolsoDTO` (si fue reembolsada).
* **Cancelar Reserva:**
    * Aplicar reglas de reembolso.
    * Devolver un `ReembolsoDTO` con la info de la reserva, fecha del reembolso y monto devuelto.

---

##  Reglas de Negocio y Validaciones

* **Control de Overbooking:** Un vuelo permite reservas por encima de su `capacidad_max`, con un límite estricto calculado como: `Capacidad Máxima + (Capacidad Máxima * 0.2)`. Si se supera este 20% extra, la operación debe fallar.
* **Política de Reembolso Monetario:** Al cancelar, la reserva cambia a estado `REEMBOLSADA` (registro histórico). El monto se calcula así:
    * Pasajero VIP: 100% de reembolso.
    * Pasajero No VIP: 70% de reembolso (penalización del 30%).
    * Vuelo a menos de 48hs: 50% de reembolso para todos (VIP y No VIP).
* **Lógica de Reasignación Automática (Pasajero Overbooked):** Si al intentar confirmar, el vuelo alcanzó su `capacidad_max`, la reserva se reasigna al vuelo más cercano en fecha con idéntico origen y destino (estado `Reasignada`). Si no hay vuelos aceptables, pasa a `REEMBOLSADA` devolviendo el 100% del monto, sin importar si es VIP.

---

## Guía de Endpoints

| Método | Enlace (URI) | Descripción Funcional                                                                                                               | Códigos HTTP |
| :--- | :--- |:------------------------------------------------------------------------------------------------------------------------------------| :--- |
| **POST** | `/api/pasajeros` | Crea un nuevo pasajero. Requiere validación de campos DTO.                                                                          | 201 Created / 400 Bad Request |
| **DELETE** | `/api/pasajeros/{id}` | Baja lógica (`activo = false`). Falla si tiene reservas Pendientes.                                                                 | 200 OK / 400 Bad Request / 404 Not Found |
| **GET** | `/api/pasajeros` | Retorna lista completa. Permite filtrar por nombre/pasaporte vía Query Params.                                                      | 200 OK |
| **GET** | `/api/pasajeros/vuelo/{idVuelo}` | Retorna pasajeros asociados a un ID de vuelo específico.                                                                            | 200 OK / 404 Not Found |
| **POST** | `/api/reservas` | Registra reserva Pendiente. Verifica vuelo no ocurrido, pasajero activo y límite 20% overbooking.                                   | 201 Created / 400 Bad Request / 409 Conflict |
| **POST** | `/api/reservas/{id}/confirmar` | Pasa reserva a Confirmada. Aplica Reasignación si está lleno. Si no hay alternativas, pasa a Reembolsada 100%.                      | 200 OK / 404 Not Found / 409 Conflict |
| **POST** | `/api/reservas/{id}/cancelar` | Cancela reserva (estado Reembolsada). Aplica penalizaciones (<48hs, VIP/regular). Retorna ReembolsoDTO.                             | 200 OK / 400 Bad Request / 404 Not Found |

---

## Restricciones Técnicas Obligatorias

* **Mapeo y BD:** Entidades correctamente mapeadas con JPA/Hibernate respetando relaciones y validaciones (no nulos, únicos).
* **Uso Estricto de DTOs:** No exponer entidades JPA en controladores. Usar DTOs para entrada y salida.
* **Validaciones del Framework:** Obligatorio usar `@Valid` y anotaciones (`@NotNull`, `@Min`, `@Size`, etc.) en DTOs de entrada.
* **Excepciones Centralizadas:** Al menos una regla de negocio compleja (ej. Overbooking superado) debe lanzar una Custom Exception procesada por `@ControllerAdvice`, retornando código HTTP adecuado (ej: 400 o 409) con mensaje claro.
* **Arquitectura:** Implementar arquitectura en capas (Controller - Service - Repository) respetando principios SOLID.

---