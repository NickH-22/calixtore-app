package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.ClienteDto;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.ClienteMapper;
import pe.com.calixtore.repository.ClienteRepository;
import pe.com.calixtore.service.ClienteService;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository repository;

    public ClienteServiceImpl(ClienteRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(ClienteMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(ClienteMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDto.Response findById(Integer id) {
        return ClienteMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public ClienteDto.Response create(ClienteDto.Request request) {
        if (repository.existsByDocumentoIdentidad(
            request.documentoIdentidad())
            || repository.existsByCorreoIgnoreCase(request.correo())) {
            throw new BusinessRuleException(
                "El documento o correo del cliente ya existe");
        }
        return ClienteMapper.toResponse(
            repository.save(ClienteMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public ClienteDto.Response update(
        Integer id, ClienteDto.Request request) {
        var entity = findEntity(id);
        ClienteMapper.update(entity, request);
        return ClienteMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public ClienteDto.Response disable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(false);
        return ClienteMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public ClienteDto.Response enable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(true);
        return ClienteMapper.toResponse(repository.save(entity));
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
                "No se puede eliminar el cliente porque tiene ventas asociadas. "
                    + "Puedes deshabilitarlo en su lugar");
        }
    }

    private pe.com.calixtore.entity.ClienteEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Cliente no encontrado: " + id));
    }
}
