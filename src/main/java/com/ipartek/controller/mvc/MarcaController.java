package com.ipartek.controller.mvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.model.Marca;
import com.ipartek.service.MarcaService;

@Controller
@RequestMapping("/marcas")
public class MarcaController {

	@Autowired
	private MarcaService marcaServ;

	@GetMapping({"", "/"})
	public String index(Model model, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		model.addAttribute("marcas", marcaServ.findAll());
		return "marcas/index"; 
	}

	@GetMapping("/create")
	public String createForm(Model model, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		model.addAttribute("marca", new Marca());
		return "marcas/form";
	}


	@PostMapping("/save")
	public String save(@ModelAttribute Marca marca, RedirectAttributes ra, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		try {
			if (marca == null || marca.getNombre() == null || marca.getNombre().isBlank()) {
				ra.addFlashAttribute("error", "El nombre de la marca es obligatorio");
				return "redirect:/marcas/create";
			}
			marcaServ.save(marca);
			ra.addFlashAttribute("success", "Marca guardada correctamente");
			return "redirect:/marcas";
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("error", "Error al guardar la marca");
			return "redirect:/marcas";
		}
	}


	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model, RedirectAttributes ra, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		Marca marca = marcaServ.findById(id);
		if (marca == null) {
			ra.addFlashAttribute("error", "Marca no encontrada");
			return "redirect:/marcas";
		}
		model.addAttribute("marca", marca);
		return "marcas/form";
	}

	@GetMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes ra, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		try {
			Marca marca = marcaServ.findById(id);
			if (marca == null) {
				ra.addFlashAttribute("error", "Marca no encontrada");
				return "redirect:/marcas";
			}
			marcaServ.deleteById(id);
			ra.addFlashAttribute("success", "Marca eliminada");
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("error", "Error al eliminar la marca");
		}
		return "redirect:/marcas";
	}

}
