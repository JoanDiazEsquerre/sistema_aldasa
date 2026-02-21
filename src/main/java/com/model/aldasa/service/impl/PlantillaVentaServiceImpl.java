package com.model.aldasa.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.DetalleComisiones;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.Comisiones;
import com.model.aldasa.entity.ConfiguracionComision;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.MetaSupervisor;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.repository.ComisionesRepository;
import com.model.aldasa.repository.DetalleComisionesRepository;
import com.model.aldasa.repository.EmpleadoRepository;
import com.model.aldasa.repository.LoteRepository;
import com.model.aldasa.repository.PlantillaVentaRepository;
import com.model.aldasa.repository.RequerimientoSeparacionRepository;
import com.model.aldasa.service.PlantillaVentaService;
import com.model.aldasa.util.EstadoRequerimientoSeparacionType;

@Service("plantillaVentaService")
public class PlantillaVentaServiceImpl implements PlantillaVentaService{

	@Autowired
	private PlantillaVentaRepository plantillaVentaRepository;
	
	@Autowired
	private LoteRepository loteRepository;
	
	@Autowired
	private EmpleadoRepository empleadoRepository;
	
	@Autowired
	private DetalleComisionesRepository detalleComisionesRepository;
	
	@Autowired
	private ComisionesRepository comisionesRepository;
	
	@Autowired
	private RequerimientoSeparacionRepository requerimientoSeparacionRepository;
	

	@Override
	public Optional<PlantillaVenta> findById(Integer id) {
		return plantillaVentaRepository.findById(id);
	}

	@Override
	public PlantillaVenta save(PlantillaVenta entity) {
		return plantillaVentaRepository.save(entity);
	}

	@Override
	public void delete(PlantillaVenta entity) {
		plantillaVentaRepository.delete(entity);
	}

	@Override
	public Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursal(
			String estado, String person, String project, String manzana, String lote, Sucursal sucursal,
			Pageable pageable) {
		return plantillaVentaRepository.findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursal(estado, person, project, manzana, lote, sucursal, pageable);
	}

	@Override
	public Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonSupervisor(
			String estado, String person, String project, String manzana, String lote, Sucursal sucursal,
			Person supervisor, Pageable pageable) {
		return plantillaVentaRepository.findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonSupervisor(estado, person, project, manzana, lote, sucursal, supervisor, pageable);
	}

	@Override
	public Page<PlantillaVenta> findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonAsesor(
			String estado, String person, String project, String manzana, String lote, Sucursal sucursal,
			Person asesor, Pageable pageable) {
		return plantillaVentaRepository.findByEstadoAndPersonVenta1SurnamesLikeAndLoteProjectNameLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProjectSucursalAndPersonAsesor(estado, person, project, manzana, lote, sucursal, asesor, pageable);
	}

	@Override
	public List<PlantillaVenta> findByEstadoAndLote(String estado, Lote lote) {
		return plantillaVentaRepository.findByEstadoAndLote(estado, lote); 
	}

	@Transactional
	@Override
	public PlantillaVenta saveAprobarPlantilla(PlantillaVenta plantilla, ConfiguracionComision configuracionComision, MetaSupervisor metaSupervisor) {
		if(plantilla.getRequerimientoSeparacion() != null) {
			plantilla.getRequerimientoSeparacion().setEstado(EstadoRequerimientoSeparacionType.TERMINADO.getDescripcion());
			requerimientoSeparacionRepository.save(plantilla.getRequerimientoSeparacion());
		}
		
		
		plantilla.getLote().setStatus("Vendido");
		plantilla.getLote().setPersonVenta(plantilla.getPersonVenta1()); 
		plantilla.getLote().setMontoVenta(plantilla.getMontoVenta());
		plantilla.getLote().setTipoPago(plantilla.getTipoPago());
		plantilla.getLote().setPersonAssessor(plantilla.getPersonAsesor());
		plantilla.getLote().setPersonSupervisor(plantilla.getPersonSupervisor());
//		plantilla.setFechaVenta(plantilla.getFechaVenta());
		
		if(plantilla.getTipoPago().equals("Crédito")) {
			plantilla.getLote().setNumeroCuota(plantilla.getNumeroCuota());
			plantilla.getLote().setMontoInicial(plantilla.getMontoInicial());
			plantilla.getLote().setInteres(plantilla.getInteres());
		}
		loteRepository.save(plantilla.getLote());
		
		
		Comisiones comisionesAsesor = comisionesRepository.findByEstadoAndMetaSupervisorAndPersonaAsesor(true, metaSupervisor, plantilla.getPersonAsesor());
		if(comisionesAsesor == null) {
			comisionesAsesor = new Comisiones();
			comisionesAsesor.setPersonaAsesor(plantilla.getPersonAsesor());
			comisionesAsesor.setMetaSupervisor(metaSupervisor);
			comisionesAsesor.setBono(BigDecimal.ZERO);
			comisionesAsesor.setBonoExtraordinario(BigDecimal.ZERO);
			comisionesAsesor.setEstado(true);
			comisionesRepository.save(comisionesAsesor);
		}
		
		
		// PARA DETALLE COMISIONES
		DetalleComisiones detalleComisionNew = new DetalleComisiones();
		detalleComisionNew.setPlantillaVenta(plantilla);
		detalleComisionNew.setComisiones(comisionesAsesor); 
		detalleComisionNew.setMontoComision(BigDecimal.ZERO);
		detalleComisionNew.setEstado(true);
		detalleComisionNew.setMontoComisionJefeVenta(BigDecimal.ZERO);
		
		BigDecimal porcentajeSup = configuracionComision.getComisionSupervisor().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
		BigDecimal montoComisionSup = plantilla.getMontoVenta().multiply(porcentajeSup);
		detalleComisionNew.setMontoComisionSupervisor(montoComisionSup);
		
		BigDecimal porcentajeSub = configuracionComision.getComisionSubgerente().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
		BigDecimal montoComisionSub = plantilla.getMontoVenta().multiply(porcentajeSub);
		detalleComisionNew.setMontoComisionSubgerente(montoComisionSub);
		
		Empleado empleadoAsesor =  empleadoRepository.findByPersonId(plantilla.getPersonAsesor().getId());
		if(empleadoAsesor.isPlanilla()) {
			if(empleadoAsesor.getCargo().getDescripcion().equals("ASESOR DE VENTA")) {
				if(plantilla.getTipoPago().equals("Contado")) {
					BigDecimal porcentaje = configuracionComision.getComisionContado().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
					BigDecimal montoComision = plantilla.getMontoVenta().multiply(porcentaje);
					detalleComisionNew.setMontoComision(montoComision);
				}else {
					BigDecimal porcentaje = configuracionComision.getComisionCredito().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
					BigDecimal montoComision = plantilla.getMontoVenta().multiply(porcentaje);
					detalleComisionNew.setMontoComision(montoComision);
				}
				detalleComisionesRepository.save(detalleComisionNew);
				
				
				//****************VERIFICA SI LLEGO A LA META CONTADO Y CAMBIA A UN NUEVO PORCENTAJE AL CONTADO
				List<DetalleComisiones> lstComisionesAsesorContado = detalleComisionesRepository.findByEstadoAndComisionesPersonaAsesorAndPlantillaVentaTipoPago(true, plantilla.getPersonAsesor(), "Contado");
				if(lstComisionesAsesorContado.size() >= configuracionComision.getVentasMetaContado()) {
					for(DetalleComisiones dContado : lstComisionesAsesorContado) {
						BigDecimal porcentaje = configuracionComision.getComisionContadoMeta().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
						BigDecimal montoComision = dContado.getPlantillaVenta().getMontoVenta().multiply(porcentaje);
						dContado.setMontoComision(montoComision);
						detalleComisionesRepository.save(dContado);
					}
				}
				
				
				//*****************ACTUALIZA BONO DEL ASESOR TABLA COMISIONES
				List<DetalleComisiones> lstComisionesAsesor = detalleComisionesRepository.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, plantilla.getPersonAsesor(), metaSupervisor);
				if(lstComisionesAsesor.size() >= configuracionComision.getMinimoVentaJunior() && lstComisionesAsesor.size() <= configuracionComision.getMaximoVentaJunior()) {
					comisionesAsesor.setBono(configuracionComision.getBonoJunior());
				}
				
				if(lstComisionesAsesor.size() >= configuracionComision.getMinimoVentaSenior() && lstComisionesAsesor.size() <= configuracionComision.getMaximoVentaSenior()) {
					comisionesAsesor.setBono(configuracionComision.getBonoSenior());
				}
				
				if(lstComisionesAsesor.size() >= configuracionComision.getMinimoVentaMaster() && lstComisionesAsesor.size() <= configuracionComision.getMaximoVentaMaster()) {
					comisionesAsesor.setBono(configuracionComision.getBonoMaster());
				}
				
				if(lstComisionesAsesor.size() >=2 && lstComisionesAsesor.size() <=4) {
					comisionesAsesor.setBonoExtraordinario(new BigDecimal(300));
				}
				if(lstComisionesAsesor.size() >=5 && lstComisionesAsesor.size() <=9) {
					comisionesAsesor.setBonoExtraordinario(new BigDecimal(600));
				}
				if(lstComisionesAsesor.size() >=10) {
					comisionesAsesor.setBonoExtraordinario(new BigDecimal(900));
				}
				
				if(lstComisionesAsesor.size() >=15 && lstComisionesAsesor.size() <=17) {
					comisionesAsesor.setBonoExtraordinario(comisionesAsesor.getBonoExtraordinario().add(new BigDecimal(500)));
				}
				if(lstComisionesAsesor.size() >=18 && lstComisionesAsesor.size() <=19) {
					comisionesAsesor.setBonoExtraordinario(comisionesAsesor.getBonoExtraordinario().add(new BigDecimal(800)));
				}
				if(lstComisionesAsesor.size() >=20) {
					comisionesAsesor.setBonoExtraordinario(comisionesAsesor.getBonoExtraordinario().add(new BigDecimal(1000)));
				}
				
			}else {
				if(plantilla.getTipoPago().equals("Contado")) {
					BigDecimal porcentaje = configuracionComision.getComisionContadoEmp().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
					BigDecimal montoComision = plantilla.getMontoVenta().multiply(porcentaje);
					detalleComisionNew.setMontoComision(montoComision);
				}else {
					BigDecimal porcentaje = configuracionComision.getComisionCreditoEmp().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
					BigDecimal montoComision = plantilla.getMontoVenta().multiply(porcentaje);
					detalleComisionNew.setMontoComision(montoComision);
				}
				detalleComisionesRepository.save(detalleComisionNew);
				
				
				//****************VERIFICA SI LLEGO A LA META CONTADO Y CAMBIA A UN NUEVO PORCENTAJE AL CONTADO
				List<DetalleComisiones> lstComisionesAsesorContado = detalleComisionesRepository.findByEstadoAndComisionesPersonaAsesorAndPlantillaVentaTipoPago(true, plantilla.getPersonAsesor(), "Contado");
				if(lstComisionesAsesorContado.size() >= configuracionComision.getVentasMetaContadoEmp()) {
					for(DetalleComisiones dContado : lstComisionesAsesorContado) {
						BigDecimal porcentaje = configuracionComision.getComisionContadoMetaEmp().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
						BigDecimal montoComision = dContado.getPlantillaVenta().getMontoVenta().multiply(porcentaje);
						dContado.setMontoComision(montoComision);
						detalleComisionesRepository.save(dContado);
					}
				}
				
				
				//*****************ACTUALIZA INFO DEL ASESOR TABLA COMISIONES
				List<DetalleComisiones> lstComisionesAsesor = detalleComisionesRepository.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, plantilla.getPersonAsesor(), metaSupervisor);
				if(lstComisionesAsesor.size() >= configuracionComision.getMinimoVentasEmp()) {
					comisionesAsesor.setBono(configuracionComision.getBonoVentaEmp());
				}
			}
			
		}else {
			
			if(plantilla.getTipoPago().equals("Contado")) {
				BigDecimal porcentaje = configuracionComision.getComisionContadoExt().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
				BigDecimal montoComision = plantilla.getMontoVenta().multiply(porcentaje);
				detalleComisionNew.setMontoComision(montoComision);
			}else {
				BigDecimal porcentaje = configuracionComision.getComisionCreditoExt().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
				BigDecimal montoComision = plantilla.getMontoVenta().multiply(porcentaje);
				detalleComisionNew.setMontoComision(montoComision);
			}
			detalleComisionesRepository.save(detalleComisionNew); 
			
			
			
			//****************VERIFICA SI LLEGO A LA META CONTADO Y CAMBIA A UN NUEVO PORCENTAJE AL CONTADO
			List<DetalleComisiones> lstComisionesAsesorContado = detalleComisionesRepository.findByEstadoAndComisionesPersonaAsesorAndPlantillaVentaTipoPago(true, plantilla.getPersonAsesor(), "Contado");
			if(lstComisionesAsesorContado.size() >= configuracionComision.getVentasMetaContadoExt()) {
				for(DetalleComisiones dContado : lstComisionesAsesorContado) {
					BigDecimal porcentaje = configuracionComision.getComisionContadoMetaExt().divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
					BigDecimal montoComision = dContado.getPlantillaVenta().getMontoVenta().multiply(porcentaje);
					dContado.setMontoComision(montoComision);
					detalleComisionesRepository.save(dContado);
				}
			}
			
			
			//*****************ACTUALIZA INFO DEL ASESOR TABLA COMISIONES
			List<DetalleComisiones> lstComisionesAsesor = detalleComisionesRepository.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, plantilla.getPersonAsesor(), metaSupervisor);
			if(lstComisionesAsesor.size() >= configuracionComision.getMinimoVentasExt()) {
				comisionesAsesor.setBono(configuracionComision.getBonoVentaExt());
			}
			
		}
		
		
//		//Actualiza comisionSupervisor
//		List<DetalleComisiones> lstDetalleSupervisor = detalleComisionesRepository.findByEstadoAndComisionesComisionSupervisor(true, comisionSupervisor);
//		comisionSupervisor.setNumVendido(lstDetalleSupervisor.size());
//		
//		if(comisionSupervisor.getNumVendido() >= comisionSupervisor.getMeta()) {
//			comisionSupervisor.setBono(configuracionComision.getBonoSupervisor());
// 		}
//		
//		BigDecimal montocomisionsuper = BigDecimal.ZERO;
//		for(DetalleComisiones dcs : lstDetalleSupervisor) {
//			BigDecimal porcentaje = dcs.getComisiones().getComisionSupervisor().getComisionPorcentaje() .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
//			BigDecimal montoComision = dcs.getPlantillaVenta().getMontoVenta().multiply(porcentaje);
//			dcs.setMontoComisionSupervisor(montoComision);
//			montocomisionsuper = montocomisionsuper.add(montoComision);
//		}
//		comisionSupervisor.setMontoComision(montocomisionsuper);
//		
//		comisionSupervisorRepository.save(comisionSupervisor);
//		
//		
//		//actualiza configuracion jefe venta
//		List<ComisionSupervisor> lstComisionSupervisor = comisionSupervisorRepository.findByEstadoAndConfiguracionComision(true, configuracionComision);		
//		
//		int totalVendido = 0;
//		for(ComisionSupervisor cs : lstComisionSupervisor) {
//			totalVendido = totalVendido+cs.getNumVendido();
//		}
//		configuracionComision.setNumVendidojv(totalVendido);
//		
//		//verifica si llega al porcentaje configurado para 	qque el jefe de ventas gane un bono extra siempre y cuando no llegue a la meta del 100%
//		BigDecimal calculo = BigDecimal.ZERO;
//		int num = configuracionComision.getNumVendidojv();
//		
//		if(num !=0) {
//			BigDecimal multiplicado = new BigDecimal(num).multiply(new BigDecimal(100));    
//			calculo = multiplicado.divide(new BigDecimal(configuracionComision.getMetajv()), 2, RoundingMode.HALF_UP);
//		}
//		
//		if(calculo.compareTo(new BigDecimal(100))>=0) {
//			configuracionComision.setBonojv(BigDecimal.ZERO);
//			configuracionComision.setComisionPorcentajejv(configuracionComision.getComisionJefeVentaMeta()); 
//		}else if(calculo.compareTo(configuracionComision.getPorcentajeBono())>=0) {
//			configuracionComision.setBonojv(configuracionComision.getBonojv().add(configuracionComision.getBonoJefeVenta()));  
//		}
//		
//		BigDecimal montoSubGerente = BigDecimal.ZERO;
//		BigDecimal montoJefeVenta = BigDecimal.ZERO;
//		List<DetalleComisiones> detalleComisionesGeneral = detalleComisionesRepository.findByEstadoAndComisionesComisionSupervisorConfiguracionComision(true, configuracionComision);
//		configuracionComision.setNumVendidojv(detalleComisionesGeneral.size()); 
//		for(DetalleComisiones dc : detalleComisionesGeneral) {
//			BigDecimal porcentaje = configuracionComision.getComisionPorcentajejv().divide(new BigDecimal(100), 3, RoundingMode.HALF_UP);
//			BigDecimal montoComision = dc.getPlantillaVenta().getMontoVenta().multiply(porcentaje);
//			dc.setMontoComisionJefeVenta(montoComision);
//			
//			montoJefeVenta = montoJefeVenta.add(dc.getMontoComisionJefeVenta());
//			detalleComisionesRepository.save(dc);
//			
//			
//			montoSubGerente = montoSubGerente.add(dc.getMontoComisionSubgerente());
//		}
//		configuracionComision.setMontoComisionjv(montoJefeVenta); 
//		configuracionComision.setMontoComisionSubgerente(montoSubGerente);
//		
//		
//		configuracionComisionRepository.save(configuracionComision);
		
		return plantillaVentaRepository.save(plantilla);
	}
	
//	public BigDecimal calcularPorcentaje(ComisionSupervisor comisionSupervisor) {
//		BigDecimal calculo = BigDecimal.ZERO;
//		int num = comisionSupervisor.getNumVendido();
//		
//		if(num !=0) {
//			BigDecimal multiplicado = new BigDecimal(num).multiply(new BigDecimal(100));    
//			calculo = multiplicado.divide(new BigDecimal(comisionSupervisor.getMeta()), 2, RoundingMode.HALF_UP);
//		}
//		return calculo;
//	}

	@Override
	public PlantillaVenta anularPlantilla(PlantillaVenta plantilla) {
		List<DetalleComisiones> lstbusquedaComision = detalleComisionesRepository.findByEstadoAndPlantillaVenta(true, plantilla);
		if(!lstbusquedaComision.isEmpty()) {
			for(DetalleComisiones dc: lstbusquedaComision) {
				dc.setEstado(false);
				detalleComisionesRepository.save(dc);
			}
		}
		
			
		plantilla.setEstado("Anulado");
		return plantillaVentaRepository.save(plantilla); 
	}

	@Override
	public int findBySumaVentaPorMesAnio(int idPersona, int mes, int anio) {
		return plantillaVentaRepository.findBySumaVentaPorMesAnio(idPersona, mes, anio);
	}

	@Override
	public int findByTotalLotesVendidosPorAsesor(int idPersona) {
		return plantillaVentaRepository.findByTotalLotesVendidosPorAsesor(idPersona);
	}

	@Override
	public int obtenerMesesQueVendioAsesor(int idPersonaAsesor) {
		return plantillaVentaRepository.obtenerMesesQueVendioAsesor(idPersonaAsesor);
	}

	@Override
	public List<PlantillaVenta> findByEstadoInAndPersonAsesorAndFechaVentaBetween(List<String> estado, Person personAsesor, Date fechaIni, Date fechaFin) {
		return plantillaVentaRepository.findByEstadoInAndPersonAsesorAndFechaVentaBetween(estado, personAsesor, fechaIni, fechaFin);
	}

	
}
