package cl.duoc.rifas.rifa.repository;

import cl.duoc.rifas.rifa.domain.entity.Premio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PremioRepository extends JpaRepository<Premio, Long> {

    List<Premio> findByRifaIdOrderByOrden(Long rifaId);
}
