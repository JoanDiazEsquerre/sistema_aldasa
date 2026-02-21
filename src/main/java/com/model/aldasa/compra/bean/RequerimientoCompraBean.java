package com.model.aldasa.compra.bean;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import javax.annotation.PostConstruct;
import javax.enterprise.context.BusyConversationException;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.inject.Named;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.entity.Area;
import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.CategoriaCompra;
import com.model.aldasa.entity.Cliente;
import com.model.aldasa.entity.Comisiones;
import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.CuentaBancaria;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.DetalleCaja;
import com.model.aldasa.entity.DetalleComisiones;
import com.model.aldasa.entity.DetalleDocumentoVenta;
import com.model.aldasa.entity.DetalleMovimientoBancario;
import com.model.aldasa.entity.DetalleRequerimientoCompra;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.IdentificacionEgreso;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.MovimientoBancario;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.RequerimientoCompra;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.SerieDocumento;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.TipoDocumento;
import com.model.aldasa.entity.TipoMovimiento;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.Unidad;
import com.model.aldasa.general.bean.EmailController;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.service.AreaService;
import com.model.aldasa.service.CajaService;
import com.model.aldasa.service.CategoriaCompraService;
import com.model.aldasa.service.ClienteService;
import com.model.aldasa.service.CuentaBancariaService;
import com.model.aldasa.service.DetalleCajaService;
import com.model.aldasa.service.DetalleMovimientoBancarioService;
import com.model.aldasa.service.DetalleRequerimientoCompraService;
import com.model.aldasa.service.EmpleadoService;
import com.model.aldasa.service.IdentificacionEgresoService;
import com.model.aldasa.service.PersonService;
import com.model.aldasa.service.RequerimientoCompraService;
import com.model.aldasa.service.RequerimientoSeparacionService;
import com.model.aldasa.service.ProjectService;
import com.model.aldasa.service.SerieDocumentoService;
import com.model.aldasa.service.SucursalService;
import com.model.aldasa.service.TipoMovimientoService;
import com.model.aldasa.service.UnidadService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.EstadoContrato;
import com.model.aldasa.util.EstadoLote;
import com.model.aldasa.util.EstadoRequerimientoSeparacionType;
import com.model.aldasa.util.UtilXls;

@ManagedBean
@ViewScoped
public class RequerimientoCompraBean extends BaseBean {
	
	@ManagedProperty(value = "#{detalleRequerimientoCompraService}")
	private DetalleRequerimientoCompraService detalleRequerimientoCompraService;
	
	@ManagedProperty(value = "#{requerimientoCompraService}")
	private RequerimientoCompraService requerimientoCompraService;
	
	@ManagedProperty(value = "#{unidadService}")
	private UnidadService unidadService;
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	@ManagedProperty(value = "#{serieDocumentoService}")
	private SerieDocumentoService serieDocumentoService;
	
	@ManagedProperty(value = "#{requerimientoSeparacionService}")
	private RequerimientoSeparacionService requerimientoSeparacionService;
	
	@ManagedProperty(value = "#{empleadoService}")
	private EmpleadoService empleadoService;
	
	@ManagedProperty(value = "#{clienteService}")
	private ClienteService clienteService;
	
	@ManagedProperty(value = "#{cuentaBancariaService}")
	private CuentaBancariaService cuentaBancariaService;
	
	@ManagedProperty(value = "#{detalleMovimientoBancarioService}")
	private DetalleMovimientoBancarioService detalleMovimientoBancarioService;
	
	@ManagedProperty(value = "#{identificacionEgresoService}")
	private IdentificacionEgresoService identificacionEgresoService;
	
	@ManagedProperty(value = "#{categoriaCompraService}")
	private CategoriaCompraService categoriaCompraService;
	
	@ManagedProperty(value = "#{areaService}")
	private AreaService areaService;
	
	@ManagedProperty(value = "#{personService}")
	private PersonService personService;
	
	@ManagedProperty(value = "#{tipoMovimientoService}")
	private TipoMovimientoService tipoMovimientoService;
	
	@ManagedProperty(value = "#{sucursalService}")
	private SucursalService sucursalService;
	
	
	private static final long serialVersionUID = 1L;
	
	private LazyDataModel<RequerimientoCompra> lstRequerimientoCompraLazy;
	private LazyDataModel<RequerimientoSeparacion> lstSeparacionesLazy;
	private LazyDataModel<DetalleMovimientoBancario> lstDetalleMovimientoBancLazy;
	
	private List<DetalleRequerimientoCompra>  lstDetalleRequerimientoCompra, lstDetReqCompraSelected;
	private List<CuentaBancaria> lstCuentaBancaria;
	private List<IdentificacionEgreso> lstIdentificacionesSelected;
	private List<CategoriaCompra> lstCatCompra;
	private List<Area> lstArea;
	private List<Person> lstPerson;
	private List<TipoMovimiento> lstTipoMovimiento;
	private List<Sucursal> lstSucursales;

	private RequerimientoCompra requerimientoCompraSelected, requerimientoCompraNew;
	private DetalleRequerimientoCompra detalleRequerimientoCompraSelected, detalleRequerimientoNew;
	private SerieDocumento serieDocumentoReq;
	private RequerimientoSeparacion requerimientoSeparacionSelected;
	private IdentificacionEgreso identificacionEgresoSelected;
	private Person busquedaPersona, personaDestino;
	private TipoMovimiento tipoMovimiento;
	private Sucursal sucursalFilter;
	
	
	private String descripcionProducto, obsDetMovimiento;
	private Date fecha;
	private Date fechaDetalleFilter;
	private BigDecimal montoIdentificar;

	private Boolean identificadoFilter;
	private boolean busquedaFecha;

	private String estado = "Pendiente" ;
	private String nombreLoteSelected, mesFilter, anioFilter;
	private CuentaBancaria cuentaBancariaSelected;
	private DetalleMovimientoBancario detalleMovimientoSelected;
	private Date fechaIni, fechaFin;
	
	SimpleDateFormat sdfFull = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	SimpleDateFormat sdfYear = new SimpleDateFormat("yyyy");
	
	private StreamedContent fileDes;
	
	@PostConstruct
	public void init() {
		lstSucursales = sucursalService.findByEstado(true);
		lstTipoMovimiento= tipoMovimientoService.findByEstadoAndTipoOrderByNombreAsc(true, "S");
		lstPerson=personService.findByStatusOrderBySurnames(true);
		lstArea = areaService.findByEstadoOrderByNombreAsc(true);
		lstCatCompra = categoriaCompraService.findByEstado(true);
		
		fechaIni = new Date();
		fechaFin = new Date();
		
		iniciarLazy();
		lstDetalleRequerimientoCompra = new ArrayList<>();
		
		Optional<SerieDocumento> op = serieDocumentoService.findById(13);
		serieDocumentoReq = op.get();
		
		iniciarDatosRequerimiento();
		iniciarSeparacionesLazy();
		
		lstCuentaBancaria=cuentaBancariaService.findByEstado(true);
		if(!lstCuentaBancaria.isEmpty())cuentaBancariaSelected = lstCuentaBancaria.get(0);
		anioFilter = sdfYear.format(new Date());
		iniciarLazyDetalleMovBancario();
		
	}
	
	public void procesarExcel() {		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Reporte");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("NÚM. CORRELATIVO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("TIPO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("ÁREA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("OBSERVACIÓN");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("DETALLE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("CATEGORIA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("MONTO DETALLE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("MONTO TOTAL");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("CLIENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("ASESOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("SUPERVISOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("USUARIO REGISTRO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("FECHA REGISTRO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("USUARIO APRUEBA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("FECHA APRUEBA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("USUARIO CONFIRMACIÓN");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("FECHA CONFIRMACIÓN");cellSub1.setCellStyle(styleTitulo);
		
		List<RequerimientoCompra> lstReqCompra = null;
		
		fechaIni.setHours(00);
        fechaIni.setMinutes(00);
        fechaIni.setSeconds(00);
        
        fechaFin.setHours(23);
        fechaFin.setMinutes(59);
        fechaFin.setSeconds(59);
        
        if(busquedaFecha) {
        	 if(identificadoFilter == null) {
        		 lstReqCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetween(estado, fechaIni, fechaFin);
             }else {
            	 lstReqCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetween(estado, identificadoFilter, fechaIni, fechaFin);
             }
        }else {
        	 if(identificadoFilter == null) {
        		 lstReqCompra=requerimientoCompraService.findByEstado(estado);
             }else {
            	 lstReqCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacion(estado, identificadoFilter);
             }
        }
        
	
		int index = 1;
		BigDecimal sumaCargo = BigDecimal.ZERO;
		
		for (RequerimientoCompra reqCompra : lstReqCompra) {
			List<DetalleRequerimientoCompra> lstDet = detalleRequerimientoCompraService.findByRequerimientoCompraAndEstado(reqCompra, true);
			sumaCargo = sumaCargo.add(reqCompra.getTotal());
			
			int indexUltimo = index;
			
			for (DetalleRequerimientoCompra d : lstDet) {
				rowSubTitulo = sheet.createRow(index);
				cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(reqCompra.getNumero());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(reqCompra.getTipo().equals("C") ? "COMPRA" : "GASTO");cellSub1.setCellStyle(styleBorder); 
				cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(reqCompra.getArea() == null ? "" :  reqCompra.getArea().getNombre());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(reqCompra.getObservacion());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(d.getDescripcion());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(d.getCategoriaCompra() == null ? "" : d.getCategoriaCompra().getNombre());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(d.getMonto()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(reqCompra.getTotal()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(reqCompra.getCliente() != null ? reqCompra.getCliente().getPerson().getSurnames()+ " "+reqCompra.getCliente().getPerson().getNames() : "");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(reqCompra.getPersonaAsesor() != null ? reqCompra.getPersonaAsesor().getSurnames()+ " "+reqCompra.getPersonaAsesor().getNames() : "");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(reqCompra.getPersonaSupervisor() != null ? reqCompra.getPersonaSupervisor().getSurnames()+ " "+reqCompra.getPersonaSupervisor().getNames() : "");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(reqCompra.getUsuario().getPerson().getSurnames() + " "+ reqCompra.getUsuario().getPerson().getNames());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(reqCompra.getFechaRegistro() == null ? "" : sdfFull.format(reqCompra.getFechaRegistro()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(reqCompra.getUsuarioAprueba() != null ? reqCompra.getUsuarioAprueba().getPerson().getSurnames() + " " +reqCompra.getUsuarioAprueba().getPerson().getNames() : "");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(reqCompra.getFechaAprueba() == null ? "" : sdfFull.format(reqCompra.getFechaAprueba()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(reqCompra.getUsuarioConfirmar() != null ? reqCompra.getUsuarioConfirmar().getPerson().getSurnames() + " " +reqCompra.getUsuarioConfirmar().getPerson().getNames() : "");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(reqCompra.getFechaConfirmar() == null ? "" : sdfFull.format(reqCompra.getFechaConfirmar()));cellSub1.setCellStyle(styleBorder);
				
				index++;
			}
			
			if(lstDet.size()>1) {
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 0, 0));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 1, 1));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 2, 2));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 3, 3));
				
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 7, 7));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 8, 8));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 9, 9));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 10, 10));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 11, 11));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 12, 12));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 13, 13));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 14, 14));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 15, 15));
				sheet.addMergedRegion(new CellRangeAddress(indexUltimo,index-1, 16, 16));
				
			}
		}
//		
//		
		for (int j = 0; j <= 14; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + "Reporte Compras y Gastos.xlsx");
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes = DefaultStreamedContent.builder().name("Reporte Compras y Gastos.xlsx").contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + "Reporte Compras y Gastos.xlsx"))
					.build();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void confirmarIdentificaciones() {
		if(lstIdentificacionesSelected.isEmpty()) {
			addErrorMessage("La lista de identificaciones esta vacía.");
			return;
		}
		
		
		BigDecimal suma = BigDecimal.ZERO;
		for(IdentificacionEgreso i : lstIdentificacionesSelected) {
			suma = suma.add(i.getMonto());
		}
		
		if(requerimientoCompraSelected.getTotal().compareTo(suma) !=0) {
			addErrorMessage("La suma de las identificaciones debe ser igual al total del requerimiento.");
			return;
		}
		
		requerimientoCompraSelected.setConfirmarIdentificacion(true);
		requerimientoCompraSelected.setUsuarioConfirmar(navegacionBean.getUsuarioLogin());
		requerimientoCompraSelected.setFechaConfirmar(new Date());
		requerimientoCompraService.save(requerimientoCompraSelected);
		
		addInfoMessage("Se realizó la confirmación de la identificacion correctamente.");
		PrimeFaces.current().executeScript("PF('ordenCompraDialog').hide();");
	}
	
	public void eliminarIdentificacion() {
		identificacionEgresoSelected.setEstado(false);
		identificacionEgresoService.save(identificacionEgresoSelected);
		
		DetalleMovimientoBancario detMov =  identificacionEgresoSelected.getDetalleMovimientoBancario();
		detMov.setMontoCargoIdentificado(detMov.getMontoCargoIdentificado().subtract(identificacionEgresoSelected.getMonto()));
		detMov.setObservacion(obsDetMovimiento);
		detMov.setTipoMovimiento(tipoMovimiento);
		detMov.setPersonaDestino(personaDestino); 
		detalleMovimientoBancarioService.save(detMov);
		
		
		lstIdentificacionesSelected = identificacionEgresoService.findByEstadoAndRequerimientoCompra(true, requerimientoCompraSelected);

		addInfoMessage("Se eliminó correctamente la identificación");
		PrimeFaces.current().executeScript("PF('dialogDeleteIdentificar').hide();");
	}
	
	public void saveIdentificacionEgreso() {
		if(obsDetMovimiento.equals("")) {
			addErrorMessage("Debes ingresar una observación");
			PrimeFaces.current().executeScript("PF('blockUIWidgetSaveIdent').unblock();");
			return;
		}
		
		if(montoIdentificar == null) {
			addErrorMessage("Ingresar un monto.");
		}else if(montoIdentificar.compareTo(BigDecimal.ZERO) <=0){
			addErrorMessage("El monto debe ser mayor a cero.");
			PrimeFaces.current().executeScript("PF('blockUIWidgetSaveIdent').unblock();");
			return;
		}
		
		
		Optional<DetalleMovimientoBancario> detMov = detalleMovimientoBancarioService.findById(detalleMovimientoSelected.getId()); 
		BigDecimal montoIdenMov = detMov.get().getMontoCargoIdentificado().add(montoIdentificar);
		
		
		
		if(montoIdenMov.compareTo(detMov.get().getImporte().abs())>0) {
			BigDecimal diferencia = detMov.get().getImporte().abs().subtract(detMov.get().getMontoCargoIdentificado());
			addErrorMessage("El importe a identificar ya supero el importe del movimiento bancario, solo puedes identificar "+ diferencia);
			PrimeFaces.current().executeScript("PF('blockUIWidgetSaveIdent').unblock();");
			return;
		}
		
		
		IdentificacionEgreso identificacionEgreso = new IdentificacionEgreso();
		identificacionEgreso.setDetalleMovimientoBancario(detalleMovimientoSelected);
		identificacionEgreso.setRequerimientoCompra(requerimientoCompraSelected);
		identificacionEgreso.setEstado(true);
		identificacionEgreso.setMonto(montoIdentificar);
		identificacionEgresoService.save(identificacionEgreso);
		
		if(identificacionEgreso!= null) {
			detMov.get().setObservacion(obsDetMovimiento);
			detMov.get().setMontoCargoIdentificado(montoIdenMov); 
			detMov.get().setPersonaDestino(personaDestino);
			detMov.get().setTipoMovimiento(tipoMovimiento);
			detalleMovimientoBancarioService.save(detMov.get());
			
			requerimientoCompraSelected.setSucursal(cuentaBancariaSelected.getSucursal());
			requerimientoCompraService.save(requerimientoCompraSelected);
			
			
			addInfoMessage("Se identificó el egresó correctamente.");
			
			lstIdentificacionesSelected = identificacionEgresoService.findByEstadoAndRequerimientoCompra(true, requerimientoCompraSelected);
			
			PrimeFaces.current().executeScript("PF('blockUIWidgetSaveIdent').unblock();");
			PrimeFaces.current().executeScript("PF('dialogIdentificar').hide();");
			
			
		}
		
	}
	
	public void seleccionarDetalleMovimientoBancario() {
		if(!requerimientoCompraSelected.isConfirmarIdentificacion()) {
		
			if(detalleMovimientoSelected.getImporte().compareTo(BigDecimal.ZERO)>=1) {
				addErrorMessage("Debes seleccionar un movimiento de tipo CARGO.");
				return;
			}
			
			IdentificacionEgreso busqueda = identificacionEgresoService.findByEstadoAndDetalleMovimientoBancarioAndRequerimientoCompra(true, detalleMovimientoSelected, requerimientoCompraSelected);
			if(busqueda != null) {
				addErrorMessage("Ya identificaste este requerimento con el movimiento bancario seleccionado.");
				return;
			}
			
			obsDetMovimiento = detalleMovimientoSelected.getObservacion();
			if(obsDetMovimiento.equals("")) {
				obsDetMovimiento = requerimientoCompraSelected.getObservacion();
			}
			montoIdentificar = BigDecimal.ZERO;
			
			
			PrimeFaces.current().executeScript("PF('dialogIdentificar').show();"); 
		}
		
	}
	
	public void seleccionarIdentificacionDelete(IdentificacionEgreso identificacionEgreso) {
		identificacionEgresoSelected = identificacionEgreso;
		
		
		Optional<DetalleMovimientoBancario> detMov = detalleMovimientoBancarioService.findById(identificacionEgresoSelected.getDetalleMovimientoBancario().getId()); 
		obsDetMovimiento = detMov.get().getObservacion();
		tipoMovimiento = detMov.get().getTipoMovimiento();
		personaDestino = detMov.get().getPersonaDestino();
		
		PrimeFaces.current().executeScript("PF('dialogDeleteIdentificar').show();"); 
		
	}
	
	public void iniciarLazyDetalleMovBancario() {

		lstDetalleMovimientoBancLazy = new LazyDataModel<DetalleMovimientoBancario>() {
			private List<DetalleMovimientoBancario> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public DetalleMovimientoBancario getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (DetalleMovimientoBancario profile : datasource) {
                    if (profile.getId() == intRowKey) {
                        return profile;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(DetalleMovimientoBancario profile) {
                return String.valueOf(profile.getId());
            }

			@Override
			public List<DetalleMovimientoBancario> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
//				String mes = "%" + (filterBy.get("mes") != null ? filterBy.get("mes").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
//				String anio = "%" + (filterBy.get("anio") != null ? filterBy.get("anio").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				

                Sort sort=Sort.by("id").descending();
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
               
                Page<DetalleMovimientoBancario> pageProfile=null;
               
                
            	if(fechaDetalleFilter == null) {
                	pageProfile= detalleMovimientoBancarioService.findByEstadoAndMovimientoBancarioCuentaBancariaAndMovimientoBancarioMesAndMovimientoBancarioAnio(true, cuentaBancariaSelected, mesFilter, anioFilter, pageable);
				}else {
					fechaDetalleFilter.setHours(0);
					fechaDetalleFilter.setMinutes(0);
					fechaDetalleFilter.setSeconds(0);
					
					pageProfile= detalleMovimientoBancarioService.findByEstadoAndMovimientoBancarioCuentaBancariaAndMovimientoBancarioMesAndMovimientoBancarioAnioAndFechaOperacion(true, cuentaBancariaSelected, mesFilter, anioFilter, fechaDetalleFilter, pageable);
				}
                
                
                setRowCount((int) pageProfile.getTotalElements());
                return datasource = pageProfile.getContent();
            }
		};
	}
	
	public String convertirHoraFull(Date hora) {
		String a = "";
		if(hora != null) {
			a = sdfFull.format(hora);
		}
		
		return a;
	}
	
	public void seleccionaSeparacion() {
		if(requerimientoSeparacionSelected!= null) {
			Empleado empleado = empleadoService.findByPersonDniAndEstado(requerimientoSeparacionSelected.getPersonAsesor().getDni(), true);
			if(empleado==null) {
				addErrorMessage("El asesor se encuenta inactivo.");
				return;
			}
			
			Cliente cliente = clienteService.findByPersonAndEstadoAndPersonaNatural(requerimientoSeparacionSelected.getPerson(), true, true);
			if(cliente == null) {
				addErrorMessage("El cliente aun no esta registrado.");
				return;
			}
			
			nombreLoteSelected = requerimientoSeparacionSelected.getLote().getNumberLote()+" -  MZ "+requerimientoSeparacionSelected.getLote().getManzana().getName()+" / "+ requerimientoSeparacionSelected.getLote().getProject().getName();
			
			requerimientoCompraNew.setRequerimientoSeparacion(requerimientoSeparacionSelected);
			requerimientoCompraNew.setObservacion("GASTOS POR PROSPECCION: "+ requerimientoSeparacionSelected.getPersonAsesor().getNames()+" "+requerimientoSeparacionSelected.getPersonAsesor().getSurnames());
			requerimientoCompraNew.setPersonaAsesor(requerimientoSeparacionSelected.getPersonAsesor());
			requerimientoCompraNew.setPersonaSupervisor(requerimientoSeparacionSelected.getPersonSupervisor());
			requerimientoCompraNew.setCliente(cliente);
			
			addInfoMessage("Se seleccionó la separación correctamente."); 
			
		}else {
			addErrorMessage("No se pudo seleccionar la separación");
		}
	}
	
	public void eliminarSeparacionSeleccionada() {
		requerimientoSeparacionSelected = null;
		requerimientoCompraNew.setRequerimientoSeparacion(null); 
		requerimientoCompraNew.setObservacion("");
		requerimientoCompraNew.setPersonaAsesor(null);
		requerimientoCompraNew.setPersonaSupervisor(null);
		requerimientoCompraNew.setCliente(null);
	}
	
	public void iniciarSeparacionesLazy() {

		lstSeparacionesLazy = new LazyDataModel<RequerimientoSeparacion>() {
			private List<RequerimientoSeparacion> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public RequerimientoSeparacion getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (RequerimientoSeparacion lote : datasource) {
                    if (lote.getId() == intRowKey) {
                        return lote;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(RequerimientoSeparacion lote) {
                return String.valueOf(lote.getId());
            }

			@Override
			public List<RequerimientoSeparacion> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
				String manzana="%"+ (filterBy.get("lote.manzana.name")!=null?filterBy.get("lote.manzana.name").getFilterValue().toString().trim().replaceAll(" ", "%"):"")+ "%";
				String numLote="%"+ (filterBy.get("lote.numberLote")!=null?filterBy.get("lote.numberLote").getFilterValue().toString().trim().replaceAll(" ", "%"):"")+ "%";
				String supervisor="%"+ (filterBy.get("personSupervisor.surnames")!=null?filterBy.get("personSupervisor.surnames").getFilterValue().toString().trim().replaceAll(" ", "%"):"")+ "%";
				String asesor="%"+ (filterBy.get("personAsesor.surnames")!=null?filterBy.get("personAsesor.surnames").getFilterValue().toString().trim().replaceAll(" ", "%"):"")+ "%";
				String persona="%"+ (filterBy.get("person.surnames")!=null?filterBy.get("person.surnames").getFilterValue().toString().trim().replaceAll(" ", "%"):"")+ "%";

				
				Sort sort=Sort.by("fecha").descending();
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
				
				Page<RequerimientoSeparacion> pageReqSep= requerimientoSeparacionService.findAllByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonSurnamesLikeAndPersonAsesorSurnamesLikeAndPersonSupervisorSurnamesLike(EstadoRequerimientoSeparacionType.EN_PROCESO.getDescripcion(), navegacionBean.getSucursalLogin(),manzana,numLote, persona, asesor, supervisor, pageable);

                setRowCount((int) pageReqSep.getTotalElements());
                return datasource = pageReqSep.getContent();
            }
		};
	}
	
	public void calculatTotal() {
		BigDecimal total = BigDecimal.ZERO;
		for(DetalleRequerimientoCompra d : lstDetalleRequerimientoCompra) {
			total = total.add(d.getMonto());
		}
		requerimientoCompraNew.setTotal(total);
	}
	
	public void iniciarDatosRequerimiento() {
		requerimientoCompraNew = new RequerimientoCompra();
		requerimientoCompraNew.setTipo("");
		requerimientoCompraNew.setTotal(BigDecimal.ZERO);
		requerimientoCompraNew.setFechaRegistro(new Date());
		
		requerimientoSeparacionSelected = null;
	}
	
	public void iniciarDatosDetalleRequerimiento() {
		detalleRequerimientoNew = new DetalleRequerimientoCompra();
		detalleRequerimientoNew.setMonto(BigDecimal.ZERO);
		detalleRequerimientoNew.setDescripcion("");
		detalleRequerimientoNew.setEstado(true);
		
	}
	
	public void listarDetallesRequemientoCompraSelected() {
		lstDetReqCompraSelected = detalleRequerimientoCompraService.findByRequerimientoCompraAndEstado(requerimientoCompraSelected, true);
		lstIdentificacionesSelected = identificacionEgresoService.findByEstadoAndRequerimientoCompra(true, requerimientoCompraSelected);
		
		if(estado.equals("Depositado")) {
			if(navegacionBean.getUsuarioLogin().isAprobarRequerimientoCompra()) {
				PrimeFaces.current().executeScript("PF('ordenCompraDialog').show();"); 
			}else {
				PrimeFaces.current().executeScript("PF('ordenCompraDialog2').show();"); 
			}
		}else {
			PrimeFaces.current().executeScript("PF('ordenCompraDialog2').show();"); 
		}
	}
	
	public void aprobarRequerimientoCompra() {
		
		requerimientoCompraSelected.setEstado("Aprobado");
		requerimientoCompraSelected.setUsuarioAprueba(navegacionBean.getUsuarioLogin());
		requerimientoCompraSelected.setFechaAprueba(new Date());
		requerimientoCompraService.save(requerimientoCompraSelected);
		addInfoMessage("Se aprobó el requerimiento compra correctamente."); 
		 
	}
	
	public void rechazarRequerimientoCompra() {
		
		requerimientoCompraSelected.setEstado("Rechazado");
		requerimientoCompraSelected.setUsuarioRechaza(navegacionBean.getUsuarioLogin());
		requerimientoCompraSelected.setFechaRechaza(new Date());
		requerimientoCompraService.save(requerimientoCompraSelected);
		addInfoMessage("Se rechazó el requerimiento compra correctamente."); 
		 
	}
	
	public void depositarRequerimientoCompra() {
		
		requerimientoCompraSelected.setEstado("Depositado");
		requerimientoCompraService.save(requerimientoCompraSelected);
		addInfoMessage("Se rechazó el requerimiento compra correctamente."); 
		
	}
	
	public void deleteDetalleTemporal(DetalleRequerimientoCompra detalle) {
		lstDetalleRequerimientoCompra.remove(detalle);
		
		calculatTotal();
		addInfoMessage("Detalle eliminado correctamente.");
	}
	
	public void deleteDetalleReqCompra(DetalleRequerimientoCompra detalle) {
		detalle.setEstado(false);
		detalleRequerimientoCompraService.save(detalle);
		
		listarDetallesRequemientoCompraSelected();
		BigDecimal nuevoTotal = BigDecimal.ZERO;
				
		for(DetalleRequerimientoCompra det : lstDetReqCompraSelected) {
			nuevoTotal = nuevoTotal.add(det.getMonto());
		}
		
		requerimientoCompraSelected.setTotal(nuevoTotal);
		requerimientoCompraService.save(requerimientoCompraSelected);
		
		addInfoMessage("Detalle eliminado correctamente.");
	}
	
	public void iniciarLazy() {

		lstRequerimientoCompraLazy = new LazyDataModel<RequerimientoCompra>() {
			private List<RequerimientoCompra> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public RequerimientoCompra getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (RequerimientoCompra ordenCompra : datasource) {
                    if (ordenCompra.getId() == intRowKey) {
                        return ordenCompra;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(RequerimientoCompra ordenCompra) {
                return String.valueOf(ordenCompra.getId());
            }

			@Override
			public List<RequerimientoCompra> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
				
				String observacion = "%" + (filterBy.get("observacion") != null ? filterBy.get("observacion").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
	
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
               
                Page<RequerimientoCompra> pageOrdenCompra= null;
                fechaIni.setHours(00);
                fechaIni.setMinutes(00);
                fechaIni.setSeconds(00);
                
                fechaFin.setHours(23);
                fechaFin.setMinutes(59);
                fechaFin.setSeconds(59);
                
                if(sucursalFilter == null) {
                	if(navegacionBean.getUsuarioLogin().isAprobarRequerimientoCompra()) {
                    	if(busquedaPersona == null) {
                        	if(busquedaFecha) {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(estado, fechaIni, fechaFin, numero, observacion, pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(estado, identificadoFilter, fechaIni, fechaFin, numero, observacion, pageable);
                                }
                           }else {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndNumeroLikeAndObservacionLike(estado, numero, observacion, pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLike(estado, identificadoFilter, numero, observacion, pageable);
                                }
                           }
                        }else {
                        	if(busquedaFecha) {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(estado, fechaIni, fechaFin, busquedaPersona, numero, observacion, pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(estado, identificadoFilter, fechaIni, fechaFin, busquedaPersona, numero, observacion,  pageable);
                                   }
                              }else {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLike(estado, busquedaPersona, numero, observacion, pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLike(estado, identificadoFilter, busquedaPersona, numero, observacion, pageable);
                                   }
                              }
                        }
                    }else {
                    	if(busquedaPersona == null) {
                        	if(busquedaFecha) {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(estado, fechaIni, fechaFin, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(estado, identificadoFilter, fechaIni, fechaFin, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                }
                           }else {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndNumeroLikeAndObservacionLikeAndUsuario(estado, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuario(estado, identificadoFilter, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                }
                           }
                        }else {
                        	if(busquedaFecha) {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, fechaIni, fechaFin, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, identificadoFilter, fechaIni, fechaFin, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                   }
                              }else {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, identificadoFilter, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), pageable);
                                   }
                              }
                        }
                    }
                }else {
                	//******
                	if(navegacionBean.getUsuarioLogin().isAprobarRequerimientoCompra()) {
                    	if(busquedaPersona == null) {
                        	if(busquedaFecha) {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(estado, fechaIni, fechaFin, numero, observacion, sucursalFilter, pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(estado, identificadoFilter, fechaIni, fechaFin, numero, observacion, sucursalFilter, pageable);
                                }
                           }else {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndNumeroLikeAndObservacionLikeAndSucursal(estado, numero, observacion, sucursalFilter, pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndSucursal(estado, identificadoFilter, numero, observacion, sucursalFilter, pageable);
                                }
                           }
                        }else {
                        	if(busquedaFecha) {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, fechaIni, fechaFin, busquedaPersona, numero, observacion, sucursalFilter, pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, identificadoFilter, fechaIni, fechaFin, busquedaPersona, numero, observacion,  sucursalFilter, pageable);
                                   }
                              }else {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, busquedaPersona, numero, observacion, sucursalFilter, pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, identificadoFilter, busquedaPersona, numero, observacion, sucursalFilter, pageable);
                                   }
                              }
                        }
                    }else {
                    	if(busquedaPersona == null) {
                        	if(busquedaFecha) {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, fechaIni, fechaFin, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, identificadoFilter, fechaIni, fechaFin, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                }
                           }else {
                           	 if(identificadoFilter == null) {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                }else {
                                	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, identificadoFilter, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                }
                           }
                        }else {
                        	if(busquedaFecha) {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, fechaIni, fechaFin, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, identificadoFilter, fechaIni, fechaFin, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                   }
                              }else {
                              	 if(identificadoFilter == null) {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                   }else {
                                   	pageOrdenCompra=requerimientoCompraService.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, identificadoFilter, busquedaPersona, numero, observacion, navegacionBean.getUsuarioLogin(), sucursalFilter, pageable);
                                   }
                              }
                        }
                    }
                	
                }
                
               

				
                setRowCount((int) pageOrdenCompra.getTotalElements());
                return datasource = pageOrdenCompra.getContent();
            }
		};
	}

	public void agregarItem() {
		if(detalleRequerimientoNew.getMonto() == null) {
			addErrorMessage("Ingresar monto.");
			return;
		}else if(detalleRequerimientoNew.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
			addErrorMessage("El monto debe ser mayor a cero");
			return;
		}
		
		if(detalleRequerimientoNew.getDescripcion().equals("")) {
			addErrorMessage("Ingresar descripción.");
			return;
		}
		
		lstDetalleRequerimientoCompra.add(detalleRequerimientoNew);
		calculatTotal();
		addInfoMessage("Item Agregado.");
		PrimeFaces.current().executeScript("PF('detalleDialog').hide();"); 
	}
	
	public void saveRequerimientoCompra() {
		if(requerimientoCompraNew.getTipo().equals("")) {
			addErrorMessage("Seleccionar un tipo.");
			return;
		}
		
		if(requerimientoCompraNew.getObservacion().equals("")) {
			addErrorMessage("Ingresar una observacion.");
			return;
		}
		
		if(lstDetalleRequerimientoCompra.isEmpty()) {
			addErrorMessage("Lista de detalles vacía"); 
			return;
		}
	
			
		requerimientoCompraNew.setFechaRegistro(new Date());
		requerimientoCompraNew.setEstado("Pendiente");
		requerimientoCompraNew.setUsuario(navegacionBean.getUsuarioLogin());
		requerimientoCompraNew.setFechaRegistro(new Date());
		RequerimientoCompra guardar = requerimientoCompraService.save(requerimientoCompraNew, lstDetalleRequerimientoCompra, serieDocumentoReq);
	

		if(guardar!= null) {
			lstDetalleRequerimientoCompra.clear();
//			enviarCorreo("contabilidad@aldasainmobiliaria.com;joanjesusanthony@gmail.com", "PRUEBA DE ENVIO PARA REQUERIMIENTOS DE COMPRA", "Esto es una prueba");
			iniciarDatosRequerimiento();
			addInfoMessage("Requerimiento guardado correctamente.");
			
		}else {
			addErrorMessage("No se pudo guardar el detalle");
		}
		
		
	}

	
	public void enviarCorreo(String destinatario, String asunto, String cuerpo) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.office365.com"); // Servidor SMTP de Outlook para Office 365
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("sistemas@aldasainmobiliaria.com", "2022@@sisinfor");
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("sistemas@aldasainmobiliaria.com"));
            
         // Dividir las direcciones de correo electrónico
            String[] toAddresses = destinatario.split(";");
            InternetAddress[] recipients = new InternetAddress[toAddresses.length];
            for (int i = 0; i < toAddresses.length; i++) {
                recipients[i] = new InternetAddress(toAddresses[i].trim());
            }

            // Establecer destinatarios
            message.setRecipients(Message.RecipientType.TO, recipients);
            
            
            message.setSubject(asunto);
            message.setText(cuerpo);

            Transport.send(message);

            FacesMessage facesMessage = new FacesMessage("Correo enviado con éxito");
            FacesContext.getCurrentInstance().addMessage(null, facesMessage);

        } catch (MessagingException e) {
            FacesMessage facesMessage = new FacesMessage("Error al enviar el correo: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null, facesMessage);
            e.printStackTrace();
        }
    }
	
	public List<Person> completePersonSurnames(String query) {
        List<Person> lista = new ArrayList<>();
        for (Person c : getLstPerson()) {
            if (c.getSurnames().toUpperCase().contains(query.toUpperCase()) || c.getNames().toUpperCase().contains(query.toUpperCase()) || c.getDni().toUpperCase().contains(query.toUpperCase())) {
                lista.add(c);
            }
        }
        return lista;
    }	
	
	public Converter getConversorCuentaBancaria() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	CuentaBancaria c = null;
                    for (CuentaBancaria si : lstCuentaBancaria) {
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
                    return ((CuentaBancaria) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorCategoriaCompra() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	CategoriaCompra c = null;
                    for (CategoriaCompra si : lstCatCompra) {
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
                    return ((CategoriaCompra) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorArea() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Area c = null;
                    for (Area si : lstArea) {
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
                    return ((Area) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorPerson() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                    Person c = null;
                    for (Person si : lstPerson) {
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
                    return ((Person) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorTipoMovimiento() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	TipoMovimiento c = null;
            		for (TipoMovimiento si : lstTipoMovimiento) {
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
                    return ((TipoMovimiento) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorSucursal() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Sucursal c = null;
            		for (Sucursal si : lstSucursales) {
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
                    return ((Sucursal) value).getId() + "";
                }
            }
        };
    }
	

	public LazyDataModel<RequerimientoCompra> getLstRequerimientoCompraLazy() {
		return lstRequerimientoCompraLazy;
	}
	public void setLstRequerimientoCompraLazy(LazyDataModel<RequerimientoCompra> lstRequerimientoCompraLazy) {
		this.lstRequerimientoCompraLazy = lstRequerimientoCompraLazy;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public Date getFecha() {
		return fecha;
	}
	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}
	public String getDescripcionProducto() {
		return descripcionProducto;
	}
	public void setDescripcionProducto(String descripcionProducto) {
		this.descripcionProducto = descripcionProducto;
	}
	public UnidadService getUnidadService() {
		return unidadService;
	}
	public void setUnidadService(UnidadService unidadService) {
		this.unidadService = unidadService;
	}
	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	public DetalleRequerimientoCompraService getDetalleRequerimientoCompraService() {
		return detalleRequerimientoCompraService;
	}
	public void setDetalleRequerimientoCompraService(DetalleRequerimientoCompraService detalleRequerimientoCompraService) {
		this.detalleRequerimientoCompraService = detalleRequerimientoCompraService;
	}
	public RequerimientoCompraService getRequerimientoCompraService() {
		return requerimientoCompraService;
	}
	public void setRequerimientoCompraService(RequerimientoCompraService requerimientoCompraService) {
		this.requerimientoCompraService = requerimientoCompraService;
	}
	public List<DetalleRequerimientoCompra> getLstDetalleRequerimientoCompra() {
		return lstDetalleRequerimientoCompra;
	}
	public void setLstDetalleRequerimientoCompra(List<DetalleRequerimientoCompra> lstDetalleRequerimientoCompra) {
		this.lstDetalleRequerimientoCompra = lstDetalleRequerimientoCompra;
	}
	public RequerimientoCompra getRequerimientoCompraSelected() {
		return requerimientoCompraSelected;
	}
	public void setRequerimientoCompraSelected(RequerimientoCompra requerimientoCompraSelected) {
		this.requerimientoCompraSelected = requerimientoCompraSelected;
	}
	public DetalleRequerimientoCompra getDetalleRequerimientoCompraSelected() {
		return detalleRequerimientoCompraSelected;
	}
	public void setDetalleRequerimientoCompraSelected(DetalleRequerimientoCompra detalleRequerimientoCompraSelected) {
		this.detalleRequerimientoCompraSelected = detalleRequerimientoCompraSelected;
	}
	public SerieDocumentoService getSerieDocumentoService() {
		return serieDocumentoService;
	}
	public void setSerieDocumentoService(SerieDocumentoService serieDocumentoService) {
		this.serieDocumentoService = serieDocumentoService;
	}
	public SerieDocumento getSerieDocumentoReq() {
		return serieDocumentoReq;
	}
	public void setSerieDocumentoReq(SerieDocumento serieDocumentoReq) {
		this.serieDocumentoReq = serieDocumentoReq;
	}
	public DetalleRequerimientoCompra getDetalleRequerimientoNew() {
		return detalleRequerimientoNew;
	}
	public void setDetalleRequerimientoNew(DetalleRequerimientoCompra detalleRequerimientoNew) {
		this.detalleRequerimientoNew = detalleRequerimientoNew;
	}
	public RequerimientoCompra getRequerimientoCompraNew() {
		return requerimientoCompraNew;
	}
	public void setRequerimientoCompraNew(RequerimientoCompra requerimientoCompraNew) {
		this.requerimientoCompraNew = requerimientoCompraNew;
	}
	public RequerimientoSeparacionService getRequerimientoSeparacionService() {
		return requerimientoSeparacionService;
	}
	public void setRequerimientoSeparacionService(RequerimientoSeparacionService requerimientoSeparacionService) {
		this.requerimientoSeparacionService = requerimientoSeparacionService;
	}
	public LazyDataModel<RequerimientoSeparacion> getLstSeparacionesLazy() {
		return lstSeparacionesLazy;
	}
	public void setLstSeparacionesLazy(LazyDataModel<RequerimientoSeparacion> lstSeparacionesLazy) {
		this.lstSeparacionesLazy = lstSeparacionesLazy;
	}
	public RequerimientoSeparacion getRequerimientoSeparacionSelected() {
		return requerimientoSeparacionSelected;
	}
	public void setRequerimientoSeparacionSelected(RequerimientoSeparacion requerimientoSeparacionSelected) {
		this.requerimientoSeparacionSelected = requerimientoSeparacionSelected;
	}
	public EmpleadoService getEmpleadoService() {
		return empleadoService;
	}
	public void setEmpleadoService(EmpleadoService empleadoService) {
		this.empleadoService = empleadoService;
	}
	public ClienteService getClienteService() {
		return clienteService;
	}
	public void setClienteService(ClienteService clienteService) {
		this.clienteService = clienteService;
	}
	public String getNombreLoteSelected() {
		return nombreLoteSelected;
	}
	public void setNombreLoteSelected(String nombreLoteSelected) {
		this.nombreLoteSelected = nombreLoteSelected;
	}
	public LazyDataModel<DetalleMovimientoBancario> getLstDetalleMovimientoBancLazy() {
		return lstDetalleMovimientoBancLazy;
	}
	public void setLstDetalleMovimientoBancLazy(LazyDataModel<DetalleMovimientoBancario> lstDetalleMovimientoBancLazy) {
		this.lstDetalleMovimientoBancLazy = lstDetalleMovimientoBancLazy;
	}
	public String getMesFilter() {
		return mesFilter;
	}
	public void setMesFilter(String mesFilter) {
		this.mesFilter = mesFilter;
	}
	public String getAnioFilter() {
		return anioFilter;
	}
	public void setAnioFilter(String anioFilter) {
		this.anioFilter = anioFilter;
	}
	public CuentaBancaria getCuentaBancariaSelected() {
		return cuentaBancariaSelected;
	}
	public void setCuentaBancariaSelected(CuentaBancaria cuentaBancariaSelected) {
		this.cuentaBancariaSelected = cuentaBancariaSelected;
	}
	public CuentaBancariaService getCuentaBancariaService() {
		return cuentaBancariaService;
	}
	public void setCuentaBancariaService(CuentaBancariaService cuentaBancariaService) {
		this.cuentaBancariaService = cuentaBancariaService;
	}
	public List<CuentaBancaria> getLstCuentaBancaria() {
		return lstCuentaBancaria;
	}
	public void setLstCuentaBancaria(List<CuentaBancaria> lstCuentaBancaria) {
		this.lstCuentaBancaria = lstCuentaBancaria;
	}
	public DetalleMovimientoBancarioService getDetalleMovimientoBancarioService() {
		return detalleMovimientoBancarioService;
	}
	public void setDetalleMovimientoBancarioService(DetalleMovimientoBancarioService detalleMovimientoBancarioService) {
		this.detalleMovimientoBancarioService = detalleMovimientoBancarioService;
	}
	public Date getFechaDetalleFilter() {
		return fechaDetalleFilter;
	}
	public void setFechaDetalleFilter(Date fechaDetalleFilter) {
		this.fechaDetalleFilter = fechaDetalleFilter;
	}
	public DetalleMovimientoBancario getDetalleMovimientoSelected() {
		return detalleMovimientoSelected;
	}
	public void setDetalleMovimientoSelected(DetalleMovimientoBancario detalleMovimientoSelected) {
		this.detalleMovimientoSelected = detalleMovimientoSelected;
	}
	public IdentificacionEgresoService getIdentificacionEgresoService() {
		return identificacionEgresoService;
	}
	public void setIdentificacionEgresoService(IdentificacionEgresoService identificacionEgresoService) {
		this.identificacionEgresoService = identificacionEgresoService;
	}
	public List<IdentificacionEgreso> getLstIdentificacionesSelected() {
		return lstIdentificacionesSelected;
	}
	public void setLstIdentificacionesSelected(List<IdentificacionEgreso> lstIdentificacionesSelected) {
		this.lstIdentificacionesSelected = lstIdentificacionesSelected;
	}
	public String getObsDetMovimiento() {
		return obsDetMovimiento;
	}
	public void setObsDetMovimiento(String obsDetMovimiento) {
		this.obsDetMovimiento = obsDetMovimiento;
	}
	public BigDecimal getMontoIdentificar() {
		return montoIdentificar;
	}
	public void setMontoIdentificar(BigDecimal montoIdentificar) {
		this.montoIdentificar = montoIdentificar;
	}
	public List<DetalleRequerimientoCompra> getLstDetReqCompraSelected() {
		return lstDetReqCompraSelected;
	}
	public void setLstDetReqCompraSelected(List<DetalleRequerimientoCompra> lstDetReqCompraSelected) {
		this.lstDetReqCompraSelected = lstDetReqCompraSelected;
	}
	public IdentificacionEgreso getIdentificacionEgresoSelected() {
		return identificacionEgresoSelected;
	}
	public void setIdentificacionEgresoSelected(IdentificacionEgreso identificacionEgresoSelected) {
		this.identificacionEgresoSelected = identificacionEgresoSelected;
	}
	public Boolean getIdentificadoFilter() {
		return identificadoFilter;
	}
	public void setIdentificadoFilter(Boolean identificadoFilter) {
		this.identificadoFilter = identificadoFilter;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public Date getFechaIni() {
		return fechaIni;
	}
	public void setFechaIni(Date fechaIni) {
		this.fechaIni = fechaIni;
	}
	public Date getFechaFin() {
		return fechaFin;
	}
	public void setFechaFin(Date fechaFin) {
		this.fechaFin = fechaFin;
	}
	public boolean isBusquedaFecha() {
		return busquedaFecha;
	}
	public void setBusquedaFecha(boolean busquedaFecha) {
		this.busquedaFecha = busquedaFecha;
	}
	public CategoriaCompraService getCategoriaCompraService() {
		return categoriaCompraService;
	}
	public void setCategoriaCompraService(CategoriaCompraService categoriaCompraService) {
		this.categoriaCompraService = categoriaCompraService;
	}
	public List<CategoriaCompra> getLstCatCompra() {
		return lstCatCompra;
	}
	public void setLstCatCompra(List<CategoriaCompra> lstCatCompra) {
		this.lstCatCompra = lstCatCompra;
	}
	public AreaService getAreaService() {
		return areaService;
	}
	public void setAreaService(AreaService areaService) {
		this.areaService = areaService;
	}
	public List<Area> getLstArea() {
		return lstArea;
	}
	public void setLstArea(List<Area> lstArea) {
		this.lstArea = lstArea;
	}
	public PersonService getPersonService() {
		return personService;
	}
	public void setPersonService(PersonService personService) {
		this.personService = personService;
	}
	public List<Person> getLstPerson() {
		return lstPerson;
	}
	public void setLstPerson(List<Person> lstPerson) {
		this.lstPerson = lstPerson;
	}
	public Person getBusquedaPersona() {
		return busquedaPersona;
	}
	public void setBusquedaPersona(Person busquedaPersona) {
		this.busquedaPersona = busquedaPersona;
	}
	public Person getPersonaDestino() {
		return personaDestino;
	}
	public void setPersonaDestino(Person personaDestino) {
		this.personaDestino = personaDestino;
	}
	public TipoMovimiento getTipoMovimiento() {
		return tipoMovimiento;
	}
	public void setTipoMovimiento(TipoMovimiento tipoMovimiento) {
		this.tipoMovimiento = tipoMovimiento;
	}
	public TipoMovimientoService getTipoMovimientoService() {
		return tipoMovimientoService;
	}
	public void setTipoMovimientoService(TipoMovimientoService tipoMovimientoService) {
		this.tipoMovimientoService = tipoMovimientoService;
	}
	public List<TipoMovimiento> getLstTipoMovimiento() {
		return lstTipoMovimiento;
	}
	public void setLstTipoMovimiento(List<TipoMovimiento> lstTipoMovimiento) {
		this.lstTipoMovimiento = lstTipoMovimiento;
	}
	public SucursalService getSucursalService() {
		return sucursalService;
	}
	public void setSucursalService(SucursalService sucursalService) {
		this.sucursalService = sucursalService;
	}
	public List<Sucursal> getLstSucursales() {
		return lstSucursales;
	}
	public void setLstSucursales(List<Sucursal> lstSucursales) {
		this.lstSucursales = lstSucursales;
	}
	public Sucursal getSucursalFilter() {
		return sucursalFilter;
	}
	public void setSucursalFilter(Sucursal sucursalFilter) {
		this.sucursalFilter = sucursalFilter;
	}
	
	
}
