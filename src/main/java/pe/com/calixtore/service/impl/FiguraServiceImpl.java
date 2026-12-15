package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.FiguraDto;
import pe.com.calixtore.entity.FranquiciaEntity;
import pe.com.calixtore.entity.LineaEntity;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.CatalogoMapper;
import pe.com.calixtore.repository.FiguraRepository;
import pe.com.calixtore.repository.FranquiciaRepository;
import pe.com.calixtore.repository.LineaRepository;
import pe.com.calixtore.service.FiguraService;

@Service
public class FiguraServiceImpl implements FiguraService {

    private final FiguraRepository repository;
    private final FranquiciaRepository franquiciaRepository;
    private final LineaRepository lineaRepository;

    public FiguraServiceImpl(
        FiguraRepository repository,
        FranquiciaRepository franquiciaRepository,
        LineaRepository lineaRepository) {
        this.repository = repository;
        this.franquiciaRepository = franquiciaRepository;
        this.lineaRepository = lineaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FiguraDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FiguraDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FiguraDto.Response findById(Integer id) {
        return CatalogoMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public FiguraDto.Response create(FiguraDto.Request request) {
        var franquicia = findFranquicia(request.idFranquicia());
        var linea = findLinea(request.idLinea());
        if (repository.existsByFranquiciaIdFranquiciaAndLineaIdLineaAndNombreIgnoreCase(
            request.idFranquicia(), request.idLinea(), request.nombre())) {
            throw new BusinessRuleException(
                "La figura ya existe para esa franquicia y línea");
        }
        var entity = CatalogoMapper.toEntity(request, franquicia, linea);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FiguraDto.Response update(
        Integer id, FiguraDto.Request request) {
        var entity = findEntity(id);
        var franquicia = findFranquicia(request.idFranquicia());
        var linea = findLinea(request.idLinea());
        CatalogoMapper.update(entity, request, franquicia, linea);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FiguraDto.Response disable(Integer id) {
        var entity = findEntity(id);
        entity.setEstado(false);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FiguraDto.Response enable(Integer id) {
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
                "No se puede eliminar la figura porque tiene ventas o movimientos asociados. "
                    + "Puedes deshabilitarla en su lugar");
        }
    }

    private pe.com.calixtore.entity.FiguraEntity findEntity(Integer id) {
        return repository.findByIdFigura(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Figura no encontrada: " + id));
    }

    private FranquiciaEntity findFranquicia(Integer id) {
        var franquicia = franquiciaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Franquicia no encontrada: " + id));
        if (!franquicia.getEstado()) {
            throw new BusinessRuleException("La franquicia está inactiva");
        }
        return franquicia;
    }

    private LineaEntity findLinea(Integer id) {
        var linea = lineaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Línea no encontrada: " + id));
        if (!linea.getEstado()) {
            throw new BusinessRuleException("La línea está inactiva");
        }
        return linea;
    }
}
