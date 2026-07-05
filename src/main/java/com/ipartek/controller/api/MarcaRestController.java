package com.ipartek.controller.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ipartek.model.Marca;
import com.ipartek.service.MarcaService;

@RestController
@RequestMapping("/api/v1/marcas")
public class MarcaRestController {

    @Autowired
    private MarcaService marcaServ;

    @GetMapping("/")
    public List<Marca> obtenerTodas() {
        try {
            return marcaServ.findAll();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @GetMapping("/{id}")
    public Marca obtenerPorId(@PathVariable Long id) {
        try {
            return marcaServ.findById(id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @PostMapping("/")
    public Marca insertar(@RequestBody Marca marca) {
        try {
            return marcaServ.save(marca);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @PutMapping("/")
    public Marca modificar(@RequestBody Marca marca) {
        try {
            return marcaServ.save(marca);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @DeleteMapping("/{id}")
    public Boolean borrar(@PathVariable Long id) {
        try {
            marcaServ.deleteById(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}