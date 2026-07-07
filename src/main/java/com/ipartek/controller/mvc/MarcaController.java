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

import com.ipartek.model.Marca;
import com.ipartek.service.MarcaService;

@Controller
@RequestMapping("/marcas")
public class MarcaController {

    @Autowired
    private MarcaService marcaServ;

    @GetMapping({"", "/"})
    public String index(Model model,
                        @org.springframework.web.bind.annotation.RequestParam(required = false) String nombre) {

        if (nombre == null || nombre.isBlank()) {
            model.addAttribute("marcas", marcaServ.findAll());
        } else {
            model.addAttribute("marcas", marcaServ.findByNombreContainingIgnoreCase(nombre));
        }

        model.addAttribute("q_nombre", nombre);
        return "marcas/index";
    }

    @GetMapping("/create")
    public String createForm(Model model, jakarta.servlet.http.HttpSession session, RedirectAttributes ra) {
        Object u = session.getAttribute("usuario");
        if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
            ra.addFlashAttribute("error", "No tienes permisos para crear marcas");
            return "redirect:/marcas";
        }
        model.addAttribute("marca", new Marca());
        return "marcas/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Marca marca, RedirectAttributes ra, jakarta.servlet.http.HttpSession session) {

        try {
            Object u = session.getAttribute("usuario");
            if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
                ra.addFlashAttribute("error", "No tienes permisos para guardar marcas");
                return "redirect:/marcas";
            }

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
    public String edit(@PathVariable Long id, Model model, RedirectAttributes ra, jakarta.servlet.http.HttpSession session) {

        Object u = session.getAttribute("usuario");
        if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
            ra.addFlashAttribute("error", "No tienes permisos para editar marcas");
            return "redirect:/marcas";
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
    public String delete(@PathVariable Long id, RedirectAttributes ra, jakarta.servlet.http.HttpSession session) {

        try {
            Object u = session.getAttribute("usuario");
            if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
                ra.addFlashAttribute("error", "No tienes permisos para eliminar marcas");
                return "redirect:/marcas";
            }

            Marca marca = marcaServ.findById(id);

            if (marca == null) {
                ra.addFlashAttribute("error", "Marca no encontrada");
                return "redirect:/marcas";
            }

            marcaServ.deleteById(id);

            ra.addFlashAttribute("success", "Marca eliminada");
            return "redirect:/marcas";

        } catch (Exception e) {
            e.printStackTrace();
            ra.addFlashAttribute("error", "Error al eliminar la marca");
            return "redirect:/marcas";
        }
    }
}