package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.repository.ArqueoCajaRepository;
import com.model.aldasa.service.ArqueoCajaService;

@Service("arqueoCajaService")
public class ArqueoCajaServiceImpl implements ArqueoCajaService {
	
	@Autowired
	private ArqueoCajaRepository arqueoCajaRepository;

	@Override
	public Optional<ArqueoCaja> findById(Integer id) {
		return arqueoCajaRepository.findById(id);
	}

	@Override
	public ArqueoCaja save(ArqueoCaja entity) {
		return arqueoCajaRepository.save(entity);
	}

	@Override
	public void delete(ArqueoCaja entity) {
		arqueoCajaRepository.delete(entity);
		
	}

	@Override
	public Page<ArqueoCaja> findByCajaSucursalAndTemporalAndNumeroLikeAndCajaNumeroLike(Sucursal sucursal,
			boolean temporal, String numero, String numeroCaja, Pageable pageable) {
		// TODO Auto-generated method stub
		return arqueoCajaRepository.findByCajaSucursalAndTemporalAndNumeroLikeAndCajaNumeroLike(sucursal, temporal, numero, numeroCaja, pageable);
	}

	@Override
	public ArqueoCaja findByCajaSucursalAndTemporalAndEstado(Sucursal sucursal, boolean temporal, boolean estado) {
		// TODO Auto-generated method stub
		return arqueoCajaRepository.findByCajaSucursalAndTemporalAndEstado(sucursal, temporal, estado);
	}

	@Override
	public int contadorArqueo(int idSucursal, int anio) {
		// TODO Auto-generated method stub
		return arqueoCajaRepository.contadorArqueo(idSucursal, anio);
	}



	
}
