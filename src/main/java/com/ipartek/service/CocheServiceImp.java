package com.ipartek.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ipartek.model.Coche;
import com.ipartek.repository.CocheRepository;

@Service
public class CocheServiceImp implements CocheService {
	
	@Autowired
	private CocheRepository cocheRepo;
	
	@Override
	public List<Coche> findAll() {
		return cocheRepo.findAll();
	}

	@Override
	public List<Coche> findAllOrderByPrecioAsc() {
		return cocheRepo.findAllByOrderByPrecioAsc();
	}

	@Override
	public List<Coche> findByModeloContainingIgnoreCase(String modelo) {
		return cocheRepo.findByModeloContainingIgnoreCase(modelo);
	}

	@Override
	public List<Coche> findByMatriculaContainingIgnoreCase(String matricula) {
		return cocheRepo.findByMatriculaContainingIgnoreCase(matricula);
	}

	@Override
	public List<Coche> findByMarcaNombreContainingIgnoreCase(String nombre) {
		return cocheRepo.findByMarcaNombreContainingIgnoreCase(nombre);
	}
	
	@Override
	public Coche findById(Long id) {
		return cocheRepo.findById(id).orElse(null);
	}
	
	@Override
	public Coche save(Coche coche) {
		return cocheRepo.save(coche);
	}
	
	@Override
	public void deleteById(Long id) {
		cocheRepo.deleteById(id);
	}

}
