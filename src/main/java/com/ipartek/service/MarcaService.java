package com.ipartek.service;

import java.util.List;

import com.ipartek.model.Marca;

public interface MarcaService {
	List<Marca> findAll();
	
	Marca findById(Long id);
	Marca save(Marca marca);
	
	void deleteById(Long id);

}
