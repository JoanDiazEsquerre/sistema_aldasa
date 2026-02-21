package com.model.aldasa.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.CuentaBancaria;
import com.model.aldasa.entity.Planilla;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Voucher;


public interface PlanillaRepository extends JpaRepository<Planilla, Integer>{
	
	Planilla findByEstadoAndTemporalAndSucursal(boolean estado, boolean temporal, Sucursal sucursal);
	
	Page<Planilla> findByEstadoAndTemporalAndSucursal(boolean estado, boolean temporal, Sucursal sucursal, Pageable pageable);
	
	

}
