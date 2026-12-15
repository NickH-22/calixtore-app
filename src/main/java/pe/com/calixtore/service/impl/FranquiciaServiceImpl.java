package pe.com.calixtore.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.com.calixtore.dto.FranquiciaDto;
import pe.com.calixtore.entity.FormatoEntity;
import pe.com.calixtore.exception.BusinessRuleException;
import pe.com.calixtore.exception.ResourceNotFoundException;
import pe.com.calixtore.mapper.CatalogoMapper;
import pe.com.calixtore.repository.FormatoRepository;
import pe.com.calixtore.repository.FiguraRepository;
import pe.com.calixtore.repository.FranquiciaRepository;
import pe.com.calixtore.service.FranquiciaService;

@Service
public class FranquiciaServiceImpl implements FranquiciaService {

    private final FranquiciaRepository repository;
    private final FormatoRepository formatoRepository;
    private final FiguraRepository figuraRepository;

    public FranquiciaServiceImpl(
        FranquiciaRepository repository,
        FormatoRepository formatoRepository,
        FiguraRepository figuraRepository) {
        this.repository = repository;
        this.formatoRepository = formatoRepository;
        this.figuraRepository = figuraRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FranquiciaDto.Response> findAll() {
        return repository.findByEstadoTrue().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FranquiciaDto.Response> findAllIncludingInactive() {
        return repository.findAll().stream()
            .map(CatalogoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FranquiciaDto.Response findById(Integer id) {
        return CatalogoMapper.toResponse(findEntity(id));
    }

    @Override
    @Transactional
    public FranquiciaDto.Response create(FranquiciaDto.Request request) {
        var formato = findFormato(request.idFormato());
        if (repository.existsByFormatoIdFormatoAndNombreIgnoreCase(
            request.idFormato(), request.nombre())) {
            throw new BusinessRuleException(
                "La franquicia ya existe para este formato");
        }
        var entity = CatalogoMapper.toEntity(request, formato);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FranquiciaDto.Response update(
        Integer id, FranquiciaDto.Request request) {
        var entity = findEntity(id);
        var formato = findFormato(request.idFormato());
        if (repository
            .existsByFormatoIdFormatoAndNombreIgnoreCaseAndIdFranquiciaNot(
                request.idFormato(), request.nombre(), id)) {
            throw new BusinessRuleException(
                "La franquicia ya existe para este formato");
        }
        CatalogoMapper.update(entity, request, formato);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FranquiciaDto.Response disable(Integer id) {
        var entity = findEntity(id);
        if (figuraRepository.existsByFranquiciaIdFranquiciaAndEstadoTrue(id)) {
            throw new BusinessRuleException(
                "No se puede deshabilitar la franquicia porque tiene figuras activas");
        }
        entity.setEstado(false);
        return CatalogoMapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public FranquiciaDto.Response enable(Integer id) {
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
                "No se puede eliminar la franquicia porque tiene figuras asociadas. "
                    + "Puedes deshabilitarla en su lugar");
        }
    }

    private pe.com.calixtore.entity.FranquiciaEntity findEntity(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Franquicia no encontrada: " + id));
    }

    private FormatoEntity findFormato(Integer id) {
        var formato = formatoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Formato no encontrado: " + id));
        if (!formato.getEstado()) {
            throw new BusinessRuleException("El formato está inactivo");
        }
        return formato;
    }
}
