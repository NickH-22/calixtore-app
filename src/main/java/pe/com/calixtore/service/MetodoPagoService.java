package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.MetodoPagoDto;

public interface MetodoPagoService {

    List<MetodoPagoDto.Response> findAll();

    List<MetodoPagoDto.Response> findAllIncludingInactive();

    MetodoPagoDto.Response findById(Integer id);

    MetodoPagoDto.Response create(MetodoPagoDto.Request request);

    MetodoPagoDto.Response update(Integer id, MetodoPagoDto.Request request);

    MetodoPagoDto.Response disable(Integer id);

    MetodoPagoDto.Response enable(Integer id);

    void delete(Integer id);
}
