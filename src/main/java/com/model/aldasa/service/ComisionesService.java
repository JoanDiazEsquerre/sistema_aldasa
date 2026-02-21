package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.Comisiones;
import com.model.aldasa.entity.MetaSupervisor;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;


public interface ComisionesService {
	
	Optional<Comisiones> findById(Integer id);
	Comisiones save(Comisiones entity);
	void delete(Comisiones entity);
	
	List<Comisiones> findByEstadoAndMetaSupervisor(boolean estado, MetaSupervisor metaSupervisor);
	Comisiones findByEstadoAndMetaSupervisorAndPersonaAsesor(boolean estado, MetaSupervisor metaSupervisor, Person personAsesor);
	

//	List<DetalleComisiones> findByEstadoAndComisiones(boolean estado, Comisiones comisiones);
//	List<DetalleComisiones> findByEstadoAndComisionesAndPlantillaVentaTipoPago(boolean estado, Comisiones comisiones, String tipoPago); 
//	List<DetalleComisiones> findByEstadoAndPlantillaVenta(boolean estado, PlantillaVenta plantillaVenta);

}
