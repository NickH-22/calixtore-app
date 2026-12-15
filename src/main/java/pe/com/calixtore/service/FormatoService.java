package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.FormatoDto;

public interface FormatoService {

    List<FormatoDto.Response> findAll();

    List<FormatoDto.Response> findAllIncludingInactive();

    FormatoDto.Response findById(Integer id);

    FormatoDto.Response create(FormatoDto.Request request);

    FormatoDto.Response update(Integer id, FormatoDto.Request request);

    FormatoDto.Response disable(Integer id);

    FormatoDto.Response enable(Integer id);

    void delete(Integer id);
}
