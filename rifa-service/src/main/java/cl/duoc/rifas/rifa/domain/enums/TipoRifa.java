package cl.duoc.rifas.rifa.domain.enums;

/**
 * Tipos de rifa utilizados por el Factory Pattern.
 */
public enum TipoRifa {
    SIMPLE,    // Tickets simples, sorteo aleatorio
    PREMIUM,   // Tickets numerados, premios múltiples
    EXPRESS    // Sorteo inmediato al completarse
}
