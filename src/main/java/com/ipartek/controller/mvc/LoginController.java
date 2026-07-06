package com.ipartek.controller.mvc;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

@Controller
public class LoginController {

	@Autowired
	private UsuarioService usuarioServ;

	// Root -> show login
	@GetMapping({"/", "/login"})
	public String loginForm(Model model) {
		model.addAttribute("usuario", new Usuario());
		return "login"; // templates/login.html
	}

	@PostMapping("/login")
	public String login(@ModelAttribute Usuario usuario, HttpSession session, RedirectAttributes ra) {
		try {
			if (usuario == null || usuario.getUsername() == null || usuario.getPassword() == null) {
				ra.addFlashAttribute("error", "Usuario y contraseña obligatorios");
				return "redirect:/login";
			}
			Usuario u = usuarioServ.validateCredentials(usuario.getUsername(), usuario.getPassword());
			if (u == null) {
				ra.addFlashAttribute("error", "Credenciales inválidas");
				return "redirect:/login";
			}
			// store user in session (without password)
			u.setPassword(null);
			session.setAttribute("usuario", u);
			return "redirect:/marcas"; // default landing
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("error", "Error al validar el login");
			return "redirect:/login";
		}
	}

	@RequestMapping("/logout")
	public String logout(HttpSession session, RedirectAttributes ra) {
		session.invalidate();
		ra.addFlashAttribute("success", "Sesión cerrada");
		return "redirect:/login";
	}

}
