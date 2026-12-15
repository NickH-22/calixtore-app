package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.MarcaDto;

public interface MarcaService {

    List<MarcaDto.Response> findAll();

    List<MarcaDto.Response> findAllIncludingInactive();

    MarcaDto.Response findById(Integer id);

    MarcaDto.Response create(MarcaDto.Request request);

    MarcaDto.Response update(Integer id, MarcaDto.Request request);

    MarcaDto.Response disable(Integer id);

    MarcaDto.Response enable(Integer id);

    void delete(Integer id);
}
