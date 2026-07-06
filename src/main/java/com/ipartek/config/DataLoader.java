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
        if (usuarioServ.findByUsername("admin") == null) {
            Usuario u = new Usuario();
            u.setUsername("admin");
            u.setPassword("admin");
            u.setRole("ADMIN");
            usuarioServ.save(u);
            System.out.println("Default admin user created: admin/admin");
        } else {
            System.out.println("Admin user already exists");
        }
    }
}
