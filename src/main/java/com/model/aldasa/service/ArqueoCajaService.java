package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.Sucursal;

public interface ArqueoCajaService {
	
	Optional<ArqueoCaja> findById(Integer id);
	ArqueoCaja save(ArqueoCaja entity);
	void delete(ArqueoCaja entity);
	
	ArqueoCaja findByCajaSucursalAndTemporalAndEstado(Sucursal sucursal, boolean temporal, boolean estado);
	int contadorArqueo(int idSucursal, int anio);
	
	Page<ArqueoCaja> findByCajaSucursalAndTemporalAndNumeroLikeAndCajaNumeroLike(Sucursal sucursal, boolean temporal, String numero, String numeroCaja,Pageable pageable);

}
