package com.ipartek.service;

import java.util.List;

import com.ipartek.model.Usuario;

public interface UsuarioService {
    Usuario findByUsername(String username);

    Usuario validateCredentials(String username, String password);

    Usuario save(Usuario usuario);

    List<Usuario> findAll();
    Usuario findById(Long id);
}
