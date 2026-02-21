package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import com.model.aldasa.entity.CategoriaInventario;

public interface CategoriaInventarioService {
	
	Optional<CategoriaInventario> findById(Integer id);
	CategoriaInventario save(CategoriaInventario entity);
	void delete(CategoriaInventario entity);
	
	List<CategoriaInventario> findByEstado(boolean status);

}
