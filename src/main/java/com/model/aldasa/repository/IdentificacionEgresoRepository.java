package com.model.aldasa.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.DetalleMovimientoBancario;
import com.model.aldasa.entity.IdentificacionEgreso;
import com.model.aldasa.entity.RequerimientoCompra;

public interface IdentificacionEgresoRepository extends JpaRepository<IdentificacionEgreso, Integer> {
	
	IdentificacionEgreso findByEstadoAndDetalleMovimientoBancarioAndRequerimientoCompra(boolean estado, DetalleMovimientoBancario bancario, RequerimientoCompra compra);

	List<IdentificacionEgreso> findByEstadoAndRequerimientoCompra(boolean estado, RequerimientoCompra requerimientoCompra);
}
