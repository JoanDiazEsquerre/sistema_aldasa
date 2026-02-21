package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.Proveedor;
import com.model.aldasa.repository.ProveedorRepository;
import com.model.aldasa.service.ProveedorService;

@Service("proveedorService")
public class ProveedorServiceImpl implements ProveedorService {
	
	@Autowired
	private ProveedorRepository proveedorRepository;

	@Override
	public Optional<Proveedor> findById(Integer id) {
		// TODO Auto-generated method stub
		return proveedorRepository.findById(id);
	}

	@Override
	public Proveedor save(Proveedor entity) {
		// TODO Auto-generated method stub
		return proveedorRepository.save(entity);
	}

	@Override
	public void delete(Proveedor entity) {
		// TODO Auto-generated method stub
		proveedorRepository.delete(entity);
	}

	@Override
	public List<Proveedor> findByEstado(boolean estado) {
		// TODO Auto-generated method stub
		return proveedorRepository.findByEstado(estado); 
	}

	@Override
	public Proveedor findByEstadoAndRuc(boolean estado, String ruc) {
		// TODO Auto-generated method stub
		return proveedorRepository.findByEstadoAndRuc(estado, ruc); 
	}

	
}
