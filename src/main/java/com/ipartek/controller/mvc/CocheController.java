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
    public String index(Model model,
                        @org.springframework.web.bind.annotation.RequestParam(required = false) String modelo,
                        @org.springframework.web.bind.annotation.RequestParam(required = false) String matricula,
                        @org.springframework.web.bind.annotation.RequestParam(required = false, name = "marca") String nombreMarca,
                        @org.springframework.web.bind.annotation.RequestParam(required = false) String sort) {

        java.util.List<Coche> resultados;

        boolean hasParams = (modelo != null && !modelo.isBlank()) || (matricula != null && !matricula.isBlank())
                || (nombreMarca != null && !nombreMarca.isBlank());

        if (!hasParams) {
            if ("asc".equalsIgnoreCase(sort)) {
                resultados = cocheServ.findAllOrderByPrecioAsc();
            } else {
                resultados = cocheServ.findAll();
            }
        } else {
            java.util.Set<Coche> set = new java.util.LinkedHashSet<>();
            if (modelo != null && !modelo.isBlank()) {
                set.addAll(cocheServ.findByModeloContainingIgnoreCase(modelo));
            }
            if (matricula != null && !matricula.isBlank()) {
                set.addAll(cocheServ.findByMatriculaContainingIgnoreCase(matricula));
            }
            if (nombreMarca != null && !nombreMarca.isBlank()) {
                set.addAll(cocheServ.findByMarcaNombreContainingIgnoreCase(nombreMarca));
            }
            resultados = new java.util.ArrayList<>(set);

            if ("asc".equalsIgnoreCase(sort)) {
                resultados.sort(java.util.Comparator.comparing(c -> c.getPrecio() == null ? Double.valueOf(0) : c.getPrecio()));
            } else if ("desc".equalsIgnoreCase(sort)) {
                resultados.sort(java.util.Comparator.comparing((Coche c) -> c.getPrecio() == null ? Double.valueOf(0) : c.getPrecio()).reversed());
            }
        }

        model.addAttribute("coches", resultados);
        model.addAttribute("q_modelo", modelo);
        model.addAttribute("q_matricula", matricula);
        model.addAttribute("q_marca", nombreMarca);
        model.addAttribute("q_sort", sort);

        return "coches/index";
    }

    @GetMapping("/create")
    public String createForm(Model model, jakarta.servlet.http.HttpSession session, RedirectAttributes ra) {
        Object u = session.getAttribute("usuario");
        if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
            ra.addFlashAttribute("error", "No tienes permisos para crear coches");
            return "redirect:/coches";
        }
        model.addAttribute("coche", new Coche());
        model.addAttribute("marcas", marcaServ.findAll());
        return "coches/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Coche coche, RedirectAttributes ra, jakarta.servlet.http.HttpSession session) {

        try {
            if (coche == null || coche.getMatricula() == null || coche.getMatricula().isBlank()) {
                ra.addFlashAttribute("error", "La matrícula es obligatoria");
                return "redirect:/coches/create";
            }

            Object u = session.getAttribute("usuario");
            if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
                ra.addFlashAttribute("error", "No tienes permisos para guardar coches");
                return "redirect:/coches";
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
    public String edit(@PathVariable Long id, Model model, RedirectAttributes ra, jakarta.servlet.http.HttpSession session) {

        Object u = session.getAttribute("usuario");
        if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
            ra.addFlashAttribute("error", "No tienes permisos para editar coches");
            return "redirect:/coches";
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
    public String delete(@PathVariable Long id, RedirectAttributes ra, jakarta.servlet.http.HttpSession session) {

        try {
            Object u = session.getAttribute("usuario");
            if (u == null || !(u instanceof com.ipartek.model.Usuario) || !"ADMIN".equalsIgnoreCase(((com.ipartek.model.Usuario) u).getRole())) {
                ra.addFlashAttribute("error", "No tienes permisos para eliminar coches");
                return "redirect:/coches";
            }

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