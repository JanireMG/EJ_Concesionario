package com.ipartek.controller.mvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    public String index(Model model) {
        model.addAttribute("coches", cocheServ.findAll());
        return "coches/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("coche", new Coche());
        model.addAttribute("marcas", marcaServ.findAll());
        return "coches/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Coche coche, RedirectAttributes ra) {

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
    public String edit(@PathVariable Long id, Model model, RedirectAttributes ra) {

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
    public String delete(@PathVariable Long id, RedirectAttributes ra) {

        try {
            Coche coche = cocheServ.findById(id);

            if (coche == null) {
                ra.addFlashAttribute("error", "Coche no encontrado");
                return "redirect:/coches";
            }

            cocheServ.deleteById(id);

            ra.addFlashAttribute("success", "Coche eliminado");
            return "redirect:/coches";

        } catch (Exception e) {
            e.printStackTrace();
            ra.addFlashAttribute("error", "Error al eliminar el coche");
            return "redirect:/coches";
        }
    }
}