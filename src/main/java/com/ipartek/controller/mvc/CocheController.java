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

import com.ipartek.model.Coche;
import com.ipartek.model.Marca;
import com.ipartek.service.CocheService;
import com.ipartek.service.MarcaService;

@Controller
@RequestMapping("/coches")
public class CocheController {

	@Autowired
	private CocheService cocheServ;

	@Autowired
	private MarcaService marcaServ;

	@GetMapping({"", "/"})
	public String index(Model model, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		model.addAttribute("coches", cocheServ.findAll());
		return "coches/index"; // template: templates/coches/index.html
	}

	@GetMapping("/create")
	public String createForm(Model model, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		model.addAttribute("coche", new Coche());
		model.addAttribute("marcas", marcaServ.findAll());
		return "coches/form"; 
	}

	@PostMapping("/save")
	public String save(@ModelAttribute Coche coche, RedirectAttributes ra, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		try {
			if (coche == null || coche.getMatricula() == null || coche.getMatricula().isBlank()) {
				ra.addFlashAttribute("error", "La matrícula es obligatoria");
				return "redirect:/coches/create";
			}

			Marca marca = (coche.getMarca() != null && coche.getMarca().getId() != null)
					? marcaServ.findById(coche.getMarca().getId())
					: null;
			coche.setMarca(marca);

			cocheServ.save(coche);
			ra.addFlashAttribute("success", "Coche guardado correctamente");
			return "redirect:/coches";
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("error", "Error al guardar el coche");
			return "redirect:/coches";
		}
	}

	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model, RedirectAttributes ra, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		Coche coche = cocheServ.findById(id);
		if (coche == null) {
			ra.addFlashAttribute("error", "Coche no encontrado");
			return "redirect:/coches";
		}
		model.addAttribute("coche", coche);
		model.addAttribute("marcas", marcaServ.findAll());
		return "coches/form";
	}


	@GetMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes ra, HttpSession session) {
		if (session.getAttribute("usuario") == null) {
			return "redirect:/login";
		}
		try {
			Coche coche = cocheServ.findById(id);
			if (coche == null) {
				ra.addFlashAttribute("error", "Coche no encontrado");
				return "redirect:/coches";
			}
			cocheServ.deleteById(id);
			ra.addFlashAttribute("success", "Coche eliminado");
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("error", "Error al eliminar el coche");
		}
		return "redirect:/coches";
	}

}
