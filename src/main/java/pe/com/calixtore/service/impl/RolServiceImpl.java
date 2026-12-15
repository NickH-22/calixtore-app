package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.RolDto;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.UsuarioMapper;
import pe.com.calixtore.repository.RolRepository;
import pe.com.calixtore.service.RolService;

@Service
public class RolServiceImpl implements RolService {

    private final RolRepository repository;

    public RolServiceImpl(RolRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(UsuarioMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(UsuarioMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RolDto.Response findById(Integer id) {
        return UsuarioMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public RolDto.Response create(RolDto.Request request) {
        if (repository.existsByNombreIgnoreCase(request.nombre())) {
            throw new BusinessRuleException("El rol ya existe");
        }
        return UsuarioMapper.toResponse(
            repository.save(UsuarioMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public RolDto.Response update(Integer id, RolDto.Request request) {
        var entity = findEntity(id);
        UsuarioMapper.update(entity, request);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public RolDto.Response disable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(false);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public RolDto.Response enable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(true);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        var entity = findEntity(id);
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException(
                "No se puede eliminar el rol porque tiene usuarios asociados. "
                    + "Puedes deshabilitarlo en su lugar");
        }
    }

    private pe.com.calixtore.entity.RolEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Rol no encontrado: " + id));
    }
}
