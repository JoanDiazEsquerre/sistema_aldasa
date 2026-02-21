package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.MovimientoArqueoCaja;


public interface MovimientoArqueoCajaRepository extends PagingAndSortingRepository<MovimientoArqueoCaja, Integer> {
	
	List<MovimientoArqueoCaja> findByEstadoAndTipoAndArqueoCaja(boolean estado, String tipo, ArqueoCaja arqueoCaja);

}
