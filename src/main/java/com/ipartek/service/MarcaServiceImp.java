package com.ipartek.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ipartek.model.Marca;
import com.ipartek.repository.MarcaRepository;

@Service
public class MarcaServiceImp implements MarcaService {
	
	@Autowired
	private MarcaRepository marcaRepo;
	
	@Override
	public List<Marca> findAll(){
		return marcaRepo.findAll();
		
	}
	
	@Override
	public Marca findById(Long id) {
		return marcaRepo.findById(id).orElse(null);
	}

	@Override
	public List<Marca> findByNombreContainingIgnoreCase(String nombre) {
		return marcaRepo.findByNombreContainingIgnoreCase(nombre);
	}
	
	@Override
	public Marca save(Marca marca) {
		return marcaRepo.save(marca);
	}


	@Override
	public void deleteById(Long id) {
		marcaRepo.deleteById(id);
	}

}
