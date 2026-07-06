package com.ipartek.controller.mvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.model.Usuario;
import com.ipartek.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

	@Autowired
	private UsuarioService usuarioServ;

	@GetMapping({"/", "/login"})
	public String loginForm(Model model) {
		model.addAttribute("usuario", new Usuario());
		return "login"; 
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

			u.setPassword(null);
			// Crear Authentication y almacenarlo en el SecurityContext para que Spring Security
			// considere al usuario como autenticado en las siguientes peticiones
			List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole()));
			UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(u.getUsername(), null, authorities);
			SecurityContextHolder.getContext().setAuthentication(auth);
			// Guardar usuario en sesión (usado por la aplicación) y también asegurar el contexto de seguridad
			session.setAttribute("usuario", u);
			session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
			// Redirigir según rol: ADMIN -> /home (panel admin), otros -> /marcas
			if (u.getRole() != null && "ADMIN".equalsIgnoreCase(u.getRole())) {
				return "redirect:/home";
			}
			return "redirect:/marcas"; 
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

	@GetMapping("/register")
	public String registerForm(Model model) {
		model.addAttribute("usuario", new Usuario());
		return "register"; 
	}

	@PostMapping("/register")
	public String register(@ModelAttribute Usuario usuario, RedirectAttributes ra) {
		try {
			if (usuario == null || usuario.getUsername() == null || usuario.getPassword() == null) {
				ra.addFlashAttribute("error", "Usuario y contraseña obligatorios");
				return "redirect:/register";
			}
			if (usuarioServ.findByUsername(usuario.getUsername()) != null) {
				ra.addFlashAttribute("error", "El nombre de usuario ya existe");
				return "redirect:/register";
			}
			usuario.setRole("USUARIO");
			usuarioServ.save(usuario);
			ra.addFlashAttribute("success", "Usuario registrado correctamente. Inicia sesión.");
			return "redirect:/login";
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("error", "Error al registrar el usuario");
			return "redirect:/register";
		}
	}

}
