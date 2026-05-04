package cl.duoc.rifas.rifa.service;

import cl.duoc.rifas.rifa.domain.entity.Rifa;

import java.util.List;

public interface RifaService {

    Rifa crearRifa(Rifa rifa);

    List<Rifa> listarRifasActivas();

    List<Rifa> listarTodasLasRifas();

    Rifa obtenerRifaPorId(Long id);

    Rifa comprarTicket(Long rifaId, Long usuarioId, String usuarioNombre);

    void realizarSorteo(Long rifaId, String estrategia);
}
