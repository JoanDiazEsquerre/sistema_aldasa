package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import com.model.aldasa.entity.CategoriaCompra;

public interface CategoriaCompraService {
	
	Optional<CategoriaCompra> findById(Integer id);
	CategoriaCompra save(CategoriaCompra entity);
	void delete(CategoriaCompra entity);
	
	List<CategoriaCompra> findByEstado(boolean status);

}
