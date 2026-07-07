package com.ipartek.controller.mvc;

import com.ipartek.model.Coche;
import com.ipartek.model.Marca;
import com.ipartek.repository.CocheRepository;
import com.ipartek.repository.MarcaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class BackupController {

    @Autowired
    private CocheRepository cocheRepository;

    @Autowired
    private MarcaRepository marcaRepository;

    @GetMapping("/backup")
    public String backupPage(Model model) {
        return "backup";
    }

    @GetMapping("/backup/export")
    public void exportCsv(@RequestParam(defaultValue = "coches") String entity, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        if ("marcas".equalsIgnoreCase(entity)) {
            response.setHeader("Content-Disposition", "attachment; filename=marcas.csv");
            try (PrintWriter pw = response.getWriter()) {
                pw.println("id,nombre");
                List<Marca> marcas = marcaRepository.findAll();
                for (Marca m : marcas) {
                    pw.printf("%d,%s\n", m.getId(), escape(m.getNombre())); //%d → imprime un número entero (int o Integer).
                    														//%s → imprime una cadena (String).
                    														//, → separa las columnas con una coma.
                    														//\n → salta a la siguiente línea.
                }
            }
        } else { 
            response.setHeader("Content-Disposition", "attachment; filename=coches.csv");
            try (PrintWriter pw = response.getWriter()) {
                pw.println("id,modelo,matricula,potencia,precio,marcaId,marcaNombre");
                List<Coche> coches = cocheRepository.findAll();
                for (Coche c : coches) {
                    String marcaNombre = c.getMarca() != null ? c.getMarca().getNombre() : "";
                    Long marcaId = c.getMarca() != null ? c.getMarca().getId() : null;
                    pw.printf("%s,%s,%s,%s,%s,%s,%s\n",
                            c.getId() == null ? "" : c.getId().toString(),
                            escape(c.getModelo()),
                            escape(c.getMatricula()),
                            c.getPotencia() == null ? "" : c.getPotencia().toString(),
                            c.getPrecio() == null ? "" : c.getPrecio().toString(),
                            marcaId == null ? "" : marcaId.toString(),
                            escape(marcaNombre)
                    );
                }
            }
        }
    }

    @PostMapping("/backup/import")
    public String importCsv(@RequestParam String entity, @RequestParam MultipartFile file, RedirectAttributes ra) {
        if (file == null || file.isEmpty()) {
            ra.addFlashAttribute("error", "Fichero vacío");
            return "redirect:/backup";
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = br.readLine();
            if (header == null) {
                ra.addFlashAttribute("error", "Fichero sin contenido");
                return "redirect:/backup";
            }

            String line;
            int processed = 0;

            if ("marcas".equalsIgnoreCase(entity)) {
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 2) {
                        String idStr = parts[0].trim();
                        String nombre = parts[1].trim();
                        Marca m = new Marca();
                        if (!idStr.isEmpty()) {
                            try {
                                m.setId(Long.parseLong(idStr));
                            } catch (NumberFormatException ignored) {}
                        }
                        m.setNombre(nombre);
                        marcaRepository.save(m);
                        processed++;
                    }
                }
            } else {
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",", -1);
                    if (parts.length >= 7) {
                        String idStr = parts[0].trim();
                        String modelo = parts[1].trim();
                        String matricula = parts[2].trim();
                        String potenciaStr = parts[3].trim();
                        String precioStr = parts[4].trim();
                        String marcaIdStr = parts[5].trim();
                        String marcaNombre = parts[6].trim();

                        Coche c = new Coche();
                        if (!idStr.isEmpty()) {
                            try { c.setId(Long.parseLong(idStr)); } catch (NumberFormatException ignored) {}
                        }
                        c.setModelo(modelo);
                        c.setMatricula(matricula);
                        if (!potenciaStr.isEmpty()) {
                            try { c.setPotencia(Integer.parseInt(potenciaStr)); } catch (NumberFormatException ignored) {}
                        }
                        if (!precioStr.isEmpty()) {
                            try { c.setPrecio(Double.parseDouble(precioStr)); } catch (NumberFormatException ignored) {}
                        }

                        Marca marca = null;
                        if (!marcaIdStr.isEmpty()) {
                            try {
                                Long mid = Long.parseLong(marcaIdStr);
                                Optional<Marca> om = marcaRepository.findById(mid);
                                if (om.isPresent()) marca = om.get();
                            } catch (NumberFormatException ignored) {}
                        }
                        if (marca == null && !marcaNombre.isEmpty()) {
                            List<Marca> found = marcaRepository.findByNombreContainingIgnoreCase(marcaNombre);
                            if (!found.isEmpty()) marca = found.get(0);
                            else {
                                Marca nm = new Marca();
                                nm.setNombre(marcaNombre);
                                marca = marcaRepository.save(nm);
                            }
                        }
                        c.setMarca(marca);
                        cocheRepository.save(c);
                        processed++;
                    }
                }
            }

            ra.addFlashAttribute("success", "Importados: " + processed);
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Error leyendo fichero: " + e.getMessage());
        }

        return "redirect:/backup";
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\n", " ").replace("\r", " ").replace(",", " ");
    }
}
