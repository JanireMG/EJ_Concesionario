package com.ipartek.service;

import java.util.List;

import com.ipartek.model.Coche;

public interface CocheService {
	
	List<Coche>findAll();
	
	Coche findById(Long id);
	Coche save(Coche coche);
	
	void deleteById(Long id);

}
