package com.ipartek.controller.mvc;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

@Controller
public class HomeController {

    @Autowired
    private UsuarioService usuarioServ;

    private boolean isAdmin(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        return u != null && "ADMIN".equalsIgnoreCase(u.getRole());
    }

    @GetMapping("/home")
    public String home(Model model, HttpSession session, RedirectAttributes ra) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if (u == null) {
            ra.addFlashAttribute("error", "Debes iniciar sesión");
            return "redirect:/login";
        }

        model.addAttribute("usuario", u);

        if (isAdmin(session)) {
            List<Usuario> usuarios = usuarioServ.findAll();
            model.addAttribute("usuarios", usuarios);
            return "home"; // vista con panel admin y pestañas
        }

        // Usuario normal -> mostrar home básico con pestañas a coches/marcas
        return "home";
    }

}
