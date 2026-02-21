package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.CategoriaCompra;


public interface CategoriaCompraRepository extends PagingAndSortingRepository<CategoriaCompra, Integer> {
	
	List<CategoriaCompra> findByEstado(boolean status);

}
