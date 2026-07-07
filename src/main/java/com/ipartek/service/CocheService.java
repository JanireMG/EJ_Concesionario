package com.ipartek.service;

import java.util.List;

import com.ipartek.model.Coche;

public interface CocheService {
	
	List<Coche>findAll();

	List<Coche> findAllOrderByPrecioAsc();

	List<Coche> findByModeloContainingIgnoreCase(String modelo);

	List<Coche> findByMatriculaContainingIgnoreCase(String matricula);

	List<Coche> findByMarcaNombreContainingIgnoreCase(String nombre);
	
	Coche findById(Long id);
	Coche save(Coche coche);
	
	void deleteById(Long id);

}
