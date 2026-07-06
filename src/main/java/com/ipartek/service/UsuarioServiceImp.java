package com.ipartek.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ipartek.model.Usuario;
import com.ipartek.repository.UsuarioRepository;

@Service
public class UsuarioServiceImp implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Usuario findByUsername(String username) {
        Optional<Usuario> op = usuarioRepo.findByUsername(username);
        return op.orElse(null);
    }

    @Override
    public Usuario validateCredentials(String username, String password) {
        Usuario u = findByUsername(username);
        if (u != null && passwordEncoder.matches(password, u.getPassword())) {
            return u;
        }
        return null;
    }

    @Override
    public Usuario save(Usuario usuario) {
        // Encriptar la contraseña si es una contraseña en texto plano
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        return usuarioRepo.save(usuario);
    }
}