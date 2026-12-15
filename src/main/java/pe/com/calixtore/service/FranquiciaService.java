package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.FranquiciaDto;

public interface FranquiciaService {

    List<FranquiciaDto.Response> findAll();

    List<FranquiciaDto.Response> findAllIncludingInactive();

    FranquiciaDto.Response findById(Integer id);

    FranquiciaDto.Response create(FranquiciaDto.Request request);

    FranquiciaDto.Response update(Integer id, FranquiciaDto.Request request);

    FranquiciaDto.Response disable(Integer id);

    FranquiciaDto.Response enable(Integer id);

    void delete(Integer id);
}
