package com.model.aldasa.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Sucursal;

public interface CuotaRepository  extends JpaRepository<Cuota, Integer> {
	
	List<Cuota> findByPagoTotalAndEstado(String pagoTotal, boolean estado);
	List<Cuota> findByContratoAndEstadoAndCuotaFuerteOrderById(Contrato contrato, boolean estado, boolean cuotaFuerte);
	List<Cuota> findByContratoAndEstadoOrderById(Contrato contrato, boolean estado);
	List<Cuota> findByContratoAndOriginal(Contrato contrato, boolean original);
	List<Cuota> findByPagoTotalAndEstadoAndContratoOrderById(String pagoTotal, boolean estado, Contrato contrato);
	List<Cuota> findByContrato(Contrato contrato);
	Cuota findTopByContratoAndEstadoOrderByNroCuotaDesc(Contrato contrato, boolean estado);
	Cuota findByNroCuotaAndContratoAndEstado(Integer nroCuota, Contrato contrato, boolean estado);
	
	Page<Cuota> findByPagoTotalAndEstado(String pagoTotal, boolean estado, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVenta(String pagoTotal, boolean estado,Person contratoPersonVenta, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectNameAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(String pagoTotal, boolean estado, String personSurnames, String personDni, String proyecto, Sucursal sucursal, String numLote, String manzana, String estadoContrato,Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndContratoLoteProjectSucursalAndContratoLoteNumberLoteLikeAndContratoLoteManzanaNameLikeAndContratoEstado(String pagoTotal, boolean estado, String personSurnames, String personDni, Sucursal sucursal,String numLote, String manzana, String estadoContrato, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndFechaPagoBetween(String pagoTotal, boolean estado, Date fechaIni, Date fechaFin, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndFechaPagoLessThan(String pagoTotal, boolean estado, Date fechaIni, Pageable pageable);
	Page<Cuota> findByPagoTotalAndEstadoAndPrepago(String pagoTotal, boolean estado, boolean prepago, Pageable pageable);


	//PARA REPORTE DE DEUDAS
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte,Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuota, boolean cuotaFuerte,Pageable pageable);	

	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni")
    Page<Cuota> findByYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroMonto")
    Page<Cuota> findByYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable); 
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable); 
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroMonto")
    Page<Cuota> findByYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable); 
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable); 
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroMonto")
    Page<Cuota> findByYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable); 
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable); 
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni")
    Page<Cuota> findByMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte,Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroMonto")
    Page<Cuota> findByMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroMonto")
    Page<Cuota> findByMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto , boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroMonto")
    Page<Cuota> findByMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni")
    Page<Cuota> findByYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroMonto")
    Page<Cuota> findByYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroMonto")
    Page<Cuota> findByYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroMonto")
    Page<Cuota> findByYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte, Pageable pageable);
	
	
	
	//PARA REPORTE DE DEUDAS CON FILTRO DE PROYECTO
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal , Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, Pageable pageable);	
	Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable);	
    Page<Cuota> findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(String pagoTotal, boolean estado, List<String> estadoContrato, Project proyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni")
    Page<Cuota> findByYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal")
    Page<Cuota> findByYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);

	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);

	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal")
    Page<Cuota> findByYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal")
    Page<Cuota> findByYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni")
    Page<Cuota> findByMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal")
    Page<Cuota> findByMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal")
    Page<Cuota> findByMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal")
    Page<Cuota> findByMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni")
    Page<Cuota> findByYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal")
    Page<Cuota> findByYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal")
    Page<Cuota> findByYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);
	
	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal")
    Page<Cuota> findByYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, Pageable pageable);

	@Query("SELECT c FROM Cuota c WHERE c.pagoTotal = :pagoTotal AND c.estado = :estado AND c.contrato.estado in :estadoContrato  AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND c.contrato.lote.project.id = :idProyecto AND c.contrato.lote.manzana.name like :manzana AND c.contrato.lote.numberLote like :numberLote AND c.contrato.personVenta.surnames like :personVenta AND c.contrato.personVenta.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
    Page<Cuota> findByYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte, Pageable pageable);

	

	
	
//	--------------------------------CALCULAR TOTALES EN REPORTE DE DEUDAS
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotal(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto")
	BigDecimal sumaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto")
	BigDecimal sumaTotalEquals(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalEquals(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto")
	BigDecimal sumaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	
	
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYear(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto")
	BigDecimal sumaTotalYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto")
	BigDecimal sumaTotalYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto")
	BigDecimal sumaTotalYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto")
	BigDecimal sumaTotalMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto")
	BigDecimal sumaTotalMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto")
	BigDecimal sumaTotalMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);

	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonth(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto")
	BigDecimal sumaTotalYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto")
	BigDecimal sumaTotalYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto")
	BigDecimal sumaTotalYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.pagoTotal = :pagoTotal AND c.estado = :estado AND cc.estado in :estadoContrato AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroMonto AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroMonto, boolean cuotaFuerte);
	
	
	
	//	--------------------------CALCULAR TOTALES EN REPORTE DE DEUDAS CON FILTRO PROYECTO
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalProyecto(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filterCuotaTotal")
	BigDecimal sumaTotalProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filterCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni  AND c.cuotaTotal = :filterCuotaTotal")
	BigDecimal sumaTotalProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni  AND c.cuotaTotal = :filterCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni  AND c.cuotaTotal < :filterCuotaTotal")
	BigDecimal sumaTotalProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni  AND c.cuotaTotal < :filterCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filterCuotaTotal, boolean cuotaFuerte);
	
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal")
	BigDecimal sumaTotalYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal")
	BigDecimal sumaTotalYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal")
	BigDecimal sumaTotalYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, boolean cuotaFuerte);
	
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal")
	BigDecimal sumaTotalMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal")
	BigDecimal sumaTotalMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal")
	BigDecimal sumaTotalMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int month, int idProyecto, String manzana, String numberLote, String personVenta,String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
	
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni")
	BigDecimal sumaTotalYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthProyecto(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, boolean cuotaFuerte);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal")
	BigDecimal sumaTotalYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal > :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthProyectoGreaterThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal")
	BigDecimal sumaTotalYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal = :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthProyectoEquals(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);
	
	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal")
	BigDecimal sumaTotalYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal);

	@Query(nativeQuery = true,value = "SELECT SUM(IF(c.pagoTotal = 'N', c.cuotaTotal-c.adelanto, c.cuotaTotal)) as suma from cuota c LEFT JOIN contrato cc on cc.id=c.idContrato LEFT JOIN lote l on l.id=cc.idLote LEFT JOIN manzana m on m.id = l.idManzana LEFT JOIN person p on p.id = cc.idPersonVenta  "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal AND YEAR(c.fechaPago) = :year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProyecto AND cc.estado in :estadoContrato AND m.name like :manzana AND l.numberLote like :numberLote AND p.surnames like :personVenta AND p.dni like :dni AND c.cuotaTotal < :filtroCuotaTotal AND c.cuotaFuerte = :cuotaFuerte")
	BigDecimal sumaTotalYearMonthProyectoLessThan(String pagoTotal, boolean estado, List<String> estadoContrato ,int year , int month, int idProyecto, String manzana, String numberLote, String personVenta, String dni, BigDecimal filtroCuotaTotal, boolean cuotaFuerte);


	// consulta para reporte de grafico DEUDAS
	@Query(nativeQuery = true,value = "SELECT COUNT(*) from cuota c " + 
			"LEFT JOIN contrato ct on ct.id = c.idContrato " + 
			"LEFT JOIN lote l on l.id = ct.idLote " + 
			"where c.estado = :estado and c.pagoTotal = :pagoTotal and YEAR(c.fechaPago)=:year AND MONTH(c.fechaPago) = :month AND l.idProject = :idProject and ct.estado in('Activo','Terminado')")
	int totalCuotasReporteGrafico_porProyecto(boolean estado, String pagoTotal, int year, int month, int idProject);
	
	@Query(nativeQuery = true,value = "SELECT COUNT(*) from cuota c "
			+ "LEFT JOIN contrato ct on ct.id = c.idContrato "
			+ "where c.estado = :estado and c.pagoTotal = :pagoTotal and YEAR(c.fechaPago)=:year and MONTH(c.fechaPago) = :month and ct.estado in('Activo','Terminado')")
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
