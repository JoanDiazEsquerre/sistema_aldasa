package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.MovimientoArqueoCaja;
import com.model.aldasa.repository.MovimientoArqueoCajaRepository;
import com.model.aldasa.service.MovimientoArqueoCajaService;

@Service("movimientoArqueoCajaService")
public class MovimientoArqueoCajaServiceImpl implements MovimientoArqueoCajaService {
	
	@Autowired
	private MovimientoArqueoCajaRepository movimientoArqueoCajaRepository;

	@Override
	public Optional<MovimientoArqueoCaja> findById(Integer id) {
		return movimientoArqueoCajaRepository.findById(id);
	}

	@Override
	public MovimientoArqueoCaja save(MovimientoArqueoCaja entity) {
		return movimientoArqueoCajaRepository.save(entity);
	}

	@Override
	public void delete(MovimientoArqueoCaja entity) {
		movimientoArqueoCajaRepository.delete(entity);
		
	}

	@Override
	public List<MovimientoArqueoCaja> findByEstadoAndTipoAndArqueoCaja(boolean estado, String tipo,
			ArqueoCaja arqueoCaja) {
		// TODO Auto-generated method stub 
		return movimientoArqueoCajaRepository.findByEstadoAndTipoAndArqueoCaja(estado, tipo, arqueoCaja);
	}

	
}
