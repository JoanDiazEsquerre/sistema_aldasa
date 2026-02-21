package com.model.aldasa.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.DetalleMovimientoBancario;
import com.model.aldasa.entity.IdentificacionEgreso;
import com.model.aldasa.entity.RequerimientoCompra;
import com.model.aldasa.repository.IdentificacionEgresoRepository;
import com.model.aldasa.service.IdentificacionEgresoService;

@Service("identificacionEgresoService")
public class IdentificacionEgresoServiceImpl implements IdentificacionEgresoService {

	@Autowired
	private  IdentificacionEgresoRepository identificacionEgresoRepository;

	@Override
	public Optional<IdentificacionEgreso> findById(Integer id) {
		// TODO Auto-generated method stub
		return identificacionEgresoRepository.findById(id);
	}

	@Override
	public IdentificacionEgreso save(IdentificacionEgreso entity) {
		// TODO Auto-generated method stub
		return identificacionEgresoRepository.save(entity);
	}

	@Override
	public void delete(IdentificacionEgreso entity) {
		// TODO Auto-generated method stub
		identificacionEgresoRepository.delete(entity);
	}

	@Override
	public List<IdentificacionEgreso> findByEstadoAndRequerimientoCompra(boolean estado,
			RequerimientoCompra requerimientoCompra) {
		// TODO Auto-generated method stub
		return identificacionEgresoRepository.findByEstadoAndRequerimientoCompra(estado, requerimientoCompra);
	}

	@Override
	public IdentificacionEgreso findByEstadoAndDetalleMovimientoBancarioAndRequerimientoCompra(boolean estado,
			DetalleMovimientoBancario bancario, RequerimientoCompra compra) {
		// TODO Auto-generated method stub
		return identificacionEgresoRepository.findByEstadoAndDetalleMovimientoBancarioAndRequerimientoCompra(estado, bancario, compra); 
	}


	
}
