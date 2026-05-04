package cl.duoc.rifas.rifa.controller;

import cl.duoc.rifas.rifa.domain.entity.Rifa;
import cl.duoc.rifas.rifa.dto.*;
import cl.duoc.rifas.rifa.patterns.factory.RifaFactory;
import cl.duoc.rifas.rifa.service.RifaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller del servicio de rifas.
 * Demuestra uso de Factory y Builder desde la capa de presentación.
 */
@RestController
@RequestMapping("/rifas")
@RequiredArgsConstructor
public class RifaController {

    private final RifaService rifaService;
    private final RifaFactory rifaFactory;

    // ── GET /rifas ─────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<RifaDTO>> listarActivas() {
        List<RifaDTO> rifas = rifaService.listarRifasActivas()
            .stream()
            .map(this::toDTO)
            .toList();
        return ResponseEntity.ok(rifas);
    }

    @GetMapping("/todas")
    public ResponseEntity<List<RifaDTO>> listarTodas() {
        List<RifaDTO> rifas = rifaService.listarTodasLasRifas()
            .stream()
            .map(this::toDTO)
            .toList();
        return ResponseEntity.ok(rifas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RifaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(toDTO(rifaService.obtenerRifaPorId(id)));
    }

    // ── POST /rifas ────────────────────────────────────────

    /**
     * Crea una rifa. Si 'usarFactory=true' usa el Factory Pattern
     * con configuraciones predeterminadas por tipo.
     */
    @PostMapping
    public ResponseEntity<RifaDTO> crearRifa(@Valid @RequestBody CrearRifaRequest request) {
        Rifa rifa;

        if (request.isUsarFactory()) {
            // Patrón Factory: crea con valores predeterminados según el tipo
            rifa = rifaFactory.crearRifa(request.getTipo(), request.getNombre(), request.getDescripcion());
        } else {
            // Patrón Builder: construcción manual paso a paso
            rifa = cl.duoc.rifas.rifa.patterns.builder.RifaBuilder.nuevo()
                .conNombre(request.getNombre())
                .conDescripcion(request.getDescripcion())
                .conPrecioTicket(request.getPrecioTicket().doubleValue())
                .conTotalTickets(request.getTotalTickets())
                .sorteoEn(request.getFechaSorteo())
                .conImagen(request.getImagenUrl())
                .build();
            rifa.setTipo(request.getTipo());
        }

        Rifa creada = rifaService.crearRifa(rifa);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(creada));
    }

    // ── POST /rifas/{id}/activar ───────────────────────────

    @PostMapping("/{id}/activar")
    public ResponseEntity<RifaDTO> activarRifa(@PathVariable Long id) {
        Rifa rifa = rifaService.obtenerRifaPorId(id);
        rifa.setEstado(cl.duoc.rifas.rifa.domain.enums.EstadoRifa.ACTIVA);
        return ResponseEntity.ok(toDTO(rifaService.crearRifa(rifa)));
    }

    // ── POST /rifas/{id}/tickets ───────────────────────────

    @PostMapping("/{rifaId}/tickets")
    public ResponseEntity<RifaDTO> comprarTicket(
            @PathVariable Long rifaId,
            @Valid @RequestBody ComprarTicketRequest request) {
        Rifa actualizada = rifaService.comprarTicket(
            rifaId, request.getUsuarioId(), request.getUsuarioNombre());
        return ResponseEntity.ok(toDTO(actualizada));
    }

    // ── POST /rifas/{id}/sorteo ────────────────────────────

    /**
     * Realiza el sorteo con la estrategia indicada.
     * estrategia: sorteoAleatorio | sorteoPonderado | sorteoSecuencial
     */
    @PostMapping("/{rifaId}/sorteo")
    public ResponseEntity<Map<String, String>> realizarSorteo(
            @PathVariable Long rifaId,
            @RequestParam(defaultValue = "sorteoAleatorio") String estrategia) {
        rifaService.realizarSorteo(rifaId, estrategia);
        return ResponseEntity.ok(Map.of(
            "mensaje", "Sorteo realizado con éxito",
            "estrategia", estrategia
        ));
    }

    // ── Mapper DTO ─────────────────────────────────────────

    private RifaDTO toDTO(Rifa rifa) {
        List<PremioDTO> premiosDTO = rifa.getPremios().stream()
            .map(p -> PremioDTO.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .valor(p.getValor())
                .imagenUrl(p.getImagenUrl())
                .orden(p.getOrden())
                .ticketGanadorId(p.getTicketGanador() != null ? p.getTicketGanador().getId() : null)
                .ganadorNombre(p.getTicketGanador() != null ? p.getTicketGanador().getUsuarioNombre() : null)
                .build())
            .toList();

        return RifaDTO.builder()
            .id(rifa.getId())
            .nombre(rifa.getNombre())
            .descripcion(rifa.getDescripcion())
            .precioTicket(rifa.getPrecioTicket())
            .totalTickets(rifa.getTotalTickets())
            .ticketsVendidos(rifa.getTicketsVendidos())
            .ticketsDisponibles(rifa.getTicketsDisponibles())
            .porcentajeVendido(rifa.getPorcentajeVendido())
            .estado(rifa.getEstado())
            .tipo(rifa.getTipo())
            .fechaSorteo(rifa.getFechaSorteo())
            .imagenUrl(rifa.getImagenUrl())
            .createdAt(rifa.getCreatedAt())
            .premios(premiosDTO)
            .build();
    }
}
