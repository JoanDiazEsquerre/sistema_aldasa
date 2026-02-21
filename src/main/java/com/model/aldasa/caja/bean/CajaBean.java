package com.model.aldasa.caja.bean;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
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
import org.primefaces.event.CellEditEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.StreamedContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.caja.jrdatasource.DataSourceMovimientoArqueoCaja;
import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.Asistencia;
import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.DetalleCaja;
import com.model.aldasa.entity.DetalleDocumentoVenta;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.MovimientoArqueoCaja;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.reporteBo.ReportGenBo;
import com.model.aldasa.service.ArqueoCajaService;
import com.model.aldasa.service.CajaService;
import com.model.aldasa.service.DetalleCajaService;
import com.model.aldasa.service.MovimientoArqueoCajaService;
import com.model.aldasa.service.PersonService;
import com.model.aldasa.service.UsuarioService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.TipoMovimientoArqueoCaja;
import com.model.aldasa.util.UtilXls;
import com.model.aldasa.ventas.jrdatasource.DataSourceDocumentoVenta;

@ManagedBean
@ViewScoped
public class CajaBean extends BaseBean {
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	@ManagedProperty(value = "#{cajaService}")
	private CajaService cajaService;
	
	@ManagedProperty(value = "#{detalleCajaService}")
	private DetalleCajaService detalleCajaService;
	
	@ManagedProperty(value = "#{arqueoCajaService}")
	private ArqueoCajaService arqueoCajaService;
	
	@ManagedProperty(value = "#{movimientoArqueoCajaService}")
	private MovimientoArqueoCajaService movimientoArqueoCajaService;
	
	@ManagedProperty(value = "#{usuarioService}")
	private UsuarioService usuarioService;
	
	@ManagedProperty(value = "#{personService}")
	private PersonService personService;
	
	@ManagedProperty(value = "#{reportGenBo}")
	private ReportGenBo reportGenBo;
	

	private LazyDataModel<Caja> lstCajaLazy;
	private LazyDataModel<Caja> lstCajaAbiertasLazy;
	private LazyDataModel<ArqueoCaja> lstArqueoLazy;
	
	private List<DetalleCaja> lstDetalleCajaSelected, lstDetalleCajaSelectedDescarga;
	private List<Usuario> lstUsuarios;
	private List<MovimientoArqueoCaja> lstIngresosDia, lstGastosDia, lstEfectivoTransito, lstValesPendientes;
	private List<MovimientoArqueoCaja> lstIngresosDiaSelected, lstGastosDiaSelected, lstEfectivoTransitoSelected, lstValesPendientesSelected;

	private List<Person> lstPersonas;
	
	private Caja cajaSelected, cajaAbiertaSelected;
	private DetalleCaja detalleCajaSelected;
	private DetalleCaja newDetalleCajaSelected;
	private Date fechaDescarga;
	private ArqueoCaja arqueoSelected, arqueoCajaTemporal;
	
	
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
	SimpleDateFormat sdfFull = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	SimpleDateFormat sdfYear = new SimpleDateFormat("yyyy");
	SimpleDateFormat sdfH = new SimpleDateFormat("hh:mm:ss a");
	private StreamedContent fileDes;
	
	private String nombreArchivo = "Detalle Caja.xlsx";
	private String nombreCaja, fechaInicioTexto;
	private boolean bloqueo;
	private BigDecimal totalDinero = BigDecimal.ZERO;
	private BigDecimal totalDineroSelected = BigDecimal.ZERO;

	private DataSourceMovimientoArqueoCaja dt;
	private Map<String, Object> parametros;
	
	
	@PostConstruct
	public void init() {
		
		iniciarLazy();
		iniciarArqueoLazy();
		iniciarCajaAbiertaLazy();
		fechaDescarga = new Date();
		lstUsuarios = usuarioService.findByStatus(true);
		lstPersonas = personService.findByStatusOrderBySurnames(true);
		
		iniciarDatosArqueoTemporal();
	}
	
	public void pdfDocumentoPdf() {

    	dt = new DataSourceMovimientoArqueoCaja();
    	BigDecimal totalIngreso = BigDecimal.ZERO;
    	BigDecimal totalGasto = BigDecimal.ZERO;
    	BigDecimal totalEfectivoTransito = BigDecimal.ZERO;
    	BigDecimal totalValePendiente = BigDecimal.ZERO;
    	
        
    	for (MovimientoArqueoCaja m : lstIngresosDiaSelected) {
    		totalIngreso = totalIngreso.add(m.getMonto());
            dt.addResumenDetalle(m);
        }
    	
    	for (MovimientoArqueoCaja m : lstGastosDiaSelected) {
    		totalGasto = totalGasto.add(m.getMonto());
            dt.addResumenDetalle(m);
        }
    	
    	for (MovimientoArqueoCaja m : lstEfectivoTransitoSelected) {
    		totalEfectivoTransito = totalEfectivoTransito.add(m.getMonto());
            dt.addResumenDetalle(m);
        }
    	
    	for (MovimientoArqueoCaja m : lstValesPendientesSelected) {
    		totalValePendiente = totalValePendiente.add(m.getMonto());
            dt.addResumenDetalle(m);
        }
    	
    	
    	BigDecimal bill200 = BigDecimal.valueOf(200).multiply(BigDecimal.valueOf(arqueoSelected.getBillete200()));
		BigDecimal bill100 = BigDecimal.valueOf(100).multiply(BigDecimal.valueOf(arqueoSelected.getBillete100()));
		BigDecimal bill50 = BigDecimal.valueOf(50).multiply(BigDecimal.valueOf(arqueoSelected.getBillete50()));
		BigDecimal bill20 = BigDecimal.valueOf(20).multiply(BigDecimal.valueOf(arqueoSelected.getBillete20()));
		BigDecimal bill10 = BigDecimal.valueOf(10).multiply(BigDecimal.valueOf(arqueoSelected.getBillete10()));

		BigDecimal mon5 = BigDecimal.valueOf(5).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda5()));
		BigDecimal mon2 = BigDecimal.valueOf(2).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda2()));
		BigDecimal mon1 = BigDecimal.valueOf(1).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda1()));
		BigDecimal mon050 = BigDecimal.valueOf(0.50).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda050()));
		BigDecimal mon020 = BigDecimal.valueOf(0.20).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda020()));
		BigDecimal mon010 = BigDecimal.valueOf(0.10).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda010()));
    	
    	
        parametros = new HashMap<String, Object>();
        
        parametros.put("RUTAIMAGEN", getRutaGrafico(navegacionBean.getRutaLogo()));
        
        parametros.put("NUM_ARQUEO", arqueoSelected.getNumero()); 
        parametros.put("FECHA_ARQUEO", sdf.format(arqueoSelected.getFechaInicio()));
        parametros.put("RESPONSABLE", arqueoSelected.getUsuarioResponsable().getPerson().getSurnames()+" "+arqueoSelected.getUsuarioResponsable().getPerson().getNames());
        parametros.put("LUGAR", arqueoSelected.getLugar());
        parametros.put("HORA_INICIO", sdfH.format(arqueoSelected.getFechaInicio()));
        parametros.put("HORA_FIN", sdfH.format(arqueoSelected.getFechaFin()));
        parametros.put("SALDO_INICIAL", arqueoSelected.getSaldoInicial());
        parametros.put("AUDITOR", arqueoSelected.getUsuarioAuditor().getPerson().getSurnames()+" "+arqueoSelected.getUsuarioAuditor().getPerson().getNames());
        parametros.put("TOTAL_INGRESO", totalIngreso);
        parametros.put("TOTAL_GASTO", totalGasto);
        parametros.put("TOTAL_EFECTIVO", totalEfectivoTransito);
        parametros.put("TOTAL_VALES", totalValePendiente);
        parametros.put("SALDO_FINAL", arqueoSelected.getSaldoFinal());
        parametros.put("BILLETE_200", arqueoSelected.getBillete200());
        parametros.put("BILLETE_100", arqueoSelected.getBillete100());
        parametros.put("BILLETE_50", arqueoSelected.getBillete50());
        parametros.put("BILLETE_20", arqueoSelected.getBillete20());
        parametros.put("BILLETE_10", arqueoSelected.getBillete10());
        parametros.put("TOTAL_BILLETE_200", bill200);
        parametros.put("TOTAL_BILLETE_100", bill100);
        parametros.put("TOTAL_BILLETE_50", bill50);
        parametros.put("TOTAL_BILLETE_20", bill20);
        parametros.put("TOTAL_BILLETE_10", bill10);
        parametros.put("TOTAL_BILLETE", bill200.add(bill100).add(bill50).add(bill20).add(bill10));
        parametros.put("MONEDA_5", arqueoSelected.getMoneda5());
        parametros.put("MONEDA_2", arqueoSelected.getMoneda2());
        parametros.put("MONEDA_1", arqueoSelected.getMoneda1());
        parametros.put("MONEDA_050", arqueoSelected.getMoneda050());
        parametros.put("MONEDA_020", arqueoSelected.getMoneda020());
        parametros.put("MONEDA_010", arqueoSelected.getMoneda010());
        parametros.put("TOTAL_MONEDA_5", mon5);
        parametros.put("TOTAL_MONEDA_2", mon2);
        parametros.put("TOTAL_MONEDA_1", mon1);
        parametros.put("TOTAL_MONEDA_050", mon050);
        parametros.put("TOTAL_MONEDA_020", mon020);
        parametros.put("TOTAL_MONEDA_010", mon010);
        parametros.put("TOTAL_MONEDA", mon5.add(mon2).add(mon1).add(mon050).add(mon020).add(mon010)); 
        parametros.put("TOTAL_DINERO_EFECTIVO", totalDineroSelected);
        parametros.put("DIFERENCIA", arqueoSelected.getDiferencia());

        
        
        
        
        
 
        parametros.put("RUTAIMAGEN", getRutaGrafico(navegacionBean.getRutaLogo()));
        
        String path = "secured/view/modulos/caja/reportes/jasper/repArqueoCaja.jasper"; 
        reportGenBo.exportByFormatNotConnectDb(dt, path, "pdf", parametros, "ARQUEO DE CAJA" , "");
        dt = null;
        parametros = null;
        
        
        // Eliminar el archivo PDF después de la descarga
        File pdfFile = new File("/opt/tomcat9/webapps/aldasa/ARQUEO DE CAJA.pdf");
//            File pdfFile = new File("D:\\PROYECTOS\\PROYECTO ALDASA\\sistema_aldasa\\src\\main\\webapp\\DOCUMENTO_" + imagenSelected.getDocumentoVenta().getSerie() + "-" + imagenSelected.getDocumentoVenta().getNumero() + ".pdf");
        if (pdfFile.exists()) {
            if (pdfFile.delete()) {
                System.out.println("Archivo PDF eliminado correctamente.");
            } else {
                System.out.println("No se pudo eliminar el archivo PDF.");
            }
        } else {
            System.out.println("El archivo PDF no existe.");
        }
       

        
    }
	
	public void abrirDetalleArqueoCajaSelected() {
		lstIngresosDiaSelected = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.INGRESO.getName(), arqueoSelected);
		lstGastosDiaSelected = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.GASTO.getName(), arqueoSelected);
		lstEfectivoTransitoSelected = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.EFECTIVO_TRANSITO.getName(), arqueoSelected);
		lstValesPendientesSelected = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.VALE_PENDIENTE.getName(), arqueoSelected);
		
		totalDineroSelected = BigDecimal.ZERO;
		calcularTotalesDineroArqueoSelected();
	}
	
	public void terminarArqueoCaja() {
		int numCorrelativo = arqueoCajaService.contadorArqueo(navegacionBean.getSucursalLogin().getId(), Integer.parseInt(sdfYear.format(new Date())))+1; 
		arqueoCajaTemporal.setNumero(numCorrelativo+" - ARQ"+sdfYear.format(new Date()));
		arqueoCajaTemporal.setTemporal(false);
		arqueoCajaTemporal.setFechaFin(new Date());
		saveArqueoTemporal();
		
		arqueoCajaTemporal = null;
		
		iniciarDatosArqueoTemporal();
		
		addInfoMessage("Se terminó el arqueo de caja correctamente.");
	}
	
	public void eliminarMovimientoArqueoIngreso(int index) {
		MovimientoArqueoCaja m = lstIngresosDia.get(index);
		if(m.getId()!= null) {
			m.setEstado(false);
			movimientoArqueoCajaService.save(m);
		}
		
		lstIngresosDia.remove(index);
		actualizarSaldoFinalArqueo();
		
		addInfoMessage("Movimiento eliminado");
		
	}
	
	public void eliminarMovimientoArqueoGasto(int index) {
		MovimientoArqueoCaja m = lstGastosDia.get(index);
		if(m.getId()!= null) {
			m.setEstado(false);
			movimientoArqueoCajaService.save(m);
		}
		
		lstGastosDia.remove(index);
		actualizarSaldoFinalArqueo();
		
		addInfoMessage("Movimiento eliminado");
		
	}
	
	public void eliminarMovimientoArqueoEfectivo(int index) {
		MovimientoArqueoCaja m = lstEfectivoTransito.get(index);
		if(m.getId()!= null) {
			m.setEstado(false);
			movimientoArqueoCajaService.save(m);
		}
		
		lstEfectivoTransito.remove(index);
		actualizarSaldoFinalArqueo();
		
		addInfoMessage("Movimiento eliminado");
		
	}
	
	public void eliminarMovimientoArqueoVale(int index) {
		MovimientoArqueoCaja m = lstValesPendientes.get(index);
		if(m.getId()!= null) {
			m.setEstado(false);
			movimientoArqueoCajaService.save(m);
		}
		
		lstValesPendientes.remove(index);
		actualizarSaldoFinalArqueo();
		
		addInfoMessage("Movimiento eliminado");
		
	}
	
	public void actualizarSaldoFinalArqueo() {
		BigDecimal totalIngreso = BigDecimal.ZERO;
		BigDecimal totalGasto = BigDecimal.ZERO;
		BigDecimal totalEfectivo = BigDecimal.ZERO;
		BigDecimal totalVale = BigDecimal.ZERO;
		
		for(MovimientoArqueoCaja m : lstIngresosDia) {
			totalIngreso = totalIngreso.add(m.getMonto());
		}
		for(MovimientoArqueoCaja m : lstGastosDia) {
			totalGasto = totalGasto.add(m.getMonto());
		}
		for(MovimientoArqueoCaja m : lstEfectivoTransito) {
			totalEfectivo = totalEfectivo.add(m.getMonto());
		}
		for(MovimientoArqueoCaja m : lstValesPendientes) {
			totalVale = totalVale.add(m.getMonto());
		}	
		
		arqueoCajaTemporal.setSaldoFinal(arqueoCajaTemporal.getSaldoInicial().add(totalIngreso).add(totalEfectivo).subtract(totalGasto).subtract(totalVale)); 
		arqueoCajaTemporal.setDiferencia(totalDinero.subtract(arqueoCajaTemporal.getSaldoFinal()));
	}
	
	public void agregarMovimientoArqueoCaja(String tipo) {
		MovimientoArqueoCaja m = new MovimientoArqueoCaja(); 
		m.setEstado(true);
		m.setFecha(new Date());
		m.setMonto(BigDecimal.ZERO);
		
		
		if(tipo.equals("INGRESO")) {
			m.setTipo(TipoMovimientoArqueoCaja.INGRESO.getName());
			lstIngresosDia.add(m);
		}else if(tipo.equals("GASTO")) {
			m.setTipo(TipoMovimientoArqueoCaja.GASTO.getName());
			lstGastosDia.add(m);
		}else if(tipo.equals("EFECTIVO")) {
			m.setTipo(TipoMovimientoArqueoCaja.EFECTIVO_TRANSITO.getName());
			lstEfectivoTransito.add(m);
		}else {
			m.setTipo(TipoMovimientoArqueoCaja.VALE_PENDIENTE.getName());
			lstValesPendientes.add(m);
		}
	}
	
	public void seleccionarCajaAbierta() {
		nombreCaja = cajaAbiertaSelected.getNumero();
	}
	
	public void iniciarArqueo() {
		if(cajaAbiertaSelected == null) {
			addErrorMessage("Debes seleccionar una caja abierta.");
			return;
		}
		
		arqueoCajaTemporal = new ArqueoCaja();
		arqueoCajaTemporal.setCaja(cajaAbiertaSelected);
		arqueoCajaTemporal.setNumero("");
		arqueoCajaTemporal.setEstado(true);
		arqueoCajaTemporal.setFechaInicio(new Date());
		arqueoCajaTemporal.setLugar("");
		arqueoCajaTemporal.setSaldoInicial(cajaAbiertaSelected.getMontoFinalEfectivo());
		arqueoCajaTemporal.setSaldoFinal(cajaAbiertaSelected.getMontoFinalEfectivo());
		arqueoCajaTemporal.setBillete200(0);
		arqueoCajaTemporal.setBillete100(0);
		arqueoCajaTemporal.setBillete50(0);
		arqueoCajaTemporal.setBillete20(0);
		arqueoCajaTemporal.setBillete10(0);
		arqueoCajaTemporal.setMoneda5(0);
		arqueoCajaTemporal.setMoneda2(0);
		arqueoCajaTemporal.setMoneda1(0);
		arqueoCajaTemporal.setMoneda050(0);
		arqueoCajaTemporal.setMoneda020(0);
		arqueoCajaTemporal.setMoneda010(0);
		arqueoCajaTemporal.setDiferencia(BigDecimal.ZERO.subtract(arqueoCajaTemporal.getSaldoFinal()));
		arqueoCajaTemporal.setTemporal(true);
		
		
		bloqueo = false;
		fechaInicioTexto = convertirHoraFull(arqueoCajaTemporal.getFechaInicio());
		
		arqueoCajaService.save(arqueoCajaTemporal);
		addInfoMessage("Se inició el arqueo de caja.");
		
	}
	
	public void saveArqueoTemporal() {
		arqueoCajaService.save(arqueoCajaTemporal);
		for(MovimientoArqueoCaja m : lstIngresosDia) {
			m.setArqueoCaja(arqueoCajaTemporal);
			movimientoArqueoCajaService.save(m);
		}
		for(MovimientoArqueoCaja m : lstGastosDia) {
			m.setArqueoCaja(arqueoCajaTemporal);
			movimientoArqueoCajaService.save(m);
		}
		for(MovimientoArqueoCaja m : lstEfectivoTransito) {
			m.setArqueoCaja(arqueoCajaTemporal);
			movimientoArqueoCajaService.save(m);
		}
		for(MovimientoArqueoCaja m : lstValesPendientes) {
			m.setArqueoCaja(arqueoCajaTemporal);
			movimientoArqueoCajaService.save(m);
		}
		addInfoMessage("Se guardó el arqueo de caja temporalmente");
	}
	
	public void cancelarArqueoCaja() {
		arqueoCajaTemporal.setEstado(false);
		arqueoCajaService.save(arqueoCajaTemporal);
		iniciarDatosArqueoTemporal();
		cajaAbiertaSelected= null;
		fechaInicioTexto = "";
		addInfoMessage("Se canceló correctamente el arqueo de caja.");
	}
	
	public void iniciarDatosArqueoTemporal() {
		arqueoCajaTemporal = arqueoCajaService.findByCajaSucursalAndTemporalAndEstado(navegacionBean.getSucursalLogin(), true, true);
		totalDinero = BigDecimal.ZERO;
		if(arqueoCajaTemporal != null) {
			cajaAbiertaSelected = arqueoCajaTemporal.getCaja();
			nombreCaja = arqueoCajaTemporal.getCaja().getNumero();
			fechaInicioTexto = convertirHoraFull(arqueoCajaTemporal.getFechaInicio());
			calcularTotalesDineroArqueo();
			bloqueo = false;
			
			lstIngresosDia = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.INGRESO.getName(), arqueoCajaTemporal);
			lstGastosDia = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.GASTO.getName(), arqueoCajaTemporal);
			lstEfectivoTransito = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.EFECTIVO_TRANSITO.getName(), arqueoCajaTemporal);
			lstValesPendientes = movimientoArqueoCajaService.findByEstadoAndTipoAndArqueoCaja(true, TipoMovimientoArqueoCaja.VALE_PENDIENTE.getName(), arqueoCajaTemporal);
		}else {
			bloqueo = true;
			cajaAbiertaSelected = null;
			
			lstIngresosDia = new ArrayList<>();
			lstGastosDia = new ArrayList<>();
			lstEfectivoTransito = new ArrayList<>();
			lstValesPendientes = new ArrayList<>();
		}
		
		
		
	}
	
	public void calcularTotalesDineroArqueo() {
		if(arqueoCajaTemporal == null) {
			totalDinero = BigDecimal.ZERO;
		}else {
			BigDecimal bill200 = BigDecimal.valueOf(200).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getBillete200()));
			BigDecimal bill100 = BigDecimal.valueOf(100).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getBillete100()));
			BigDecimal bill50 = BigDecimal.valueOf(50).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getBillete50()));
			BigDecimal bill20 = BigDecimal.valueOf(20).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getBillete20()));
			BigDecimal bill10 = BigDecimal.valueOf(10).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getBillete10()));

			BigDecimal mon5 = BigDecimal.valueOf(5).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getMoneda5()));
			BigDecimal mon2 = BigDecimal.valueOf(2).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getMoneda2()));
			BigDecimal mon1 = BigDecimal.valueOf(1).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getMoneda1()));
			BigDecimal mon050 = BigDecimal.valueOf(0.50).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getMoneda050()));
			BigDecimal mon020 = BigDecimal.valueOf(0.20).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getMoneda020()));
			BigDecimal mon010 = BigDecimal.valueOf(0.10).multiply(BigDecimal.valueOf(arqueoCajaTemporal.getMoneda010()));
			
			
			totalDinero = bill200.add(bill100).add(bill50).add(bill20).add(bill10).add(mon5).add(mon2).add(mon1).add(mon050).add(mon020).add(mon010);
			arqueoCajaTemporal.setDiferencia(totalDinero.subtract(arqueoCajaTemporal.getSaldoFinal()));
		}
	}
	
	public void calcularTotalesDineroArqueoSelected() {		
		BigDecimal bill200 = BigDecimal.valueOf(200).multiply(BigDecimal.valueOf(arqueoSelected.getBillete200()));
		BigDecimal bill100 = BigDecimal.valueOf(100).multiply(BigDecimal.valueOf(arqueoSelected.getBillete100()));
		BigDecimal bill50 = BigDecimal.valueOf(50).multiply(BigDecimal.valueOf(arqueoSelected.getBillete50()));
		BigDecimal bill20 = BigDecimal.valueOf(20).multiply(BigDecimal.valueOf(arqueoSelected.getBillete20()));
		BigDecimal bill10 = BigDecimal.valueOf(10).multiply(BigDecimal.valueOf(arqueoSelected.getBillete10()));

		BigDecimal mon5 = BigDecimal.valueOf(5).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda5()));
		BigDecimal mon2 = BigDecimal.valueOf(2).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda2()));
		BigDecimal mon1 = BigDecimal.valueOf(1).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda1()));
		BigDecimal mon050 = BigDecimal.valueOf(0.50).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda050()));
		BigDecimal mon020 = BigDecimal.valueOf(0.20).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda020()));
		BigDecimal mon010 = BigDecimal.valueOf(0.10).multiply(BigDecimal.valueOf(arqueoSelected.getMoneda010()));
		
		
		totalDineroSelected = bill200.add(bill100).add(bill50).add(bill20).add(bill10).add(mon5).add(mon2).add(mon1).add(mon050).add(mon020).add(mon010);
		
	}
	
	
	
	public void eliminarCajaAbiertaSelected() {
		if(arqueoCajaTemporal.getId() != null) {
			addErrorMessage("Ya se inició el arque de caja.");
			return;
		}
		cajaAbiertaSelected = null;
		nombreCaja = "";
	}
	
	public void editarCorrelativo(DetalleCaja detalle) {
		if(detalle.getCorrelativo()!=null) {
			detalleCajaService.save(detalle);
			
            addInfoMessage("Se cambió el correlativo correctamente.");
		}
	}
	
	public void editarSustentoContable(DetalleCaja detalle) {
		if(detalle.getSustentoContable()!=null) {
			detalleCajaService.save(detalle);
			
            addInfoMessage("Se cambió el sustento contable correctamente.");
		}
	}
	
	public void editarDescripcion(DetalleCaja detalle) {
		if(detalle.getDescripcion()!=null) {
			detalleCajaService.save(detalle);
			
            addInfoMessage("Se cambió la descripción correctamente.");
		}
	}
	
	public void deleteDetalleCaja() {
			newDetalleCajaSelected.setEstado(false);
			detalleCajaService.save(newDetalleCajaSelected);
			
			
			listarDetallesCajaSelected();
			
			cajaService.save(cajaSelected, lstDetalleCajaSelected);
			addInfoMessage("Detalle Eliminado.");
	
	}
	
	public void procesarExcelReporteContable() {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Detalle Caja");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
	
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSubFecha = rowSubTitulo.createCell(0);cellSubFecha.setCellValue("FECHA");cellSubFecha.setCellStyle(styleTitulo);
		Cell cellSubEmpleado = rowSubTitulo.createCell(1);cellSubEmpleado.setCellValue("NÚMERO DE COMPROBANTE");cellSubEmpleado.setCellStyle(styleTitulo);
		Cell cellSubEntrada1 = rowSubTitulo.createCell(2);cellSubEntrada1.setCellValue("INGRESO");cellSubEntrada1.setCellStyle(styleTitulo);
		Cell cellSubSalida1 = rowSubTitulo.createCell(3);cellSubSalida1.setCellValue("EGRESO");cellSubSalida1.setCellStyle(styleTitulo);
		Cell cellSubEntrada2 = rowSubTitulo.createCell(4);cellSubEntrada2.setCellValue("SALDO");cellSubEntrada2.setCellStyle(styleTitulo);
		
		int index = 2;
		
		BigDecimal saldoAnterior = cajaSelected.getMontoInicioEfectivo();
		Row rowDetail = sheet.createRow(1);
		Cell cellfecha = rowDetail.createCell(0);cellfecha.setCellValue("");cellfecha.setCellStyle(styleTitulo);
		Cell celldesc = rowDetail.createCell(1);celldesc.setCellValue("SALDO ANTERIOR");celldesc.setCellStyle(styleTitulo);
		Cell cellI0 = rowDetail.createCell(2);cellI0.setCellValue("");cellI0.setCellStyle(styleTitulo);
		Cell cellE0 = rowDetail.createCell(3);cellE0.setCellValue("");cellE0.setCellStyle(styleTitulo);
		Cell cellmonto = rowDetail.createCell(4);cellmonto.setCellValue(saldoAnterior +"");cellmonto.setCellStyle(styleTitulo);
		
		if (!lstDetalleCajaSelectedDescarga.isEmpty()) {
			for (int i = 0; i< lstDetalleCajaSelectedDescarga.size();i++) {	
				DetalleCaja detalle = lstDetalleCajaSelectedDescarga.get(i);
				
				Row rowDetalle = sheet.createRow(index);
				Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(sdf.format(detalle.getFecha()));cellfechah.setCellStyle(styleBorder);
				Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue(detalle.getSustentoContable()+" / "+detalle.getCorrelativo());cellDesc.setCellStyle(styleBorder);
				Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue(detalle.getTipoMovimiento().equals("Ingreso") ? detalle.getMonto()+"" : "");cellIngreso.setCellStyle(styleBorder);
				Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue(detalle.getTipoMovimiento().equals("Egreso") ? detalle.getMonto()+"" : "");cellEgreso.setCellStyle(styleBorder);
				
				if(detalle.getTipoMovimiento().equals("Ingreso")) {
					saldoAnterior = saldoAnterior.add(detalle.getMonto());
					Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior +"");cellE1.setCellStyle(styleBorder);
				}else {
					saldoAnterior = saldoAnterior.subtract(detalle.getMonto());
					Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleBorder);
				}
				index++;
			}
		}
		
		Row rowDetalle = sheet.createRow(index);
		Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(sdf.format(lstDetalleCajaSelectedDescarga.get(lstDetalleCajaSelected.size()-1).getFecha()));cellfechah.setCellStyle(styleTitulo);
		Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue("SALDO FINAL");cellDesc.setCellStyle(styleTitulo);
		Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue("");cellIngreso.setCellStyle(styleTitulo);
		Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue("");cellEgreso.setCellStyle(styleTitulo);
		Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleTitulo);
		
		for (int j = 0; j <= 4; j++) {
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

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	
	public void procesarExcel() {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Detalle Caja");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
	
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSubFecha = rowSubTitulo.createCell(0);cellSubFecha.setCellValue("FECHA");cellSubFecha.setCellStyle(styleTitulo);
		Cell cellSubEmpleado = rowSubTitulo.createCell(1);cellSubEmpleado.setCellValue("DESCRIPCION");cellSubEmpleado.setCellStyle(styleTitulo);
		Cell cellSubEntrada1 = rowSubTitulo.createCell(2);cellSubEntrada1.setCellValue("INGRESO");cellSubEntrada1.setCellStyle(styleTitulo);
		Cell cellSubSalida1 = rowSubTitulo.createCell(3);cellSubSalida1.setCellValue("EGRESO");cellSubSalida1.setCellStyle(styleTitulo);
		Cell cellSubEntrada2 = rowSubTitulo.createCell(4);cellSubEntrada2.setCellValue("SALDO");cellSubEntrada2.setCellStyle(styleTitulo);
		
		int index = 2;
		
		BigDecimal saldoAnterior = cajaSelected.getMontoInicioEfectivo();
		Row rowDetail = sheet.createRow(1);
		Cell cellfecha = rowDetail.createCell(0);cellfecha.setCellValue("");cellfecha.setCellStyle(styleTitulo);
		Cell celldesc = rowDetail.createCell(1);celldesc.setCellValue("SALDO ANTERIOR");celldesc.setCellStyle(styleTitulo);
		Cell cellI0 = rowDetail.createCell(2);cellI0.setCellValue("");cellI0.setCellStyle(styleTitulo);
		Cell cellE0 = rowDetail.createCell(3);cellE0.setCellValue("");cellE0.setCellStyle(styleTitulo);
		Cell cellmonto = rowDetail.createCell(4);cellmonto.setCellValue(saldoAnterior +"");cellmonto.setCellStyle(styleTitulo);
		
		if (!lstDetalleCajaSelectedDescarga.isEmpty()) {
			for (int i = 0; i< lstDetalleCajaSelectedDescarga.size();i++) {	
				DetalleCaja detalle = lstDetalleCajaSelectedDescarga.get(i);
				
				if(i!=0) {
					String fechaAnterior = sdf.format(lstDetalleCajaSelectedDescarga.get(i-1).getFecha());
					String fechaActual = sdf.format(lstDetalleCajaSelectedDescarga.get(i).getFecha());
					
					if(!fechaAnterior.equals(fechaActual)) {
						Row rowDetalle = sheet.createRow(index);
						Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(fechaAnterior);cellfechah.setCellStyle(styleTitulo);
						Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue("SALDO FINAL");cellDesc.setCellStyle(styleTitulo);
						Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue("");cellIngreso.setCellStyle(styleTitulo);
						Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue("");cellEgreso.setCellStyle(styleTitulo);
						Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleTitulo);
						index++;
					}
				}
				
				Row rowDetalle = sheet.createRow(index);
				Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(sdf.format(detalle.getFecha()));cellfechah.setCellStyle(styleBorder);
				Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue( detalle.getSustentoContable().concat(!detalle.getSustentoContable().equals("") ? " " : "")+ detalle.getCorrelativo().concat(!detalle.getCorrelativo().equals("") ? " / " : "")  + detalle.getDescripcion());cellDesc.setCellStyle(styleBorder);
				Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue(detalle.getTipoMovimiento().equals("Ingreso") ? detalle.getMonto()+"" : "");cellIngreso.setCellStyle(styleBorder);
				Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue(detalle.getTipoMovimiento().equals("Egreso") ? detalle.getMonto()+"" : "");cellEgreso.setCellStyle(styleBorder);
				
				if(detalle.getTipoMovimiento().equals("Ingreso")) {
					saldoAnterior = saldoAnterior.add(detalle.getMonto());
					Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior +"");cellE1.setCellStyle(styleBorder);
				}else {
					saldoAnterior = saldoAnterior.subtract(detalle.getMonto());
					Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleBorder);
				}
				index++;
			}
		}
		
		Row rowDetalle = sheet.createRow(index);
		Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(sdf.format(lstDetalleCajaSelectedDescarga.get(lstDetalleCajaSelected.size()-1).getFecha()));cellfechah.setCellStyle(styleTitulo);
		Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue("SALDO FINAL");cellDesc.setCellStyle(styleTitulo);
		Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue("");cellIngreso.setCellStyle(styleTitulo);
		Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue("");cellEgreso.setCellStyle(styleTitulo);
		Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleTitulo);
		
		for (int j = 0; j <= 4; j++) {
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

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	
	public void procesarExcelPorDia() {
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Detalle Caja");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
	
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSubFecha = rowSubTitulo.createCell(0);cellSubFecha.setCellValue("FECHA");cellSubFecha.setCellStyle(styleTitulo);
		Cell cellSubEmpleado = rowSubTitulo.createCell(1);cellSubEmpleado.setCellValue("DESCRIPCION");cellSubEmpleado.setCellStyle(styleTitulo);
		Cell cellSubEntrada1 = rowSubTitulo.createCell(2);cellSubEntrada1.setCellValue("INGRESO");cellSubEntrada1.setCellStyle(styleTitulo);
		Cell cellSubSalida1 = rowSubTitulo.createCell(3);cellSubSalida1.setCellValue("EGRESO");cellSubSalida1.setCellStyle(styleTitulo);
		Cell cellSubEntrada2 = rowSubTitulo.createCell(4);cellSubEntrada2.setCellValue("SALDO");cellSubEntrada2.setCellStyle(styleTitulo);
		
		int index = 2;
		
		BigDecimal saldoAnterior = cajaSelected.getMontoInicioEfectivo();
		Row rowDetail = sheet.createRow(1);
		Cell cellfecha = rowDetail.createCell(0);cellfecha.setCellValue(sdf.format(cajaSelected.getFecha()));cellfecha.setCellStyle(styleTitulo);
		Cell celldesc = rowDetail.createCell(1);celldesc.setCellValue("SALDO ANTERIOR");celldesc.setCellStyle(styleTitulo);
		Cell cellI0 = rowDetail.createCell(2);cellI0.setCellValue("");cellI0.setCellStyle(styleTitulo);
		Cell cellE0 = rowDetail.createCell(3);cellE0.setCellValue("");cellE0.setCellStyle(styleTitulo);
		Cell cellmonto = rowDetail.createCell(4);cellmonto.setCellValue(saldoAnterior +"");cellmonto.setCellStyle(styleTitulo);
		
		if (!lstDetalleCajaSelectedDescarga.isEmpty()) {
			for (int i = 0; i< lstDetalleCajaSelectedDescarga.size();i++) {	
				DetalleCaja detalle = lstDetalleCajaSelectedDescarga.get(i);
				
				String fechaDesc = sdf.format(fechaDescarga);
				String fechaRecorrido = sdf.format(detalle.getFecha());
				
				
				if(!fechaDesc.equals(fechaRecorrido)){
					if(detalle.getTipoMovimiento().equals("Ingreso")) {
						saldoAnterior = saldoAnterior.add(detalle.getMonto());
					}else {
						saldoAnterior = saldoAnterior.subtract(detalle.getMonto());
					}
				}else {
					if(i!=0) {
						cellfecha.setCellValue(sdf.format(lstDetalleCajaSelectedDescarga.get(i-1).getFecha()));
						cellmonto.setCellValue(saldoAnterior+"");
					}
					
					break;
				}
				
			}
			String capturaFecha = "";
			
			for (int i = 0; i< lstDetalleCajaSelectedDescarga.size();i++) {	
				DetalleCaja detalle = lstDetalleCajaSelectedDescarga.get(i);
				capturaFecha=sdf.format(detalle.getFecha());
				
				String fechaDesc = sdf.format(fechaDescarga);
				String fechaRecorrido = sdf.format(detalle.getFecha());
				
				
				if(fechaDesc.equals(fechaRecorrido)){
					Row rowDetalle = sheet.createRow(index);
					Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(sdf.format(detalle.getFecha()));cellfechah.setCellStyle(styleBorder);
					Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue( detalle.getSustentoContable().concat(!detalle.getSustentoContable().equals("") ? " " : "")+ detalle.getCorrelativo().concat(!detalle.getCorrelativo().equals("") ? " / " : "")  + detalle.getDescripcion());cellDesc.setCellStyle(styleBorder);
					Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue(detalle.getTipoMovimiento().equals("Ingreso") ? detalle.getMonto()+"" : "");cellIngreso.setCellStyle(styleBorder);
					Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue(detalle.getTipoMovimiento().equals("Egreso") ? detalle.getMonto()+"" : "");cellEgreso.setCellStyle(styleBorder);
					
					if(detalle.getTipoMovimiento().equals("Ingreso")) {
						saldoAnterior = saldoAnterior.add(detalle.getMonto());
						Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior +"");cellE1.setCellStyle(styleBorder);
					}else {
						saldoAnterior = saldoAnterior.subtract(detalle.getMonto());
						Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleBorder);
					}
					index++;
				}
			}
			
			Row rowDetalle = sheet.createRow(index);
			Cell cellfechah = rowDetalle.createCell(0);cellfechah.setCellValue(capturaFecha);cellfechah.setCellStyle(styleTitulo);
			Cell cellDesc = rowDetalle.createCell(1);cellDesc.setCellValue("SALDO FINAL");cellDesc.setCellStyle(styleTitulo);
			Cell cellIngreso = rowDetalle.createCell(2);cellIngreso.setCellValue("");cellIngreso.setCellStyle(styleTitulo);
			Cell cellEgreso = rowDetalle.createCell(3);cellEgreso.setCellValue("");cellEgreso.setCellStyle(styleTitulo);
			Cell cellE1 = rowDetalle.createCell(4);cellE1.setCellValue(saldoAnterior+"");cellE1.setCellStyle(styleTitulo);
			
		}
		
		
//		
		for (int j = 0; j <= 4; j++) {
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

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
	
	public void validaCerrarCaja() {
		if(cajaSelected.getEstado().equals("Cerrada")) {
			addErrorMessage("Ésta caja está cerrada.");
			return;
		}
		PrimeFaces.current().executeScript("PF('cerrarCaja').show();");
	}
	
	public void cerrarCaja() {
		BigDecimal totalEfectivo = cajaSelected.getMontoInicioEfectivo();
		List<DetalleCaja> lstdetalle = detalleCajaService.findByCajaAndEstadoOrderByFechaDesc(cajaSelected, true);
		for(DetalleCaja detalle: lstdetalle) {
			if(detalle.getOrigen().equals("Efectivo")) {
				if(detalle.getTipoMovimiento().equals("Ingreso")) {
					totalEfectivo = totalEfectivo.add(detalle.getMonto());
				}else {
					totalEfectivo = totalEfectivo.subtract(detalle.getMonto());
				}
			}
			
		}
		BigDecimal totalPos = cajaSelected.getMontoInicioPos();
		lstdetalle = detalleCajaService.findByCajaAndEstadoOrderByFechaDesc(cajaSelected, true);
		for(DetalleCaja detalle: lstdetalle) {
			if(detalle.getOrigen().equals("POS")) {
				if(detalle.getTipoMovimiento().equals("Ingreso")) {
					totalPos = totalPos.add(detalle.getMonto());
				}else {
					totalPos = totalPos.subtract(detalle.getMonto());
				}
			}
			
		}
		
		cajaSelected.setMontoFinalEfectivo(totalEfectivo);
		cajaSelected.setMontoFinalPos(totalPos);
		cajaSelected.setEstado("Cerrada");
		cajaService.save(cajaSelected);
		addInfoMessage("Caja cerrada correctamente.");
	}
	
	
	public BigDecimal calcularFinalPos(Caja caja) {
		BigDecimal total = caja.getMontoInicioPos();
		List<DetalleCaja> lstdetalle = detalleCajaService.findByCajaAndEstadoOrderByFechaDesc(caja, true);
		for(DetalleCaja detalle: lstdetalle) {
			if(detalle.getOrigen().equals("POS")) {
				if(detalle.getTipoMovimiento().equals("Ingreso")) {
					total = total.add(detalle.getMonto());
				}else {
					total = total.subtract(detalle.getMonto());
				}
			}
		}
		return total;
	}
	
	public void saveDetalleCaja() {
		if(detalleCajaSelected.getDescripcion().equals("")) {
			addErrorMessage("Debe ingresar una descripcion.");
			return;
		}
		
		if(detalleCajaSelected.getMonto()==null) {
			addErrorMessage("Debe ingresar un monto");
			return;
		}
		
		
		detalleCajaSelected.setCaja(cajaSelected);
		detalleCajaSelected.setFecha(new Date());
		detalleCajaSelected.setEstado(true);

		detalleCajaService.save(detalleCajaSelected);
		
		
		listarDetallesCajaSelected();
		
		cajaService.save(cajaSelected, lstDetalleCajaSelected);
		addInfoMessage("Se guardó el movimiento de caja correctamente."); 
		
	}
	
	public void listarDetallesCajaSelected() {
		lstDetalleCajaSelected = detalleCajaService.findByCajaAndEstadoOrderByFechaDesc(cajaSelected, true);
		lstDetalleCajaSelectedDescarga = detalleCajaService.findByCajaAndEstadoOrderByFechaAsc(cajaSelected, true);
		detalleCajaSelected = new DetalleCaja();
		detalleCajaSelected.setTipoMovimiento("Ingreso");
		detalleCajaSelected.setOrigen("Efectivo");
		
	} 
	
	public void saveCaja() {
		if(cajaSelected.getFecha()==null) {
			addErrorMessage("Debe seleccionar una fecha.");{
				return;
			}
		}else {
			List<Caja> lstCaja = cajaService.findBySucursalAndFecha(navegacionBean.getSucursalLogin(), cajaSelected.getFecha());
			if(!lstCaja.isEmpty()) {
				addErrorMessage("Ya se resgistró una caja con la misma fecha.");{
					return;
				}
			}
		}
		
		if(cajaSelected.getNumero() == null || cajaSelected.getNumero().equals("")) {
			addErrorMessage("Ingresa número de caja.");
			return;
		}else {
			String numero = cajaSelected.getNumero().trim();
			Caja busqueda = cajaService.findByNumeroAndSucursal(numero, navegacionBean.getSucursalLogin());
			if(busqueda!= null) {
				addErrorMessage("Ya existe una caja con el numero ingresado.");
				return;
			}
			
			cajaSelected.setNumero(numero);
			
		}
		
		if(cajaSelected.getMontoInicioEfectivo()==null) {
			addErrorMessage("Debe ingresar un monto inicial de efectivo.");{
				return;
			}
		}
		
		if(cajaSelected.getMontoInicioPos()==null) {
			addErrorMessage("Debe ingresar un monto inicial del POS.");{
				return;
			}
		}
		
		cajaSelected.setMontoFinalEfectivo(cajaSelected.getMontoInicioEfectivo());
		cajaSelected.setMontoFinalPos(cajaSelected.getMontoInicioPos());
		cajaSelected.setUsuario(navegacionBean.getUsuarioLogin());
		cajaSelected.setEstado("Abierta");
		cajaSelected.setSucursal(navegacionBean.getSucursalLogin());
		
		Caja caja =cajaService.save(cajaSelected);
		if(caja!=null) {
			addInfoMessage("Se aperturó correctamente la caja.");
			PrimeFaces.current().executeScript("PF('cajaDialog').hide();");
		}else {
			addErrorMessage("No se puedo guardar la caja.");
		}

	
	}
	
	public void  aperturarCaja() {
		List<Caja> lstCaja = cajaService.findBySucursalAndEstado(navegacionBean.getSucursalLogin(), "Abierta");
		if(!lstCaja.isEmpty()) { 
			addErrorMessage("Existe una caja abierta.");
			return;
		}
		
		Caja ultimaCaja = cajaService.findFirstBySucursalAndEstadoOrderByIdDesc(navegacionBean.getSucursalLogin(), "Cerrada");
		
		cajaSelected = new Caja();
		cajaSelected.setFecha(new Date());
		if(ultimaCaja!=null) {
			cajaSelected.setMontoInicioEfectivo(ultimaCaja.getMontoFinalEfectivo());
			cajaSelected.setMontoInicioPos(ultimaCaja.getMontoFinalPos());
		}
		
		
		PrimeFaces.current().executeScript("PF('cajaDialog').show();");

	}
	
	public void iniciarLazy() {

		lstCajaLazy = new LazyDataModel<Caja>() {
			private List<Caja> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public Caja getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (Caja caja : datasource) {
                    if (caja.getId() == intRowKey) {
                        return caja;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(Caja caja) {
                return String.valueOf(caja.getId());
            }

			@Override
			public List<Caja> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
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

            
                
                Page<Caja> pageEmpleado= cajaService.findBySucursalOrderByIdDesc(navegacionBean.getSucursalLogin(), pageable);
                
                
                setRowCount((int) pageEmpleado.getTotalElements());
                return datasource = pageEmpleado.getContent();
            }
		};
	}
	
	public void iniciarCajaAbiertaLazy() {

		lstCajaAbiertasLazy = new LazyDataModel<Caja>() {
			private List<Caja> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public Caja getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (Caja caja : datasource) {
                    if (caja.getId() == intRowKey) {
                        return caja;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(Caja caja) {
                return String.valueOf(caja.getId());
            }

			@Override
			public List<Caja> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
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

            
                
                Page<Caja> pageCaja= cajaService.findBySucursalAndEstadoOrderByIdDesc(navegacionBean.getSucursalLogin(), "Abierta" ,pageable);
                
                
                setRowCount((int) pageCaja.getTotalElements());
                return datasource = pageCaja.getContent();
            }
		};
	}
	
	public void iniciarArqueoLazy() {

		lstArqueoLazy = new LazyDataModel<ArqueoCaja>() {
			private List<ArqueoCaja> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public ArqueoCaja getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (ArqueoCaja caja : datasource) {
                    if (caja.getId() == intRowKey) {
                        return caja;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(ArqueoCaja caja) {
                return String.valueOf(caja.getId());
            }

			@Override
			public List<ArqueoCaja> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String numeroCaja = "%" + (filterBy.get("caja.numero") != null ? filterBy.get("caja.numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
               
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

            
                
                Page<ArqueoCaja> pageArqueo= arqueoCajaService.findByCajaSucursalAndTemporalAndNumeroLikeAndCajaNumeroLike(navegacionBean.getSucursalLogin(), false, numero, numeroCaja,pageable);
                
                
                setRowCount((int) pageArqueo.getTotalElements());
                return datasource = pageArqueo.getContent();
            }
		};
	}
	
	public String convertirHora(Date hora) {
		String a="";
		if(hora!=null) {
			a = sdf.format(hora);

		}
		return a;
	}
	
	public void onCellEdit(CellEditEvent event) {
        Object oldValue = event.getOldValue();
        Object newValue = event.getNewValue();

        if (newValue != null && !newValue.equals(oldValue)) {
            addInfoMessage("Hora guarda");
        }
    }
	
	public void editarFecha(DetalleCaja d) {
		if(d.getFecha()!=null) {
			detalleCajaService.save(d);
            addInfoMessage("Se cambió la fecha correctamente.");
		}
	}
	
	public String convertirHoraFull(Date hora) {
		String a="";
		if(hora!=null) {
			a = sdfFull.format(hora);

		}
		return a;
	}
	
	public List<Usuario> completeUsuario(String query) {
        List<Usuario> lista = new ArrayList<>();
        for (Usuario c : getLstUsuarios()) {
            if (c.getPerson().getSurnames().toUpperCase().contains(query.toUpperCase()) || c.getPerson().getNames().toUpperCase().contains(query.toUpperCase()) || c.getPerson().getDni().toUpperCase().contains(query.toUpperCase())) {
                lista.add(c);
            }
        }
        return lista;
    }	
	
	public List<Person> completePerson(String query) {
        List<Person> lista = new ArrayList<>();
        for (Person c : getLstPersonas()) {
            if (c.getSurnames().toUpperCase().contains(query.toUpperCase()) || c.getNames().toUpperCase().contains(query.toUpperCase()) || c.getDni().toUpperCase().contains(query.toUpperCase())) {
                lista.add(c);
            }
        }
        return lista;
    }	
	
	public Converter getConversorUsuario() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Usuario c = null;
                    for (Usuario si : lstUsuarios) {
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
	
	public Converter getConversorPerson() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Person c = null;
                    for (Person si : lstPersonas) {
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

	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	public CajaService getCajaService() {
		return cajaService;
	}
	public void setCajaService(CajaService cajaService) {
		this.cajaService = cajaService;
	}
	public DetalleCajaService getDetalleCajaService() {
		return detalleCajaService;
	}
	public void setDetalleCajaService(DetalleCajaService detalleCajaService) {
		this.detalleCajaService = detalleCajaService;
	}
	public LazyDataModel<Caja> getLstCajaLazy() {
		return lstCajaLazy;
	}
	public void setLstCajaLazy(LazyDataModel<Caja> lstCajaLazy) {
		this.lstCajaLazy = lstCajaLazy;
	}
	public Caja getCajaSelected() {
		return cajaSelected;
	}
	public void setCajaSelected(Caja cajaSelected) {
		this.cajaSelected = cajaSelected;
	}
	public List<DetalleCaja> getLstDetalleCajaSelected() {
		return lstDetalleCajaSelected;
	}
	public void setLstDetalleCajaSelected(List<DetalleCaja> lstDetalleCajaSelected) {
		this.lstDetalleCajaSelected = lstDetalleCajaSelected;
	}
	public SimpleDateFormat getSdf() {
		return sdf;
	}
	public void setSdf(SimpleDateFormat sdf) {
		this.sdf = sdf;
	}
	public DetalleCaja getDetalleCajaSelected() {
		return detalleCajaSelected;
	}
	public void setDetalleCajaSelected(DetalleCaja detalleCajaSelected) {
		this.detalleCajaSelected = detalleCajaSelected;
	}
	public SimpleDateFormat getSdfFull() {
		return sdfFull;
	}
	public void setSdfFull(SimpleDateFormat sdfFull) {
		this.sdfFull = sdfFull;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public String getNombreArchivo() {
		return nombreArchivo;
	}
	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}
	public DetalleCaja getNewDetalleCajaSelected() {
		return newDetalleCajaSelected;
	}
	public void setNewDetalleCajaSelected(DetalleCaja newDetalleCajaSelected) {
		this.newDetalleCajaSelected = newDetalleCajaSelected;
	}
	public Date getFechaDescarga() {
		return fechaDescarga;
	}
	public void setFechaDescarga(Date fechaDescarga) {
		this.fechaDescarga = fechaDescarga;
	}
	public List<DetalleCaja> getLstDetalleCajaSelectedDescarga() {
		return lstDetalleCajaSelectedDescarga;
	}
	public void setLstDetalleCajaSelectedDescarga(List<DetalleCaja> lstDetalleCajaSelectedDescarga) {
		this.lstDetalleCajaSelectedDescarga = lstDetalleCajaSelectedDescarga;
	}
	public ArqueoCajaService getArqueoCajaService() {
		return arqueoCajaService;
	}
	public void setArqueoCajaService(ArqueoCajaService arqueoCajaService) {
		this.arqueoCajaService = arqueoCajaService;
	}
	public MovimientoArqueoCajaService getMovimientoArqueoCajaService() {
		return movimientoArqueoCajaService;
	}
	public void setMovimientoArqueoCajaService(MovimientoArqueoCajaService movimientoArqueoCajaService) {
		this.movimientoArqueoCajaService = movimientoArqueoCajaService;
	}
	public LazyDataModel<ArqueoCaja> getLstArqueoLazy() {
		return lstArqueoLazy;
	}
	public void setLstArqueoLazy(LazyDataModel<ArqueoCaja> lstArqueoLazy) {
		this.lstArqueoLazy = lstArqueoLazy;
	}
	public ArqueoCaja getArqueoSelected() {
		return arqueoSelected;
	}
	public void setArqueoSelected(ArqueoCaja arqueoSelected) {
		this.arqueoSelected = arqueoSelected;
	}
	public LazyDataModel<Caja> getLstCajaAbiertasLazy() {
		return lstCajaAbiertasLazy;
	}
	public void setLstCajaAbiertasLazy(LazyDataModel<Caja> lstCajaAbiertasLazy) {
		this.lstCajaAbiertasLazy = lstCajaAbiertasLazy;
	}
	public Caja getCajaAbiertaSelected() {
		return cajaAbiertaSelected;
	}
	public void setCajaAbiertaSelected(Caja cajaAbiertaSelected) {
		this.cajaAbiertaSelected = cajaAbiertaSelected;
	}
	public String getNombreCaja() {
		return nombreCaja;
	}
	public void setNombreCaja(String nombreCaja) {
		this.nombreCaja = nombreCaja;
	}
	public UsuarioService getUsuarioService() {
		return usuarioService;
	}
	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	public List<Usuario> getLstUsuarios() {
		return lstUsuarios;
	}
	public void setLstUsuarios(List<Usuario> lstUsuarios) {
		this.lstUsuarios = lstUsuarios;
	}
	public ArqueoCaja getArqueoCajaTemporal() {
		return arqueoCajaTemporal;
	}
	public void setArqueoCajaTemporal(ArqueoCaja arqueoCajaTemporal) {
		this.arqueoCajaTemporal = arqueoCajaTemporal;
	}
	public boolean isBloqueo() {
		return bloqueo;
	}
	public void setBloqueo(boolean bloqueo) {
		this.bloqueo = bloqueo;
	}
	public String getFechaInicioTexto() {
		return fechaInicioTexto;
	}
	public void setFechaInicioTexto(String fechaInicioTexto) {
		this.fechaInicioTexto = fechaInicioTexto;
	}
	public BigDecimal getTotalDinero() {
		return totalDinero;
	}
	public void setTotalDinero(BigDecimal totalDinero) {
		this.totalDinero = totalDinero;
	}
	public List<MovimientoArqueoCaja> getLstIngresosDia() {
		return lstIngresosDia;
	}
	public void setLstIngresosDia(List<MovimientoArqueoCaja> lstIngresosDia) {
		this.lstIngresosDia = lstIngresosDia;
	}
	public List<MovimientoArqueoCaja> getLstGastosDia() {
		return lstGastosDia;
	}
	public void setLstGastosDia(List<MovimientoArqueoCaja> lstGastosDia) {
		this.lstGastosDia = lstGastosDia;
	}
	public List<MovimientoArqueoCaja> getLstEfectivoTransito() {
		return lstEfectivoTransito;
	}
	public void setLstEfectivoTransito(List<MovimientoArqueoCaja> lstEfectivoTransito) {
		this.lstEfectivoTransito = lstEfectivoTransito;
	}
	public List<MovimientoArqueoCaja> getLstValesPendientes() {
		return lstValesPendientes;
	}
	public void setLstValesPendientes(List<MovimientoArqueoCaja> lstValesPendientes) {
		this.lstValesPendientes = lstValesPendientes;
	}
	public PersonService getPersonService() {
		return personService;
	}
	public void setPersonService(PersonService personService) {
		this.personService = personService;
	}
	public List<Person> getLstPersonas() {
		return lstPersonas;
	}
	public void setLstPersonas(List<Person> lstPersonas) {
		this.lstPersonas = lstPersonas;
	}
	public List<MovimientoArqueoCaja> getLstIngresosDiaSelected() {
		return lstIngresosDiaSelected;
	}
	public void setLstIngresosDiaSelected(List<MovimientoArqueoCaja> lstIngresosDiaSelected) {
		this.lstIngresosDiaSelected = lstIngresosDiaSelected;
	}
	public List<MovimientoArqueoCaja> getLstGastosDiaSelected() {
		return lstGastosDiaSelected;
	}
	public void setLstGastosDiaSelected(List<MovimientoArqueoCaja> lstGastosDiaSelected) {
		this.lstGastosDiaSelected = lstGastosDiaSelected;
	}
	public List<MovimientoArqueoCaja> getLstEfectivoTransitoSelected() {
		return lstEfectivoTransitoSelected;
	}
	public void setLstEfectivoTransitoSelected(List<MovimientoArqueoCaja> lstEfectivoTransitoSelected) {
		this.lstEfectivoTransitoSelected = lstEfectivoTransitoSelected;
	}
	public List<MovimientoArqueoCaja> getLstValesPendientesSelected() {
		return lstValesPendientesSelected;
	}
	public void setLstValesPendientesSelected(List<MovimientoArqueoCaja> lstValesPendientesSelected) {
		this.lstValesPendientesSelected = lstValesPendientesSelected;
	}
	public SimpleDateFormat getSdfYear() {
		return sdfYear;
	}
	public void setSdfYear(SimpleDateFormat sdfYear) {
		this.sdfYear = sdfYear;
	}
	public BigDecimal getTotalDineroSelected() {
		return totalDineroSelected;
	}
	public void setTotalDineroSelected(BigDecimal totalDineroSelected) {
		this.totalDineroSelected = totalDineroSelected;
	}
	public ReportGenBo getReportGenBo() {
		return reportGenBo;
	}
	public void setReportGenBo(ReportGenBo reportGenBo) {
		this.reportGenBo = reportGenBo;
	}
	public DataSourceMovimientoArqueoCaja getDt() {
		return dt;
	}
	public void setDt(DataSourceMovimientoArqueoCaja dt) {
		this.dt = dt;
	}
	public Map<String, Object> getParametros() {
		return parametros;
	}
	public void setParametros(Map<String, Object> parametros) {
		this.parametros = parametros;
	}
	
	
	
}
