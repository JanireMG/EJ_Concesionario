package com.ipartek.service;

import java.util.List;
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
    public List<Usuario> findAll() {
        return usuarioRepo.findAll();
    }

    @Override
    public Usuario findById(Long id) {
        return usuarioRepo.findById(id).orElse(null);
    }

    @Override
    public Usuario validateCredentials(String username, String password) {
        Usuario u = findByUsername(username);
        if (u != null && passwordEncoder.matches(password, u.getPassword())) {
            // No permitir login si está BLOQUEADO o BANEADO
            if ("BLOQUEADO".equalsIgnoreCase(u.getRole()) || "BANEADO".equalsIgnoreCase(u.getRole())) {
                return null;
            }
            return u;
        }
        return null;
    }

    @Override
    public Usuario save(Usuario usuario) {
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        return usuarioRepo.save(usuario);
    }

    
}