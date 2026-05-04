package cl.duoc.rifas.rifa.patterns.strategy;

import cl.duoc.rifas.rifa.domain.entity.Ticket;

import java.util.List;

/**
 * ══════════════════════════════════════════════════════
 * PATRÓN STRATEGY
 * ══════════════════════════════════════════════════════
 *
 * Propósito: Define una familia de algoritmos de sorteo,
 *            encapsula cada uno y los hace intercambiables.
 *
 * Ventaja: Podemos cambiar el algoritmo de sorteo sin
 *          modificar el código que lo usa (OCP).
 *
 * Implementaciones:
 *  - SorteoAleatorioStrategy  → sorteo completamente aleatorio
 *  - SorteoPonderadoStrategy  → más tickets = más chances
 *  - SorteoSecuencialStrategy → ganador por número más bajo
 */
public interface SorteoStrategy {

    /**
     * Selecciona los tickets ganadores de una lista de participantes.
     *
     * @param tickets    lista de todos los tickets de la rifa
     * @param cantPremios cuántos ganadores se deben seleccionar
     * @return lista de tickets ganadores
     */
    List<Ticket> seleccionarGanadores(List<Ticket> tickets, int cantPremios);

    /**
     * Nombre descriptivo de la estrategia (para logs y UI).
     */
    String getNombre();
}
