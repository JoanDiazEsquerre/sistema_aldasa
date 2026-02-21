package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.TipoMovimiento;

public interface TipoMovimientoRepository extends JpaRepository<TipoMovimiento, Integer>  {
	
	TipoMovimiento findByNombreAndEstado(String nombre, boolean estado);
	
	List<TipoMovimiento> findByEstadoAndTipoOrderByNombreAsc(boolean estado, String tipo);

	Page<TipoMovimiento> findByEstadoAndNombreLikeAndTipoLike(boolean estado, String nombre, String tipo, Pageable pageable); 
}
