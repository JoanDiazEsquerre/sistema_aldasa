package com.model.aldasa.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.DetalleRequerimientoSeparacion;
import com.model.aldasa.entity.ImagenRequerimientoSeparacion;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Prospection;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.repository.DetalleRequerimientoSeparacionRepository;
import com.model.aldasa.repository.ImagenRequerimientoSeparacionRepository;
import com.model.aldasa.repository.LoteRepository;
import com.model.aldasa.repository.RequerimientoSeparacionRepository;
import com.model.aldasa.service.RequerimientoSeparacionService;
import com.model.aldasa.util.EstadoLote;
import com.model.aldasa.util.EstadoRequerimientoSeparacionType;

@Service("requerimientoSeparacionService")
public class RequerimientoSeparacionServiceImpl implements RequerimientoSeparacionService {
	
	@Autowired
	private RequerimientoSeparacionRepository requerimientoSeparacionRepository;
	
	@Autowired
	private LoteRepository loteRepository;
	
	@Autowired
	private DetalleRequerimientoSeparacionRepository detalleRequerimientoSeparacionRepository;
	
	@Autowired
	private ImagenRequerimientoSeparacionRepository imagenRequerimientoSeparacionRepository;

	@Override
	public Optional<RequerimientoSeparacion> findById(Integer id) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findById(id);
	}

	@Override
	public RequerimientoSeparacion save(RequerimientoSeparacion entity) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.save(entity);
	}

	@Override
	public void delete(RequerimientoSeparacion entity) {
		// TODO Auto-generated method stub
		requerimientoSeparacionRepository.delete(entity);
	}

	@Override
	public List<RequerimientoSeparacion> findByProspection(Prospection prostection) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findByProspection(prostection);
	}

	

	@Override
	public RequerimientoSeparacion findAllByLoteAndEstado(Lote lote, String estado) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByLoteAndEstado(lote, estado);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndGeneraDocumento(String estado,
			Sucursal sucursal, boolean generaDocuento, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndGeneraDocumento(estado, sucursal, generaDocuento, pageable); 
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(
			String estado, Sucursal sucursal, String manzana, String numLote, String person, String asesor,
			String supervisor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(estado, sucursal, manzana, numLote, person, asesor, supervisor, pageable);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(
			String estado, Sucursal sucursal, Project proyecto, String manzana, String numLote, String person,
			String asesor, String supervisor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(estado, sucursal, proyecto, manzana, numLote, person, asesor, supervisor, pageable);
	}

	@Override
	public List<RequerimientoSeparacion> findByEstado(String estado) {
		// TODO Auto-generated method stub 
		return requerimientoSeparacionRepository.findByEstado(estado);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(
			String estado, Sucursal sucursal, String person, String asesor, String supervisor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(estado, sucursal, person, asesor, supervisor, pageable); 
	}

	@Override
	public List<RequerimientoSeparacion> findByLote(Lote lote) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findByLote(lote);
	}

	@Override
	public List<RequerimientoSeparacion> findByPersonId(Integer idPerson) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findByPersonId(idPerson); 
	}

	@Override
	public RequerimientoSeparacion findByContrato(Contrato contrato) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findByContrato(contrato); 
	}

	@Override
	@Transactional
	public boolean saveCombinacionRequerimiento(RequerimientoSeparacion reqSepCombinarSelected, List<RequerimientoSeparacion> lstReqSepCombinar) {
		// TODO Auto-generated method stub
		BigDecimal montoSeparacionNuevo = reqSepCombinarSelected.getMonto();
		
		for(RequerimientoSeparacion rs : lstReqSepCombinar) {
			montoSeparacionNuevo = montoSeparacionNuevo.add(rs.getMonto());
			
			if(rs.getLote()!= null) {
				rs.getLote().setStatus(EstadoLote.DISPONIBLE.getName());
				loteRepository.save(rs.getLote());
			}
			
			List<DetalleRequerimientoSeparacion> lstDetRequerimientoSeparacion = detalleRequerimientoSeparacionRepository.findByEstadoAndRequerimientoSeparacion(true, rs);
			for(DetalleRequerimientoSeparacion d : lstDetRequerimientoSeparacion) {
				d.setRequerimientoSeparacion(reqSepCombinarSelected);
				detalleRequerimientoSeparacionRepository.save(d);
			}
			
			List<ImagenRequerimientoSeparacion> lstDetImagen = imagenRequerimientoSeparacionRepository.findByRequerimientoSeparacionAndEstado(rs, true);
			for(ImagenRequerimientoSeparacion d : lstDetImagen) {
				d.setRequerimientoSeparacion(reqSepCombinarSelected);
				imagenRequerimientoSeparacionRepository.save(d);
			}
			
			rs.setEstado(EstadoRequerimientoSeparacionType.ANULADO.getDescripcion());
			requerimientoSeparacionRepository.save(rs);
		}
		
		reqSepCombinarSelected.setMonto(montoSeparacionNuevo);
		requerimientoSeparacionRepository.save(reqSepCombinarSelected);
		return true;
	}

	@Override
	public List<RequerimientoSeparacion> findByPersonAsesorAndFechaBetweenAndEstadoIn(Person personAsesor, Date fechaIni,
			Date fechaFin, List<String> lstEstado) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findByPersonAsesorAndFechaBetweenAndEstadoIn(personAsesor, fechaIni, fechaFin, lstEstado);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(
			String estado, Sucursal sucursal, String person, String asesor, String supervisor, Person personAsesor,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(estado, sucursal, person, asesor, supervisor, personAsesor, pageable);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(
			String estado, Sucursal sucursal, String person, String asesor, String supervisor, Person personSupervisor,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndSucursalAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(estado, sucursal, person, asesor, supervisor, personSupervisor, pageable);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(
			String estado, Sucursal sucursal, String manzana, String numLote, String person, String asesor,
			String supervisor, Person personAsesor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(estado, sucursal, manzana, numLote, person, asesor, supervisor, personAsesor, pageable);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(
			String estado, Sucursal sucursal, String manzana, String numLote, String person, String asesor,
			String supervisor, Person personSupervisor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(estado, sucursal, manzana, numLote, person, asesor, supervisor, personSupervisor, pageable);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(
			String estado, Sucursal sucursal, Project proyecto, String manzana, String numLote, String person,
			String asesor, String supervisor, Person personAsesor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonAsesor(estado, sucursal, proyecto, manzana, numLote, person, asesor, supervisor, personAsesor, pageable);
	}

	@Override
	public Page<RequerimientoSeparacion> findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(
			String estado, Sucursal sucursal, Project proyecto, String manzana, String numLote, String person,
			String asesor, String supervisor, Person personSupervisor, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoSeparacionRepository.findAllByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLikeAndPersonSupervisor(estado, sucursal, proyecto, manzana, numLote, person, asesor, supervisor, personSupervisor, pageable);
	}
	
	



}
