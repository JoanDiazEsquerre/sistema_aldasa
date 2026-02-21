package com.model.aldasa.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.repository.CuotaRepository;
import com.model.aldasa.service.CuotaService;

@Service("cuotaService")
public class CuotaServiceImpl implements CuotaService{

	@Autowired
	private  CuotaRepository cuotaRepository;

	@Override
	public Optional<Cuota> findById(Integer id) {
		return cuotaRepository.findById(id);
	}

	@Override
	public Cuota save(Cuota entity) {
		return cuotaRepository.save(entity);
	}

	@Override
	public void delete(Cuota entity) {
		cuotaRepository.delete(entity);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstado(String pagoTotal, boolean estado) {
		return cuotaRepository.findByPagoTotalAndEstado(pagoTotal, estado);
	}

	@Override
	public List<Cuota> findByContratoAndEstadoOrderById(Contrato contrato, boolean estado) {
		return cuotaRepository.findByContratoAndEstadoOrderById(contrato, estado);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstado(String pagoTotal, boolean estado, Pageable pageable) {

		return cuotaRepository.findByPagoTotalAndEstado(pagoTotal, estado, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectNameAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(
			String pagoTotal, boolean estado, String personSurnames, String personDni, String proyecto, Sucursal sucursal,String numLote, String manzana, String estadoContrato, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectNameAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(pagoTotal, estado, personSurnames, personDni, proyecto, sucursal,numLote,manzana, estadoContrato, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(
			String pagoTotal, boolean estado, String personSurnames, String personDni, Sucursal sucursal, String numLote, String manzana,String estadoContrato, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(pagoTotal, estado, personSurnames, personDni, sucursal,numLote,manzana, estadoContrato, pageable);
	}

	@Override
	public List<Cuota> findByContratoAndOriginal(Contrato contrato, boolean original) {
		return cuotaRepository.findByContratoAndOriginal(contrato, original);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVenta(String pagoTotal, boolean estado,
			Person contratoPersonVenta, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoPersonVenta(pagoTotal, estado, contratoPersonVenta, pageable);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoOrderById(String pagoTotal, boolean estado,
			Contrato contrato) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoOrderById(pagoTotal, estado, contrato);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndFechaPagoBetween(String pagoTotal, boolean estado, Date fechaIni,
			Date fechaFin, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndFechaPagoBetween(pagoTotal, estado, fechaIni, fechaFin, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndFechaPagoLessThan(String pagoTotal, boolean estado, Date fechaIni,
			Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndFechaPagoLessThan(pagoTotal, estado, fechaIni, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndPrepago(String pagoTotal, boolean estado, boolean prepago, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndPrepago(pagoTotal, estado, prepago, pageable);
	}

	@Override
	public List<Cuota> findByContrato(Contrato contrato) {
		return cuotaRepository.findByContrato(contrato);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, cuotaFuerte,pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni,filtroCuota, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte,Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni,filtroCuota, cuotaFuerte,pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni,filtroCuota, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni,filtroCuota, cuotaFuerte,pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni,filtroCuota, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte,Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni,filtroCuota, cuotaFuerte,pageable);
	}

	@Override
	public Page<Cuota> findByYear(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByYear(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByYear(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYear(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable) {
		return cuotaRepository.findByYearGreaterThan(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByYearGreaterThan(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto,	Pageable pageable) {
		return cuotaRepository.findByYearEquals(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByYearEquals(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable) {
		return cuotaRepository.findByYearLessThan(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearLessThan(pagoTotal, estado, estadoContrato, year,manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByMonth(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, pageable);
	}

	@Override
	public Page<Cuota> findByMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonth(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable) {
		return cuotaRepository.findByMonthGreaterThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByMonthGreaterThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni,BigDecimal filtroMonto, Pageable pageable) {
		return cuotaRepository.findByMonthEquals(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni,BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonthEquals(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto,	Pageable pageable) {
		return cuotaRepository.findByMonthLessThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonthLessThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByYearMonth(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearMonth(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto,Pageable pageable) {
		return cuotaRepository.findByYearMonthGreaterThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByYearMonthGreaterThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable) {
		return cuotaRepository.findByYearMonthEquals(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByYearMonthEquals(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable) {
		return cuotaRepository.findByYearMonthLessThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByYearMonthLessThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(String pagoTotal, boolean estado,
			List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(String pagoTotal, boolean estado,
			List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(String pagoTotal, boolean estado,
			List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(String pagoTotal, boolean estado,
			List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, pageable);
	}

	@Override
	public Page<Cuota> findByYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByYearProyecto(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearProyecto(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByYearProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByYearProyectoEquals(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearProyectoEquals(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByYearProyectoLessThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearProyectoLessThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta,dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByMonthProyecto(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonthProyecto(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByMonthProyectoEquals(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonthProyectoEquals(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByMonthProyectoLessThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByMonthProyectoLessThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyecto(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyecto(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal,Pageable pageable) {
		return cuotaRepository.findByYearMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyectoEquals(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyectoEquals(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyectoLessThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, pageable);
	}
	
	@Override
	public Page<Cuota> findByYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByYearMonthProyectoLessThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte, pageable);
	}

	@Override
	public BigDecimal sumaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotal(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni); 
	}
	
	@Override
	public BigDecimal sumaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotal(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, cuotaFuerte); 
	}
	
	@Override
	public BigDecimal sumaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalGreaterThan(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, filtroMonto); 
	}
	
	@Override
	public BigDecimal sumaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalGreaterThan(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte); 
	}
	
	@Override
	public BigDecimal sumaTotalEquals(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalEquals(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, filtroMonto); 
	}
	
	@Override
	public BigDecimal sumaTotalEquals(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalEquals(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte); 
	}
	
	@Override
	public BigDecimal sumaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalLessThan(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, filtroMonto); 
	}
	
	@Override
	public BigDecimal sumaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalLessThan(pagoTotal, estado, estadoContrato, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte); 
	}

	@Override
	public BigDecimal sumaTotalYear(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalYear(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalYear(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYear(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalYearGreaterThan(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearGreaterThan(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalYearEquals(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearEquals(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalYearLessThan(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearLessThan(pagoTotal, estado, estadoContrato, year, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}

	@Override
	public BigDecimal sumaTotalMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalMonth(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonth(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalMonthGreaterThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthGreaterThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalMonthEquals(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthEquals(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalMonthLessThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month, String manzana,
			String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthLessThan(pagoTotal, estado, estadoContrato, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}

	@Override
	public BigDecimal sumaTotalYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalYearMonth(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonth(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalYearMonthGreaterThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthGreaterThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalYearMonthEquals(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthEquals(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto) {
		return cuotaRepository.sumaTotalYearMonthLessThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year, int month,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthLessThan(pagoTotal, estado, estadoContrato, year, month, manzana, numberLote, personVenta, dni, filtroMonto, cuotaFuerte);
	}

	@Override
	public BigDecimal sumaTotalProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalProyecto(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalProyecto(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal) {
		return cuotaRepository.sumaTotalProyectoGreaterThan(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalProyectoGreaterThan(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal) {
		return cuotaRepository.sumaTotalProyectoEquals(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalProyectoEquals(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal) {
		return cuotaRepository.sumaTotalProyectoLessThan(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto,
			String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalProyectoLessThan(pagoTotal, estado, estadoContrato, idProyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, cuotaFuerte);
	}

	@Override
	public BigDecimal sumaTotalYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalYearProyecto(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearProyecto(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalYearProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalYearProyectoEquals(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearProyectoEquals(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalYearProyectoLessThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearProyectoLessThan(pagoTotal, estado, estadoContrato, year, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}

	@Override
	public BigDecimal sumaTotalMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalMonthProyecto(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthProyecto(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalMonthProyectoEquals(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthProyectoEquals(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalMonthProyectoLessThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int month,
			int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalMonthProyectoLessThan(pagoTotal, estado, estadoContrato, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}

	@Override
	public BigDecimal sumaTotalYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni) {
		return cuotaRepository.sumaTotalYearMonthProyecto(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthProyecto(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalYearMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthProyectoGreaterThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalYearMonthProyectoEquals(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthProyectoEquals(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal) {
		return cuotaRepository.sumaTotalYearMonthProyectoLessThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal);
	}
	
	@Override
	public BigDecimal sumaTotalYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int year,
			int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte) {
		return cuotaRepository.sumaTotalYearMonthProyectoLessThan(pagoTotal, estado, estadoContrato, year, month, idProyecto, manzana, numberLote, personVenta, dni, filtroCuotaTotal, cuotaFuerte);
	}

	@Override
	public int totalCuotasReporteGrafico_porProyecto(boolean estado, String pagoTotal, int year, int month,
			int idProject) {
		return cuotaRepository.totalCuotasReporteGrafico_porProyecto(estado, pagoTotal, year, month, idProject);
	}

	@Override
	public int totalCuotasReporteGrafico_general(boolean estado, String pagoTotal, int year, int month) {
		return cuotaRepository.totalCuotasReporteGrafico_general(estado, pagoTotal, year, month);
	}

	@Override
	public Cuota findTopByContratoAndEstadoOrderByNroCuotaDesc(Contrato contrato, boolean estado) {
		return cuotaRepository.findTopByContratoAndEstadoOrderByNroCuotaDesc(contrato, estado); 
	}

	@Override
	public Cuota findByNroCuotaAndContratoAndEstado(Integer nroCuota, Contrato contrato, boolean estado) {
		return cuotaRepository.findByNroCuotaAndContratoAndEstado(nroCuota, contrato, estado);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto,
			Date primerDiaDate, Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate,
			Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetween(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto,
			Date primerDiaDate, Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, Date primerDiaDate, Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetween(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto,
			Date primerDiaDate, Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, filtroMonto, proyecto, primerDiaDate, ultimoDiaDate); 
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetween(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, filtroMonto, proyecto, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetween(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, filtroMonto, proyecto, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, Project proyecto, Date primerDiaDate,
			Date ultimoDiaDate) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetween(estadoPago, estado, lstEstadoContrato, proyecto, primerDiaDate, ultimoDiaDate);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(
			String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana,
			String numberLote, String personVenta, String dni, boolean cuotaFuerte,
			Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(
			String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(
			String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal,	boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, cuotaFuerte, pageable);
	}

	@Override
	public Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(
			String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(pagoTotal, estado, estadoContrato, proyecto, manzana, numberLote, personVenta, dni, filterCuotaTotal, cuotaFuerte, pageable);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto,
			Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetweenAndCuotaFuerte(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto,
			Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetweenAndCuotaFuerte(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto,
			Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto,
			Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		// TODO Auto-generated method stub
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, filtroMonto, proyecto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto,
			Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		// TODO Auto-generated method stub
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, filtroMonto, proyecto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto,
			Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte) {
		// TODO Auto-generated method stub
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, filtroMonto, proyecto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(
			String estadoPago, boolean estado, List<String> lstEstadoContrato, Project proyecto, Date primerDiaDate,
			Date ultimoDiaDate, boolean cuotaFuerte) {
		// TODO Auto-generated method stub
		return cuotaRepository.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoPago, estado, lstEstadoContrato, proyecto, primerDiaDate, ultimoDiaDate, cuotaFuerte);
	}

	@Override
	public List<Cuota> findByContratoAndEstadoAndCuotaFuerteOrderById(Contrato contrato, boolean estado,
			boolean cuotaFuerte) {
		// TODO Auto-generated method stub
		return cuotaRepository.findByContratoAndEstadoAndCuotaFuerteOrderById(contrato, estado, cuotaFuerte);
	}

	


	

	


	


}
