package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.MovimientoBancario;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.TipoMovimiento;

public interface TipoMovimientoService {
	
	Optional<TipoMovimiento> findById(Integer id);
	TipoMovimiento save(TipoMovimiento entity);
	void delete(TipoMovimiento entity);
	TipoMovimiento findByNombreAndEstado(String nombre, boolean estado);
	
	List<TipoMovimiento> findByEstadoAndTipoOrderByNombreAsc(boolean estado, String tipo);
	
	Page<TipoMovimiento> findByEstadoAndNombreLikeAndTipoLike(boolean estado, String nombre, String tipo, Pageable pageable); 


}
