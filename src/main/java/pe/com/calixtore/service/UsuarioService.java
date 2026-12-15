package pe.com.calixtore.service;

import java.util.List;

import pe.com.calixtore.dto.UsuarioDto;

public interface UsuarioService {

    List<UsuarioDto.Response> findAll();

    List<UsuarioDto.Response> findAllIncludingInactive();

    UsuarioDto.Response findById(Integer id);

    UsuarioDto.Response create(UsuarioDto.Request request);

    UsuarioDto.Response update(Integer id, UsuarioDto.Request request);

    UsuarioDto.Response disable(Integer id);

    UsuarioDto.Response enable(Integer id);

    void delete(Integer id);
}
