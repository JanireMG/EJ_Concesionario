package com.ipartek.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ipartek.model.Coche;

@Repository
public interface CocheRepository extends JpaRepository<Coche, Long> {

	java.util.List<Coche> findByModeloContainingIgnoreCase(String modelo);
	java.util.List<Coche> findByMatriculaContainingIgnoreCase(String matricula);
	java.util.List<Coche> findByMarcaNombreContainingIgnoreCase(String nombre);
	java.util.List<Coche> findAllByOrderByPrecioAsc();
}
