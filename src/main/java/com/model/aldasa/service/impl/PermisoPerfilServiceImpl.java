package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.PermisoPerfil;
import com.model.aldasa.entity.Profile;
import com.model.aldasa.repository.PermisoPerfilRepository;
import com.model.aldasa.service.PermisoPerfilService;

@Service("permisoPerfilService")
public class PermisoPerfilServiceImpl implements PermisoPerfilService {
	
	@Autowired
	private PermisoPerfilRepository permisoPerfilRepository;

	@Override
	public Optional<PermisoPerfil> findById(Integer id) {
		// TODO Auto-generated method stub
		return permisoPerfilRepository.findById(id);
	}

	@Override
	public PermisoPerfil save(PermisoPerfil entity) {
		// TODO Auto-generated method stub
		return permisoPerfilRepository.save(entity);
	}

	@Override
	public void delete(PermisoPerfil entity) {
		// TODO Auto-generated method stub
		permisoPerfilRepository.delete(entity);
	}

	@Override
	public List<PermisoPerfil> findByEstadoAndPerfilOrderByModuloSistemaNombre(boolean estado, Profile perfil) {
		// TODO Auto-generated method stub
		return permisoPerfilRepository.findByEstadoAndPerfilOrderByModuloSistemaNombre(estado, perfil);
	}

	
	

}
