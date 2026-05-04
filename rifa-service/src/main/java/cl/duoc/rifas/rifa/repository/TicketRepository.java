package cl.duoc.rifas.rifa.repository;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByRifaId(Long rifaId);

    List<Ticket> findByUsuarioId(Long usuarioId);

    List<Ticket> findByRifaIdAndEsGanadorTrue(Long rifaId);

    Optional<Ticket> findByRifaIdAndNumeroTicket(Long rifaId, Integer numeroTicket);

    int countByRifaId(Long rifaId);
}
