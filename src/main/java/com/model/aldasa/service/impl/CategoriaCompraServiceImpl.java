package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.CategoriaCompra;
import com.model.aldasa.repository.CategoriaCompraRepository;
import com.model.aldasa.service.CategoriaCompraService;

@Service("categoriaCompraService")
public class CategoriaCompraServiceImpl implements CategoriaCompraService {
	
	@Autowired
	private CategoriaCompraRepository categoriaCompraRepository;

	@Override
	public Optional<CategoriaCompra> findById(Integer id) {
		return categoriaCompraRepository.findById(id);
	}

	@Override
	public CategoriaCompra save(CategoriaCompra entity) {
		return categoriaCompraRepository.save(entity);
	}

	@Override
	public void delete(CategoriaCompra entity) {
		categoriaCompraRepository.delete(entity);
		
	}

	@Override
	public List<CategoriaCompra> findByEstado(boolean status) {
		return categoriaCompraRepository.findByEstado(status);
	}

}
