package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.MetodoPagoDto;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.MetodoPagoMapper;
import pe.com.calixtore.repository.MetodoPagoRepository;
import pe.com.calixtore.service.MetodoPagoService;

@Service
public class MetodoPagoServiceImpl implements MetodoPagoService {

    private final MetodoPagoRepository repository;

    public MetodoPagoServiceImpl(MetodoPagoRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPagoDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(MetodoPagoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPagoDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(MetodoPagoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MetodoPagoDto.Response findById(Integer id) {
        return MetodoPagoMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public MetodoPagoDto.Response create(MetodoPagoDto.Request request) {
        if (repository.existsByNombreIgnoreCase(request.nombre())) {
            throw new BusinessRuleException("El método de pago ya existe");
        }
        return MetodoPagoMapper.toResponse(
            repository.save(MetodoPagoMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public MetodoPagoDto.Response update(
        Integer id, MetodoPagoDto.Request request) {
        var entity = findEntity(id);
        MetodoPagoMapper.update(entity, request);
        return MetodoPagoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public MetodoPagoDto.Response disable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(false);
        return MetodoPagoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public MetodoPagoDto.Response enable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(true);
        return MetodoPagoMapper.toResponse(repository.save(entity));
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
                "No se puede eliminar el método de pago porque tiene ventas asociadas. "
                    + "Puedes deshabilitarlo en su lugar");
        }
    }

    private pe.com.calixtore.entity.MetodoPagoEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Método de pago no encontrado: " + id));
    }
}
