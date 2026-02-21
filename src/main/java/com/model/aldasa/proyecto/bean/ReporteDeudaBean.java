package com.model.aldasa.proyecto.bean;
 
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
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
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.bar.BarChartDataSet;
import org.primefaces.model.charts.bar.BarChartModel;
import org.primefaces.model.charts.donut.DonutChartDataSet;
import org.primefaces.model.charts.donut.DonutChartModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.Manzana;
import com.model.aldasa.entity.ObservacionContrato;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.ResumenContratos;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.service.ContratoService;
import com.model.aldasa.service.CuotaService;
import com.model.aldasa.service.LoteService;
import com.model.aldasa.service.ManzanaService;
import com.model.aldasa.service.ObservacionContratoService;
import com.model.aldasa.service.ProjectService;
import com.model.aldasa.service.UsuarioService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.EstadoContrato;

import com.model.aldasa.util.Perfiles;
import com.model.aldasa.util.UtilXls;


@ManagedBean
@ViewScoped
public class ReporteDeudaBean extends BaseBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{cuotaService}")
	private CuotaService cuotaService;
	
	@ManagedProperty(value = "#{projectService}")
	private ProjectService projectService;
	
	@ManagedProperty(value = "#{observacionContratoService}")
	private ObservacionContratoService observacionContratoService;
	
	@ManagedProperty(value = "#{contratoService}")
	private ContratoService contratoService;
	
	@ManagedProperty(value = "#{manzanaService}")
	private ManzanaService manzanaService;
	
	@ManagedProperty(value = "#{usuarioService}")
	private UsuarioService usuarioService;
	
	@ManagedProperty(value = "#{loteService}")
	private LoteService loteService;
	
	
	
	private LazyDataModel<Cuota> lstCuotaLazy;
	private LazyDataModel<Contrato> lstContratoLazy;
	private List<Project> lstProject;
	private List<Manzana> lstManzana;
	private List<Usuario> lstUsuarioCobranza;
	private List<ResumenContratos> lstResumenContratos;

	
	private Project projectFilter, projectGrafico, projectContratoFilter;
	private Manzana manzanaContratoFilter;
	
	String estadoFilter, manzanaFilter="", loteFilter="", surnamesFilter="", dniFilter="", filtroCuota="ninguno"; 
	int year, month, yearGrafico, busquedaCuotasAtrasadas = 0;
	BigDecimal total = BigDecimal.ZERO, deudaTotalGeneral, filtroMonto = new BigDecimal(1000); 
	private String estadoDeudaGrafico;
	private Boolean cuotaFuerteFilter = null;
	
	private Cuota cuotaSelected;
	
	private BarChartModel barModel2;
	private DonutChartModel donutModel;
	
	SimpleDateFormat sdfM = new SimpleDateFormat("MM");  
	SimpleDateFormat sdfY = new SimpleDateFormat("yyyy");
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
	
	private List<ObservacionContrato> lstObservacionContrato = new ArrayList<>();
	private List<Contrato> lstContratosGrafico;
	private List<String> lstEstadoContrato=new ArrayList<>();
     
	private StreamedContent fileDes;
     
	
	SimpleDateFormat sdfQuery = new SimpleDateFormat("yyyy-MM-dd");  
	
	@PostConstruct
	public void init() {
		lstEstadoContrato.add(EstadoContrato.ACTIVO.getName());
	    lstEstadoContrato.add(EstadoContrato.TERMINADO.getName());
		
		estadoFilter = "N";
		year= Integer.parseInt(sdfY.format(new Date()));
		yearGrafico= Integer.parseInt(sdfY.format(new Date()));
		month= Integer.parseInt(sdfM.format(new Date()));
		lstProject= projectService.findByStatusOrderByNameAsc(true);
		lstManzana = manzanaService.findByStatusOrderByNameAsc(true);
		
		lstUsuarioCobranza = usuarioService.findByProfileIdAndStatus(Perfiles.ASISTENTE_COBRANZA.getId(), true);
		
		iniciarLazy();
		
		createBarModel2();
		
		estadoDeudaGrafico= "al Dia";
//		busquedaDatosGrafico();
		crearDonut();

		iniciarLazyContratos();
		mostrarResumenContratos();
	}
	
	public void procesarExcel() throws ParseException {
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Reporte Deuda");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("PROYECTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("MANZANA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("CLIENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("DNI CLIENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("NUM CUOTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("FECHA PAGO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("CUOTA S.I");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("INTERES");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("ADELANTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("CUOTA TOTAL");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("CUOTA FUERTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("ESTADO CONTRATO");cellSub1.setCellStyle(styleTitulo);
		
		int index = 1;
		
		List<Cuota> lstCuota = new ArrayList<>();
		
		if(year == 0) {
			addErrorMessage("Seleccionar un año.");
			return;
		}
		
		if(month == 0) {
			addErrorMessage("Seleccionar un mes.");
			return;
		}
		
		
		int anio = year;
		int mes = month; // Julio (de 1 a 12)

		// Usamos YearMonth para trabajar con mes y año
		YearMonth yearMonth = YearMonth.of(anio, mes);

		// Primer día del mes
		LocalDate primerDia = yearMonth.atDay(1);

		// Último día del mes
		LocalDate ultimoDia = yearMonth.atEndOfMonth();
		
		Date primerDiaDate = Date.from(primerDia.atStartOfDay(ZoneId.systemDefault()).toInstant());
		Date ultimoDiaDate = Date.from(ultimoDia.atStartOfDay(ZoneId.systemDefault()).toInstant());
		
		
		if(projectFilter == null) {
			switch (filtroCuota) {
			case "mayor":
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				break;
				
			case "igual":
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);
				}
				break;
				
			case "menor":
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, filtroMonto, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				break;

			default:
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				
				break;
			}
			
			
		}else {
			switch (filtroCuota) {
			case "mayor":
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, filtroMonto, projectFilter, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalGreaterThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, filtroMonto, projectFilter, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				break;
				
			case "igual":
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, filtroMonto, projectFilter, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, filtroMonto, projectFilter, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				break;
				
			case "menor":
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, filtroMonto, projectFilter, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndCuotaTotalLessThanAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, filtroMonto, projectFilter, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				break;

			default:
				if(cuotaFuerteFilter == null) {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetween(estadoFilter, true, lstEstadoContrato, projectFilter, primerDiaDate, ultimoDiaDate);
				}else {
					lstCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndFechaPagoBetweenAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, projectFilter, primerDiaDate, ultimoDiaDate, cuotaFuerteFilter);

				}
				break;
			}
			
		}
		
//		
		if (!lstCuota.isEmpty()) {
			for (Cuota c : lstCuota) {
				
				
				rowSubTitulo = sheet.createRow(index);
				cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(c.getContrato().getLote().getProject().getName());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(c.getContrato().getLote().getManzana().getName());cellSub1.setCellStyle(styleBorder);				
				cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(c.getContrato().getLote().getNumberLote());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(c.getContrato().getPersonVenta().getSurnames()+" "+ c.getContrato().getPersonVenta().getNames());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(c.getContrato().getPersonVenta().getDni());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(c.getNroCuota());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(sdf.format(c.getFechaPago()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(c.getCuotaSI()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(c.getInteres()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(c.getAdelanto()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue((c.getCuotaTotal().subtract(c.getAdelanto()))+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue((c.isCuotaFuerte() ? "SI":"NO"));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(c.getContrato().getEstado());cellSub1.setCellStyle(styleBorder);
				
				
				index++;
			}
		}
		
		
		for (int j = 0; j <= 12; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/Reporte Deuda.xlsx");
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes = DefaultStreamedContent.builder().name("Reporte Deuda.xlsx").contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/Reporte Deuda.xlsx" ))
					.build();
			
			 
			// Eliminar el archivo PDF después de la descarga
//            File pdfFile = new File("/opt/tomcat/webapps/aldasa/WEB-INF/fileAttachments/Reporte Deuda.xlsx");
//            File pdfFile = new File("D:\\PROYECTOS\\PROYECTO ALDASA\\sistema_aldasa\\src\\main\\webapp\\WEB-INF\\fileAttachments\\Reporte Deuda.xlsx");
//            if (pdfFile.exists()) {
//                if (pdfFile.delete()) {
//                    System.out.println("Archivo PDF eliminado correctamente.");
//                } else {
//                    System.out.println("No se pudo eliminar el archivo PDF.");
//                }
//            } else {
//                System.out.println("El archivo PDF no existe.");
//            }
		

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	
	public void mostrarResumenContratos(){
		lstResumenContratos = new ArrayList<>();
		deudaTotalGeneral = BigDecimal.ZERO;

		for(Project proyecto : lstProject) {
			ResumenContratos resumenContratosNew = new ResumenContratos();
			resumenContratosNew.setNombreProyecto(proyecto.getName());
			resumenContratosNew.setTotalLotes(0);
			resumenContratosNew.setTotalTerminados(0);
			resumenContratosNew.setTotalDisponibles(0);
			resumenContratosNew.setTotalAlDia(0);
			resumenContratosNew.setTotalAtrasados2a5(0);
			resumenContratosNew.setTotalAtrasados6a9(0);
			resumenContratosNew.setTotalAtrasados10aMas(0);
			
			resumenContratosNew.setPorcDisponible(0.0);
			resumenContratosNew.setPorcTerminado(0.0);
			resumenContratosNew.setPorcAlDia(0.0);
			resumenContratosNew.setPorc2a5(0.0);
			resumenContratosNew.setPorc6a9(0.0);
			resumenContratosNew.setPorc10aMas(0.0);
			
			resumenContratosNew.setTotalDeuda(BigDecimal.ZERO);
			
			List<Lote> lstLotes = loteService.findByProjectAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(proyecto, "%%");
			resumenContratosNew.setTotalLotes(lstLotes.size());
			
			resumenContratosNew.setTotalDisponibles(loteService.totalDisponiblesByProyecto(proyecto.getId()));
			resumenContratosNew.setTotalTerminados(contratoService.totalTerminadosByProyecto(proyecto.getId()));
			
			List<Contrato> lstContrato = contratoService.findByEstadoAndLoteProject(EstadoContrato.ACTIVO.getName(), proyecto);
			BigDecimal montoPendiente = BigDecimal.ZERO;
			
			for(Contrato con : lstContrato) {
				
				List<Cuota> lstcuotas = cuotaService.findByContratoAndEstadoOrderById(con, true);
				
				if(!lstcuotas.isEmpty()) {
					for(Cuota cuota : lstcuotas) {
						if(cuota.getNroCuota()!=0) {
							
							if(cuota.getPagoTotal().equals("N") && !cuota.isPrepago()) {
								montoPendiente = montoPendiente.add(cuota.getCuotaTotal().subtract(cuota.getAdelanto()));
								
							}
							
						}
					}
				}
				
				
				
				if(con.getCuotasAtrasadas() == 0 || con.getCuotasAtrasadas() == 1){
					resumenContratosNew.setTotalAlDia(resumenContratosNew.getTotalAlDia()+1);
				}
				if(con.getCuotasAtrasadas() >=2 && con.getCuotasAtrasadas()<=5) {
					resumenContratosNew.setTotalAtrasados2a5(resumenContratosNew.getTotalAtrasados2a5()+1);
				}
				if(con.getCuotasAtrasadas() >=6 && con.getCuotasAtrasadas()<=9) {
					resumenContratosNew.setTotalAtrasados6a9(resumenContratosNew.getTotalAtrasados6a9()+1);
				}
				if(con.getCuotasAtrasadas() >=10) {
					resumenContratosNew.setTotalAtrasados10aMas(resumenContratosNew.getTotalAtrasados10aMas()+1);
				}
			}
			
			deudaTotalGeneral = deudaTotalGeneral.add(montoPendiente);
			resumenContratosNew.setTotalDeuda(montoPendiente);
			lstResumenContratos.add(resumenContratosNew);
			
		}
	}
	
	
	public void actualizarCuotasAtrasadas() {
		List<Contrato> lstContratos = contratoService.findByEstado(EstadoContrato.ACTIVO.getName());
		for(Contrato c : lstContratos) {
	
			int numCuotasAtrasadas=0;
			
			List<Cuota> lstcuotas = cuotaService.findByContratoAndEstadoOrderById(c, true);
			if(!lstcuotas.isEmpty()) {
				for(Cuota cuota : lstcuotas) {
					if(cuota.getNroCuota()!=0) { 
						if(cuota.getPagoTotal().equals("N") && !cuota.isPrepago()) {	
							if(cuota.getFechaPago().before(new Date())) {
								numCuotasAtrasadas++;
								
							}
						}
					}
				
				}
			}
			
			if(numCuotasAtrasadas != c.getCuotasAtrasadas()) {
				c.setCuotasAtrasadas(numCuotasAtrasadas);
				contratoService.save(c);
			}
		
		}	
		
		addInfoMessage("Se actualizó las cuotas atrasadas de los contratos ACTIVOS");
 		
	}
	
//	public int calcularCuotasAtrasadas(Contrato c) {
//		
//		int numCuotasAtrasadas=0;
//			
//		List<Cuota> lstcuotas = cuotaService.findByContratoAndEstado(c, true);
//		if(!lstcuotas.isEmpty()) {
//			for(Cuota cuota : lstcuotas) {
//				if(cuota.getNroCuota()!=0) { 
//					if(cuota.getPagoTotal().equals("N") && !cuota.isPrepago()) {	
//						if(cuota.getFechaPago().before(new Date())) {
//							numCuotasAtrasadas++;
//							
//						}
//					}
//				}
//			
//			}
//		}
//			
//		return numCuotasAtrasadas;
//				
//		
//	}
	
	public void actualizarUsuarioCobranza(Contrato contrato) {
        contratoService.save(contrato);
        addInfoMessage("Se actualizó el Usuario de Cobranza correctamente.");
        crearDonut();
    }
	
	
	public void actualizarDonut() {
        crearDonut();
    }
	
	private void crearDonut() {
        donutModel = new DonutChartModel();
        ChartData data = new ChartData();

        DonutChartDataSet dataSet = new DonutChartDataSet();
        List<Number> values = new ArrayList<>();
        
        long alDia = 0;
        long conMora=0;
        long conCompromiso =0;
        long  terminados = 0;
        
        if(projectContratoFilter==null) {
        	alDia = contratoService.countByEstadoAndCuotasAtrasadas(EstadoContrato.ACTIVO.getName(), 0);
            conMora = contratoService.countByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPago(EstadoContrato.ACTIVO.getName(), 0, "NO");
            conCompromiso = contratoService.countByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPago(EstadoContrato.ACTIVO.getName(), 0, "SI");
            terminados = contratoService.countByEstado(EstadoContrato.TERMINADO.getName());
        }else {
        	alDia = contratoService.countByEstadoAndCuotasAtrasadasAndLoteProject(EstadoContrato.ACTIVO.getName(), 0, projectContratoFilter);
            conMora = contratoService.countByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPagoAndLoteProject(EstadoContrato.ACTIVO.getName(), 0, "NO", projectContratoFilter);
            conCompromiso = contratoService.countByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPagoAndLoteProject(EstadoContrato.ACTIVO.getName(), 0, "SI", projectContratoFilter);
            terminados = contratoService.countByEstadoAndLoteProject(EstadoContrato.TERMINADO.getName(), projectContratoFilter);
        }
        
        
//        List<Contrato> lstcompromiso = new ArrayList<>();
//		
//		for(Contrato c :conMora) {
//			if(c.getCompromisoPago().equals("SI")) { 
//				if(c.getFechaVencimientoComp().after(new Date()) || sdfQuery.format(c.getFechaVencimientoComp()).equals(sdfQuery.format(new Date()))) {   
//					lstcompromiso.add(c);
//				}
//			}
//		}
		
		
	
        
        values.add(conMora);
        values.add(alDia);
        values.add(conCompromiso);
        values.add(terminados);
      
        dataSet.setData(values);

        List<String> bgColors = new ArrayList<>();
        bgColors.add("rgb(255, 99, 132)");
        bgColors.add("rgb(54, 162, 235)");
        bgColors.add("rgb(25, 229, 28)");
        bgColors.add("rgb(255, 249, 51)");
       
        dataSet.setBackgroundColor(bgColors);

        data.addChartDataSet(dataSet);

        List<String> labels = new ArrayList<>();
        labels.add("Atrasados");
        labels.add("Al Día");
        labels.add("Con Compromiso");
        labels.add("Terminados");
        data.setLabels(labels);

        donutModel.setData(data);
    }
	
	public void cargarListaObservacion() {
		lstObservacionContrato = observacionContratoService.findByEstadoAndContratoOrderByFechaRegistroDesc(true, cuotaSelected.getContrato());
	}
	
	public void createBarModel2() {
        barModel2 = new BarChartModel();
        ChartData data = new ChartData();

        BarChartDataSet barDataSet = new BarChartDataSet();
        barDataSet.setLabel("CUOTAS PENDIENTES");
        barDataSet.setBackgroundColor("rgba(255, 99, 132, 0.2)");
        barDataSet.setBorderColor("rgb(255, 99, 132)");
        barDataSet.setBorderWidth(1);
        List<Number> values = new ArrayList<>();
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 1) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 1, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 2) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 2, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 3) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 3, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 4) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 4, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 5) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 5, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 6) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 6, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 7) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 7, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 8) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 8, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 9) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 9, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 10) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 10, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 11) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 11, projectGrafico.getId()));
        values.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "N", yearGrafico, 12) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "N", yearGrafico, 12, projectGrafico.getId()));
        barDataSet.setData(values);

        BarChartDataSet barDataSet2 = new BarChartDataSet();
        barDataSet2.setLabel("CUOTAS PAGADAS");
        barDataSet2.setBackgroundColor("rgba(75, 192, 192, 0.2)");
        barDataSet2.setBorderColor("rgb(75, 192, 192)");
        barDataSet2.setBorderWidth(1);
        List<Number> values2 = new ArrayList<>();
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 1) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 1, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 2) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 2, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 3) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 3, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 4) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 4, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 5) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 5, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 6) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 6, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 7) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 7, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 8) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 8, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 9) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 9, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 10) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 10, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 11) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 11, projectGrafico.getId()));
        values2.add(projectGrafico == null ? cuotaService.totalCuotasReporteGrafico_general(true, "S", yearGrafico, 12) : cuotaService.totalCuotasReporteGrafico_porProyecto(true, "S", yearGrafico, 12, projectGrafico.getId()));
        barDataSet2.setData(values2);

        data.addChartDataSet(barDataSet);
        data.addChartDataSet(barDataSet2);

        List<String> labels = new ArrayList<>();
        labels.add("Enero");
        labels.add("Febrero");
        labels.add("Marzo");
        labels.add("Abril");
        labels.add("Mayo");
        labels.add("Junio");
        labels.add("Julio");
        labels.add("Agosto");
        labels.add("Septiembre");
        labels.add("Octubre");
        labels.add("Noviembre");
        labels.add("Diciembre");
        data.setLabels(labels);
        barModel2.setData(data);

        //Options
//        BarChartOptions options = new BarChartOptions();
//        options.setMaintainAspectRatio(false);
//        CartesianScales cScales = new CartesianScales();
//        CartesianLinearAxes linearAxes = new CartesianLinearAxes();
//        linearAxes.setStacked(true);
//        linearAxes.setOffset(true);
//        cScales.addXAxesData(linearAxes);
//        cScales.addYAxesData(linearAxes);
//        options.setScales(cScales);
//
//        Title title = new Title();
//        title.setDisplay(true);
//        title.setText("Bar Chart");
//        options.setTitle(title);
//
//        barModel2.setOptions(options);

       
    }
	
	public void iniciarLazy() {

		lstCuotaLazy = new LazyDataModel<Cuota>() {
			private List<Cuota> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public Cuota getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (Cuota cuota : datasource) {
                    if (cuota.getId() == intRowKey) {
                        return cuota;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(Cuota cuota) {
                return String.valueOf(cuota.getId());
            }

			@Override
			public List<Cuota> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
				String manzana = "%" + manzanaFilter+ "%";
				String numLote = "%" + loteFilter+ "%";
				String cliente = "%" + surnamesFilter + "%";
				String dni = "%" + dniFilter + "%";
				
							
               Sort sort=Sort.by("fechaPago").ascending();
                if(sortBy!=null) {
                	for (Map.Entry<String, SortMeta> entry : sortBy.entrySet()) {
                	   if(entry.getValue().getOrder().isAscending()) {
                		   sort = Sort.by(entry.getKey()).descending();
                	   }else {
                		   sort = Sort.by(entry.getKey()).ascending();
                		   
                	   }
                	}
                }        
                Pageable pageable = PageRequest.of(first/pageSize, pageSize,sort);
               
                Page<Cuota> pageCuota=null;
                
               
                if(projectFilter==null) {
                	 if(month == 0 && year == 0) {
						if (filtroCuota.equals("ninguno")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, pageable);
								total = cuotaService.sumaTotal(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, cuotaFuerteFilter, pageable);
								total = cuotaService.sumaTotal(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, cuotaFuerteFilter);
							}
							
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, pageable);
								total = cuotaService.sumaTotalGreaterThan(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter,pageable);
								total = cuotaService.sumaTotalGreaterThan(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
								
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, pageable);
								total = cuotaService.sumaTotalEquals(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter,pageable);
								total = cuotaService.sumaTotalEquals(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, pageable);
								total = cuotaService.sumaTotalLessThan(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter,pageable);
								total = cuotaService.sumaTotalLessThan(estadoFilter, true, lstEstadoContrato, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						}
                	 }
                     if(month != 0 && year == 0) {
						if (filtroCuota.equals("ninguno")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonth(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, pageable);
		                     	total = cuotaService.sumaTotalMonth(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni);
							}else {
								pageCuota = cuotaService.findByMonth(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalMonth(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonthGreaterThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalMonthGreaterThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByMonthGreaterThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalMonthGreaterThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonthEquals(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalMonthEquals(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByMonthEquals(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter,pageable);
		                     	total = cuotaService.sumaTotalMonthEquals(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonthLessThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalMonthLessThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByMonthLessThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalMonthLessThan(estadoFilter, true, lstEstadoContrato, month, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						}
                     }
                     if(month == 0 && year != 0) {
                     	if (filtroCuota.equals("ninguno")) {
                     		if(cuotaFuerteFilter == null) {
	                     		pageCuota = cuotaService.findByYear(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, pageable);
	                         	total = cuotaService.sumaTotalYear(estadoFilter, true, lstEstadoContrato, year, manzana, numLote,cliente,dni);
                     		}else {
                     			pageCuota = cuotaService.findByYear(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, cuotaFuerteFilter, pageable);
	                         	total = cuotaService.sumaTotalYear(estadoFilter, true, lstEstadoContrato, year, manzana, numLote,cliente,dni, cuotaFuerteFilter);
                     		}
                     		
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearGreaterThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalYearGreaterThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearGreaterThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalYearGreaterThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearEquals(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalYearEquals(estadoFilter, true, lstEstadoContrato, year, manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearEquals(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalYearEquals(estadoFilter, true, lstEstadoContrato, year, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearLessThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalYearLessThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearLessThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalYearLessThan(estadoFilter, true, lstEstadoContrato, year, manzana, numLote, cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						}
                     }
                     if(month != 0 && year != 0) {
                     	if (filtroCuota.equals("ninguno")) {
                     		if(cuotaFuerteFilter == null) {
	                     		pageCuota = cuotaService.findByYearMonth(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, pageable);
	                         	total = cuotaService.sumaTotalYearMonth(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni);
                     		}else {
                     			pageCuota = cuotaService.findByYearMonth(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, cuotaFuerteFilter, pageable);
	                         	total = cuotaService.sumaTotalYearMonth(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, cuotaFuerteFilter);
                     		}
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearMonthGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, pageable);
	                         	total = cuotaService.sumaTotalYearMonthGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearMonthGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
	                         	total = cuotaService.sumaTotalYearMonthGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearMonthEquals(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, pageable);
	                         	total = cuotaService.sumaTotalYearMonthEquals(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearMonthEquals(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
	                         	total = cuotaService.sumaTotalYearMonthEquals(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearMonthLessThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, pageable);
	                         	total = cuotaService.sumaTotalYearMonthLessThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearMonthLessThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
	                         	total = cuotaService.sumaTotalYearMonthLessThan(estadoFilter, true, lstEstadoContrato, year ,month, manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						}
                     	
                     }
                }else {
                	if(month == 0 && year == 0) {
                     	if (filtroCuota.equals("ninguno")) {
                     		if(cuotaFuerteFilter == null) {
	                     		pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLike(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, pageable);
	                         	total = cuotaService.sumaTotalProyecto(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni);
                     		}else {
                     			pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaFuerte(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, cuotaFuerteFilter,pageable);
	                         	total = cuotaService.sumaTotalProyecto(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, cuotaFuerteFilter);
                     		}
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThan(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalProyectoGreaterThan(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalGreaterThanAndCuotaFuerte(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalProyectoGreaterThan(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotal(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalProyectoEquals(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalAndCuotaFuerte(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalProyectoEquals(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThan(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, filtroMonto, pageable);
		                     	total = cuotaService.sumaTotalProyectoLessThan(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByPagoTotalAndEstadoAndContratoEstadoInAndContratoLoteProjectAndContratoLoteManzanaNameLikeAndContratoLoteNumberLoteLikeAndContratoPersonVentaSurnamesLikeAndContratoPersonVentaDniLikeAndCuotaTotalLessThanAndCuotaFuerte(estadoFilter, true, lstEstadoContrato,projectFilter, manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
		                     	total = cuotaService.sumaTotalProyectoLessThan(estadoFilter, true, lstEstadoContrato,projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						}
                	}
	                if(month != 0 && year == 0) {
	                 	if (filtroCuota.equals("ninguno")) {
	                 		if(cuotaFuerteFilter == null) {
		                 		pageCuota = cuotaService.findByMonthProyecto(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, pageable);
			                 	total = cuotaService.sumaTotalMonthProyecto(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni);
	                 		}else {
	                 			pageCuota = cuotaService.findByMonthProyecto(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, cuotaFuerteFilter, pageable);
			                 	total = cuotaService.sumaTotalMonthProyecto(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, cuotaFuerteFilter);
	                 		}
							
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, pageable);
			                 	total = cuotaService.sumaTotalMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
			                 	total = cuotaService.sumaTotalMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, pageable);
			                 	total = cuotaService.sumaTotalMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
			                 	total = cuotaService.sumaTotalMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, pageable);
			                 	total = cuotaService.sumaTotalMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter, pageable);
			                 	total = cuotaService.sumaTotalMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, month, projectFilter.getId(), manzana, numLote,cliente, dni, filtroMonto, cuotaFuerteFilter);
							}
						}
	                }
	                if(month == 0 && year != 0) {
	                	   
	                	if (filtroCuota.equals("ninguno")) {
	                		if(cuotaFuerteFilter == null) {
		                		pageCuota = cuotaService.findByYearProyecto(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote, cliente, dni, pageable);
			                	total = cuotaService.sumaTotalYearProyecto(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote, cliente, dni);
	                		}else {
	                			pageCuota = cuotaService.findByYearProyecto(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote, cliente, dni, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearProyecto(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote, cliente, dni, cuotaFuerteFilter);
	                		}
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, pageable);
			                	total = cuotaService.sumaTotalYearProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearProyectoEquals(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, pageable);
			                	total = cuotaService.sumaTotalYearProyectoEquals(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearProyectoEquals(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearProyectoEquals(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearProyectoLessThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, pageable);
			                	total = cuotaService.sumaTotalYearProyectoLessThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearProyectoLessThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearProyectoLessThan(estadoFilter, true, lstEstadoContrato, year, projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						}
	                } 
	                if(month != 0 && year != 0) {
	                	if (filtroCuota.equals("ninguno")) {
	                		if(cuotaFuerteFilter == null) {
		                		pageCuota = cuotaService.findByYearMonthProyecto(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyecto(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni);
	                		}else {
	                			pageCuota = cuotaService.findByYearMonthProyecto(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyecto(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, cuotaFuerteFilter);
	                		}
						} else if (filtroCuota.equals("mayor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyectoGreaterThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("igual")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyectoEquals(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						} else if (filtroCuota.equals("menor")) {
							if(cuotaFuerteFilter == null) {
								pageCuota = cuotaService.findByYearMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto);
							}else {
								pageCuota = cuotaService.findByYearMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter, pageable);
			                	total = cuotaService.sumaTotalYearMonthProyectoLessThan(estadoFilter, true, lstEstadoContrato, year ,month , projectFilter.getId(), manzana, numLote,cliente,dni, filtroMonto, cuotaFuerteFilter);
							}
						}
	                }
                }
                  
                setRowCount((int) pageCuota.getTotalElements());
                return datasource = pageCuota.getContent();
            }
		};
	}
	
	
	
	public void iniciarLazyContratos() {

		lstContratoLazy = new LazyDataModel<Contrato>() {
			private List<Contrato> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public Contrato getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (Contrato cuota : datasource) {
                    if (cuota.getId() == intRowKey) {
                        return cuota;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(Contrato cuota) {
                return String.valueOf(cuota.getId());
            }

			@Override
			public List<Contrato> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
				
				String personaVenta = "%" + (filterBy.get("personVenta.surnames") != null ? filterBy.get("personVenta.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String manzana = "%" + (filterBy.get("lote.manzana.name") != null ? filterBy.get("lote.manzana.name").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String numLote = "%" + (filterBy.get("lote.numberLote") != null ? filterBy.get("lote.numberLote").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
        				
							
               Sort sort=Sort.by("id").ascending();
                if(sortBy!=null) {
                	for (Map.Entry<String, SortMeta> entry : sortBy.entrySet()) {
                	   if(entry.getValue().getOrder().isAscending()) {
                		   sort = Sort.by(entry.getKey()).descending();
                	   }else {
                		   sort = Sort.by(entry.getKey()).ascending();
                		   
                	   }
                	}
                }        
                Pageable pageable = PageRequest.of(first/pageSize, pageSize,sort);
               
                Page<Contrato> pageCuota=null;
                
                if(projectContratoFilter==null) {
	                if(estadoDeudaGrafico.equals("al Dia")) { 
	                	pageCuota = contratoService.findByEstadoAndCuotasAtrasadasAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLike(EstadoContrato.ACTIVO.getName(), 0,personaVenta, manzana, numLote, pageable);
	                }else if(estadoDeudaGrafico.equals("Atrasados")) { 
	                	if(busquedaCuotasAtrasadas == 0) {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLike(EstadoContrato.ACTIVO.getName(), 0, "NO",personaVenta,manzana, numLote, pageable) ; 
	                	}else {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLike(EstadoContrato.ACTIVO.getName(), busquedaCuotasAtrasadas, "NO", personaVenta,manzana, numLote,pageable);
	                	}
	                }else if(estadoDeudaGrafico.equals("Compromiso")) { 
	                	if(busquedaCuotasAtrasadas == 0) {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLike(EstadoContrato.ACTIVO.getName(), 0, "SI",personaVenta,manzana, numLote, pageable) ; 
	                	}else {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLike(EstadoContrato.ACTIVO.getName(), busquedaCuotasAtrasadas, "SI",personaVenta,manzana, numLote, pageable);
	                	}
	                }else if(estadoDeudaGrafico.equals("terminado")) { 
	                	pageCuota = contratoService.findByEstado(EstadoContrato.TERMINADO.getName(), pageable);
	                }
                }else {
                	if(estadoDeudaGrafico.equals("al Dia")) { 
	                	pageCuota = contratoService.findByEstadoAndCuotasAtrasadasAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProject(EstadoContrato.ACTIVO.getName(), 0,personaVenta, manzana, numLote, projectContratoFilter, pageable);
	                }else if(estadoDeudaGrafico.equals("Atrasados")) { 
	                	if(busquedaCuotasAtrasadas == 0) {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProject(EstadoContrato.ACTIVO.getName(), 0, "NO",personaVenta,manzana, numLote,projectContratoFilter, pageable) ; 
	                	}else {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProject(EstadoContrato.ACTIVO.getName(), busquedaCuotasAtrasadas, "NO", personaVenta,manzana, numLote,projectContratoFilter,pageable);
	                	}
	                }else if(estadoDeudaGrafico.equals("Compromiso")) { 
	                	if(busquedaCuotasAtrasadas == 0) {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasGreaterThanAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProject(EstadoContrato.ACTIVO.getName(), 0, "SI",personaVenta,manzana, numLote,projectContratoFilter, pageable) ; 
	                	}else {
	                		pageCuota = contratoService.findByEstadoAndCuotasAtrasadasAndCompromisoPagoAndPersonVentaSurnamesLikeAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndLoteProject(EstadoContrato.ACTIVO.getName(), busquedaCuotasAtrasadas, "SI",personaVenta,manzana, numLote,projectContratoFilter, pageable);
	                	}
	                }else if(estadoDeudaGrafico.equals("terminado")) { 
	                	pageCuota = contratoService.findByEstado(EstadoContrato.TERMINADO.getName(), pageable);
	                }
                }
             	
                     	
                  
                setRowCount((int) pageCuota.getTotalElements());
                return datasource = pageCuota.getContent();
            }
		};
	}
	
	public Converter getConversorProject() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Project c = null;
                    for (Project si : lstProject) {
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
                    return ((Project) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorManzana() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Manzana c = null;
                    for (Manzana si : lstManzana) {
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
                    return ((Manzana) value).getId() + "";
                }
            }
        };
    }

	public Converter getConversorUsuario() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Usuario c = null;
                    for (Usuario si : lstUsuarioCobranza) {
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
                    return ((Usuario) value).getId() + "";
                }
            }
        };
    }

	public String getEstadoFilter() {
		return estadoFilter;
	}
	public void setEstadoFilter(String estadoFilter) {
		this.estadoFilter = estadoFilter;
	}
	public LazyDataModel<Cuota> getLstCuotaLazy() {
		return lstCuotaLazy;
	}
	public void setLstCuotaLazy(LazyDataModel<Cuota> lstCuotaLazy) {
		this.lstCuotaLazy = lstCuotaLazy;
	}
	public CuotaService getCuotaService() {
		return cuotaService;
	}
	public void setCuotaService(CuotaService cuotaService) {
		this.cuotaService = cuotaService;
	}
	public int getYear() {
		return year;
	}
	public void setYear(int year) {
		this.year = year;
	}
	public int getMonth() {
		return month;
	}
	public void setMonth(int month) {
		this.month = month;
	}
	public SimpleDateFormat getSdfM() {
		return sdfM;
	}
	public void setSdfM(SimpleDateFormat sdfM) {
		this.sdfM = sdfM;
	}
	public SimpleDateFormat getSdfY() {
		return sdfY;
	}
	public void setSdfY(SimpleDateFormat sdfY) {
		this.sdfY = sdfY;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public ProjectService getProjectService() {
		return projectService;
	}
	public void setProjectService(ProjectService projectService) {
		this.projectService = projectService;
	}
	public List<Project> getLstProject() {
		return lstProject;
	}
	public void setLstProject(List<Project> lstProject) {
		this.lstProject = lstProject;
	}
	public Project getProjectFilter() {
		return projectFilter;
	}
	public void setProjectFilter(Project projectFilter) {
		this.projectFilter = projectFilter;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public String getManzanaFilter() {
		return manzanaFilter;
	}
	public void setManzanaFilter(String manzanaFilter) {
		this.manzanaFilter = manzanaFilter;
	}
	public String getLoteFilter() {
		return loteFilter;
	}
	public void setLoteFilter(String loteFilter) {
		this.loteFilter = loteFilter;
	}
	public String getSurnamesFilter() {
		return surnamesFilter;
	}
	public void setSurnamesFilter(String surnamesFilter) {
		this.surnamesFilter = surnamesFilter;
	}
	public String getDniFilter() {
		return dniFilter;
	}
	public void setDniFilter(String dniFilter) {
		this.dniFilter = dniFilter;
	}
	public int getYearGrafico() {
		return yearGrafico;
	}
	public void setYearGrafico(int yearGrafico) {
		this.yearGrafico = yearGrafico;
	}
	public Project getProjectGrafico() {
		return projectGrafico;
	}
	public void setProjectGrafico(Project projectGrafico) {
		this.projectGrafico = projectGrafico;
	}
	public BarChartModel getBarModel2() {
		return barModel2;
	}
	public void setBarModel2(BarChartModel barModel2) {
		this.barModel2 = barModel2;
	}
	public ObservacionContratoService getObservacionContratoService() {
		return observacionContratoService;
	}
	public void setObservacionContratoService(ObservacionContratoService observacionContratoService) {
		this.observacionContratoService = observacionContratoService;
	}
	public Cuota getCuotaSelected() {
		return cuotaSelected;
	}
	public void setCuotaSelected(Cuota cuotaSelected) {
		this.cuotaSelected = cuotaSelected;
	}
	public List<ObservacionContrato> getLstObservacionContrato() {
		return lstObservacionContrato;
	}
	public void setLstObservacionContrato(List<ObservacionContrato> lstObservacionContrato) {
		this.lstObservacionContrato = lstObservacionContrato;
	}
	
	public ContratoService getContratoService() {
		return contratoService;
	}
	public void setContratoService(ContratoService contratoService) {
		this.contratoService = contratoService;
	}
	public String getEstadoDeudaGrafico() {
		return estadoDeudaGrafico;
	}
	public void setEstadoDeudaGrafico(String estadoDeudaGrafico) {
		this.estadoDeudaGrafico = estadoDeudaGrafico;
	}

	public DonutChartModel getDonutModel() {
		return donutModel;
	}
	public void setDonutModel(DonutChartModel donutModel) {
		this.donutModel = donutModel;
	}
	public List<Contrato> getLstContratosGrafico() {
		return lstContratosGrafico;
	}
	public void setLstContratosGrafico(List<Contrato> lstContratosGrafico) {
		this.lstContratosGrafico = lstContratosGrafico;
	}
	public SimpleDateFormat getSdfQuery() {
		return sdfQuery;
	}
	public void setSdfQuery(SimpleDateFormat sdfQuery) {
		this.sdfQuery = sdfQuery;
	}
	public int getBusquedaCuotasAtrasadas() {
		return busquedaCuotasAtrasadas;
	}
	public void setBusquedaCuotasAtrasadas(int busquedaCuotasAtrasadas) {
		this.busquedaCuotasAtrasadas = busquedaCuotasAtrasadas;
	}
	public Project getProjectContratoFilter() {
		return projectContratoFilter;
	}
	public void setProjectContratoFilter(Project projectContratoFilter) {
		this.projectContratoFilter = projectContratoFilter;
	}
	public List<Manzana> getLstManzana() {
		return lstManzana;
	}
	public void setLstManzana(List<Manzana> lstManzana) {
		this.lstManzana = lstManzana;
	}
	public Manzana getManzanaContratoFilter() {
		return manzanaContratoFilter;
	}
	public void setManzanaContratoFilter(Manzana manzanaContratoFilter) {
		this.manzanaContratoFilter = manzanaContratoFilter;
	}
	public ManzanaService getManzanaService() {
		return manzanaService;
	}
	public void setManzanaService(ManzanaService manzanaService) {
		this.manzanaService = manzanaService;
	}
	public List<Usuario> getLstUsuarioCobranza() {
		return lstUsuarioCobranza;
	}
	public void setLstUsuarioCobranza(List<Usuario> lstUsuarioCobranza) {
		this.lstUsuarioCobranza = lstUsuarioCobranza;
	}
	public UsuarioService getUsuarioService() {
		return usuarioService;
	}
	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	public LazyDataModel<Contrato> getLstContratoLazy() {
		return lstContratoLazy;
	}
	public void setLstContratoLazy(LazyDataModel<Contrato> lstContratoLazy) {
		this.lstContratoLazy = lstContratoLazy;
	}
	public List<ResumenContratos> getLstResumenContratos() {
		return lstResumenContratos;
	}
	public void setLstResumenContratos(List<ResumenContratos> lstResumenContratos) {
		this.lstResumenContratos = lstResumenContratos;
	}
	public LoteService getLoteService() {
		return loteService;
	}
	public void setLoteService(LoteService loteService) {
		this.loteService = loteService;
	}
	public BigDecimal getDeudaTotalGeneral() {
		return deudaTotalGeneral;
	}
	public void setDeudaTotalGeneral(BigDecimal deudaTotalGeneral) {
		this.deudaTotalGeneral = deudaTotalGeneral;
	}
	public String getFiltroCuota() {
		return filtroCuota;
	}
	public void setFiltroCuota(String filtroCuota) {
		this.filtroCuota = filtroCuota;
	}
	public List<String> getLstEstadoContrato() {
		return lstEstadoContrato;
	}
	public void setLstEstadoContrato(List<String> lstEstadoContrato) {
		this.lstEstadoContrato = lstEstadoContrato;
	}
	public BigDecimal getFiltroMonto() {
		return filtroMonto;
	}
	public void setFiltroMonto(BigDecimal filtroMonto) {
		this.filtroMonto = filtroMonto;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public Boolean getCuotaFuerteFilter() {
		return cuotaFuerteFilter;
	}
	public void setCuotaFuerteFilter(Boolean cuotaFuerteFilter) {
		this.cuotaFuerteFilter = cuotaFuerteFilter;
	}
	
	
	
}
