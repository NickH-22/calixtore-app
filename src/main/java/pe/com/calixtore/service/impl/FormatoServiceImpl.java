package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.FormatoDto;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.CatalogoMapper;
import pe.com.calixtore.repository.FormatoRepository;
import pe.com.calixtore.repository.FranquiciaRepository;
import pe.com.calixtore.service.FormatoService;

@Service
public class FormatoServiceImpl implements FormatoService {

    private final FormatoRepository repository;
    private final FranquiciaRepository franquiciaRepository;

    public FormatoServiceImpl(
        FormatoRepository repository,
        FranquiciaRepository franquiciaRepository) {
        this.repository = repository;
        this.franquiciaRepository = franquiciaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormatoDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormatoDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FormatoDto.Response findById(Integer id) {
        return CatalogoMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public FormatoDto.Response create(FormatoDto.Request request) {
        if (repository.existsByNombreIgnoreCase(request.nombre())) {
            throw new BusinessRuleException("El formato ya existe");
        }
        var entity = CatalogoMapper.toEntity(request);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FormatoDto.Response update(
        Integer id, FormatoDto.Request request) {
        var entity = findEntity(id);
        if (repository.existsByNombreIgnoreCaseAndIdFormatoNot(
            request.nombre(), id)) {
            throw new BusinessRuleException("El formato ya existe");
        }
        CatalogoMapper.update(entity, request);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FormatoDto.Response disable(Integer id) {
        var entity = findEntity(id);
        if (franquiciaRepository.existsByFormatoIdFormatoAndEstadoTrue(id)) {
            throw new BusinessRuleException(
                "No se puede deshabilitar el formato porque tiene franquicias activas");
        }
        entity.setEstado(false);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FormatoDto.Response enable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(true);
        return CatalogoMapper.toResponse(repository.save(entity));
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
                "No se puede eliminar el formato porque tiene franquicias asociadas. "
                    + "Puedes deshabilitarlo en su lugar");
        }
    }

    private pe.com.calixtore.entity.FormatoEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Formato no encontrado: " + id));
    }
}
