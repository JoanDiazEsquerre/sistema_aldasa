package com.model.aldasa.service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.CuentaBancaria;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Sucursal;

public interface CuotaService {

	Optional< Cuota> findById(Integer id);
	Cuota save( Cuota entity);
	void delete( Cuota entity);
	
	List<Cuota> findByPagoTotalAndEstado(String pagoTotal, boolean estado);
	List<Cuota> findByContratoAndEstadoOrderById(Contrato contrato, boolean estado);
	List<Cuota> findByContratoAndEstadoAndCuotaFuerteOrderById(Contrato contrato, boolean estado, boolean cuotaFuerte);

	List<Cuota> findByContratoAndOriginal(Contrato contrato, boolean original);
	List<Cuota> findByPagoTotalAndEstadoAndContratoOrderById(String pagoTotal, boolean estado, Contrato contrato);
	List<Cuota> findByContrato(Contrato contrato);
	Cuota findTopByContratoAndEstadoOrderByNroCuotaDesc(Contrato contrato, boolean estado);
	Cuota findByNroCuotaAndContratoAndEstado(Integer nroCuota, Contrato contrato, boolean estado);

	Page<Cuota> findByPagoTotalAndEstado(String pagoTotal, boolean estado, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVenta(String pagoTotal, boolean estado,Person contratoPersonVenta, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectNameAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(String pagoTotal, boolean estado, String personSurnames, String personDni, String proyecto, Sucursal sucursal, String numLote, String manzana, String estadoContrato, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(String pagoTotal, boolean estado, String personSurnames, String personDni, Sucursal sucursal,String numLote, String manzana, String estadoContrato, Pageable pageable);

	Page<Cuota> findByPagoTotalAndEstadoAndFechaPagoBetween(String pagoTotal, boolean estado, Date fechaIni, Date fechaFin, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndFechaPagoLessThan(String pagoTotal, boolean estado, Date fechaIni, Pageable pageable);

	Page<Cuota> findByPagoTotalAndEstadoAndPrepago(String pagoTotal, boolean estado, boolean prepago, Pageable pageable);


	//PARA REPORTE DE DEUDAS
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte,Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte,Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte, Pageable pageable);	

	
	Page<Cuota> findByYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	Page<Cuota> findByYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	Page<Cuota> findByYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	Page<Cuota> findByYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	Page<Cuota> findByYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	Page<Cuota> findByYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	Page<Cuota> findByYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	Page<Cuota> findByYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
    
	Page<Cuota> findByMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	Page<Cuota> findByMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	Page<Cuota> findByMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	Page<Cuota> findByMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,Pageable pageable);
	Page<Cuota> findByMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni,BigDecimal filtroMonto, Pageable pageable);
	Page<Cuota> findByMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni,BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	Page<Cuota> findByMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	Page<Cuota> findByMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,Pageable pageable);

    
    Page<Cuota> findByYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
    Page<Cuota> findByYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte,Pageable pageable);
    Page<Cuota> findByYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
    Page<Cuota> findByYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte,Pageable pageable);
    Page<Cuota> findByYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
    Page<Cuota> findByYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
    Page<Cuota> findByYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
    
    
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable);	

    
    Page<Cuota> findByYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, Pageable pageable);
    Page<Cuota> findByYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    
    Page<Cuota> findByMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, Pageable pageable);
    Page<Cuota> findByMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    
    Page<Cuota> findByYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
    Page<Cuota> findByYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
    Page<Cuota> findByYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
    Page<Cuota> findByYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);

    
    BigDecimal sumaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni);
    BigDecimal sumaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalEquals(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalEquals(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    
    BigDecimal sumaTotalYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni);
    BigDecimal sumaTotalYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);

    BigDecimal sumaTotalMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni);
    BigDecimal sumaTotalMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    
    BigDecimal sumaTotalYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni);
    BigDecimal sumaTotalYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
    BigDecimal sumaTotalYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    BigDecimal sumaTotalYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
    
    BigDecimal sumaTotalProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni);
    BigDecimal sumaTotalProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal);
    BigDecimal sumaTotalProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal);
    BigDecimal sumaTotalProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal);
    BigDecimal sumaTotalProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte);

    
    BigDecimal sumaTotalYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni);
    BigDecimal sumaTotalYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    
    BigDecimal sumaTotalMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni);
    BigDecimal sumaTotalMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    
    BigDecimal sumaTotalYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni);
    BigDecimal sumaTotalYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal);
    BigDecimal sumaTotalYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
    BigDecimal sumaTotalYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
    BigDecimal sumaTotalYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);

    
    
    int totalCuotasReporteGrafico_porProyecto(boolean estado, String pagoTotal, int year, int month, int idProject);
    int totalCuotasReporteGrafico_general(boolean estado, String pagoTotal, int year, int month);
    
    
    
    // ESTO ES PARA LA DESCARGAR EL REPORTE DE DEUDAS
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetween(String estadoPago, boolean estado, List<String> lstEstadoContrato, Project proyecto, Date primerDiaDate, Date ultimoDiaDate);
    
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, BigDecimal filtroMonto, Project proyecto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    List<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(String estadoPago, boolean estado, List<String> lstEstadoContrato, Project proyecto, Date primerDiaDate, Date ultimoDiaDate, boolean cuotaFuerte);
    
    
}
