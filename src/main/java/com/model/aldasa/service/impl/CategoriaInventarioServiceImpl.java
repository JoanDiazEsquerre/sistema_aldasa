package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.CategoriaInventario;
import com.model.aldasa.repository.CategoriaInventarioRepository;
import com.model.aldasa.service.CategoriaInventarioService;

@Service("categoriaInventarioService")
public class CategoriaInventarioServiceImpl implements CategoriaInventarioService {
	
	@Autowired
	private CategoriaInventarioRepository categoriaInventarioRepository;

	@Override
	public Optional<CategoriaInventario> findById(Integer id) {
		return categoriaInventarioRepository.findById(id);
	}

	@Override
	public CategoriaInventario save(CategoriaInventario entity) {
		return categoriaInventarioRepository.save(entity);
	}

	@Override
	public void delete(CategoriaInventario entity) {
		categoriaInventarioRepository.delete(entity);
		
	}

	@Override
	public List<CategoriaInventario> findByEstado(boolean status) {
		return categoriaInventarioRepository.findByEstado(status);
	}

}
