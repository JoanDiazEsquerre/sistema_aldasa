package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.ConfiguracionComision;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.MetaSupervisor;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.Sucursal;

public interface PlantillaVentaService {

	Optional<PlantillaVenta> findById(Integer id);
	PlantillaVenta save(PlantillaVenta entity);
	PlantillaVenta saveAprobarPlantilla(PlantillaVenta entity, ConfiguracionComision configuracionComision, MetaSupervisor metaSupervisor);
	PlantillaVenta anularPlantilla(PlantillaVenta entity); 
	void delete(PlantillaVenta entity);
	
	List<PlantillaVenta> findByEstadoAndLote(String estado, Lote lote);
	List<PlantillaVenta> findByEstadoInAndPersonAsesorAndFechaVentaBetween(List<String> estado, Person personAsesor, Date fechaIni, Date fechaFin);
	
	//para administrador
	Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursal(String estado, String person, String project, String manzana, String lote, Sucursal sucursal, Pageable pageable);

	//para supervisor
	Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonSupervisor(String estado, String person, String project, String manzana, String lote, Sucursal sucursal, Person supervisor, Pageable pageable);

	
	//para asesor
	Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonAsesor(String estado, String prospect, String project, String manzana, String lote, Sucursal sucursal, Person asesor, Pageable pageable);

	
	int findBySumaVentaPorMesAnio(int idPersona, int mes, int anio);
	int findByTotalLotesVendidosPorAsesor(int idPersona);
	
	int obtenerMesesQueVendioAsesor(int idPersonaAsesor);
}
