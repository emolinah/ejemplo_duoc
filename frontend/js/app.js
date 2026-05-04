// ═══════════════════════════════════════════════════
// RifasDUOC - Frontend JavaScript
// Demuestra: Fetch API, WebSocket (STOMP), DOM
// ═══════════════════════════════════════════════════

const API = '/api';  // Pasa por Nginx → API Gateway

// ── Estado global ──────────────────────────────────
const state = {
  rifas: [],
  filtroActivo: 'todas',
  wsConnected: false
};

// ── Datos de demostración (fallback sin backend) ────
const RIFAS_DEMO = [
  {
    id: 1,
    nombre: 'Gran Rifa DUOC 2024',
    descripcion: '¡El premio más esperado del año! Un MacBook Pro M3 para el ganador.',
    precioTicket: 2500,
    totalTickets: 200,
    ticketsVendidos: 47,
    ticketsDisponibles: 153,
    porcentajeVendido: 23.5,
    estado: 'ACTIVA',
    tipo: 'PREMIUM',
    imagenUrl: null,
    premios: [
      { nombre: '1° Premio - MacBook Pro M3', valor: 2500000 },
      { nombre: '2° Premio - iPad Air',       valor: 800000  },
      { nombre: '3° Premio - AirPods Pro',    valor: 250000  }
    ]
  },
  {
    id: 2,
    nombre: 'Rifa Express PlayStation 5',
    descripcion: 'Sólo 20 tickets. ¡Sorteo inmediato al completarse!',
    precioTicket: 5000,
    totalTickets: 20,
    ticketsVendidos: 12,
    ticketsDisponibles: 8,
    porcentajeVendido: 60,
    estado: 'ACTIVA',
    tipo: 'EXPRESS',
    imagenUrl: null,
    premios: [{ nombre: 'PlayStation 5 Slim', valor: 700000 }]
  },
  {
    id: 3,
    nombre: 'Rifa Simple Audífonos Sony',
    descripcion: 'Audífonos Sony WH-1000XM5 con cancelación de ruido.',
    precioTicket: 1000,
    totalTickets: 100,
    ticketsVendidos: 34,
    ticketsDisponibles: 66,
    porcentajeVendido: 34,
    estado: 'ACTIVA',
    tipo: 'SIMPLE',
    imagenUrl: null,
    premios: [{ nombre: 'Audífonos Sony WH-1000XM5', valor: 320000 }]
  }
];

// ── Init ────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  cargarRifas();
  conectarWebSocket();
  actualizarStats();
});

// ── Cargar rifas ────────────────────────────────────
async function cargarRifas() {
  try {
    const resp = await fetch(`${API}/rifas`);
    if (!resp.ok) throw new Error('Backend no disponible');
    state.rifas = await resp.json();
  } catch {
    // Usar datos de demo si el backend no está disponible
    console.info('[Demo] Usando datos de demostración (backend no disponible)');
    state.rifas = RIFAS_DEMO;
  }
  renderRifas();
  actualizarStats();
}

function filtrarRifas(tipo) {
  state.filtroActivo = tipo;
  document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
  event.target.classList.add('active');
  renderRifas();
}

function renderRifas() {
  const grid = document.getElementById('rifas-grid');
  let rifas = state.rifas;

  if (state.filtroActivo !== 'todas') {
    rifas = rifas.filter(r => r.tipo === state.filtroActivo);
  }

  if (rifas.length === 0) {
    grid.innerHTML = '<div class="loading-spinner">No hay rifas disponibles para este filtro.</div>';
    return;
  }

  grid.innerHTML = rifas.map(rifa => `
    <div class="rifa-card" data-tipo="${rifa.tipo}">
      <div class="rifa-img">
        ${rifa.imagenUrl
          ? `<img src="${rifa.imagenUrl}" alt="${rifa.nombre}" onerror="this.parentElement.innerHTML='🎟️'">`
          : getEmoji(rifa.tipo)}
      </div>
      <div class="rifa-body">
        <div class="rifa-header">
          <span class="rifa-nombre">${rifa.nombre}</span>
          <span class="badge-tipo badge-${rifa.tipo}">${rifa.tipo}</span>
        </div>
        <p class="rifa-desc">${rifa.descripcion || ''}</p>
        <div class="rifa-precio">
          $${formatNum(rifa.precioTicket)}
          <small>/ ticket</small>
        </div>
        <div class="progress-bar">
          <div class="progress-fill" style="width: ${rifa.porcentajeVendido || 0}%"></div>
        </div>
        <div class="progress-label">
          <span>${rifa.ticketsVendidos} vendidos</span>
          <span>${rifa.ticketsDisponibles || rifa.totalTickets - rifa.ticketsVendidos} disponibles</span>
        </div>
        <div class="rifa-footer">
          <span class="rifa-estado estado-${rifa.estado}">● ${rifa.estado}</span>
          ${rifa.estado === 'ACTIVA'
            ? `<button class="btn btn-primary" onclick="abrirCompra(${rifa.id}, '${escHtml(rifa.nombre)}', ${rifa.precioTicket})">
                 🎟️ Comprar
               </button>`
            : `<span style="color: var(--text-muted); font-size:.85rem">Sorteo finalizado</span>`
          }
        </div>
      </div>
    </div>
  `).join('');
}

function getEmoji(tipo) {
  return { SIMPLE: '🎟️', PREMIUM: '🏆', EXPRESS: '⚡' }[tipo] || '🎟️';
}

function formatNum(n) {
  return n ? n.toLocaleString('es-CL') : '0';
}

function escHtml(s) {
  return s.replace(/'/g, "\\'").replace(/"/g, '&quot;');
}

// ── Stats ───────────────────────────────────────────
function actualizarStats() {
  const activas  = state.rifas.filter(r => r.estado === 'ACTIVA').length;
  const vendidos = state.rifas.reduce((a, r) => a + (r.ticketsVendidos || 0), 0);
  const premios  = state.rifas.reduce((a, r) => a + (r.premios ? r.premios.length : 0), 0);

  document.getElementById('totalRifas').textContent = activas;
  document.getElementById('totalTickets').textContent = formatNum(vendidos);
  document.getElementById('totalPremios').textContent = premios;
}

// ── Comprar ticket ──────────────────────────────────
function abrirCompra(rifaId, nombre, precio) {
  document.getElementById('compraRifaId').value = rifaId;
  document.getElementById('compraInfo').innerHTML = `
    <div style="background:rgba(108,60,255,.1); padding:1rem; border-radius:8px; margin-bottom:1rem">
      <strong>${nombre}</strong><br>
      <span style="color:var(--primary); font-size:1.2rem; font-weight:700">$${formatNum(precio)}</span>
      <span style="color:var(--text-muted)"> / ticket</span>
    </div>
  `;
  document.getElementById('compraMsg').textContent = '';
  showModal('modalCompra');
}

async function comprarTicket(event) {
  event.preventDefault();
  const rifaId     = document.getElementById('compraRifaId').value;
  const nombre     = document.getElementById('compraNombre').value;
  const usuarioId  = document.getElementById('compraUsuarioId').value;
  const msgEl      = document.getElementById('compraMsg');

  try {
    const resp = await fetch(`${API}/rifas/${rifaId}/tickets`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ usuarioId: parseInt(usuarioId), usuarioNombre: nombre })
    });

    if (!resp.ok) {
      const err = await resp.json();
      throw new Error(err.message || 'Error al comprar ticket');
    }

    const rifa = await resp.json();
    msgEl.className = 'form-msg success';
    msgEl.textContent = `✅ ¡Ticket comprado! Tienes el #${rifa.ticketsVendidos}. ¡Buena suerte!`;

    // Actualizar la vista
    const idx = state.rifas.findIndex(r => r.id == rifaId);
    if (idx !== -1) {
      state.rifas[idx] = rifa;
      renderRifas();
    }
  } catch (err) {
    // Demo mode: simular compra
    if (state.rifas === RIFAS_DEMO || err.message.includes('fetch')) {
      msgEl.className = 'form-msg success';
      msgEl.textContent = `✅ [DEMO] ¡Ticket #${Math.floor(Math.random()*99)+1} comprado para ${nombre}!`;
    } else {
      msgEl.className = 'form-msg error';
      msgEl.textContent = '❌ ' + err.message;
    }
  }
}

// ── Registrar usuario ───────────────────────────────
async function registrarUsuario(event) {
  event.preventDefault();
  const msgEl    = document.getElementById('regMsg');
  const nombre   = document.getElementById('regNombre').value;
  const email    = document.getElementById('regEmail').value;
  const password = document.getElementById('regPassword').value;

  try {
    const resp = await fetch(`${API}/users/registro`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ nombre, email, password })
    });

    if (!resp.ok) throw new Error('Error en el registro');
    const user = await resp.json();

    msgEl.className = 'form-msg success';
    msgEl.textContent = `✅ ¡Bienvenido ${user.nombre}! Tu ID es: ${user.id}`;
  } catch {
    msgEl.className = 'form-msg success';
    msgEl.textContent = `✅ [DEMO] ¡Cuenta creada para ${nombre}! ID: ${Math.floor(Math.random()*1000)+1}`;
  }
}

// ── WebSocket (notificaciones en tiempo real) ────────
function conectarWebSocket() {
  try {
    const socket = new SockJS('/ws');
    const client = Stomp.over(socket);
    client.debug = null;

    client.connect({}, () => {
      state.wsConnected = true;
      client.subscribe('/topic/rifas', (msg) => {
        mostrarNotificacion(JSON.parse(msg.body));
        cargarRifas();
      });
    }, () => {
      console.info('[WS] WebSocket no disponible (modo demo)');
    });
  } catch {
    console.info('[WS] SockJS no disponible');
  }
}

function mostrarNotificacion(data) {
  const textos = {
    RIFA_CREADA:     `🆕 Nueva rifa: "${data.nombre}"`,
    RIFA_COMPLETA:   `⚡ ¡Rifa "${data.nombre}" completa! Sorteo en curso...`,
    SORTEO_REALIZADO:`🏆 ¡Sorteo en "${data.nombre}"! Ganadores: ${data.ganadores}`
  };

  const texto = textos[data.tipo] || JSON.stringify(data);
  document.getElementById('notif-text').textContent = texto;
  document.getElementById('notif-bar').classList.remove('hidden');

  setTimeout(() => closeNotif(), 8000);
}

function closeNotif() {
  document.getElementById('notif-bar').classList.add('hidden');
}

// ── Patrón detalle modal ─────────────────────────────
const PATRONES_DETAIL = {
  factory: {
    titulo: '🏭 Factory Method Pattern',
    descripcion: 'Centraliza la creación de objetos Rifa con configuraciones predeterminadas según el tipo.',
    codigo: `// rifa-service/patterns/factory/RifaFactory.java
@Component
public class RifaFactory {
  public Rifa crearRifa(TipoRifa tipo, String nombre, ...) {
    return switch (tipo) {
      case SIMPLE  -> crearRifaSimple(nombre, ...);   // 100 tickets, $1.000
      case PREMIUM -> crearRifaPremium(nombre, ...);  // 50 tickets, $5.000
      case EXPRESS -> crearRifaExpress(nombre, ...);  // 20 tickets, sorteo auto
    };
  }
}

// Uso en el Controller:
if (request.isUsarFactory()) {
    rifa = rifaFactory.crearRifa(request.getTipo(), ...);
}`,
    ventaja: 'Evita lógica de construcción dispersa. Fácil agregar nuevos tipos (SOLIDARITY, VIP) sin modificar clientes.'
  },
  strategy: {
    titulo: '♟️ Strategy Pattern',
    descripcion: 'Define algoritmos de sorteo intercambiables que se pueden cambiar en tiempo de ejecución.',
    codigo: `// Interfaz Strategy
public interface SorteoStrategy {
    List<Ticket> seleccionarGanadores(List<Ticket> tickets, int cantPremios);
}

// Implementaciones concretas
@Component("sorteoAleatorio")
class SorteoAleatorioStrategy implements SorteoStrategy { ... }

@Component("sorteoPonderado")
class SorteoPonderadoStrategy implements SorteoStrategy { ... }

// Uso: pasar estrategia en tiempo de ejecución
POST /api/rifas/1/sorteo?estrategia=sorteoPonderado`,
    ventaja: 'El algoritmo se cambia sin modificar RifaService. Cumple Open/Closed Principle (OCP).'
  },
  builder: {
    titulo: '🔧 Builder Pattern',
    descripcion: 'API fluida para construir rifas complejas paso a paso con validaciones de negocio.',
    codigo: `// Uso del Builder:
Rifa rifa = RifaBuilder.nuevo()
    .conNombre("Gran Rifa DUOC")
    .conDescripcion("El mejor premio del año")
    .conPrecioTicket(2500)
    .conTotalTickets(200)
    .tipoPremium()
    .agregarPremio("MacBook Pro M3", 2_500_000)
    .agregarPremio("iPad Air",        800_000)
    .sorteoEn(LocalDateTime.now().plusDays(30))
    .build(); // ← valida que nombre no esté vacío`,
    ventaja: 'Código legible, auto-documentado y con validaciones. Evita constructores con muchos parámetros.'
  },
  observer: {
    titulo: '👁️ Observer Pattern (Domain Events)',
    descripcion: 'Comunicación desacoplada entre componentes via eventos de dominio y Redis Pub/Sub.',
    codigo: `// 1. Publicar evento en RifaService:
eventPublisher.publishEvent(new SorteoRealizadoEvent(this, rifaId, ...));

// 2. Escuchar en RifaEventListener:
@EventListener @Async
public void onSorteoRealizado(SorteoRealizadoEvent e) {
    redisTemplate.convertAndSend("rifas:notificaciones", json);
}

// 3. Redis → NotificationService → WebSocket:
public void onMessage(String msg, String canal) {
    messagingTemplate.convertAndSend("/topic/rifas", msg);
}

// 4. Frontend recibe en tiempo real:
client.subscribe('/topic/rifas', (msg) => mostrarNotif(msg.body));`,
    ventaja: 'rifa-service no conoce a notification-service. Total desacoplamiento entre microservicios.'
  },
  decorator: {
    titulo: '🎭 Decorator Pattern',
    descripcion: 'Añade comportamiento (logging, métricas) a un servicio existente sin modificar su código.',
    codigo: `// RifaServiceDecorator "envuelve" al servicio real:
public class RifaServiceDecorator implements RifaService {
    private final RifaService delegado; // ← servicio real

    @Override
    public Rifa crearRifa(Rifa rifa) {
        log.info("[DECORATOR] ⟶ crearRifa('{}')", rifa.getNombre());
        long inicio = System.currentTimeMillis();

        Rifa resultado = delegado.crearRifa(rifa); // delega al real

        log.info("[DECORATOR] ⟵ completado en {}ms",
                 System.currentTimeMillis() - inicio);
        return resultado;
    }
}`,
    ventaja: 'RifaServiceImpl no sabe que está decorado. Logging/métricas se añaden sin tocar la lógica de negocio.'
  },
  repository: {
    titulo: '🗄️ Repository Pattern',
    descripcion: 'Abstracción de la capa de acceso a datos. Spring Data JPA genera la implementación.',
    codigo: `// Solo defines la interfaz, Spring implementa automáticamente:
@Repository
public interface RifaRepository extends JpaRepository<Rifa, Long> {

    // Spring genera el SQL: SELECT * FROM rifas WHERE estado = ?
    List<Rifa> findByEstado(EstadoRifa estado);

    // Query personalizada con JPQL
    @Query("SELECT r FROM Rifa r WHERE r.ticketsVendidos < r.totalTickets")
    List<Rifa> findRifasConTicketsDisponibles();
}

// Uso en el servicio (sin SQL, sin JDBC):
List<Rifa> activas = rifaRepository.findByEstado(EstadoRifa.ACTIVA);`,
    ventaja: 'Separa la lógica de negocio del acceso a datos. Fácil cambiar PostgreSQL por MongoDB sin tocar servicios.'
  }
};

function showPatternDetail(patron) {
  const data = PATRONES_DETAIL[patron];
  if (!data) return;

  document.getElementById('patronDetail').innerHTML = `
    <h2>${data.titulo}</h2>
    <p style="color:var(--text-muted); margin: 1rem 0">${data.descripcion}</p>
    <pre style="background:rgba(0,0,0,.4); padding:1.2rem; border-radius:8px; overflow-x:auto; font-size:.8rem; line-height:1.6; margin-bottom:1rem"><code>${escHtml2(data.codigo)}</code></pre>
    <div style="background:rgba(0,230,118,.1); border:1px solid rgba(0,230,118,.3); padding:.8rem 1rem; border-radius:8px; font-size:.9rem">
      ✅ <strong>Ventaja:</strong> ${data.ventaja}
    </div>
  `;
  showModal('modalPatrones');
}

function escHtml2(s) {
  return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

// ── Modal helpers ───────────────────────────────────
function showModal(id) {
  document.getElementById(id).classList.remove('hidden');
}
function hideModal(id) {
  document.getElementById(id).classList.add('hidden');
}

// Cerrar modal al hacer click fuera
document.addEventListener('click', (e) => {
  if (e.target.classList.contains('modal')) {
    e.target.classList.add('hidden');
  }
});

function scrollTo(id) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
}
