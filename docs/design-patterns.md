# Patrones de Diseño — RifasDUOC
## Unidades 2.1 y 2.2

## Resumen de patrones implementados

| Patrón | Categoría | Clase principal | Propósito |
|--------|-----------|-----------------|-----------|
| Factory Method | Creacional | `RifaFactory` | Crear rifas con configs predeterminadas |
| Builder | Creacional | `RifaBuilder` | API fluida para construir rifas |
| Strategy | Comportamiento | `SorteoStrategy` | Algoritmos de sorteo intercambiables |
| Observer | Comportamiento | `RifaEventListener` | Eventos de dominio desacoplados |
| Decorator | Estructural | `RifaServiceDecorator` | Logging sin modificar el servicio |
| Repository | Arquitectural | `RifaRepository` | Abstracción de acceso a datos |
| Singleton | Creacional | Beans de Spring | Instancia única por bean |
| Circuit Breaker | Resiliencia | `GatewayConfig` | Tolerancia a fallos en gateway |

---

## Patrones Creacionales

### Factory Method
**Problema:** Necesitamos crear distintos tipos de rifas con configuraciones específicas.

```java
// Sin Factory (código repetido en múltiples lugares):
Rifa rifa = new Rifa();
rifa.setPrecioTicket(new BigDecimal("5000"));
rifa.setTotalTickets(50);
// ... 20 líneas más ...

// Con Factory (una línea):
Rifa rifa = rifaFactory.crearRifa(TipoRifa.PREMIUM, "Gran Rifa", "Descripción");
```

**Archivos:** `rifa-service/src/.../patterns/factory/RifaFactory.java`

---

### Builder
**Problema:** Constructores con demasiados parámetros son difíciles de leer y usar.

```java
// Sin Builder (ilegible, propenso a errores):
new Rifa("nombre", "desc", 2500.0, 200, null, ACTIVA, PREMIUM, fecha, null)

// Con Builder (fluido, auto-documentado):
RifaBuilder.nuevo()
    .conNombre("Gran Rifa DUOC")
    .conPrecioTicket(2500)
    .tipoPremium()
    .sorteoEn(LocalDateTime.now().plusDays(30))
    .build()
```

**Archivos:** `rifa-service/src/.../patterns/builder/RifaBuilder.java`

---

## Patrones de Comportamiento

### Strategy
**Problema:** El algoritmo de sorteo puede cambiar (aleatorio, ponderado, secuencial).

```java
// Inyección del mapa de estrategias por Spring:
private final Map<String, SorteoStrategy> estrategias;

// Selección en tiempo de ejecución:
SorteoStrategy estrategia = estrategias.get("sorteoPonderado");
List<Ticket> ganadores = estrategia.seleccionarGanadores(tickets, 3);
```

**Para agregar una nueva estrategia:** solo crear una clase que implemente `SorteoStrategy`.

**Archivos:** `rifa-service/src/.../patterns/strategy/`

---

### Observer (Domain Events + Redis Pub/Sub)
**Problema:** El servicio de rifas necesita notificar sin conocer quién escucha.

```
Flujo completo:
RifaService
  → publishEvent(SorteoRealizadoEvent)         [Spring ApplicationEvent]
  → RifaEventListener.onSorteoRealizado()      [@EventListener]
  → redisTemplate.convertAndSend("rifas:..") [Redis Pub/Sub]
  → RedisRifaListener.onMessage()              [notification-service]
  → messagingTemplate.convertAndSend(...)      [WebSocket STOMP]
  → Frontend browser                           [SockJS/STOMP]
```

**Archivos:** `rifa-service/src/.../patterns/observer/` + `notification-service/src/.../listener/`

---

## Patrones Estructurales

### Decorator
**Problema:** Necesitamos logging y métricas sin modificar la lógica de negocio.

```java
// Decorador "envuelve" al servicio real:
RifaService service = new RifaServiceDecorator(new RifaServiceImpl(...));

// Al llamar service.crearRifa():
//  1. Decorator: log INICIO
//  2. Delega a RifaServiceImpl.crearRifa() ← código de negocio sin logs
//  3. Decorator: log FIN + tiempo
```

**Archivos:** `rifa-service/src/.../patterns/decorator/RifaServiceDecorator.java`

---

## Patrones Arquitectónicos

### API Gateway Pattern
El `api-gateway` es el único punto de entrada. Implementa:
- **Rate Limiting** (Redis): max 10 req/s por IP
- **Circuit Breaker** (Resilience4j): fallback si un servicio falla
- **Load Balancing** (Eureka): distribuye carga entre instancias

### Service Discovery (Eureka)
Los microservicios se registran en Eureka y se encuentran por nombre:
```yaml
uri: lb://rifa-service  # Eureka resuelve a la IP real
```

### Repository Pattern
Spring Data JPA genera SQL automáticamente:
```java
List<Rifa> findByEstadoOrderByCreatedAtDesc(EstadoRifa estado);
// → SELECT * FROM rifas WHERE estado = ? ORDER BY created_at DESC
```
