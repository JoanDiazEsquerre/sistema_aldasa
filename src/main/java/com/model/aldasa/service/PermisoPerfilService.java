package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import com.model.aldasa.entity.PermisoPerfil;
import com.model.aldasa.entity.Profile;


public interface PermisoPerfilService {
	
	Optional<PermisoPerfil> findById(Integer id);
	PermisoPerfil save(PermisoPerfil entity);
	void delete(PermisoPerfil entity);
	
	List<PermisoPerfil> findByEstadoAndPerfilOrderByModuloSistemaNombre(boolean estado, Profile perfil);

}
