package cl.duoc.rifas.rifa.repository;

import cl.duoc.rifas.rifa.domain.entity.Rifa;
import cl.duoc.rifas.rifa.domain.enums.EstadoRifa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Patrón Repository.
 * Spring Data JPA genera la implementación automáticamente.
 */
@Repository
public interface RifaRepository extends JpaRepository<Rifa, Long> {

    List<Rifa> findByEstado(EstadoRifa estado);

    List<Rifa> findByEstadoOrderByCreatedAtDesc(EstadoRifa estado);

    @Query("SELECT r FROM Rifa r WHERE r.ticketsVendidos < r.totalTickets AND r.estado = 'ACTIVA'")
    List<Rifa> findRifasConTicketsDisponibles();

    @Query("SELECT r FROM Rifa r ORDER BY r.createdAt DESC")
    List<Rifa> findAllOrderByCreatedAtDesc();
}
