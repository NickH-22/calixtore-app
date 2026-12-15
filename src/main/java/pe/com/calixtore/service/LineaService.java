package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.LineaDto;

public interface LineaService {

    List<LineaDto.Response> findAll();

    List<LineaDto.Response> findAllIncludingInactive();

    LineaDto.Response findById(Integer id);

    LineaDto.Response create(LineaDto.Request request);

    LineaDto.Response update(Integer id, LineaDto.Request request);

    LineaDto.Response disable(Integer id);

    LineaDto.Response enable(Integer id);

    void delete(Integer id);
}
