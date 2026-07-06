package com.ipartek.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UsuarioService usuarioServ;

    @Override
    public void run(String... args) throws Exception {
        Usuario adminExistente = usuarioServ.findByUsername("admin");
        
        if (adminExistente == null) {
            // Crear nuevo admin
            Usuario u = new Usuario();
            u.setUsername("admin");
            u.setPassword("admin");
            u.setRole("ADMIN");
            usuarioServ.save(u);
            System.out.println("✅ Default admin user created: admin/admin");
        } else if (adminExistente.getPassword() != null && !adminExistente.getPassword().startsWith("$2a$")) {
            // Admin existe pero contraseña no está hasheada. Actualizar con hash BCrypt
            adminExistente.setPassword("admin"); // Service lo hasheará automáticamente
            adminExistente.setRole("ADMIN");
            usuarioServ.save(adminExistente);
            System.out.println("✅ Admin user password updated with BCrypt");
        } else {
            System.out.println("✅ Admin user already exists with hashed password");
        }
    }
}