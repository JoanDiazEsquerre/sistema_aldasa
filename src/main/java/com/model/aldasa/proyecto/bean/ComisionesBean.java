package com.model.aldasa.proyecto.bean;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.servlet.ServletContext;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.StreamedContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.entity.Comisiones;
import com.model.aldasa.entity.ConfiguracionComision;
import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.DetalleComisiones;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.MetaSupervisor;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.Team;
//import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.service.CargoService;
import com.model.aldasa.service.ComisionesService;
import com.model.aldasa.service.ConfiguracionComisionService;
import com.model.aldasa.service.ContratoService;
import com.model.aldasa.service.DetalleComisionesService;
import com.model.aldasa.service.EmpleadoService;
import com.model.aldasa.service.LoteService;
import com.model.aldasa.service.MetaSupervisorService;
import com.model.aldasa.service.PersonService;
import com.model.aldasa.service.PlantillaVentaService;
import com.model.aldasa.service.RequerimientoCompraService;
import com.model.aldasa.service.RequerimientoSeparacionService;
import com.model.aldasa.service.TeamService;
import com.model.aldasa.service.UsuarioService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.EstadoContrato;
import com.model.aldasa.util.EstadoPlantillaVentaType;
import com.model.aldasa.util.EstadoRequerimientoSeparacionType;
import com.model.aldasa.util.UtilXls;

@ManagedBean
@ViewScoped
public class ComisionesBean extends BaseBean implements Serializable  {

	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{empleadoService}")
	private EmpleadoService empleadoService;
	
	@ManagedProperty(value = "#{teamService}")
	private TeamService teamService; 
	
	@ManagedProperty(value = "#{usuarioService}")
	private UsuarioService usuarioService; 
	
	@ManagedProperty(value = "#{loteService}")
	private LoteService loteService;
	
	@ManagedProperty(value = "#{configuracionComisionService}")
	private ConfiguracionComisionService configuracionComisionService;
	
	@ManagedProperty(value = "#{detalleComisionesService}")
	private DetalleComisionesService detalleComisionesService;
	
	@ManagedProperty(value = "#{personService}")
	private PersonService personService;
	
	@ManagedProperty(value = "#{metaSupervisorService}")
	private MetaSupervisorService metaSupervisorService;
	
	@ManagedProperty(value = "#{cargoService}")
	private CargoService cargoService;
	
	@ManagedProperty(value = "#{contratoService}")
	private ContratoService contratoService;
	
	@ManagedProperty(value = "#{comisionesService}")
	private ComisionesService comisionesService;
	
	@ManagedProperty(value = "#{plantillaVentaService}")
	private PlantillaVentaService plantillaVentaService;
	
	@ManagedProperty(value = "#{requerimientoSeparacionService}")
	private RequerimientoSeparacionService requerimientoSeparacionService;
	
	
	
	private LazyDataModel<MetaSupervisor> lstMetaSupervisorLazy;
	
	private ConfiguracionComision configuracionComisionSelected;
	private MetaSupervisor metaSupervisorSelected;
	private DetalleComisiones detalleComisionesSelected;
	private Comisiones comisionesSelected;
	
	private BigDecimal totalContado, totalIniciales, totalEnVenta, totalComision, totalBonoViatico, totalBonoExt;
	private BigDecimal montoComisionAsesor, comisionSupervisor, comisionSubgerente, bonoViatico, bonoExt, bonoSupervisor;
	private int lotesVendidos;
	
	private List<ConfiguracionComision> lstConfiguracionComision;
	private List<Comisiones> lstComisiones;
	private List<Empleado> lstEmpleados;
	
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy"); 
	
	private StreamedContent fileDes, fileDes2;
	
	@PostConstruct
	public void init() {
		cargarListaConfiguracion();
		
		iniciarLazyMetaSupervisorSupervisor();
	
		cambiarComision();
	}
	
	public void saveMetaSupervisor(){
		
		if(bonoSupervisor== null) {
			bonoSupervisor =BigDecimal.ZERO;
		}else if(bonoSupervisor.compareTo(BigDecimal.ZERO)<0) {
			bonoSupervisor =BigDecimal.ZERO;
		}
			
		
		metaSupervisorSelected.setBono(bonoSupervisor);
		metaSupervisorService.save(metaSupervisorSelected);
		
		cambiarComision();
//		listarComisiones();
		
		addInfoMessage("Se cambió correctamente el monto");
		PrimeFaces.current().executeScript("PF('metaDialog').hide();"); 
    }
	
	public void saveComisiones(){
		
		if(bonoViatico== null) {
			bonoViatico =BigDecimal.ZERO;
		}else if(bonoViatico.compareTo(BigDecimal.ZERO)<0) {
			bonoViatico =BigDecimal.ZERO;
		}
			
		if(bonoExt== null) {
			bonoExt=BigDecimal.ZERO;
		}else if(bonoExt.compareTo(BigDecimal.ZERO)<0) {
			bonoExt=BigDecimal.ZERO;
		}
		
		


		
		comisionesSelected.setBono(bonoViatico);
		comisionesSelected.setBonoExtraordinario(bonoExt);
		comisionesService.save(comisionesSelected);
		
		cambiarComision();
		listarComisiones();
		
		addInfoMessage("Se cambió correctamente el monto");
		PrimeFaces.current().executeScript("PF('comisionDialog').hide();"); 
    }
	
	public void setearDatosComision() {
		bonoViatico = comisionesSelected.getBono();
		bonoExt = comisionesSelected.getBonoExtraordinario();
	}
	
	public void setearDatosMetaSupervisor() {
		bonoSupervisor = metaSupervisorSelected.getBono();
	}
	
	public void setearDatosDetalleComision() {
		montoComisionAsesor = detalleComisionesSelected.getMontoComision();
		comisionSupervisor = detalleComisionesSelected.getMontoComisionSupervisor();
		comisionSubgerente = detalleComisionesSelected.getMontoComisionSubgerente();
	}
	
	
	public void saveDetalleComisiones(){
		
		if(montoComisionAsesor== null) {
			montoComisionAsesor =BigDecimal.ZERO;
		}else if(montoComisionAsesor.compareTo(BigDecimal.ZERO)<0) {
			montoComisionAsesor =BigDecimal.ZERO;
		}
			
		if(comisionSupervisor== null) {
			comisionSupervisor=BigDecimal.ZERO;
		}else if(comisionSupervisor.compareTo(BigDecimal.ZERO)<0) {
			comisionSupervisor=BigDecimal.ZERO;
		}
		
		if(comisionSubgerente== null) {
			comisionSubgerente =BigDecimal.ZERO;
		}else if(comisionSubgerente.compareTo(BigDecimal.ZERO)<0) {
			comisionSubgerente =BigDecimal.ZERO;
		}
		

		
		detalleComisionesSelected.setMontoComision(montoComisionAsesor);
		detalleComisionesSelected.setMontoComisionSupervisor(comisionSupervisor); 
		detalleComisionesSelected.setMontoComisionSubgerente(comisionSubgerente); 
		detalleComisionesService.save(detalleComisionesSelected);
		
		cambiarComision();
		listarComisiones();
		
		addInfoMessage("Se cambió correctamente el monto");
		PrimeFaces.current().executeScript("PF('detalleComisionDialog').hide();"); 
    }
	
	public void cambiarComision() {
		totalContado = BigDecimal.ZERO;
		totalIniciales = BigDecimal.ZERO;
		totalEnVenta = BigDecimal.ZERO;
		totalComision = BigDecimal.ZERO;
		totalBonoViatico = BigDecimal.ZERO;
		totalBonoExt = BigDecimal.ZERO;
		
		lotesVendidos = 0;
		
		List<MetaSupervisor> lstMeta = metaSupervisorService.findByConfiguracionComisionAndEstado(configuracionComisionSelected, true);
		for(MetaSupervisor ms : lstMeta) {
			totalComision = totalComision.add(obtenerComisionSupervisor(ms));
			totalBonoViatico = totalBonoViatico.add(ms.getBono());
			
			List<Comisiones> lstComisiones = comisionesService.findByEstadoAndMetaSupervisor(true, ms);
			for(Comisiones comi : lstComisiones) {
				totalBonoViatico = totalBonoViatico.add(comi.getBono());
				totalBonoExt = totalBonoExt.add(comi.getBonoExtraordinario());
				
				List<DetalleComisiones> lstDetalleComisiones = detalleComisionesService.findByEstadoAndComisiones(true, comi);
				for(DetalleComisiones detCom: lstDetalleComisiones) {
					totalEnVenta = totalEnVenta.add(detCom.getPlantillaVenta().getMontoVenta());
					totalComision = totalComision.add(detCom.getMontoComision());
					lotesVendidos++;
					
					if(detCom.getPlantillaVenta().getTipoPago().equals("Contado")) {
						totalContado  = totalContado.add(detCom.getPlantillaVenta().getMontoVenta());
					}else {
						totalIniciales = totalIniciales.add(detCom.getPlantillaVenta().getMontoInicial());
					}
				}
			}
			
			
			
		}
	}
	
	public void cargarListaConfiguracion() {
		lstConfiguracionComision = configuracionComisionService.findByEstadoOrderByIdDesc(true);
		configuracionComisionSelected = lstConfiguracionComision.get(0);
	}
	
	public String obtenerTipoEmpleado(Person personAsesor) {
		String tipo = "";
		
		Empleado empleadoAsesor =  empleadoService.findByPersonId(personAsesor.getId());
		if(empleadoAsesor.isPlanilla()) {
			if(empleadoAsesor.getCargo().getDescripcion().equals("ASESOR DE VENTA")) {
				tipo="Interno";
			}else {
				tipo="Empresa";
				
			}
			
		}else {
			tipo="Externo";
			
		}
		
		return tipo;
	}
	
	public int obtenerLotesVendidosSupervisor(MetaSupervisor metaSupervisor) {
		
		List<DetalleComisiones> lstDet = detalleComisionesService.findByEstadoAndComisionesMetaSupervisor(true, metaSupervisor);
		
		return lstDet.size();
	}
	
	public BigDecimal obtenerComisionSupervisor(MetaSupervisor metaSupervisor) {
		BigDecimal comision = BigDecimal.ZERO;
		
		List<DetalleComisiones> lstDet = detalleComisionesService.findByEstadoAndComisionesMetaSupervisor(true, metaSupervisor);
		for(DetalleComisiones det : lstDet) {
			comision = comision.add(det.getMontoComisionSupervisor());
		}
		
		
		return comision;
	}
	
	public int obtenerLotesVendidosAsesor(Person personAsesor) {
		
		List<DetalleComisiones> lstDet = detalleComisionesService.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, personAsesor, metaSupervisorSelected);
		
		return lstDet.size();
	}
	
	public BigDecimal obtenerComisionAsesor(Person personAsesor) {
		BigDecimal comision = BigDecimal.ZERO;
		
		List<DetalleComisiones> lstDet = detalleComisionesService.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, personAsesor, metaSupervisorSelected);
		for(DetalleComisiones det : lstDet) {
			comision = comision.add(det.getMontoComision());
		}
		
		
		return comision;
	}
	
	public List<DetalleComisiones> obtenerDetalleComisiones(Person personAsesor){
		List<DetalleComisiones> lstDet = detalleComisionesService.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, personAsesor, metaSupervisorSelected);
		return lstDet;
	}
	
	public void procesarExcel() {
		
		String nombreArchivo= "Reporte de comisiones "+metaSupervisorSelected.getPersonSupervisor().getNames()+".xlsx";
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Documento Venta");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B', -1, -1, -1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A', -1, -1, -1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("ASESOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("TIPO EMPLEADO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("CLIENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("DNI CLIENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("PROYECTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("MANZANA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("ÁREA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("TIPO DE PAGO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("PRECIO LOTE ");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("INICIAL LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("PORC. COMISIÓN");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("COMISION POR LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("TOTAL COMISION ASESOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("BONO VIÁTICO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("BONO EXT.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("COMISION SUPERVISOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue("COMISION SUBGERENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(18);cellSub1.setCellValue("FIRMA CONTRATO");cellSub1.setCellStyle(styleTitulo);

		int index = 1;
		BigDecimal totalAsesor = BigDecimal.ZERO;
		BigDecimal totalBonoAsesor = BigDecimal.ZERO;
		BigDecimal totalBonoAsesorExt = BigDecimal.ZERO;
		BigDecimal totalSupervisor = BigDecimal.ZERO;
		BigDecimal totalJefeVenta = BigDecimal.ZERO;
		BigDecimal totalSubgerente = BigDecimal.ZERO;
		BigDecimal totalInicial = BigDecimal.ZERO;
		BigDecimal totalPrecioLote = BigDecimal.ZERO;
		
		if (!lstComisiones.isEmpty()) {
			for (Comisiones comisionAsesor : lstComisiones) {
				List<DetalleComisiones> lstDet = detalleComisionesService.findByEstadoAndComisionesPersonaAsesorAndComisionesMetaSupervisor(true, comisionAsesor.getPersonaAsesor(), metaSupervisorSelected);
				if(!lstDet.isEmpty()) {
					totalBonoAsesor =totalBonoAsesor.add(comisionAsesor.getBono());
					totalBonoAsesorExt =totalBonoAsesorExt.add(comisionAsesor.getBonoExtraordinario());
					int indexUltimo = index;
					BigDecimal totalComisionAsesor = BigDecimal.ZERO;
					for (DetalleComisiones dc : lstDet) {
						totalComisionAsesor = totalComisionAsesor.add(dc.getMontoComision());
					}
					
					for (DetalleComisiones dc : lstDet) {
						rowSubTitulo = sheet.createRow(index);
						cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(comisionAsesor.getPersonaAsesor().getNames()+" "+comisionAsesor.getPersonaAsesor().getSurnames());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(obtenerTipoEmpleado(comisionAsesor.getPersonaAsesor()));cellSub1.setCellStyle(styleBorder); 
						cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(dc.getPlantillaVenta().getPersonVenta1().getNames()+" "+dc.getPlantillaVenta().getPersonVenta1().getSurnames());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(dc.getPlantillaVenta().getPersonVenta1().getDni());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(dc.getPlantillaVenta().getLote().getProject().getName());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(dc.getPlantillaVenta().getLote().getManzana().getName());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(dc.getPlantillaVenta().getLote().getNumberLote());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(dc.getPlantillaVenta().getLote().getArea() == null ? "":dc.getPlantillaVenta().getLote().getArea()+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(dc.getPlantillaVenta().getTipoPago());cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(dc.getPlantillaVenta().getMontoVenta()+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(dc.getPlantillaVenta().getMontoInicial() ==null?"0" : dc.getPlantillaVenta().getMontoInicial()+"");cellSub1.setCellStyle(styleBorder);
						
						BigDecimal parte1 = dc.getMontoComision().multiply(new BigDecimal(100));
						
						cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(parte1.divide(dc.getPlantillaVenta().getMontoVenta(), 2, RoundingMode.HALF_UP)+"%");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(dc.getMontoComision()+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(totalComisionAsesor+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(comisionAsesor.getBono()+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(comisionAsesor.getBonoExtraordinario()+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(dc.getMontoComisionSupervisor()+"");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue(dc.getMontoComisionSubgerente()+"");cellSub1.setCellStyle(styleBorder);
						
						List<Contrato> lstContrato = contratoService.findByLote(dc.getPlantillaVenta().getLote());
						String firma = "NO";
						if(!lstContrato.isEmpty()) {
							for(Contrato c : lstContrato) {
								if(!c.getEstado().equals(EstadoContrato.RESUELTO.getName()) && !c.getEstado().equals(EstadoContrato.ANULADO.getName())) {
									if(c.isFirma()) {
										firma = "SI";
									}else {
										firma = "NO";
									}
								}
							}
							
						}
						
						cellSub1 = rowSubTitulo.createCell(18);cellSub1.setCellValue(firma);cellSub1.setCellStyle(styleBorder);
						
						totalAsesor = totalAsesor.add(dc.getMontoComision());
						totalSupervisor = totalSupervisor.add(dc.getMontoComisionSupervisor());
						totalJefeVenta = totalJefeVenta.add(dc.getMontoComisionJefeVenta());
						totalSubgerente = totalSubgerente.add(dc.getMontoComisionSubgerente());
						totalPrecioLote = totalPrecioLote.add(dc.getPlantillaVenta().getMontoVenta());
						if(dc.getPlantillaVenta().getMontoInicial()!=null) {
							totalInicial = totalInicial.add(dc.getPlantillaVenta().getMontoInicial());
						}
						
						
						index++;
					}
					
					if(lstDet.size()>1) {
						sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 0, 0));
						sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 1, 1));
						sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 13, 13));
						sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 14, 14));
						sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 15, 15));
					}

				}
			
			}
//				
//				if(d.getTipoDocumento().getCodigo().equals("03") ||d.getTipoDocumento().getCodigo().equals("01")) {
//					total = total.add(d.getTotal());
//				}
//				
//				index++;
		}
		
		
		rowSubTitulo = sheet.createRow(index);
		sheet.addMergedRegion(new CellRangeAddress(index,index, 0, 8));
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(totalPrecioLote+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(totalInicial+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(totalAsesor+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(totalAsesor+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(totalBonoAsesor+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(totalBonoAsesorExt+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(totalSupervisor+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue(totalSubgerente+"");cellSub1.setCellStyle(styleBorder);
		
		
		index = index+5;
		
		rowSubTitulo = sheet.createRow(index);
		sheet.addMergedRegion(new CellRangeAddress(index,index, 0, 3));
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("RESUMEN");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorder);
		
		index++;

		rowSubTitulo = sheet.createRow(index);
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("SUPERVISOR");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("COMISION");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("BONO");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("LOTE VENDIDOS");cellSub1.setCellStyle(styleBorder);
		
		index++;

		rowSubTitulo = sheet.createRow(index);
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(metaSupervisorSelected.getPersonSupervisor().getNames()+" "+metaSupervisorSelected.getPersonSupervisor().getSurnames());cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(obtenerComisionSupervisor(metaSupervisorSelected)+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(metaSupervisorSelected.getBono()+"");cellSub1.setCellStyle(styleBorder);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(obtenerLotesVendidosSupervisor(metaSupervisorSelected)+"");cellSub1.setCellStyle(styleBorder);
		
		
		for (int j = 0; j <= 18; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreArchivo);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes = DefaultStreamedContent.builder().name(nombreArchivo).contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreArchivo))
					.build();
			
			PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').hide();"); 


		} catch (FileNotFoundException e) {
			PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').hide();"); 

			e.printStackTrace();
		} catch (IOException e) {
			PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').hide();"); 

			e.printStackTrace();
		}
	}
	
	public void procesarExcelReporteVentasAsesores() {
		
		String nombreArchivo= "Reporte Equipo "+metaSupervisorSelected.getPersonSupervisor().getNames().toUpperCase()+".xlsx";
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Documento Venta");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B', -1,-1,-1);
		CellStyle styleBorderVerde = UtilXls.styleCell(workbook, 'B', 112, 173, 71);
		CellStyle styleBorderRojo = UtilXls.styleCell(workbook, 'A', 255, 0, 0);
		CellStyle styleBorderNegro = UtilXls.styleCell(workbook, 'B', 0, 0, 0);
		CellStyle styleBorderAzul = UtilXls.styleCell(workbook, 'A', 43, 18, 232);
		CellStyle styleTituloAmarillo = UtilXls.styleCell(workbook, 'A', 255, 192, 0);
		CellStyle styleBorderCenterVerde = UtilXls.styleCell(workbook, 'A', 112, 173, 71);
		CellStyle styleBorderCenter = UtilXls.styleCell(workbook, 'A', -1, -1, -1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("ASESOR");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("LOTES VENDIDOS");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("MONTO DE VENTA");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("INICIAL");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("MONTO CONTADO");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("ESTADO DEL CONTRATO");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(" ");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("SEPARACIONES");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("FECHA SEPARACION");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("FECHA VENCIMIENTO");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(" ");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("NUM. SEP.");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("META X ASESOR");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("VENTAS POR ASESOR");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("AVANCE POR ASESOR");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("VENTAS POR EQUIPO ");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("AVANCE POR EQUIPO ");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue("META DE EQUIPO");cellSub1.setCellStyle(styleTituloAmarillo);
		

		int index = 1;
		int cantEmpleado=2;
		int numSep = 0;
		int numVenta = 0;
		int lotesVendidosEquipo = obtenerLotesVendidosSupervisor(metaSupervisorSelected);
		BigDecimal porcentajeMeta = calcularPorcentaje(metaSupervisorSelected);
		BigDecimal totalInicial = BigDecimal.ZERO;
		BigDecimal totalContado = BigDecimal.ZERO;
		
		List<String> lstEstado = new ArrayList<>();
		lstEstado.add(EstadoPlantillaVentaType.APROBADO.getName());
		lstEstado.add(EstadoPlantillaVentaType.TERMINADO.getName());
		
		List<String> lstEstadoSep = new ArrayList<>();
		lstEstadoSep.add(EstadoRequerimientoSeparacionType.PENDIENTE.getDescripcion());
		lstEstadoSep.add(EstadoRequerimientoSeparacionType.EN_PROCESO.getDescripcion());
		
		if (!lstEmpleados.isEmpty()) {
			for (Empleado e : lstEmpleados) {
				
				
				
				List<RequerimientoSeparacion> lstRS = requerimientoSeparacionService.findByPersonAsesorAndFechaBetweenAndEstadoIn(e.getPerson(), metaSupervisorSelected.getConfiguracionComision().getFechaInicio(), metaSupervisorSelected.getConfiguracionComision().getFechaFin(), lstEstadoSep);
				List<PlantillaVenta> lstPV = plantillaVentaService.findByEstadoInAndPersonAsesorAndFechaVentaBetween(lstEstado, e.getPerson(), metaSupervisorSelected.getConfiguracionComision().getFechaInicio(), metaSupervisorSelected.getConfiguracionComision().getFechaFin());
				int indexUltimo = index;
				
				System.out.println("**************Empleado : "+ e.getPerson().getNames()+" "+ e.getPerson().getSurnames());
				System.out.println("**************VENTAS : "+ lstPV.size());
				System.out.println("**************SEPARACIONES : "+ lstRS.size());
				
				if(!lstPV.isEmpty()) {
					for(PlantillaVenta pv : lstPV) {
						numVenta++;
						List<Contrato> lstContrato = contratoService.findByLote(pv.getLote());
						String firma = "SIN FIRMAR";
						if(!lstContrato.isEmpty()) {
							for(Contrato c : lstContrato) {
								if(!c.getEstado().equals(EstadoContrato.RESUELTO.getName()) && !c.getEstado().equals(EstadoContrato.ANULADO.getName())) {
									if(c.isFirma()) {
										firma = "FIRMADO";
									}else {
										firma = "SIN FIRMAR";
									}
								}
							}
							
						}
						
						if(pv.getTipoPago().equals("Contado")) {
							totalContado = totalContado.add(pv.getMontoVenta());
						}else {
							totalInicial = totalInicial.add(pv.getMontoInicial());
						}
						
						
						rowSubTitulo = sheet.createRow(index);
						cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(pv.getPersonAsesor().getNames()+" "+pv.getPersonAsesor().getSurnames());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(pv.getLote().getManzana().getName()+"-"+pv.getLote().getNumberLote() +" "+pv.getLote().getProject().getName());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(pv.getMontoVenta()+"");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(!pv.getTipoPago().equals("Contado") ? pv.getMontoInicial() + "":"");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(pv.getTipoPago().equals("Contado") ? pv.getMontoVenta()+"":"");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);						
						cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(firma);cellSub1.setCellStyle(firma.equals("FIRMADO")? styleBorderAzul : styleBorderRojo);
						cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
						cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
						cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(lstRS.size());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("4");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(lstPV.size());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(((lstPV.size()*100)/4)+"%");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(lotesVendidosEquipo+"");cellSub1.setCellStyle(styleBorderCenterVerde);
						cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(porcentajeMeta+"%");cellSub1.setCellStyle(styleBorderCenterVerde);
						cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue(metaSupervisorSelected.getMeta());cellSub1.setCellStyle(styleBorderCenterVerde);
						
							
						index++;
					}
				}
				
				
				if(!lstRS.isEmpty()) {
					for(RequerimientoSeparacion rs : lstRS) {
						numSep++;
						rowSubTitulo = sheet.createRow(index);
						cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(rs.getPersonAsesor().getNames()+" "+rs.getPersonAsesor().getSurnames());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
						cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
						cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(rs.getLote() == null ? "SIN ASIGNAR" : rs.getLote().getManzana().getName()+"-"+rs.getLote().getNumberLote() +" "+rs.getLote().getProject().getName()+ " S/ "+rs.getMonto());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(sdf.format(rs.getFecha()));cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);
						cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(sdf.format(rs.getFechaVencimiento()));cellSub1.setCellStyle(rs.getFechaVencimiento().before(new Date()) ? styleBorderRojo : cantEmpleado % 2 == 0 ? styleBorderVerde : styleBorder);

						
						
						cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
						cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(lstRS.size());cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("4");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(lstPV.size()+"");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(((lstPV.size()*100)/4)+"%");cellSub1.setCellStyle(cantEmpleado % 2 == 0 ? styleBorderCenterVerde : styleBorderCenter);
						cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(lotesVendidosEquipo+"");cellSub1.setCellStyle(styleBorderCenterVerde);
						cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(porcentajeMeta+"%");cellSub1.setCellStyle(styleBorderCenterVerde);
						cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue(metaSupervisorSelected.getMeta());cellSub1.setCellStyle(styleBorderCenterVerde);
							
						index++;
					}
				}
				
				
				int filas = lstRS.size() + lstPV.size();
				if(filas!=0)cantEmpleado++;
				if(filas > 1) {
					
					sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 0, 0));
					sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 11, 11));
					sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 12, 12));
					sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 13, 13));
					sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 14, 14));
				}
			}
				
		}
		
		if(index > 2) {
			sheet.addMergedRegion(new CellRangeAddress(1,index-1, 15, 15));
			sheet.addMergedRegion(new CellRangeAddress(1,index-1, 16, 16));
			sheet.addMergedRegion(new CellRangeAddress(1,index-1, 17, 17));
		}
		
		rowSubTitulo = sheet.createRow(index);
		sheet.addMergedRegion(new CellRangeAddress(index,index, 0, 2));
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorderNegro);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorderNegro);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorderNegro);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(totalInicial+"");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(totalContado+"");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorderNegro);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorderNegro);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorderNegro);

		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorderNegro);

		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(numSep);cellSub1.setCellStyle(styleBorderRojo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(numVenta);cellSub1.setCellStyle(styleBorderAzul);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTituloAmarillo);
		
		
//		index = index+5;
//		
//		rowSubTitulo = sheet.createRow(index);
//		sheet.addMergedRegion(new CellRangeAddress(index,index, 0, 3));
//		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("RESUMEN");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("TOTALES");cellSub1.setCellStyle(styleBorder);
//		
//		index++;
//
//		rowSubTitulo = sheet.createRow(index);
//		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("SUPERVISOR");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("COMISION");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("BONO");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("LOTE VENDIDOS");cellSub1.setCellStyle(styleBorder);
//		
//		index++;
//
//		rowSubTitulo = sheet.createRow(index);
//		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(metaSupervisorSelected.getPersonSupervisor().getNames()+" "+metaSupervisorSelected.getPersonSupervisor().getSurnames());cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(obtenerComisionSupervisor(metaSupervisorSelected)+"");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(metaSupervisorSelected.getBono()+"");cellSub1.setCellStyle(styleBorder);
//		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(obtenerLotesVendidosSupervisor(metaSupervisorSelected)+"");cellSub1.setCellStyle(styleBorder);
		
		
		for (int j = 0; j <= 17; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreArchivo);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes2 = DefaultStreamedContent.builder().name(nombreArchivo).contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreArchivo))
					.build();
			
			PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').hide();"); 


		} catch (FileNotFoundException e) {
			PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').hide();"); 

			e.printStackTrace();
		} catch (IOException e) {
			PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').hide();"); 

			e.printStackTrace();
		}
	}
	
	public void listarComisiones() {
		lstComisiones = comisionesService.findByEstadoAndMetaSupervisor(true, metaSupervisorSelected);
		
		Team equipoSelected = teamService.findByPersonSupervisorAndStatus(metaSupervisorSelected.getPersonSupervisor(), true);
		lstEmpleados = empleadoService.findByEstadoAndTeam(true, equipoSelected);
		
	}
	
	public BigDecimal calcularPorcentaje(MetaSupervisor metaSupervisor) {
		List<DetalleComisiones> lstDetalleComisiones = detalleComisionesService.findByEstadoAndComisionesMetaSupervisor(true, metaSupervisor);
		BigDecimal calculo = BigDecimal.ZERO;
		int num = lstDetalleComisiones.size();
		
		if(num !=0) {
			BigDecimal multiplicado = new BigDecimal(num).multiply(new BigDecimal(100));    
			calculo = multiplicado.divide(new BigDecimal(metaSupervisor.getMeta()), 2, RoundingMode.HALF_UP);
		}
		return calculo;
	}
	
	public void iniciarLazyMetaSupervisorSupervisor() {
		lstMetaSupervisorLazy = new LazyDataModel<MetaSupervisor>() {
			private List<MetaSupervisor> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public MetaSupervisor getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (MetaSupervisor comisiones : datasource) {
                    if (comisiones.getId() == intRowKey) {
                        return comisiones;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(MetaSupervisor comisiones) {
                return String.valueOf(comisiones.getId());
            }

			@Override
			public List<MetaSupervisor> load(int first, int pageSize, Map<String, SortMeta> sortBy,Map<String, FilterMeta> filterBy) {				
				
                Sort sort=Sort.by("id").ascending();
                if(sortBy!=null) {
                	for (Map.Entry<String, SortMeta> entry : sortBy.entrySet()) {
                	    System.out.println(entry.getKey() + "/" + entry.getValue());
                	   if(entry.getValue().getOrder().isAscending()) {
                		   sort = Sort.by(entry.getKey()).descending();
                	   }else {
                		   sort = Sort.by(entry.getKey()).ascending();
                	   }
                	}
                }
                
                Pageable pageable = PageRequest.of(first/pageSize, pageSize,sort);
                
				Page<MetaSupervisor> pageComisiones = metaSupervisorService.findByEstadoAndConfiguracionComision(true, configuracionComisionSelected, pageable);
			
					
				setRowCount((int) pageComisiones.getTotalElements());
				return datasource = pageComisiones.getContent();
			}
		};
	}
	
	public Converter getConversorConfiguracionComision() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	ConfiguracionComision c = null;
                    for (ConfiguracionComision si : lstConfiguracionComision) {
                        if (si.getId().toString().equals(value)) {
                            c = si;
                        }
                    }
                    return c;
                }
            }

            @Override
            public String getAsString(FacesContext context, UIComponent component, Object value) {
                if (value == null || value.equals("")) {
                    return "";
                } else {
                    return ((ConfiguracionComision) value).getId() + "";
                }
            }
        };
    }
	
	public EmpleadoService getEmpleadoService() {
		return empleadoService;
	}
	public void setEmpleadoService(EmpleadoService empleadoService) {
		this.empleadoService = empleadoService;
	}
	public TeamService getTeamService() {
		return teamService;
	}
	public void setTeamService(TeamService teamService) {
		this.teamService = teamService;
	}
	public UsuarioService getUsuarioService() {
		return usuarioService;
	}
	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	public LoteService getLoteService() {
		return loteService;
	}
	public void setLoteService(LoteService loteService) {
		this.loteService = loteService;
	}
	public ConfiguracionComisionService getConfiguracionComisionService() {
		return configuracionComisionService;
	}
	public void setConfiguracionComisionService(ConfiguracionComisionService configuracionComisionService) {
		this.configuracionComisionService = configuracionComisionService;
	}
//	public DetalleComisionesService getComisionesService() {
//		return comisionesService;
//	}
//	public void setComisionesService(DetalleComisionesService comisionesService) {
//		this.comisionesService = comisionesService;
//	}
	public PersonService getPersonService() {
		return personService;
	}
	public void setPersonService(PersonService personService) {
		this.personService = personService;
	}
	public MetaSupervisorService getMetaSupervisorService() {
		return metaSupervisorService;
	}
	public void setMetaSupervisorService(MetaSupervisorService metaSupervisorService) {
		this.metaSupervisorService = metaSupervisorService;
	}
	public CargoService getCargoService() {
		return cargoService;
	}
	public void setCargoService(CargoService cargoService) {
		this.cargoService = cargoService;
	}
	public ConfiguracionComision getConfiguracionComisionSelected() {
		return configuracionComisionSelected;
	}
	public void setConfiguracionComisionSelected(ConfiguracionComision configuracionComisionSelected) {
		this.configuracionComisionSelected = configuracionComisionSelected;
	}
	public List<ConfiguracionComision> getLstConfiguracionComision() {
		return lstConfiguracionComision;
	}
	public void setLstConfiguracionComision(List<ConfiguracionComision> lstConfiguracionComision) {
		this.lstConfiguracionComision = lstConfiguracionComision;
	}
	public SimpleDateFormat getSdf() {
		return sdf;
	}
	public void setSdf(SimpleDateFormat sdf) {
		this.sdf = sdf;
	}
	public DetalleComisionesService getDetalleComisionesService() {
		return detalleComisionesService;
	}
	public void setDetalleComisionesService(DetalleComisionesService detalleComisionesService) {
		this.detalleComisionesService = detalleComisionesService;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public LazyDataModel<MetaSupervisor> getLstMetaSupervisorLazy() {
		return lstMetaSupervisorLazy;
	}
	public void setLstMetaSupervisorLazy(LazyDataModel<MetaSupervisor> lstMetaSupervisorLazy) {
		this.lstMetaSupervisorLazy = lstMetaSupervisorLazy;
	}
	public MetaSupervisor getMetaSupervisorSelected() {
		return metaSupervisorSelected;
	}
	public void setMetaSupervisorSelected(MetaSupervisor metaSupervisorSelected) {
		this.metaSupervisorSelected = metaSupervisorSelected;
	}
	public List<Comisiones> getLstComisiones() {
		return lstComisiones;
	}
	public void setLstComisiones(List<Comisiones> lstComisiones) {
		this.lstComisiones = lstComisiones;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public ContratoService getContratoService() {
		return contratoService;
	}
	public void setContratoService(ContratoService contratoService) {
		this.contratoService = contratoService;
	}
	public BigDecimal getTotalContado() {
		return totalContado;
	}
	public void setTotalContado(BigDecimal totalContado) {
		this.totalContado = totalContado;
	}
	public BigDecimal getTotalIniciales() {
		return totalIniciales;
	}
	public void setTotalIniciales(BigDecimal totalIniciales) {
		this.totalIniciales = totalIniciales;
	}
	public BigDecimal getTotalEnVenta() {
		return totalEnVenta;
	}
	public void setTotalEnVenta(BigDecimal totalEnVenta) {
		this.totalEnVenta = totalEnVenta;
	}
	public int getLotesVendidos() {
		return lotesVendidos;
	}
	public void setLotesVendidos(int lotesVendidos) {
		this.lotesVendidos = lotesVendidos;
	}
	public BigDecimal getTotalComision() {
		return totalComision;
	}
	public void setTotalComision(BigDecimal totalComision) {
		this.totalComision = totalComision;
	}
	public ComisionesService getComisionesService() {
		return comisionesService;
	}
	public void setComisionesService(ComisionesService comisionesService) {
		this.comisionesService = comisionesService;
	}
	public DetalleComisiones getDetalleComisionesSelected() {
		return detalleComisionesSelected;
	}
	public void setDetalleComisionesSelected(DetalleComisiones detalleComisionesSelected) {
		this.detalleComisionesSelected = detalleComisionesSelected;
	}
	public BigDecimal getMontoComisionAsesor() {
		return montoComisionAsesor;
	}
	public void setMontoComisionAsesor(BigDecimal montoComisionAsesor) {
		this.montoComisionAsesor = montoComisionAsesor;
	}
	public BigDecimal getComisionSupervisor() {
		return comisionSupervisor;
	}
	public void setComisionSupervisor(BigDecimal comisionSupervisor) {
		this.comisionSupervisor = comisionSupervisor;
	}
	public BigDecimal getComisionSubgerente() {
		return comisionSubgerente;
	}
	public void setComisionSubgerente(BigDecimal comisionSubgerente) {
		this.comisionSubgerente = comisionSubgerente;
	}
	public Comisiones getComisionesSelected() {
		return comisionesSelected;
	}
	public void setComisionesSelected(Comisiones comisionesSelected) {
		this.comisionesSelected = comisionesSelected;
	}
	public BigDecimal getBonoViatico() {
		return bonoViatico;
	}
	public void setBonoViatico(BigDecimal bonoViatico) {
		this.bonoViatico = bonoViatico;
	}
	public BigDecimal getBonoExt() {
		return bonoExt;
	}
	public void setBonoExt(BigDecimal bonoExt) {
		this.bonoExt = bonoExt;
	}
	public BigDecimal getTotalBonoViatico() {
		return totalBonoViatico;
	}
	public void setTotalBonoViatico(BigDecimal totalBonoViatico) {
		this.totalBonoViatico = totalBonoViatico;
	}
	public BigDecimal getTotalBonoExt() {
		return totalBonoExt;
	}
	public void setTotalBonoExt(BigDecimal totalBonoExt) {
		this.totalBonoExt = totalBonoExt;
	}
	public BigDecimal getBonoSupervisor() {
		return bonoSupervisor;
	}
	public void setBonoSupervisor(BigDecimal bonoSupervisor) {
		this.bonoSupervisor = bonoSupervisor;
	}
	public PlantillaVentaService getPlantillaVentaService() {
		return plantillaVentaService;
	}
	public void setPlantillaVentaService(PlantillaVentaService plantillaVentaService) {
		this.plantillaVentaService = plantillaVentaService;
	}
	public List<Empleado> getLstEmpleados() {
		return lstEmpleados;
	}
	public void setLstEmpleados(List<Empleado> lstEmpleados) {
		this.lstEmpleados = lstEmpleados;
	}
	public RequerimientoSeparacionService getRequerimientoSeparacionService() {
		return requerimientoSeparacionService;
	}
	public void setRequerimientoSeparacionService(RequerimientoSeparacionService requerimientoSeparacionService) {
		this.requerimientoSeparacionService = requerimientoSeparacionService;
	}
	public StreamedContent getFileDes2() {
		return fileDes2;
	}
	public void setFileDes2(StreamedContent fileDes2) {
		this.fileDes2 = fileDes2;
	}	
	
}
