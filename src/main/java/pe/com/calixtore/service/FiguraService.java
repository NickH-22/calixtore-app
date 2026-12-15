package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.FiguraDto;

public interface FiguraService {

    List<FiguraDto.Response> findAll();

    List<FiguraDto.Response> findAllIncludingInactive();

    FiguraDto.Response findById(Integer id);

    FiguraDto.Response create(FiguraDto.Request request);

    FiguraDto.Response update(Integer id, FiguraDto.Request request);

    FiguraDto.Response disable(Integer id);

    FiguraDto.Response enable(Integer id);

    void delete(Integer id);
}
