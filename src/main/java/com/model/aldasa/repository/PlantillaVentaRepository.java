package com.model.aldasa.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.model.aldasa.entity.DocumentoVenta;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.Sucursal;

public interface PlantillaVentaRepository extends JpaRepository<PlantillaVenta, Integer>{

	PlantillaVenta findByDocumentoVenta(DocumentoVenta documentoVenta);
	
	List<PlantillaVenta> findByEstadoAndLote(String estado, Lote lote);
	List<PlantillaVenta> findByEstadoInAndPersonAsesorAndFechaVentaBetween(List<String> estado, Person personAsesor, Date fechaIni, Date fechaFin);
	
	Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursal(String estado, String person, String project, String manzana, String lote, Sucursal sucursal, Pageable pageable);
	Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonSupervisor(String estado, String person, String project, String manzana, String lote, Sucursal sucursal, Person supervisor, Pageable pageable);
	Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonAsesor(String estado, String person, String project, String manzana, String lote, Sucursal sucursal, Person asesor, Pageable pageable);

	
	@Query(nativeQuery = true,value = "SELECT COUNT(*) from plantillaventa pv LEFT JOIN person pa on pa.id = pv.idPersonAsesor " + 
			"where pv.estado = 'Terminado' and pa.id = :idPersona and MONTH(pv.fechaVenta) = :mes and YEAR(pv.fechaVenta) = :anio")
	int findBySumaVentaPorMesAnio(int idPersona, int mes, int anio);
	
	@Query(nativeQuery = true,value = "SELECT COUNT(*) from plantillaventa pv where pv.estado = 'Terminado' and pv.idPersonAsesor = :idPersona")
	int findByTotalLotesVendidosPorAsesor(int idPersona);
	
	
	@Query(nativeQuery = true,value = "SELECT COUNT(*) AS total_filas " + 
			"FROM (SELECT COUNT(*) AS cantidad FROM plantillaventa pv "
			+ "LEFT JOIN person p ON p.id = pv.idPersonAsesor "
			+ "WHERE pv.estado = 'Terminado' AND p.id = :idPersona GROUP BY YEAR(pv.fechaVenta), MONTH(pv.fechaVenta)" + 
			") sub;")
	int obtenerMesesQueVendioAsesor(int idPersona);
	

}
