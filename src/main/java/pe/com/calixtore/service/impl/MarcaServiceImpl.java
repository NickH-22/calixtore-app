package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.MarcaDto;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.CatalogoMapper;
import pe.com.calixtore.repository.MarcaRepository;
import pe.com.calixtore.repository.LineaRepository;
import pe.com.calixtore.service.MarcaService;

@Service
public class MarcaServiceImpl implements MarcaService {

    private final MarcaRepository repository;
    private final LineaRepository lineaRepository;

    public MarcaServiceImpl(
        MarcaRepository repository,
        LineaRepository lineaRepository) {
        this.repository = repository;
        this.lineaRepository = lineaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarcaDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarcaDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MarcaDto.Response findById(Integer id) {
        return CatalogoMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public MarcaDto.Response create(MarcaDto.Request request) {
        if (repository.existsByNombreIgnoreCase(request.nombre())) {
            throw new BusinessRuleException("La marca ya existe");
        }
        return CatalogoMapper.toResponse(
            repository.save(CatalogoMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public MarcaDto.Response update(Integer id, MarcaDto.Request request) {
        var entity = findEntity(id);
        if (repository.existsByNombreIgnoreCaseAndIdMarcaNot(
            request.nombre(), id)) {
            throw new BusinessRuleException("La marca ya existe");
        }
        CatalogoMapper.update(entity, request);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public MarcaDto.Response disable(Integer id) {
        var entity = findEntity(id);
        if (lineaRepository.existsByMarcaIdMarcaAndEstadoTrue(id)) {
            throw new BusinessRuleException(
                "No se puede deshabilitar la marca porque tiene líneas activas");
        }
        entity.setEstado(false);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public MarcaDto.Response enable(Integer id) {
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
                "No se puede eliminar la marca porque tiene líneas asociadas. "
                    + "Puedes deshabilitarla en su lugar");
        }
    }

    private pe.com.calixtore.entity.MarcaEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Marca no encontrada: " + id));
    }
}
