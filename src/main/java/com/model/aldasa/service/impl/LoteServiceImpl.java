package com.model.aldasa.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.Manzana;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.repository.LoteRepository; 
import com.model.aldasa.service.LoteService;

@Service("loteService")
public class LoteServiceImpl implements LoteService {

	@Autowired
	private LoteRepository loteRepository;
	
	@Override
	public Lote save(Lote entity) {
		return loteRepository.save(entity);
	}
	
	@Override
	public void delete(Lote entity) {
		loteRepository.delete(entity);
	}
	
	@Override
	public List<Lote> findByStatus(String status) {
		return loteRepository.findByStatus(status);
	}
	
	@Override
	public Lote findByNumberLoteAndManzanaAndProject (String name, Manzana manzana, Project project) {
		return loteRepository.findByNumberLoteAndManzanaAndProject(name, manzana, project);
	}
	
	@Override
	public Lote findByNumberLoteAndManzanaAndProjectException(String name, int manzana, int project, int idLote) {
		return loteRepository.findByNumberLoteAndManzanaAndProjectException(name, manzana, project, idLote);
	}


	@Override
	public Lote findById(int id) {
		return loteRepository.findById(id);
	}

	@Override
	public List<Lote> findByProjectAndManzanaAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(Project project, Manzana manzana, String status) {
		return loteRepository.findByProjectAndManzanaAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(project, manzana,status);
	}

	@Override
	public Page<Lote> findAllByStatusLikeAndPersonSupervisorDniLikeAndPersonAssessorDniLikeAndFechaVendidoBetween(
			String status, String idPersonSupervisor, String idPersonAsesor, Date fechaIni, Date fechaFin,
			Pageable pageable) {
		return loteRepository.findAllByStatusLikeAndPersonSupervisorDniLikeAndPersonAssessorDniLikeAndFechaVendidoBetween(status, idPersonSupervisor, idPersonAsesor, fechaIni, fechaFin, pageable); 
	}

	@Override
	public List<Lote> findByStatusAndPersonSupervisorAndPersonAssessorDniLikeAndFechaVendidoBetween(String Status, Person personSupervisor,String dniAsesor,
			Date fechaIni, Date fechaFin) {
		return loteRepository.findByStatusAndPersonSupervisorAndPersonAssessorDniLikeAndFechaVendidoBetween(Status, personSupervisor, dniAsesor,fechaIni, fechaFin);
	} 
	
	@Override
	public List<Lote> findByStatusAndPersonAssessorDniAndFechaVendidoBetween(String Status, String dniAsesor, Date fechaIni, Date fechaFin) {
		return loteRepository.findByStatusAndPersonAssessorDniAndFechaVendidoBetween(Status, dniAsesor, fechaIni, fechaFin);
	}

	@Override
	public List<Lote> findByStatusAndPersonAssessorDniAndTipoPagoAndFechaVendidoBetween(String Status, String dniAsesor,
			String tipoPago, Date fechaIni, Date fechaFin) {
		// TODO Auto-generated method stub
		return loteRepository.findByStatusAndPersonAssessorDniAndTipoPagoAndFechaVendidoBetween(Status, dniAsesor, tipoPago, fechaIni, fechaFin);
	}

	@Override
	public Page<Lote> findByNumberLoteLikeAndStatusLikeAndProjectSucursal(String numberLote, String status, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return loteRepository.findByNumberLoteLikeAndStatusLikeAndProjectSucursal(numberLote, status, sucursal, pageable);
	}

	@Override
	public List<Lote> findByStatusAndProjectSucursal(String status, Sucursal sucursal) {
		// TODO Auto-generated method stub
		return loteRepository.findByStatusAndProjectSucursal(status, sucursal);
	}

	@Override
	public List<Lote> findByProjectAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(Project project, String Status) {
		// TODO Auto-generated method stub
		return loteRepository.findByProjectAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(project, Status);
	}

	@Override
	public Page<Lote> findByStatusAndProjectSucursalAndNumberLoteLikeAndManzanaNameLikeAndProjectNameLike(
			String status, Sucursal sucursal, String numberLote, String nameManzana,
			String proyecto, Pageable pageable) {
		// TODO Auto-generated method stub
		return loteRepository.findByStatusAndProjectSucursalAndNumberLoteLikeAndManzanaNameLikeAndProjectNameLike(status, sucursal, numberLote, nameManzana, proyecto, pageable);
	}

	@Override
	public Page<Lote> findByStatusAndProjectSucursalAndNumberLoteLikeAndManzanaNameLikeAndProjectNameLikeAndProject(
			String status, Sucursal sucursal, String numberLote, String nameManzana,
			String proyecto, Project project, Pageable pageable) {
		// TODO Auto-generated method stub
		return loteRepository.findByStatusAndProjectSucursalAndNumberLoteLikeAndManzanaNameLikeAndProjectNameLikeAndProject(status, sucursal, numberLote, nameManzana, proyecto, project, pageable);
	}

	@Override
	public Page<Lote> findByNumberLoteLikeAndStatusLikeAndProjectSucursalAndManzana(String numberLote, String status,
			Sucursal sucursal, Manzana manzana, Pageable pageable) {
		// TODO Auto-generated method stub
		return loteRepository.findByNumberLoteLikeAndStatusLikeAndProjectSucursalAndManzana(numberLote, status, sucursal, manzana, pageable); 
	}

	@Override
	public Page<Lote> findByNumberLoteLikeAndStatusLikeAndProjectSucursalAndProject(String numberLote, String status,
			Sucursal sucursal, Project project, Pageable pageable) {
		// TODO Auto-generated method stub
		return loteRepository.findByNumberLoteLikeAndStatusLikeAndProjectSucursalAndProject(numberLote, status, sucursal, project, pageable);
	}

	@Override
	public Page<Lote> findByNumberLoteLikeAndStatusLikeAndProjectSucursalAndManzanaAndProject(String numberLote,
			String status, Sucursal sucursal, Manzana manzana, Project project, Pageable pageable) {
		// TODO Auto-generated method stub
		return loteRepository.findByNumberLoteLikeAndStatusLikeAndProjectSucursalAndManzanaAndProject(numberLote, status, sucursal, manzana, project, pageable);
	}

	@Override
	public int totalDisponiblesByManzanaAndProyecto(int idManzana, int idProyecto) {
		// TODO Auto-generated method stub
		return loteRepository.totalDisponiblesByManzanaAndProyecto(idManzana, idProyecto); 
	}

	@Override
	public int totalDisponiblesByProyecto(int idProyecto) {
		// TODO Auto-generated method stub
		return loteRepository.totalDisponiblesByProyecto(idProyecto);
	}

	@Override
	public List<Lote> findByProjectOrderByManzanaNameAscNumberLoteAsc(Project project) {
		// TODO Auto-generated method stub
		return loteRepository.findByProjectOrderByManzanaNameAscNumberLoteAsc(project);
	}



	


	
}
