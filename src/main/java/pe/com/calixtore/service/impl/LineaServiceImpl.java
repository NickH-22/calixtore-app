package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.LineaDto;
import pe.com.calixtore.entity.MarcaEntity;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.CatalogoMapper;
import pe.com.calixtore.repository.LineaRepository;
import pe.com.calixtore.repository.FiguraRepository;
import pe.com.calixtore.repository.MarcaRepository;
import pe.com.calixtore.service.LineaService;

@Service
public class LineaServiceImpl implements LineaService {

    private final LineaRepository repository;
    private final MarcaRepository marcaRepository;
    private final FiguraRepository figuraRepository;

    public LineaServiceImpl(
        LineaRepository repository,
        MarcaRepository marcaRepository,
        FiguraRepository figuraRepository) {
        this.repository = repository;
        this.marcaRepository = marcaRepository;
        this.figuraRepository = figuraRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LineaDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LineaDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LineaDto.Response findById(Integer id) {
        return CatalogoMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public LineaDto.Response create(LineaDto.Request request) {
        var marca = findMarca(request.idMarca());
        if (repository.existsByMarcaIdMarcaAndNombreIgnoreCase(
            request.idMarca(), request.nombre())) {
            throw new BusinessRuleException("La línea ya existe para esta marca");
        }
        return CatalogoMapper.toResponse(
            repository.save(CatalogoMapper.toEntity(request, marca)));
    }

    @Override
    @Transactional
    public LineaDto.Response update(Integer id, LineaDto.Request request) {
        var entity = findEntity(id);
        var marca = findMarca(request.idMarca());
        if (repository.existsByMarcaIdMarcaAndNombreIgnoreCaseAndIdLineaNot(
            request.idMarca(), request.nombre(), id)) {
            throw new BusinessRuleException(
                "La línea ya existe para esta marca");
        }
        CatalogoMapper.update(entity, request, marca);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public LineaDto.Response disable(Integer id) {
        var entity = findEntity(id);
        if (figuraRepository.existsByLineaIdLineaAndEstadoTrue(id)) {
            throw new BusinessRuleException(
                "No se puede deshabilitar la línea porque tiene figuras activas");
        }
        entity.setEstado(false);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public LineaDto.Response enable(Integer id) {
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
                "No se puede eliminar la línea porque tiene figuras asociadas. "
                    + "Puedes deshabilitarla en su lugar");
        }
    }

    private pe.com.calixtore.entity.LineaEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Línea no encontrada: " + id));
    }

    private MarcaEntity findMarca(Integer id) {
        var marca = marcaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Marca no encontrada: " + id));
        if (!marca.getEstado()) {
            throw new BusinessRuleException("La marca está inactiva");
        }
        return marca;
    }
}
