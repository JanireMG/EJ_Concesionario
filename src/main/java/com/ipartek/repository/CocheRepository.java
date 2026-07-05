package com.ipartek.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ipartek.model.Coche;

@Repository
public interface CocheRepository extends JpaRepository<Coche, Long> {

}
