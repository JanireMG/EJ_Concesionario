package com.ipartek.controller.mvc;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioServ;

    private boolean isAdmin(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        return u != null && "ADMIN".equalsIgnoreCase(u.getRole());
    }

    @GetMapping({"", "/"})
    public String index(Model model, HttpSession session, RedirectAttributes ra) {
        if (!isAdmin(session)) {
            ra.addFlashAttribute("error", "Acceso denegado");
            return "redirect:/login";
        }
        List<Usuario> usuarios = usuarioServ.findAll();
        model.addAttribute("usuarios", usuarios);
        return "usuarios/index";
    }

    @GetMapping("/{id}/set/{role}")
    public String setRole(@PathVariable Long id, @PathVariable String role, HttpSession session, RedirectAttributes ra) {
        if (!isAdmin(session)) {
            ra.addFlashAttribute("error", "Acceso denegado");
            return "redirect:/login";
        }
        Usuario usuario = usuarioServ.findById(id);
        if (usuario == null) {
            ra.addFlashAttribute("error", "Usuario no encontrado");
            return "redirect:/usuarios";
        }
        String newRole = role.toUpperCase();
        if (!newRole.equals("ADMIN") && !newRole.equals("USUARIO") && !newRole.equals("BLOQUEADO") && !newRole.equals("BANEADO")) {
            ra.addFlashAttribute("error", "Rol inválido");
            return "redirect:/usuarios";
        }
        usuario.setRole(newRole);
        usuarioServ.save(usuario);
        ra.addFlashAttribute("success", "Rol cambiado a " + newRole);
        return "redirect:/usuarios";
    }
}
