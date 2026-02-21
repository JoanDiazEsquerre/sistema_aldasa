package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import com.model.aldasa.entity.Proveedor;

public interface ProveedorService {

	Optional<Proveedor> findById(Integer id);
	Proveedor save(Proveedor entity);
	void delete(Proveedor entity);
	List<Proveedor> findByEstado(boolean estado);
	Proveedor findByEstadoAndRuc(boolean estado, String ruc);
}
