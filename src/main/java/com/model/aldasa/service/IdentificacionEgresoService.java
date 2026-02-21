package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.DetalleMovimientoBancario;
import com.model.aldasa.entity.IdentificacionEgreso;
import com.model.aldasa.entity.RequerimientoCompra;

public interface IdentificacionEgresoService {

	Optional<IdentificacionEgreso> findById(Integer id);
	IdentificacionEgreso save(IdentificacionEgreso entity);
	void delete(IdentificacionEgreso entity);
		   
	IdentificacionEgreso findByEstadoAndDetalleMovimientoBancarioAndRequerimientoCompra(boolean estado, DetalleMovimientoBancario bancario, RequerimientoCompra compra);
	
	List<IdentificacionEgreso> findByEstadoAndRequerimientoCompra(boolean estado, RequerimientoCompra requerimientoCompra);
  

	
}
