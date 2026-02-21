package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.DetalleCaja;
import com.model.aldasa.entity.Sucursal;

public interface CajaService {

	Optional<Caja> findById(Integer id);
	Caja save(Caja entity, List<DetalleCaja> lstDetalle);
	Caja save(Caja entity);
	void delete(Caja entity);
	
	Caja findFirstBySucursalAndEstadoOrderByIdDesc(Sucursal sucursal,String estado);
	Caja findByNumeroAndSucursal(String numero, Sucursal sucursal);
	   
	List<Caja> findBySucursalAndEstado(Sucursal sucursal,String estado);
	List<Caja> findBySucursalAndFecha(Sucursal sucursal, Date fecha);
  
	Page<Caja> findBySucursalOrderByIdDesc(Sucursal sucursal, Pageable pageable);
	Page<Caja> findBySucursalAndEstadoOrderByIdDesc(Sucursal sucursal, String estado, Pageable pageable);

	
}
