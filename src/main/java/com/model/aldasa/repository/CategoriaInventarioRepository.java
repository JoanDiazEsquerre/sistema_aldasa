package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.CategoriaInventario;


public interface CategoriaInventarioRepository extends PagingAndSortingRepository<CategoriaInventario, Integer> {
	
	List<CategoriaInventario> findByEstado(boolean status);

}
