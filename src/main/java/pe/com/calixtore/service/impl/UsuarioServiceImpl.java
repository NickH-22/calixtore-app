package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.UsuarioDto;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.UsuarioMapper;
import pe.com.calixtore.repository.RolRepository;
import pe.com.calixtore.repository.UsuarioRepository;
import pe.com.calixtore.service.UsuarioService;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(
        UsuarioRepository repository,
        RolRepository rolRepository,
        PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(UsuarioMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(UsuarioMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDto.Response findById(Integer id) {
        return UsuarioMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public UsuarioDto.Response create(UsuarioDto.Request request) {
        if (repository.existsByNombreUsuarioIgnoreCase(request.nombreUsuario())
            || repository.existsByCorreoIgnoreCase(request.correo())) {
            throw new BusinessRuleException(
                "El nombre de usuario o correo ya existe");
        }
        var rol = findRol(request.idRol());
        var encoded = passwordEncoder.encode(request.clave());
        var entity = UsuarioMapper.toEntity(request, rol, encoded);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public UsuarioDto.Response update(
        Integer id, UsuarioDto.Request request) {
        var entity = findEntity(id);
        var rol = findRol(request.idRol());
        var encoded = passwordEncoder.encode(request.clave());
        UsuarioMapper.update(entity, request, rol, encoded);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public UsuarioDto.Response disable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(false);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public UsuarioDto.Response enable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(true);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        var entity = findEntity(id);
        var sesion = SecurityContextHolder.getContext().getAuthentication();
        if (sesion != null
            && entity.getNombreUsuario().equalsIgnoreCase(sesion.getName())) {
            throw new BusinessRuleException(
                "No puedes eliminar tu propio usuario");
        }
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException(
                "No se puede eliminar el usuario porque tiene ventas o movimientos asociados. "
                    + "Puedes deshabilitarlo en su lugar");
        }
    }

    private pe.com.calixtore.entity.UsuarioEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Usuario no encontrado: " + id));
    }

    private pe.com.calixtore.entity.RolEntity findRol(Integer id) {
        var rol = rolRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Rol no encontrado: " + id));
        if (!rol.getEstado()) {
            throw new BusinessRuleException("El rol está inactivo");
        }
        return rol;
    }
}
