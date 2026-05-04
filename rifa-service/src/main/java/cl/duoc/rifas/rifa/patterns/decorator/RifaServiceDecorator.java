package cl.duoc.rifas.rifa.patterns.decorator;

import cl.duoc.rifas.rifa.domain.entity.Rifa;
import cl.duoc.rifas.rifa.service.RifaService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * ══════════════════════════════════════════════════════
 * PATRÓN DECORATOR
 * ══════════════════════════════════════════════════════
 *
 * Propósito: Añadir comportamiento (logging, métricas, auditoría)
 *            a un servicio existente SIN modificar su código.
 *
 * Ventaja: Cumple OCP (Open/Closed Principle).
 *          El servicio original no sabe que está decorado.
 */
@Slf4j
public class RifaServiceDecorator implements RifaService {

    private final RifaService delegado;

    public RifaServiceDecorator(RifaService delegado) {
        this.delegado = delegado;
    }

    @Override
    public Rifa crearRifa(Rifa rifa) {
        log.info("[DECORATOR] ⟶ crearRifa('{}')", rifa.getNombre());
        long inicio = System.currentTimeMillis();

        Rifa resultado = delegado.crearRifa(rifa);

        long duracion = System.currentTimeMillis() - inicio;
        log.info("[DECORATOR] ⟵ crearRifa completado en {}ms — ID generado: {}", duracion, resultado.getId());
        return resultado;
    }

    @Override
    public List<Rifa> listarRifasActivas() {
        log.debug("[DECORATOR] ⟶ listarRifasActivas()");
        List<Rifa> resultado = delegado.listarRifasActivas();
        log.debug("[DECORATOR] ⟵ listarRifasActivas — {} rifas encontradas", resultado.size());
        return resultado;
    }

    @Override
    public Rifa comprarTicket(Long rifaId, Long usuarioId, String usuarioNombre) {
        log.info("[DECORATOR] ⟶ comprarTicket(rifaId={}, usuario={})", rifaId, usuarioNombre);
        Rifa resultado = delegado.comprarTicket(rifaId, usuarioId, usuarioNombre);
        log.info("[DECORATOR] ⟵ comprarTicket completado — tickets vendidos: {}/{}",
            resultado.getTicketsVendidos(), resultado.getTotalTickets());
        return resultado;
    }

    @Override
    public List<Rifa> listarTodasLasRifas() {
        return delegado.listarTodasLasRifas();
    }

    @Override
    public Rifa obtenerRifaPorId(Long id) {
        return delegado.obtenerRifaPorId(id);
    }

    @Override
    public void realizarSorteo(Long rifaId, String estrategia) {
        log.info("[DECORATOR] ⟶ realizarSorteo(rifaId={}, estrategia={})", rifaId, estrategia);
        delegado.realizarSorteo(rifaId, estrategia);
        log.info("[DECORATOR] ⟵ realizarSorteo completado");
    }
}
