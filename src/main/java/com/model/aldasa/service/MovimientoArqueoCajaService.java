package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.MovimientoArqueoCaja;

public interface MovimientoArqueoCajaService {
	
	Optional<MovimientoArqueoCaja> findById(Integer id);
	MovimientoArqueoCaja save(MovimientoArqueoCaja entity);
	void delete(MovimientoArqueoCaja entity);
	
	List<MovimientoArqueoCaja> findByEstadoAndTipoAndArqueoCaja(boolean estado, String tipo, ArqueoCaja arqueoCaja);
}
