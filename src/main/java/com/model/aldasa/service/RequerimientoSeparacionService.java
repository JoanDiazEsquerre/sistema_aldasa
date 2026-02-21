package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Prospection;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Usuario;

public interface RequerimientoSeparacionService {
	
	Optional<RequerimientoSeparacion> findById(Integer id);
	RequerimientoSeparacion save(RequerimientoSeparacion entity);
	void delete(RequerimientoSeparacion entity);
	boolean saveCombinacionRequerimiento(RequerimientoSeparacion rs, List<RequerimientoSeparacion> lstReqSep);
	
	RequerimientoSeparacion findAllByLoteAndEstado(Lote lote, String estado);
	RequerimientoSeparacion findByContrato(Contrato contrato);
	
	List<RequerimientoSeparacion> findByProspection(Prospection prostection);
	
	List<RequerimientoSeparacion> findByEstado(String estado);
	List<RequerimientoSeparacion> findByLote(Lote lote);
	List<RequerimientoSeparacion> findByPersonId(Integer idPerson);
	List<RequerimientoSeparacion> findByPersonAsesorAndFechaBetweenAndEstadoIn(Person personAsesor, Date fechaIni, Date fechaFin, List<String> lstEstado);
	
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(String estado, Sucursal sucursal, String manzana, String numLote, String person, String asesor, String supervisor,Pageable pageable);
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(String estado, Sucursal sucursal, String manzana, String numLote, String person, String asesor, String supervisor, Person personAsesor, Pageable pageable);
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(String estado, Sucursal sucursal, String manzana, String numLote, String person, String asesor, String supervisor, Person personSupervisor, Pageable pageable);

	
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(String estado, Sucursal sucursal,Project proyecto, String manzana, String numLote, String person, String asesor, String supervisor,Pageable pageable);
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(String estado, Sucursal sucursal,Project proyecto, String manzana, String numLote, String person, String asesor, String supervisor, Person personAsesor,Pageable pageable);
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(String estado, Sucursal sucursal,Project proyecto, String manzana, String numLote, String person, String asesor, String supervisor, Person personSupervisor,Pageable pageable);

	
	Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndGeneraDocumento(String estado, Sucursal sucursal, boolean generaDocuento,Pageable pageable);


	Page<RequerimientoSeparacion> findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(String estado, Sucursal sucursal, String person, String asesor, String supervisor,Pageable pageable);
	Page<RequerimientoSeparacion> findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(String estado, Sucursal sucursal, String person, String asesor, String supervisor, Person personAsesor,Pageable pageable);
	Page<RequerimientoSeparacion> findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(String estado, Sucursal sucursal, String person, String asesor, String supervisor, Person personSupervisor,Pageable pageable);

	
}
