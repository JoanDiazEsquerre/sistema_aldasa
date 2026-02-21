package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.Comisiones;
import com.model.aldasa.entity.MetaSupervisor;
import com.model.aldasa.entity.Person;



public interface ComisionesRepository  extends JpaRepository<Comisiones, Integer>{
	
	List<Comisiones> findByEstadoAndMetaSupervisor(boolean estado, MetaSupervisor metaSupervisor);
	Comisiones findByEstadoAndMetaSupervisorAndPersonaAsesor(boolean estado, MetaSupervisor metaSupervisor, Person personAsesor);

}
