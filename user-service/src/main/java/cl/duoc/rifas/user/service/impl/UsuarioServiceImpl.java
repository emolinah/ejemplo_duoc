package cl.duoc.rifas.user.service.impl;

import cl.duoc.rifas.user.domain.entity.Usuario;
import cl.duoc.rifas.user.dto.RegistroRequest;
import cl.duoc.rifas.user.dto.UsuarioDTO;
import cl.duoc.rifas.user.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioDTO registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con el email: " + request.getEmail());
        }

        Usuario usuario = Usuario.builder()
            .nombre(request.getNombre())
            .email(request.getEmail().toLowerCase())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .build();

        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Usuario registrado: {} (id={})", guardado.getEmail(), guardado.getId());
        return toDTO(guardado);
    }

    @Transactional(readOnly = true)
    @Cacheable("usuarios")
    public UsuarioDTO obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
            .map(this::toDTO)
            .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll()
            .stream()
            .map(this::toDTO)
            .toList();
    }

    private UsuarioDTO toDTO(Usuario u) {
        return UsuarioDTO.builder()
            .id(u.getId())
            .email(u.getEmail())
            .nombre(u.getNombre())
            .rol(u.getRol())
            .activo(u.getActivo())
            .createdAt(u.getCreatedAt())
            .build();
    }
}
