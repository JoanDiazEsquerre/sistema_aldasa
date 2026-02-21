package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.PermisoPerfil;
import com.model.aldasa.entity.Profile;

public interface PermisoPerfilRepository extends PagingAndSortingRepository<PermisoPerfil, Integer>{

	List<PermisoPerfil> findByEstadoAndPerfilOrderByModuloSistemaNombre(boolean estado, Profile perfil);

}
