package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.InventarioBienes;
import com.model.aldasa.repository.InventarioBienesRepository;
import com.model.aldasa.service.InventarioBienesService;

@Service("inventarioBienesService")
public class InventarioBienesServiceImpl implements InventarioBienesService{

	@Autowired
	private InventarioBienesRepository inventarioBienesRepository;

	@Override
	public Optional<InventarioBienes> findById(Integer id) {
		// TODO Auto-generated method stub
		return inventarioBienesRepository.findById(id);
	}

	@Override
	public InventarioBienes save(InventarioBienes entity) {
		// TODO Auto-generated method stub
		return inventarioBienesRepository.save(entity);
	}

	@Override
	public void delete(InventarioBienes entity) {
		// TODO Auto-generated method stub
		inventarioBienesRepository.delete(entity);
	}

	
	
	@Override
	public InventarioBienes save2(InventarioBienes entity) {
		inventarioBienesRepository.save(entity);
		entity.setCodigo("ALD-"+entity.getId());
		inventarioBienesRepository.save(entity);
		
		return entity;
	}

	@Override
	public int iniciarInventarioUpdate() {
		// TODO Auto-generated method stub
		return inventarioBienesRepository.iniciarInventarioUpdate();
	}

	@Override
	public Page<InventarioBienes> findByEstadoAndCodigoLikeAndCategoriaInventarioNombreLikeAndEmpleadoResponsablePersonSurnamesLikeAndAreaNombreLikeAndMarcaLikeAndModeloLikeAndSerieLikeAndEstadoProductoLikeAndUbicacionLike(
			boolean estado, String codigo, String categoria, String empleadoSurnames, String area, String marca,
			String modelo, String serie, String estadoProduct, String ubicacion, Pageable pageable) {
		// TODO Auto-generated method stub
		return inventarioBienesRepository.findByEstadoAndCodigoLikeAndCategoriaInventarioNombreLikeAndEmpleadoResponsablePersonSurnamesLikeAndAreaNombreLikeAndMarcaLikeAndModeloLikeAndSerieLikeAndEstadoProductoLikeAndUbicacionLike(estado, codigo, categoria, empleadoSurnames, area, marca, modelo, serie, estadoProduct, ubicacion, pageable);
	}

	@Override
	public List<InventarioBienes> findByEstado(boolean estado) {
		// TODO Auto-generated method stub
		return inventarioBienesRepository.findByEstado(estado);
	}

}
