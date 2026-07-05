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

import com.ipartek.model.Coche;
import com.ipartek.service.CocheService;



@RestController
@RequestMapping("/api/v1/coches")
public class CocheRestController {

	    @Autowired
	    private CocheService cocheServ;

	    @GetMapping("/")
	    public List<Coche> obtenerTodos() {
	        try {
	            return cocheServ.findAll();
	        } catch (Exception e) {
	            e.printStackTrace();
	            return null;
	        }
	    }

	    @GetMapping("/{id}")
	    public Coche obtenerPorId(@PathVariable Long id) {
	        try {
	            return cocheServ.findById(id);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return null;
	        }
	    }

	    @PostMapping("/")
	    public Coche insertar(@RequestBody Coche coche) {
	        try {
	            return cocheServ.save(coche);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return null;
	        }
	    }

	    @PutMapping("/")
	    public Coche modificar(@RequestBody Coche coche) {
	        try {
	            return cocheServ.save(coche);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return null;
	        }
	    }

	    @DeleteMapping("/{id}")
	    public Boolean borrar(@PathVariable Long id) {
	        try {
	            cocheServ.deleteById(id);
	            return true;
	        } catch (Exception e) {
	            e.printStackTrace();
	            return false;
	        }
	    }
	}

