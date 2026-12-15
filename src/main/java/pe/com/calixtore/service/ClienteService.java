package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.ClienteDto;

public interface ClienteService {

    List<ClienteDto.Response> findAll();

    List<ClienteDto.Response> findAllIncludingInactive();

    ClienteDto.Response findById(Integer id);

    ClienteDto.Response create(ClienteDto.Request request);

    ClienteDto.Response update(Integer id, ClienteDto.Request request);

    ClienteDto.Response disable(Integer id);

    ClienteDto.Response enable(Integer id);

    void delete(Integer id);
}
