package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.Proveedor;

public interface ProveedorRepository extends PagingAndSortingRepository<Proveedor, Integer> {

	List<Proveedor> findByEstado(boolean estado);
	Proveedor findByEstadoAndRuc(boolean estado, String ruc);
}
