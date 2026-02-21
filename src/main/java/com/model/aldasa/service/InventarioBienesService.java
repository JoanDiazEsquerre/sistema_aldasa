package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.InventarioBienes;

public interface InventarioBienesService {
	
	Optional<InventarioBienes> findById(Integer id);
	InventarioBienes save(InventarioBienes entity);
	InventarioBienes save2(InventarioBienes entity);
	void delete(InventarioBienes entity);
	int iniciarInventarioUpdate();
	
	List<InventarioBienes> findByEstado(boolean estado);
	
	Page<InventarioBienes> findByEstadoAndCodigoLikeAndCategoriaInventarioNombreLikeAndEmpleadoResponsablePersonSurnamesLikeAndAreaNombreLikeAndMarcaLikeAndModeloLikeAndSerieLikeAndEstadoProductoLikeAndUbicacionLike(boolean estado, String codigo, String categoria, String empleadoSurnames, String area, String marca, String modelo, String serie, String estadoProducto, String ubicacion,Pageable pageable);
	

}
