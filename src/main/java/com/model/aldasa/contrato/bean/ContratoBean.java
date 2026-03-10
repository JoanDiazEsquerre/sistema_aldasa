package com.model.aldasa.contrato.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;
import javax.servlet.ServletContext;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import org.apache.xmlbeans.XmlException;

import org.primefaces.PrimeFaces;
import org.primefaces.component.column.Column;
import org.primefaces.context.PrimeRequestContext;
import org.primefaces.event.CellEditEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.ContratoArchivo;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.DetalleDocumentoVenta;
import com.model.aldasa.entity.DetalleImagenLote;
import com.model.aldasa.entity.DetalleRequerimientoSeparacion;
import com.model.aldasa.entity.DocumentoVenta;
import com.model.aldasa.entity.Imagen;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.Manzana;
import com.model.aldasa.entity.ObservacionContrato;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.Simulador;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.proyecto.jrdatasource.DataSourceCronogramaPago;
import com.model.aldasa.proyecto.jrdatasource.DataSourceEstadoCuentaContrato;
import com.model.aldasa.reporteBo.ReportGenBo;
import com.model.aldasa.service.ContratoArchivoService;
import com.model.aldasa.service.ContratoService;
import com.model.aldasa.service.CuotaService;
import com.model.aldasa.service.DetalleDocumentoVentaService;
import com.model.aldasa.service.DetalleImagenLoteService;
import com.model.aldasa.service.DetalleRequerimientoSeparacionService;
import com.model.aldasa.service.DocumentoVentaService;
import com.model.aldasa.service.ImagenPlantillaVentaService;
import com.model.aldasa.service.ImagenService;
import com.model.aldasa.service.LoteService;
import com.model.aldasa.service.ManzanaService;
import com.model.aldasa.service.ObservacionContratoService;
import com.model.aldasa.service.PersonService;
import com.model.aldasa.service.PlantillaVentaService;
import com.model.aldasa.service.ProjectService;
import com.model.aldasa.service.ProyectoPartidaService;
import com.model.aldasa.service.RequerimientoSeparacionService;
import com.model.aldasa.service.UsuarioService;
import com.model.aldasa.service.VoucherService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.EstadoContrato;
import com.model.aldasa.util.EstadoLote;
import com.model.aldasa.util.EstadoPlantillaVentaType;
import com.model.aldasa.util.NumeroALetra;
import com.model.aldasa.util.Perfiles;
import com.model.aldasa.util.UtilXls;
import com.model.aldasa.ventas.bean.LoadImageDocumentoBean;
import com.model.aldasa.ventas.jrdatasource.DataSourceDocumentoVenta;

import java.time.LocalDate;
import java.time.Period;

@ManagedBean
@ViewScoped
public class ContratoBean extends BaseBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{loteService}")
	private LoteService loteService;
	
	@ManagedProperty(value = "#{personService}")
	private PersonService personService;
	
	@ManagedProperty(value = "#{contratoService}")
	private ContratoService contratoService;
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	@ManagedProperty(value = "#{cuotaService}")
	private CuotaService cuotaService;
	
	@ManagedProperty(value = "#{requerimientoSeparacionService}")
	private RequerimientoSeparacionService requerimientoSeparacionService;
	
	@ManagedProperty(value = "#{voucherService}")
	private VoucherService voucherService;
	
	@ManagedProperty(value = "#{detalleDocumentoVentaService}")
	private DetalleDocumentoVentaService detalleDocumentoVentaService;
	
	@ManagedProperty(value = "#{reportGenBo}")
	private ReportGenBo reportGenBo;
	
	@ManagedProperty(value = "#{observacionContratoService}")
	private ObservacionContratoService observacionContratoService;
	
	@ManagedProperty(value = "#{plantillaVentaService}")
	private PlantillaVentaService plantillaVentaService;
	
	@ManagedProperty(value = "#{usuarioService}")
	private UsuarioService usuarioService;
	
	@ManagedProperty(value = "#{projectService}")
	private ProjectService projectService;
	
	@ManagedProperty(value = "#{imagenService}")
	private ImagenService imagenService;
	
	@ManagedProperty(value = "#{loadImageDocumentoBean}")
	private LoadImageDocumentoBean loadImageDocumentoBean;
	
	@ManagedProperty(value = "#{proyectoPartidaService}")
	private ProyectoPartidaService proyectoPartidaService;
	
	@ManagedProperty(value = "#{imagenPlantillaVentaService}")
	private ImagenPlantillaVentaService imagenPlantillaVentaService;
	
	@ManagedProperty(value = "#{documentoVentaService}")
	private DocumentoVentaService documentoVentaService;
	
	@ManagedProperty(value = "#{detalleImagenLoteService}")
	private DetalleImagenLoteService detalleImagenLoteService;
	
	@ManagedProperty(value = "#{contratoArchivoService}")
	private ContratoArchivoService contratoArchivoService;
	
	@ManagedProperty(value = "#{manzanaService}")
	private ManzanaService manzanaService;
	
	@ManagedProperty(value = "#{detalleRequerimientoSeparacionService}")
	private DetalleRequerimientoSeparacionService detalleRequerimientoSeparacionService;
	
	@ManagedProperty(value = "#{generarContratoBean}")
	private GenerarContratoBean generarContratoBean;
	
	
	private LazyDataModel<Contrato> lstContratoLazy;
	private LazyDataModel<Lote> lstLotesSinContratoLazy;
	
	private List<Person> lstPerson;
	private List<Simulador> lstSimulador = new ArrayList<>();
	private List<Simulador> lstSimuladorPrevio = new ArrayList<>();
	private List<ObservacionContrato> lstObservacionContrato = new ArrayList<>();
	private List<Usuario> lstUsuarioCobranza;
	private List<Cuota> lstCuotaVista = new ArrayList<>();
	private List<Project> lstProject, lstProyectosCambio, lstProyectoGerencial, lstProyectoLoteLibre = new ArrayList<>();
	private List<Imagen> lstImagenVoucher;
	private List<ObservacionContrato> lstObsContrato = new ArrayList<>();
	private List<ContratoArchivo> lstContratoArchivoSelected;
	private List<Manzana> lstManzanasCambio;
	private List<Lote> lstLotesCambio;
	private List<Lote> lstLotesGerencial;
	private List<Manzana> lstManzanaGerencial = new ArrayList<>();
	private List<DetalleDocumentoVenta> lstDetalleDocumentoVentaSelected; 

	private Lote loteSelected, loteCambio;
	private Contrato contratoSelected;
	private ObservacionContrato obsSelected;
	private Project projectFilter, projectFilterLote, proyectoCambio, proyectoGerencial, proyectoLoteLibre;
	private ContratoArchivo archivoSelected;
	private Manzana manzanaCambio;
	private Person busquedaPersona;
	private Imagen imagenSelected;

	
	private StreamedContent fileDes, fileDesVoucher, fileResumen, fileDesImagenes, fileRepLotesLibres;
	private String nombreArchivo = "Contrato.docx";
	private String nombreArchivoImagen = "Imagenes.docx";
	private String nombreArchivoReporte = "Reporte Contratos.xlsx";
	private String nombreArchivoReporteVoucher = "Reporte Voucher.xlsx";
	private String nombreArchivoObsContrato = "Reporte Observaciones Contratos.xlsx";
	private String nombreResumenContrato = "Resumen Ventas Contratos.xlsx";

	private String nombreLoteSelected;
	private Date fechaVenta, fechaPrimeraCuota, fechaCompromiso, fechaIniObs = new Date(), fechaFinObs = new Date();
	private Person persona1, persona2, persona3, persona4, persona5;
	private BigDecimal montoVenta, montoInicial, interes; 
	private BigDecimal sumaCuotaSI, sumaInteres, sumaCuotaTotal, montoCuotaEspecial, totalSaldoCapital, totalInteresPendiente, descuento, calculoDescuento, pagoConDescuento, pagoSinDescuento, ahorro;
	private String tipoPago ="", observacion ="";
	private int nroCuotas, totalCuotaEspecial, year, month, totalTerminados, totalDisponibles, totalAlDia, totalAtrasados3a4, totalAtrasados5a6, totalAtrasados7aMas, totalResueltos;
	private Integer hastaCuotaEspecial;
	private String estado, nombreArchivoUpload, montoLetra;
	private boolean cuotaEspecial= false, cuotaEspecialFilter=false, compromisoPago=false, habilitarCambioDescuento = true;
	private String compromisoPagoFilter, tipoReporte;
	private int cantidadLotes=0;
	private double porcTerminado, porcDisponible, porcAlDia, porc3a4, porc5a6, porc7aMas, porcResuelto; 
	private int totalLotes = 0;
	
	
	private NumeroALetra numeroAletra = new NumeroALetra();
	
	private Map<String, Object> parametros;
	
	private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private DataSourceCronogramaPago dt;
    private DataSourceEstadoCuentaContrato dtc;
    private DataSourceDocumentoVenta dtd; 
    private UploadedFile file;
	
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
	SimpleDateFormat sdfM = new SimpleDateFormat("MM");  
	SimpleDateFormat sdfY = new SimpleDateFormat("yyyy");  
	SimpleDateFormat sdfY2 = new SimpleDateFormat("yy"); 
	SimpleDateFormat sdfDay = new SimpleDateFormat("dd"); 
	SimpleDateFormat sdfFull = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	SimpleDateFormat sdfQuery = new SimpleDateFormat("yyyy-MM-dd");  
    SimpleDateFormat sdfCompleto = new SimpleDateFormat("dd 'de' MMMM 'del' yyyy", new Locale("es", "ES"));
	
	@PostConstruct
	public void init() {
		tipoReporte = "R1";
		lstProyectosCambio = projectService.findByStatusOrderByNameAsc(true);
		lstProyectoGerencial = projectService.findByStatusOrderByNameAsc(true);
//		proyectoGerencial = lstProyectoGerencial.get(0);
//		listarLotesGerencial();
		
		compromisoPagoFilter="%%";
		lstProject= projectService.findByStatusAndSucursalOrderByNameAsc(true, navegacionBean.getSucursalLogin());
		estado = EstadoContrato.ACTIVO.getName();
		lstUsuarioCobranza = usuarioService.findByProfileIdAndStatus(Perfiles.ASISTENTE_COBRANZA.getId(), true);
		iniciarLazy();
		listarPersonas();
		observacion="";
		
		iniciarLotesSinContratoLazy();
		sumarCuotasEspeciales();
		
		month = 0;
		year = 0;
	}
	
	public void eliminarProyectoReporteLotesLibres(int row) {
		
		lstProyectoLoteLibre.remove(row);
		addInfoMessage("Eliminado correctamente.");
	
	}
	
	public void agregarProyectoReporteLotesLibres() {
		
		if(proyectoLoteLibre!= null) {
		
			if(lstProyectoLoteLibre.isEmpty()) {
				lstProyectoLoteLibre.add(proyectoLoteLibre);
				addInfoMessage("Se añadio correctamente.");
			}else {
				for(Project p : lstProyectoLoteLibre) {
					if(p.getId().equals(proyectoLoteLibre.getId())) {
						addErrorMessage("Ya se agregó el proyecto."); 
						return;
					}
				}
				
				lstProyectoLoteLibre.add(proyectoLoteLibre);
				addInfoMessage("Se añadio correctamente.");
			}
		}
	
	}
	
	
	
	public void cambioIncluirCorreoArchivo(ContratoArchivo c) {
		contratoArchivoService.save(c);
		addInfoMessage("Se cambió correctamente.");
	}
	
	public void cambioIncluirCorreoImagen(Imagen c) {
		imagenService.save(c);
		addInfoMessage("Se cambió correctamente.");
	}
	
	public String detectarCuotaAtrasada(Cuota cuota) {
		String texto="";
		if(cuota.getPagoTotal().equals("N")) {
			if(cuota.getFechaPago().before(new Date())) { 
				texto = " (Atrasado)";
			}
		}
		
		return texto;
	}
	
	public void copiarDatosCuotaAnterior(Cuota cuota) {
		if(cuota.getNroCuota() == 0 || cuota.getNroCuota() == 1){
			addErrorMessage("No se puede copiar en iniciales o prepagos."); 
			return;
		}
		
		Cuota cuotaAnterior = cuotaService.findByNroCuotaAndContratoAndEstado(cuota.getNroCuota()-1, contratoSelected, true);
		if(cuotaAnterior!= null) {
			cuota.setCuotaSI(cuotaAnterior.getCuotaSI());
			cuota.setInteres(cuotaAnterior.getInteres());
			cuota.setCuotaTotal(cuotaAnterior.getCuotaTotal());
			cuotaService.save(cuota);
			
			verCronogramaPago();
			addInfoMessage("Se copió la cuota anterior correctamente");
			
		}else {
			addErrorMessage("No se puede copiar."); 
		}
	}
	
	public void cambiarCuotaFuerte(Cuota cuota) {
		if(cuota.isCuotaFuerte()){
			cuota.setCuotaFuerte(false);
		}else {
			cuota.setCuotaFuerte(true);
		}
		
		cuotaService.save(cuota);	
		verCronogramaPago();
		addInfoMessage("Se cambió correctamente");
		
	}
	
	public void editarInteres() {
		if(contratoSelected.getInteres() == null) {
			addErrorMessage("Interés ingresado es invalido.");
			return;
		}
		
		contratoService.save(contratoSelected);
		addInfoMessage("Se actualizó el interés correctamente.");
	}
	
	public void agregarFilaCronograma() {
		Cuota ultimaCuota = cuotaService.findTopByContratoAndEstadoOrderByNroCuotaDesc(contratoSelected, true);
		if(ultimaCuota!= null) {
			
			Cuota cuotaNew = new Cuota();
			cuotaNew.setNroCuota(ultimaCuota.getNroCuota()+1);
			cuotaNew.setFechaPago(sumarRestarMeses(ultimaCuota.getFechaPago(), 1));
			cuotaNew.setCuotaSI(BigDecimal.ZERO);
			cuotaNew.setInteres(BigDecimal.ZERO);
			cuotaNew.setCuotaTotal(BigDecimal.ZERO);
			cuotaNew.setAdelanto(BigDecimal.ZERO);
			cuotaNew.setPagoTotal("N");
			cuotaNew.setContrato(contratoSelected);
			cuotaNew.setEstado(true);
			cuotaNew.setOriginal(false);
			cuotaNew.setPrepago(false);
			cuotaNew.setCuotaRef(null);
			
			cuotaService.save(cuotaNew);
			contratoSelected.setNumeroCuota(cuotaNew.getNroCuota());
			contratoService.save(contratoSelected);
			
			addInfoMessage("Se agregó la cuota correctamente");
			verCronogramaPago();
		}
	}
	
	public void pdfEstadoCuenta() { 	
		if (lstCuotaVista == null || lstCuotaVista.isEmpty()) {
			addInfoMessage("No hay datos para mostrar");
		} else {
			dtc = new DataSourceEstadoCuentaContrato();
			BigDecimal saldoCapital = contratoSelected.getMontoVenta().add(contratoSelected.getMontoInicial()); 
			
			for (Cuota c : lstCuotaVista) {

				saldoCapital = saldoCapital.subtract(c.getCuotaSI());
				c.setSaldoCapital(saldoCapital);
				
				dtc.addResumenDetalle(c);
			}

			parametros = new HashMap<String, Object>();
			parametros.put("RUTAIMAGEN", getRutaGrafico(navegacionBean.getRutaLogo()));
			parametros.put("NOMBRECLIENTE", contratoSelected.getPersonVenta().getSurnames()+" "+contratoSelected.getPersonVenta().getNames());
			parametros.put("DNI", contratoSelected.getPersonVenta().getDni());
			parametros.put("DIRECCION", contratoSelected.getPersonVenta().getAddress());
			parametros.put("TIPOMONEDA", "SOLES");
			parametros.put("PLAZO", contratoSelected.getNumeroCuota());
			parametros.put("FECHAVENTA", sdf.format(contratoSelected.getFechaVenta()));
			parametros.put("MONTOVENTA", String.format("%.2f", (contratoSelected.getMontoVenta())));
			parametros.put("PROYECTO", contratoSelected.getLote().getProject().getName());
			parametros.put("MZLT", contratoSelected.getLote().getManzana().getName()+"-"+contratoSelected.getLote().getNumberLote());
			parametros.put("CUOTASPAGADAS", contratoSelected.getCuotasPagadas());
			parametros.put("FECHATEXTO","Chiclayo, "+ sdfCompleto.format(new Date()));
			parametros.put("FECHARESOLUCION", sdf.format(new Date()));
			parametros.put("FECHAVENC",sdf.format(sumarRestarFecha(new Date(), -2)));
			
			
			BigDecimal adelanto = BigDecimal.ZERO;
			BigDecimal deuda = BigDecimal.ZERO;
			BigDecimal interes = BigDecimal.ZERO;
			List<Cuota>lstCuotaPendientes = cuotaService.findByPagoTotalAndEstadoAndContratoOrderById("N", true, contratoSelected);
			for(Cuota cuota : lstCuotaPendientes) {
				if(cuota.getNroCuota()!=0) { 
					
					if(cuota.getFechaPago().before(new Date())) {
						adelanto = adelanto.add(cuota.getAdelanto());
						deuda = deuda.add(cuota.getCuotaSI());
						interes = interes.add(cuota.getInteres());	
					}
				}
			
			}
			
			parametros.put("SALDODEUDOR", String.format("%.2f", (deuda)));
			parametros.put("FECHAVENCIMIENTO", "");
			if(!lstCuotaPendientes.isEmpty()) {
				parametros.put("FECHAVENCIMIENTO", sdf.format(lstCuotaPendientes.get(0).getFechaPago()));
			}
			
			parametros.put("CUOTASVENCIDAS", contratoSelected.getCuotasAtrasadas());
			parametros.put("INTERESDEUDOR", String.format("%.2f", (interes))+"");
			parametros.put("ADELANTODEUDOR", String.format("%.2f", (adelanto)));
			parametros.put("TOTALDEUDOR", String.format("%.2f", (deuda.add(interes).subtract(adelanto)))+"");
			

			String path = "secured/view/modulos/contrato/reportes/jasper/repEstadoCuenta.jasper";
			reportGenBo.exportByFormatNotConnectDb(dtc, path, "pdf", parametros, "ESTADO DE CUENTA", "");
			dtc = null;
			parametros = null;

		
        
        
	        // Eliminar el archivo PDF después de la descarga
	        File pdfFile = new File("/opt/tomcat/webapps/aldasa/ESTADO DE CUENTA.pdf");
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
        
    }
	
	public void pdfCaratulaContrato() { 	
		if (lstCuotaVista == null || lstCuotaVista.isEmpty()) {
			addInfoMessage("No hay datos para mostrar");
		} else {
			dtc = new DataSourceEstadoCuentaContrato();
			
			parametros = new HashMap<String, Object>();
			parametros.put("RUTAIMAGEN", getRutaGrafico(navegacionBean.getRutaLogo()));
			
			String texto = "<style backcolor=\"yellow\">" 
			        + " "+contratoSelected.getLote().getManzana().getName()
			        + "-" + contratoSelected.getLote().getNumberLote()
			        + " / " + contratoSelected.getLote().getProject().getName()+" "
			        + "</style>";

			parametros.put("LOTEPROYECTO", texto);
//			parametros.put("LOTEPROYECTO", "<font style='background-color:yellow'>"+contratoSelected.getLote().getManzana().getName()+"-"+contratoSelected.getLote().getNumberLote() + " / "+contratoSelected.getLote().getProject().getName()+"</font>");		
			parametros.put("FECHAVENTA", sdf.format(contratoSelected.getFechaVenta()));			
			parametros.put("CLIENTE", contratoSelected.getPersonVenta().getSurnames()+" "+contratoSelected.getPersonVenta().getNames());
			parametros.put("DNI", contratoSelected.getPersonVenta().getDni());
			parametros.put("ESTADOCIVIL", contratoSelected.getPersonVenta().getCivilStatus());
			parametros.put("ASESOR", contratoSelected.getPersonaAsesor() == null ? "" : contratoSelected.getPersonaAsesor().getNames()+" "+contratoSelected.getPersonaAsesor().getSurnames());
			parametros.put("SUPERVISOR", contratoSelected.getPersonaSupervisor() == null ? "" : contratoSelected.getPersonaSupervisor().getNames()+" "+contratoSelected.getPersonaSupervisor().getSurnames());
			parametros.put("TIPOVENTA", contratoSelected.getTipoPago().toUpperCase());
			parametros.put("CUOTAS", contratoSelected.getTipoPago().equals("Contado") ? "0" : contratoSelected.getNumeroCuota());
			parametros.put("PRECIO", String.format("%.2f", (contratoSelected.getMontoVenta())));	
			parametros.put("AREA", contratoSelected.getLote().getArea() +" M2");
			
			String path = "secured/view/modulos/contrato/reportes/jasper/repCaratulaContrato.jasper";
			if(contratoSelected.getPersonVenta2()!= null) {
				parametros.put("CLIENTE2", contratoSelected.getPersonVenta2().getSurnames()+" "+contratoSelected.getPersonVenta2().getNames());
				parametros.put("DNI2", contratoSelected.getPersonVenta2().getDni());
				parametros.put("ESTADOCIVIL2", contratoSelected.getPersonVenta2().getCivilStatus());
				
				path = "secured/view/modulos/contrato/reportes/jasper/repCaratulaContrato2.jasper";
			}
			
			reportGenBo.exportByFormatNotConnectDb(dtc, path, "pdf", parametros, "CARATULA", "");
			dtc = null;
			parametros = null;

		
        
        
	        // Eliminar el archivo PDF después de la descarga
	        File pdfFile = new File("/opt/tomcat/webapps/aldasa/CARATULA.pdf");
//	            File pdfFile = new File("D:\\PROYECTOS\\PROYECTO ALDASA\\sistema_aldasa\\src\\main\\webapp\\CARATULA.pdf");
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
        
    }
	
	
	public String buscarAsesorCobranza(Lote lote) {
		String asesor = lote.getManzana().getName()+"-"+lote.getNumberLote();
		Contrato contratoActivo = contratoService.findByLoteAndEstado(lote, EstadoContrato.ACTIVO.getName());
		if(contratoActivo!=null) {
			if(contratoActivo.getUsuarioCobranza()!= null) {
				return asesor+ " ("+ contratoActivo.getUsuarioCobranza().getUsername()+")";
			}
		}
		
		Contrato contratoTerminado = contratoService.findByLoteAndEstado(lote, EstadoContrato.TERMINADO.getName());
		if(contratoTerminado!=null) {
			if(contratoTerminado.getUsuarioCobranza()!= null) {
				return asesor+" ("+ contratoTerminado.getUsuarioCobranza().getUsername()+")";
			}
		}
		
		return asesor;
	}
	
	public void eliminarPersonaCobranzaAsesorSupervisor(String tipo) {
		String persona = "";
		if(tipo.equals("COBRANZA")) {
			contratoSelected.setUsuarioCobranza(null);
			persona = "ASESOR DE COBRANZA";
		}else if(tipo.equals("ASESOR")) {
			contratoSelected.setPersonaAsesor(null);
			persona = "ASESOR DE VENTA";
		}else if(tipo.equals("SUPERVISOR")) {
			contratoSelected.setPersonaSupervisor(null);
			persona = "SUPERVISOR";
		}
		
		contratoService.save(contratoSelected);
		if(tipo.equals("")) {
			addInfoMessage("Se guardó correctamente.");
		}else {
			addInfoMessage("Se eliminó correctamente el "+persona);
		}
		
		
	}
	
	public void pdfDocumentoElectronico() {

        if (lstDetalleDocumentoVentaSelected == null || lstDetalleDocumentoVentaSelected.isEmpty()) {
            addInfoMessage("No hay datos para mostrar");
        } else {
        	
        	dtd = new DataSourceDocumentoVenta();
            for (int i = 0; i < lstDetalleDocumentoVentaSelected.size(); i++) {
               
            	lstDetalleDocumentoVentaSelected.get(i).setDocumentoVenta(imagenSelected.getDocumentoVenta());
                dtd.addResumenDetalle(lstDetalleDocumentoVentaSelected.get(i));
            }
        	
        	
            parametros = new HashMap<String, Object>();
            parametros.put("TOTALSTRING", montoLetra);
            if (imagenSelected.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("B")) {
            	 parametros.put("TIPOCOMPROBANTE", "BOLETA DE VENTA");
            }else {
            	parametros.put("TIPOCOMPROBANTE", imagenSelected.getDocumentoVenta().getTipoDocumento().getDescripcion().toUpperCase());
            }   
            
            parametros.put("NOMBRECOMERCIAL", imagenSelected.getDocumentoVenta().getRazonSocial());
            parametros.put("RUC", imagenSelected.getDocumentoVenta().getRuc());
            parametros.put("DIRECCION", imagenSelected.getDocumentoVenta().getDireccion());
            parametros.put("NOMBRECOMERCIAL", imagenSelected.getDocumentoVenta().getRazonSocial());
            parametros.put("FECHAEMISION", sdf.format(imagenSelected.getDocumentoVenta().getFechaEmision()));
            parametros.put("TIPOMONEDA", imagenSelected.getDocumentoVenta().getTipoMoneda().equals("S")?"Soles":"Dólares");
            parametros.put("OBSERVACION", imagenSelected.getDocumentoVenta().getObservacion());
            parametros.put("CONDICIONPAGO", imagenSelected.getDocumentoVenta().getTipoPago());
            
            
            parametros.put("ANTICIPOS", imagenSelected.getDocumentoVenta().getAnticipos());

            
            String fecha = sdf.format(imagenSelected.getDocumentoVenta().getFechaEmision());
            parametros.put("OPGRAVADA", imagenSelected.getDocumentoVenta().getOpGravada());
            parametros.put("OPEXONERADA", imagenSelected.getDocumentoVenta().getOpExonerada());
            parametros.put("OPINAFECTA", imagenSelected.getDocumentoVenta().getOpInafecta());
            parametros.put("OPGRATUITA", imagenSelected.getDocumentoVenta().getOpGratuita());
            parametros.put("DESCUENTOS", imagenSelected.getDocumentoVenta().getDescuentos());
            parametros.put("ISC", imagenSelected.getDocumentoVenta().getIsc());
            parametros.put("IGV", imagenSelected.getDocumentoVenta().getIgv());
            parametros.put("OTROSCARGOS", imagenSelected.getDocumentoVenta().getOtrosCargos());
            parametros.put("OTROSTRIBUTOS", imagenSelected.getDocumentoVenta().getOtrosTributos());
            parametros.put("IMPORTETOTAL", imagenSelected.getDocumentoVenta().getTotal());
            parametros.put("QR", navegacionBean.getSucursalLogin().getRuc() + "|" + imagenSelected.getDocumentoVenta().getTipoDocumento().getCodigo() + "|" + 
	    		imagenSelected.getDocumentoVenta().getSerie() + "|" + imagenSelected.getDocumentoVenta().getNumero() + "|" + "0" + "|" + imagenSelected.getDocumentoVenta().getTotal() + "|" + 
	    		fecha + "|" + (imagenSelected.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("B")?"1":"6") + "|" + imagenSelected.getDocumentoVenta().getRuc() + "|");



            String bar = navegacionBean.getSucursalLogin().getRuc().trim() + "|" + imagenSelected.getDocumentoVenta().getSerie()+"-"+imagenSelected.getDocumentoVenta().getNumero() + "|" + imagenSelected.getDocumentoVenta().getFechaEmision();
            parametros.put("BARCODESTRING", bar);
            parametros.put("RUCEMPRESA", navegacionBean.getSucursalLogin().getRuc());
            
            if(imagenSelected.getDocumentoVenta().getDocumentoVentaRef()!=null) {
            	parametros.put("TIPODOCUMENTOREF", "DOCUMENTO RELACIONADO:");
            	parametros.put("DOCUMENTOREF", imagenSelected.getDocumentoVenta().getDocumentoVentaRef().getSerie() + "-"+imagenSelected.getDocumentoVenta().getDocumentoVentaRef().getNumero());
            }else if(imagenSelected.getDocumentoVenta().getNumeroNotaCredito() != null) {
            	if(!imagenSelected.getDocumentoVenta().getNumeroNotaCredito().equals("")) {
            		parametros.put("TIPODOCUMENTOREF", "NOTA DE CRÉDITO:");
                	parametros.put("DOCUMENTOREF", imagenSelected.getDocumentoVenta().getNumeroNotaCredito());
            	}
            }else if(imagenSelected.getDocumentoVenta().getNumeroNotaDebito() != null) {
            	if(!imagenSelected.getDocumentoVenta().getNumeroNotaDebito().equals("")) {
            		parametros.put("TIPODOCUMENTOREF", "NOTA DE DÉBITO:");
                	parametros.put("DOCUMENTOREF", imagenSelected.getDocumentoVenta().getNumeroNotaDebito());
            	}
            }else {
            	parametros.put("TIPODOCUMENTOREF", "");
            	parametros.put("DOCUMENTOREF", "");
            }
            
            
            
            parametros.put("RUTAIMAGEN", getRutaGrafico(obtenerRutaLogo(imagenSelected.getDocumentoVenta().getSucursal()))); 
            
            String path = "secured/view/modulos/ventas/reportes/jasper/repDocumentoFacturaElectronica.jasper"; 
            
            reportGenBo.exportByFormatNotConnectDb(dtd, path, "pdf", parametros, "DOCUMENTO_" + imagenSelected.getDocumentoVenta().getSerie() + "-" + imagenSelected.getDocumentoVenta().getNumero() , "");
            dtd = null;
            parametros = null;
            
            
         // Eliminar el archivo PDF después de la descarga
            File pdfFile = new File("/opt/tomcat/webapps/aldasa/DOCUMENTO_" + imagenSelected.getDocumentoVenta().getSerie() + "-" + imagenSelected.getDocumentoVenta().getNumero() + ".pdf");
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
    }
	
	public String obtenerRutaLogo(Sucursal sucursalLogin) {
		String rutaLogo = "";
		if(sucursalLogin.getId().toString().equals("1")) {
			
			rutaLogo = "/recursos/images/LOGO.png";
		}else if(sucursalLogin.getId().toString().equals("2")){
			rutaLogo = "/recursos/images/LOGO_ABARCA.png";
		}else if(sucursalLogin.getId().toString().equals("3")) {
			rutaLogo = "/recursos/images/LOGO_CONSORCIO.png";
		}else {
			rutaLogo = "/recursos/images/LOGO_ALDASA_BIENES_RAICES.png";
		}
		
		return rutaLogo;
	}
	
	public void listarDetalleDocumentoVenta(Imagen imagen) {
		if(imagen.getDocumentoVenta()==null) {
			addErrorMessage("Este voucher no esta enlazado con una boleta.");
			return;
		}
		
		montoLetra = numeroAletra.Convertir(imagen.getDocumentoVenta().getTotal()+"", true, "SOLES");
		lstDetalleDocumentoVentaSelected = detalleDocumentoVentaService.findByDocumentoVentaAndEstado(imagen.getDocumentoVenta(), true);
		
		PrimeFaces.current().executeScript("PF('docVentDialog').show();"); 
	}
	
	public String asignarColorReporteGerencial() {
		String color = "black";
		
		
		return color;
	}
	
	public void listarLotesGerencial(){	
		totalTerminados = 0;
		totalDisponibles = 0;
		totalAlDia = 0;
		totalAtrasados3a4 = 0;
		totalAtrasados5a6 = 0;
		totalAtrasados7aMas = 0;
		totalResueltos = 0;
		
		porcTerminado = 0;
		porcDisponible = 0;
		porcAlDia = 0;
		porc3a4 = 0;
		porc5a6 = 0;
		porc7aMas = 0;
		
		totalLotes = 0;
		
		int totalActivos = 0;
		
		if(proyectoGerencial!= null) {
			lstManzanaGerencial= manzanaService.findByProject(proyectoGerencial.getId());
			
			lstLotesGerencial = new ArrayList<>();
			if (!lstManzanaGerencial.isEmpty()) {
				int contManzana = 0;
				for (Manzana m : lstManzanaGerencial) {
					int mznAlDia = 0, mznTerminado = 0, mznDisponible = 0, mznAtrasado1 = 0, mznAtrasado2 = 0, mznAtrasado3 = 0, mznResuelto=0;
					
					List<Lote> lstLotesPorMz = loteService.findByProjectAndManzanaAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(proyectoGerencial, m, "%%");
					if (!lstLotesPorMz.isEmpty()) {
						for (Lote lt : lstLotesPorMz) {
							
							if(lt.getStatus().equals(EstadoLote.INACTIVO.getName())) {
								lt.setNombreLote(lt.getManzana().getName()+"-"+lt.getNumberLote() + (lt.getAmpliacion().equals("S") ? " (AMP)":""));
								lt.setColor("#9c9f9c");
								mznResuelto++;
								totalResueltos++;
							}else {
								lt.setNombreLote(lt.getManzana().getName()+"-"+lt.getNumberLote()+ (lt.getAmpliacion().equals("S") ? " (AMP)":""));
								lt.setColor("#3ff32d");
								
								Contrato contrato = contratoService.findByLoteAndEstado(lt, EstadoContrato.ACTIVO.getName());
								if (contrato != null) {
									totalActivos++;
									
									if (contrato.getCuotasAtrasadas() >= 0 && contrato.getCuotasAtrasadas() <= 2) {
										lt.setColor("#33beff");
										totalAlDia++;
										mznAlDia++;
									}
									if (contrato.getCuotasAtrasadas() >= 3 && contrato.getCuotasAtrasadas() <= 4) {
										lt.setColor("#DAF7A6");
										totalAtrasados3a4++;
										mznAtrasado1++;
									}
									if (contrato.getCuotasAtrasadas() >= 5 && contrato.getCuotasAtrasadas() <= 6) {
										lt.setColor("#FFC300");
										totalAtrasados5a6++;
										mznAtrasado2++;
									}
									if (contrato.getCuotasAtrasadas() >= 7) {
										lt.setColor("#FF5733");
										totalAtrasados7aMas++;
										mznAtrasado3++;
									}
									
									
									if (contrato.getUsuarioCobranza() != null) {
										lt.setNombreLote(lt.getManzana().getName()+"-"+lt.getNumberLote() + " ("+ contrato.getUsuarioCobranza().getUsername() + ")" +(lt.getAmpliacion().equals("S") ? " (AMP)":""));
									}
								}

								Contrato contratoTer = contratoService.findByLoteAndEstado(lt, EstadoContrato.TERMINADO.getName());
								if (contratoTer != null) {
									mznTerminado++;
									
									totalTerminados++;
									
									lt.setColor("#fc33ff");

									if (contratoTer.getUsuarioCobranza() != null) {
										lt.setNombreLote(lt.getManzana().getName()+"-"+lt.getNumberLote() + " ("+ contratoTer.getUsuarioCobranza().getUsername() + ")" + (lt.getAmpliacion().equals("S") ? " (AMP)":""));
									}
								}
								
								if(contrato == null && contratoTer == null) {
									totalDisponibles++;
									mznDisponible++;
								}
							}
							

							
							lstLotesGerencial.add(lt);
						}

						
						Lote lot = new Lote();
						lot.setId(0);
						lot.setNumberLote("x");
						lstLotesGerencial.add(lot);

						totalLotes = totalLotes + lstLotesPorMz.size();
					}
				
					
					lstManzanaGerencial.get(contManzana).setTerminados(mznTerminado);
					lstManzanaGerencial.get(contManzana).setDisponibles(mznDisponible);
					lstManzanaGerencial.get(contManzana).setAlDia(mznAlDia);
					lstManzanaGerencial.get(contManzana).setAtrasados1(mznAtrasado1);
					lstManzanaGerencial.get(contManzana).setAtrasados2(mznAtrasado2);
					lstManzanaGerencial.get(contManzana).setAtrasados3(mznAtrasado3);
					lstManzanaGerencial.get(contManzana).setResueltos(mznResuelto);
					
					
					contManzana++;
					
				}
			}
			cantidadLotes=0;
			
			if(!lstLotesGerencial.isEmpty()) {
				cantidadLotes = lstLotesGerencial.size();
				
			}
			
			
			//+++++++++  CALULAR PORCENTAJES
			porcDisponible =Double.parseDouble(String.format("%.2f", ((double)totalDisponibles * 100) / (double)totalLotes));
			porcTerminado = Double.parseDouble(String.format("%.2f", ((double)totalTerminados * 100) / (double)totalLotes));
			porcAlDia = Double.parseDouble(String.format("%.2f", ((double)totalAlDia * 100) / (double)totalActivos));
			porc3a4 = Double.parseDouble(String.format("%.2f", ((double)totalAtrasados3a4 * 100) / (double)totalActivos));
			porc5a6 =Double.parseDouble(String.format("%.2f", ((double)totalAtrasados5a6 * 100) / (double)totalActivos));
			porc7aMas = Double.parseDouble(String.format("%.2f", ((double)totalAtrasados7aMas * 100) / (double)totalActivos));
			porcResuelto =Double.parseDouble(String.format("%.2f", ((double)totalResueltos * 100) / (double)totalLotes));
		}
		
		
	}
	
	
	public void iniciarVariablesCambioLote() {
		proyectoCambio=null;
		lstManzanasCambio = new ArrayList<>();
		manzanaCambio = null;
		lstLotesCambio = new ArrayList<>();
		loteCambio = null;
	}
	
	public void saveCambioLote() {
		
		if(loteCambio== null) {
			addErrorMessage("Debes seleccionar un lote.");
			return;
		}
		
		if(contratoSelected.getLote().getId().equals(loteCambio.getId())) {
			addErrorMessage("Has seleccionado el mismo lote."); 
			return;
		}
		
		Contrato contratoActivo = contratoService.findByLoteAndEstado(loteCambio, EstadoContrato.ACTIVO.getName());
		Contrato contratoTerminado = contratoService.findByLoteAndEstado(loteCambio, EstadoContrato.TERMINADO.getName());
		
		if(contratoActivo != null || contratoTerminado != null) {
			addErrorMessage("Ya existe un contrato ACTIVO o TERMINADO con el lote seleccionado.");
			return;
		}
		
	
		Lote loteNuevo = loteService.findById(loteCambio.getId());
		
		if(loteNuevo.getStatus().equals(EstadoLote.SEPARADO.getName()) || loteNuevo.getStatus().equals(EstadoLote.VENDIDO.getName())) {
			addErrorMessage("El lote al que deseas cambiar ya se encuentra "+ loteNuevo.getStatus().toUpperCase()); 
			return;
		}
		
		
		// esto es para cambiar el lote a la plantilla de venta
		
//		List<PlantillaVenta> lstPlantillaVenta = plantillaVentaService.findByEstadoAndLote(EstadoPlantillaVentaType.TERMINADO.getName(), contratoSelected.getLote()); 
//		for(PlantillaVenta pv : lstPlantillaVenta) {
//			boolean cambiarLotePlantilla = false;
//			
//			if(contratoSelected.getPersonVenta()!=null) {
//				if(contratoSelected.getPersonVenta().getId().equals(pv.getPerson().getId())) { 
//					cambiarLotePlantilla = true;
//				}
//			}
//			if(contratoSelected.getPersonVenta2()!=null) {
//				if(contratoSelected.getPersonVenta2().getId().equals(pv.getPerson().getId())) { 
//					cambiarLotePlantilla = true;
//				}
//			}
//			if(contratoSelected.getPersonVenta3()!=null) {
//				if(contratoSelected.getPersonVenta3().getId().equals(pv.getPerson().getId())) { 
//					cambiarLotePlantilla = true;
//				}
//			}
//			if(contratoSelected.getPersonVenta4()!=null) {
//				if(contratoSelected.getPersonVenta4().getId().equals(pv.getPerson().getId())) { 
//					cambiarLotePlantilla = true;
//				}
//			}
//			if(contratoSelected.getPersonVenta5()!=null) {
//				if(contratoSelected.getPersonVenta5().getId().equals(pv.getPerson().getId())) { 
//					cambiarLotePlantilla = true;
//				}
//			}
//			
//			if(cambiarLotePlantilla) {
//				pv.setLote(loteCambio);
//				plantillaVentaService.save(pv);
//				
//				if(pv.getRequerimientoSeparacion()!= null) {
//					pv.getRequerimientoSeparacion().setLote(loteCambio); 
//					requerimientoSeparacionService.save(pv.getRequerimientoSeparacion());
//				}
//			}
//			
//		}
		
		
		contratoSelected.getLote().setStatus(EstadoLote.DISPONIBLE.getName()); 
		loteService.save(contratoSelected.getLote());
		
		contratoSelected.setLote(loteCambio);
		loteCambio.setStatus(EstadoLote.VENDIDO.getName());
		loteService.save(loteCambio);
		
		contratoService.save(contratoSelected);
		
		
		
		
		
		addInfoMessage("Se cambio de lote correctamente.");
		PrimeFaces.current().executeScript("PF('cambiarLoteDialog').hide();");
		
	}
	
	public void listarLotes() {
		if(manzanaCambio != null) {
			lstLotesCambio = loteService.findByProjectAndManzanaAndStatusLikeOrderByManzanaNameAscNumberLoteAsc(proyectoCambio, manzanaCambio, "%%");
		}else {
			lstLotesCambio = new ArrayList<>();
		}
	}
	
	public void listarManzanas() {
		manzanaCambio=null;
		loteCambio = null;
		lstLotesCambio = new ArrayList<>();
		lstManzanasCambio = new ArrayList<>();
		if(proyectoCambio != null) {
			lstManzanasCambio = manzanaService.findByProject(proyectoCambio.getId());
		}
	}
	
	public void actualizarCuotasAtrasadas() {
		List<Contrato> lstContratos = contratoService.findByEstado(estado);
		for(Contrato c : lstContratos) {
	
			int numCuotasAtrasadas=0;
			int numMesesDeuda = 0;
			int numCuotasPagadas=0;
			
			List<Cuota> lstcuotas = cuotaService.findByContratoAndEstadoOrderById(c, true);
			if(!lstcuotas.isEmpty()) {
				boolean detecta = false;
				
				for(Cuota cuota : lstcuotas) {
					if(cuota.getNroCuota()!=0) { 
						if(cuota.getPagoTotal().equals("N") && !cuota.isPrepago()) {	
							if(cuota.getFechaPago().before(new Date())) {
								numCuotasAtrasadas++;
								
								if(!detecta) {
									LocalDate fecha1 = cuota.getFechaPago().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
							        LocalDate fecha2 = new Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

							        // Calcula el período entre las dos fechas
							        Period periodo = Period.between(fecha1, fecha2);

							        // Calcula los meses transcurridos
							        numMesesDeuda = periodo.getYears() * 12 + periodo.getMonths();				
								}
								detecta=true;
								
							}
						}
						
						if(cuota.getPagoTotal().equals("S") && !cuota.isPrepago()) {
							numCuotasPagadas++;
						}
					}
				
				}
			}
			
			if(numCuotasAtrasadas != c.getCuotasAtrasadas() || numMesesDeuda != c.getMesesDeuda() || numCuotasPagadas != c.getCuotasPagadas()) {
				c.setCuotasAtrasadas(numCuotasAtrasadas);
				c.setMesesDeuda(numMesesDeuda);
				c.setCuotasPagadas(numCuotasPagadas);
				contratoService.save(c);
			}
		
		}	
		
		addInfoMessage("Se actualizó las cuotas atrasadas de los contratos "+ estado);
 		
	}
	
	public void sumarCuotasEspeciales() {
		totalCuotaEspecial = contratoService.totalCuotasEspeciales(estado);
	}
	
	public void eliminarArchivo() {
        File archivo = new File(navegacionBean.getSucursalLogin().getEmpresa().getRutaArchivoContrato() + archivoSelected.getNombreArchivo());
        
        if (archivo.exists()) {
            if (archivo.delete()) {
            	
            	archivoSelected.setEstado(false);
            	contratoArchivoService.save(archivoSelected);
            	
            	listarArchivosContrato();
            	
            	if(archivoSelected.isCompromisoPago()) {
            		contratoSelected.setCompromisoPago("NO");
                	contratoSelected.setFechaVencimientoComp(null);
                	contratoService.save(contratoSelected);
            	}	
            	
            	addInfoMessage("El archivo ha sido eliminado correctamente.");
            } else {
            	addErrorMessage("No se pudo eliminar el archivo.");
            }
        } else {
        	addErrorMessage("El archivo no existe.");
        }
    }
	
	public void subirImagenes() {
		if(file == null) {
			addErrorMessage("Por favor seleccionar un archivo."); 
			return;
		}
		
		if(nombreArchivoUpload.equals("")) {
			addErrorMessage("Ingresar un nombre para el archivo.");
			return;
		}else {
			nombreArchivoUpload = nombreArchivoUpload.trim();
			
			ContratoArchivo busqueda = contratoArchivoService.findByEstadoAndNombre(true, nombreArchivoUpload);
			if(busqueda!=null) {
				addErrorMessage("Ya existe un archivo con el mismo nombre, por favor intenta agregando los datos del lote.");
				return;
			}
			
		}
		
		if(compromisoPago) {
			if(fechaCompromiso==null) {
				addErrorMessage("Seleccionar una fecha de vencimiento del compromiso.");
				return;
			}
		}
		
		String rename = nombreArchivoUpload + "." + getExtension(file.getFileName()); 
		
		ContratoArchivo contratoArchivo = new ContratoArchivo();
		contratoArchivo.setContrato(contratoSelected);
		contratoArchivo.setNombreArchivo(rename);
		contratoArchivo.setNombre(nombreArchivoUpload);
		contratoArchivo.setEstado(true);
		contratoArchivo.setCompromisoPago(compromisoPago); 
		contratoArchivo.setFechaVencimiento(compromisoPago?fechaCompromiso:null);
		contratoArchivo.setUsuarioRegistro(navegacionBean.getUsuarioLogin());
		contratoArchivo.setFechaRegistro(new Date());
		contratoArchivo.setIncluirCorreo(false);
		contratoArchivoService.save(contratoArchivo);
		
		if(compromisoPago) {
			contratoSelected.setCompromisoPago("SI");
			contratoSelected.setFechaVencimientoComp(fechaCompromiso);
			contratoService.save(contratoSelected);
		}
		
        subirArchivo(rename, file);
        listarArchivosContrato();
        nombreArchivoUpload= "";
        file=null;
        compromisoPago=false;
//        addInfoMessage("Se subío correctamente el archivo");
            
		
	}
	
	public void subirArchivo(String nombre, UploadedFile file) {
		//  File result = new File("/home/imagen/IMG-DOCUMENTO-VENTA/" + nombre);
		//  File result = new File("C:\\IMG-DOCUMENTO-VENTA\\" + nombre);
	  File result = new File(navegacionBean.getSucursalLogin().getEmpresa().getRutaArchivoContrato() + nombre);
	
		  try {
		
		      FileOutputStream fileOutputStream = new FileOutputStream(result);
		
		      byte[] buffer = new byte[1024];
		
		      int bulk;
		
		      // Here you get uploaded picture bytes, while debugging you can see that 34818
		      InputStream inputStream = file.getInputStream();
		
		      while (true) {
		
		          bulk = inputStream.read(buffer);
		
		          if (bulk < 0) {
		
		              break;
		
		          } //end of if
		
		          fileOutputStream.write(buffer, 0, bulk);
		          fileOutputStream.flush();
		
		      } //end fo while(true)
		
		      fileOutputStream.close();
		      inputStream.close();
		
		      addInfoMessage("El archivo subió correctamente.");
		
		  } catch (IOException e) {
		      e.printStackTrace();     
		      addErrorMessage("El archivo no se pudo subir.");
		  }
	}
	
	public static String getExtension(String filename) {
        int index = filename.lastIndexOf('.');
        if (index == -1) {
            return "";
        } else {
            return filename.substring(index + 1);
        }
    }
	
	public void listarArchivosContrato() {
		lstContratoArchivoSelected = contratoArchivoService.findByEstadoAndContrato(true, contratoSelected);
	}
	
	public void procesarExcelObsContrato() {
		PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').show();"); 
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Observacion Contrato");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("PROYECTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("MANZANA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("OBSERVACIÓN");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("FECHA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("USUARIO");cellSub1.setCellStyle(styleTitulo);
		
		int index = 1;
		
		fechaIniObs.setHours(0);
		fechaIniObs.setMinutes(0);
		fechaIniObs.setSeconds(0);
        fechaFinObs.setHours(23);
        fechaFinObs.setMinutes(59);
        fechaFinObs.setSeconds(59);
		
		lstObsContrato = observacionContratoService.findByEstadoAndFechaRegistroBetween(true, fechaIniObs, fechaFinObs);
		
		if (!lstObsContrato.isEmpty()) {
			for (ObservacionContrato d : lstObsContrato) {
				
				
				rowSubTitulo = sheet.createRow(index);
				cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(d.getContrato().getLote().getProject().getName());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(d.getContrato().getLote().getManzana().getName());cellSub1.setCellStyle(styleBorder);				
				cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(d.getContrato().getLote().getNumberLote());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(d.getObservacion() == null ? "" : d.getObservacion());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(d.getFechaRegistro() == null ? "" : sdfFull.format(d.getFechaRegistro()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(d.getUsuario() == null ? "" : d.getUsuario().getUsername());cellSub1.setCellStyle(styleBorder);
				
				
				index++;
			}
		}
		
		
		for (int j = 0; j <= 5; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreArchivoObsContrato);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes = DefaultStreamedContent.builder().name(nombreArchivoObsContrato).contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreArchivoObsContrato))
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
	
	public void procesarExcelRepLotesLibres() {
		String nombreArchivo = "Reporte Lotes Libres.xlsx";
		PrimeFaces.current().executeScript("PF('blockUIWidgetGeneral').show();"); 
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Observacion Contrato");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Row rowSubTitulo2 = sheet.createRow(1);
		Cell cellSub1 = null;
		Cell cellSub2 = null;
		
		int indexCabeceraNivel1 = 0;
		for(Project p : lstProyectoLoteLibre) {
			cellSub1 = rowSubTitulo.createCell(indexCabeceraNivel1);cellSub1.setCellValue(p.getName());cellSub1.setCellStyle(styleTitulo);
			
			cellSub2 = rowSubTitulo2.createCell(indexCabeceraNivel1);cellSub2.setCellValue("MZ-LT");cellSub2.setCellStyle(styleTitulo);
			cellSub2 = rowSubTitulo2.createCell(indexCabeceraNivel1+1);cellSub2.setCellValue("ÁREA");cellSub2.setCellStyle(styleTitulo);
			cellSub2 = rowSubTitulo2.createCell(indexCabeceraNivel1+2);cellSub2.setCellValue("ESQUINA");cellSub2.setCellStyle(styleTitulo);
			
			
			
			indexCabeceraNivel1 = indexCabeceraNivel1 +3;
			
			sheet.addMergedRegion(new CellRangeAddress(0, 0, indexCabeceraNivel1-3, indexCabeceraNivel1-1)); 
		}
		
		
		
		
		int index = -1;

		if (!lstProyectoLoteLibre.isEmpty()) {
		    for (Project p : lstProyectoLoteLibre) {

		        int indexFila = 2; // 🔹 reinicia la fila para cada proyecto

		        List<Lote> lstLotesLibres = loteService.findByProjectOrderByManzanaNameAscNumberLoteAsc(p); 

		        if (!lstLotesLibres.isEmpty()) {
		            for (Lote lt : lstLotesLibres) {

		                Contrato contActivo = contratoService.findByLoteAndEstado(lt, EstadoContrato.ACTIVO.getName());

		                Contrato contTerminado = contratoService.findByLoteAndEstado(lt, EstadoContrato.TERMINADO.getName());

		                if (contActivo == null && contTerminado == null) {

		                    Row row = sheet.getRow(indexFila);
		                    if (row == null) {
		                        row = sheet.createRow(indexFila);
		                    }

		                    Cell cell = row.createCell(index + 1);
		                    cell.setCellValue(lt.getManzana().getName() + "-" + lt.getNumberLote());cell.setCellStyle(styleBorder);

		                    cell = row.createCell(index + 2);
		                    cell.setCellValue(lt.getArea() == null ? "" : lt.getArea() + "");cell.setCellStyle(styleBorder);

		                    cell = row.createCell(index + 3);
		                    cell.setCellValue(lt.isEsquina() ? "SI": "");cell.setCellStyle(styleBorder);

		                    indexFila++;
		                }
		            }
		        }

		        index = index + 3;
		    }
		}



		
		
		for (int j = 0; j <= indexCabeceraNivel1; j++) {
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
			fileRepLotesLibres = DefaultStreamedContent.builder().name(nombreArchivo).contentType("aplication/xls")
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
	
	public void procesarResumenContrato() {
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Resumen Venta Contrato");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("PROYECTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("MANZANA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("FECHA VENTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("TIPO VENTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("MONTO VENTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("INICIAL");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("NUMERO CUOTAS");cellSub1.setCellStyle(styleTitulo); 
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("CLIENTE(S)");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("DNI");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("DIRECCION");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("CORREO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("TELEFONO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("CELULAR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("FIRMÓ CONTRATO?");cellSub1.setCellStyle(styleTitulo);
		
		int index = 1;
		
        List<Contrato> lstContrato = new ArrayList<>();
        
        if(year==0 && month ==0) {
        	lstContrato = contratoService.findByEstado(estado);
        }
        if(year!=0 && month ==0) {
        	lstContrato = contratoService.findByEstadoAndFechaVentaYear(estado,year);
        }
        if(year==0 && month !=0) {
        	lstContrato = contratoService.findByEstadoAndFechaVentaMonth(estado, month);
        }
        if(year!=0 && month !=0) {
        	lstContrato = contratoService.findByEstadoAndFechaVentaYearAndFechaVentaMonth(estado, year, month);
        }
        
		
		if (!lstContrato.isEmpty()) {
			for (Contrato d : lstContrato) {
				
				
				rowSubTitulo = sheet.createRow(index);
				cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(d.getLote().getProject().getName());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(d.getLote().getManzana().getName());cellSub1.setCellStyle(styleBorder);				
				cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(d.getLote().getNumberLote());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(sdf.format(d.getFechaVenta()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(d.getTipoPago());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(d.getMontoVenta()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(d.getMontoInicial() == null ? "" : d.getMontoInicial()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(d.getNumeroCuota() == null ? "" : d.getNumeroCuota()+"");cellSub1.setCellStyle(styleBorder);
				
				String nomClientes = d.getPersonVenta().getSurnames()+" "+d.getPersonVenta().getNames()+" \n";
				if(d.getPersonVenta2() != null) nomClientes = nomClientes+ d.getPersonVenta2().getSurnames()+" "+d.getPersonVenta2().getNames()+" \n";
				if(d.getPersonVenta3() != null) nomClientes = nomClientes+ d.getPersonVenta3().getSurnames()+" "+d.getPersonVenta3().getNames()+" \n";
				if(d.getPersonVenta4() != null) nomClientes = nomClientes+ d.getPersonVenta4().getSurnames()+" "+d.getPersonVenta4().getNames()+" \n";
				if(d.getPersonVenta5() != null) nomClientes = nomClientes+ d.getPersonVenta5().getSurnames()+" "+d.getPersonVenta5().getNames()+" \n";
				
				String dniClientes = d.getPersonVenta().getDni()+" \n";
				if(d.getPersonVenta2() != null) dniClientes = dniClientes+ d.getPersonVenta2().getDni()+" \n";
				if(d.getPersonVenta3() != null) dniClientes = dniClientes+ d.getPersonVenta3().getDni()+" \n";
				if(d.getPersonVenta4() != null) dniClientes = dniClientes+ d.getPersonVenta4().getDni()+" \n";
				if(d.getPersonVenta5() != null) dniClientes = dniClientes+ d.getPersonVenta5().getDni()+" \n";
				
				String direccionClientes = d.getPersonVenta().getAddress()+" \n";
				if(d.getPersonVenta2() != null) direccionClientes = direccionClientes+ d.getPersonVenta2().getAddress()+" \n";
				if(d.getPersonVenta3() != null) direccionClientes = direccionClientes+ d.getPersonVenta3().getAddress()+" \n";
				if(d.getPersonVenta4() != null) direccionClientes = direccionClientes+ d.getPersonVenta4().getAddress()+" \n";
				if(d.getPersonVenta5() != null) direccionClientes = direccionClientes+ d.getPersonVenta5().getAddress()+" \n";
				
				String correoClientes = d.getPersonVenta().getEmail()+" \n";
				if(d.getPersonVenta2() != null) correoClientes = correoClientes+ d.getPersonVenta2().getEmail()+" \n";
				if(d.getPersonVenta3() != null) correoClientes = correoClientes+ d.getPersonVenta3().getEmail()+" \n";
				if(d.getPersonVenta4() != null) correoClientes = correoClientes+ d.getPersonVenta4().getEmail()+" \n";
				if(d.getPersonVenta5() != null) correoClientes = correoClientes+ d.getPersonVenta5().getEmail()+" \n";
				
				String telefonoClientes = d.getPersonVenta().getPhone()+" \n";
				if(d.getPersonVenta2() != null) telefonoClientes = telefonoClientes+ d.getPersonVenta2().getPhone()+" \n";
				if(d.getPersonVenta3() != null) telefonoClientes = telefonoClientes+ d.getPersonVenta3().getPhone()+" \n";
				if(d.getPersonVenta4() != null) telefonoClientes = telefonoClientes+ d.getPersonVenta4().getPhone()+" \n";
				if(d.getPersonVenta5() != null) telefonoClientes = telefonoClientes+ d.getPersonVenta5().getPhone()+" \n";
				
				String celularClientes = d.getPersonVenta().getCellphone()+" \n";
				if(d.getPersonVenta2() != null) celularClientes = celularClientes+ d.getPersonVenta2().getCellphone()+" \n";
				if(d.getPersonVenta3() != null) celularClientes = celularClientes+ d.getPersonVenta3().getCellphone()+" \n";
				if(d.getPersonVenta4() != null) celularClientes = celularClientes+ d.getPersonVenta4().getCellphone()+" \n";
				if(d.getPersonVenta5() != null) celularClientes = celularClientes+ d.getPersonVenta5().getCellphone()+" \n";
				
				
				
				cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(nomClientes);cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(dniClientes);cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(direccionClientes);cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(correoClientes);cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(telefonoClientes);cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(celularClientes);cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(d.isFirma() ? "SI": "NO");cellSub1.setCellStyle(styleBorder);
				
				
				index++;
			}
		}
		
		
		for (int j = 0; j <= 14; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreResumenContrato);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileResumen = DefaultStreamedContent.builder().name(nombreResumenContrato).contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreResumenContrato))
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
	
	public String convertirHoraFull(Date hora) {
		String a = "";
		if(hora != null) {
			a = sdfFull.format(hora);
		}
		
		return a;
	}
	
	public void verVouchersPago() {
		loadImageDocumentoBean.setNombreArchivo("0.png");
		lstImagenVoucher = new ArrayList<>();
		List<DocumentoVenta> lstDocumentoVentaVoucher = new ArrayList<>();
		
//		List<Imagen> lstImagenLote = imagenService.findByLoteAndEstado(contratoSelected.getLote(), true);
//		if(!lstImagenLote.isEmpty()) {
//			lstImagenVoucher.addAll(lstImagenLote);
//		}
		
		List<DetalleImagenLote> lstDetalleImagen = new ArrayList<>();
		
		lstDetalleImagen =  detalleImagenLoteService.findByEstadoAndLoteAndImagenEstado(true, contratoSelected.getLote(), true); 
		if(!lstDetalleImagen.isEmpty()) {
			for(DetalleImagenLote det : lstDetalleImagen) {
				lstImagenVoucher.add(det.getImagen());
			}
			
		}
		
		
		List<DetalleDocumentoVenta> lstDetalleDocumentoVentaSep = new ArrayList<>();
		RequerimientoSeparacion rq = requerimientoSeparacionService.findByContrato(contratoSelected);
		if(rq != null) {
			List<DetalleRequerimientoSeparacion> lstDetReq = detalleRequerimientoSeparacionService.findByEstadoAndRequerimientoSeparacion(true, rq);
			for(DetalleRequerimientoSeparacion dt : lstDetReq) {
				if(dt.getDetalleDocumentoVenta()!= null) {
					lstDetalleDocumentoVentaSep.add(dt.getDetalleDocumentoVenta());
				}
			}
		}
		
		
		List<DetalleDocumentoVenta> lstDetalleDocumentoVenta  = detalleDocumentoVentaService.findByDocumentoVentaEstadoAndCuotaContratoOrderByCuotaContratoIdAsc(true, contratoSelected);
		
		lstDetalleDocumentoVentaSep.addAll(lstDetalleDocumentoVenta);
		
//		if(lstDetalleDocumentoVenta.isEmpty()) {
//			addWarnMessage("No se ha encontrado ningun documento de venta."); 
//			return;
//		}
		
		for(DetalleDocumentoVenta det1: lstDetalleDocumentoVentaSep) {
			if(lstDocumentoVentaVoucher.isEmpty()) {
				if(!det1.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("C") && !det1.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("D")) {
					if(det1.getDocumentoVenta().getNotacredito()==null &&  det1.getDocumentoVenta().getNotaDebito()==null) {
						lstDocumentoVentaVoucher.add(det1.getDocumentoVenta());
					}else {
						if(det1.getDocumentoVenta().getNotacredito()!=null) {
							if(det1.getDocumentoVenta().getNotacredito()==false) {
								lstDocumentoVentaVoucher.add(det1.getDocumentoVenta());
								continue;
							}
							
						}
						if(det1.getDocumentoVenta().getNotaDebito()!=null) {
							if(det1.getDocumentoVenta().getNotaDebito()==false) { 
								lstDocumentoVentaVoucher.add(det1.getDocumentoVenta());
								continue;
							}
						}
						
					}
					
				}
				
			}else {
				boolean encuentra = false;
				for(DocumentoVenta dv : lstDocumentoVentaVoucher) {
					if(dv.getId().equals(det1.getDocumentoVenta().getId())) {
						encuentra = true;
					}
				}
				
				if(!encuentra) {
					if(!det1.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("C") && !det1.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("D")) {
						if(det1.getDocumentoVenta().getNotacredito()==null &&  det1.getDocumentoVenta().getNotaDebito()==null) {
							lstDocumentoVentaVoucher.add(det1.getDocumentoVenta());
						}else {
							if(det1.getDocumentoVenta().getNotacredito()!=null) {
								if(det1.getDocumentoVenta().getNotacredito()==false) {
									lstDocumentoVentaVoucher.add(det1.getDocumentoVenta());
									continue;
								}
								
							}
							if(det1.getDocumentoVenta().getNotaDebito()!=null) {
								if(det1.getDocumentoVenta().getNotaDebito()==false) { 
									lstDocumentoVentaVoucher.add(det1.getDocumentoVenta());
									continue;
								}
							}
							
						}
						
					}
				}
			}
		}
		
		for(DocumentoVenta d : lstDocumentoVentaVoucher) {
			
			
//			if(contratoSelected.getEstado().equals(EstadoContrato.RESUELTO.getName())) {
//				List<Imagen> lstImagenDV = imagenService.findByDocumentoVentaAndEstadoAndResuelto(d, true, true);
//				
//				if(!lstImagenDV.isEmpty()) {
//					lstImagenVoucher.addAll(lstImagenDV);
//				}
//			}else {
//				List<Imagen> lstImagenDV = imagenService.findByDocumentoVentaAndEstadoAndResuelto(d, true, false);
//				if(!lstImagenDV.isEmpty()) {
//					lstImagenVoucher.addAll(lstImagenDV);
//				}
//			}
			
			
			if(contratoSelected.getEstado().equals(EstadoContrato.RESUELTO.getName())) {
				List<Imagen> lstImagenDV = imagenService.findByDocumentoVentaAndEstado(d, true);
				
				if(!lstImagenDV.isEmpty()) {
					lstImagenVoucher.addAll(lstImagenDV);
				}
			}else {
				List<Imagen> lstImagenDV = imagenService.findByDocumentoVentaAndEstadoAndResuelto(d, true, false);
				if(!lstImagenDV.isEmpty()) {
					lstImagenVoucher.addAll(lstImagenDV);
				}
			}
			
			
			
			
			
		}
		
//		PrimeFaces.current().executeScript("PF('voucherDialog').show();"); 
		
	}
	
	public String obtenerDetalleBoleta(DocumentoVenta documentoVenta) {
		String detalle="";
		if(documentoVenta!=null) {
			
			List<DetalleDocumentoVenta> lstDet = detalleDocumentoVentaService.findByDocumentoVentaAndEstado(documentoVenta, true);
			
			int cont = 0;
			for(DetalleDocumentoVenta det: lstDet) {
				if(cont !=0) {
					detalle = detalle+ " \n";
				}
				
				detalle = detalle + det.getDescripcion()+".";
				cont++;
			}
			
			
		}
		
		
		return detalle;
	}
	
	public void actualizarPersonaContrato() {
        contratoService.save(contratoSelected);
        PrimeFaces.current().executeScript("PF('cambiarTitularDialog').hide();");
        addInfoMessage("Se actualizó los titulares del contrato.");
    }
	
	public void procesarExcel() {		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Reporte Contratos");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("PROYECTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("MANZANA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("LOTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("CLIENTE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("DNI");cellSub1.setCellStyle(styleTitulo);
		
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("TIPO VENTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("FECHA VENTA");cellSub1.setCellStyle(styleTitulo);
		
		
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("FECHA PRIMERO CUOTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("FECHA PROX CUOTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("IMPORTE PROX CUOTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("CUOTAS PROGRAMADAS");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("MESES TRANSCURRIDOS");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("CUOTAS PAGADAS");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("CUOTAS ATRADASAS");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("MONTO CUOTAS PAGADAS");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("MONTO CUOTAS ATRASADAS");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("SALDO PENDIENTE");cellSub1.setCellStyle(styleTitulo); 
		cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue("ASESOR COBRANZA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(18);cellSub1.setCellValue("FIRMA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(19);cellSub1.setCellValue("MINUTA LEGALIZADA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(20);cellSub1.setCellValue("MINUTA AUTORIZADA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(21);cellSub1.setCellValue("ESCRITURA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(22);cellSub1.setCellValue("INDEPENDIZACION");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(22);cellSub1.setCellValue("I.P");cellSub1.setCellStyle(styleTitulo);

		
		List<Contrato> lstContratos = null; 
		if(projectFilter == null) {
			lstContratos = contratoService.findByEstadoAndLoteProjectSucursal(estado, navegacionBean.getSucursalLogin()); 
		}else {
			lstContratos = contratoService.findByEstadoAndLoteProjectSucursalAndLoteProject(estado, navegacionBean.getSucursalLogin(), projectFilter); 
		}
		
		int index = 1;
		BigDecimal total = BigDecimal.ZERO;
		
		if (!lstContratos.isEmpty()){
			for(Contrato c : lstContratos) {
				
				int numCuotasProg = 0;
				int numCuotasPagadas=0;
				int numCuotasPendientes=0;
				int numCuotasAtrasadas=0;
				
				Date fechaProxCuota = null;
				BigDecimal montoProxCuota = BigDecimal.ZERO;
				BigDecimal montoPagado = BigDecimal.ZERO;
				BigDecimal montoAtrasado = BigDecimal.ZERO;
				BigDecimal montoPendiente = BigDecimal.ZERO;
				
				LocalDate fecha1 = null;
		        LocalDate fecha2 = null;
		        int mesesTranscurridos = 0;
		        
		        if(!c.getTipoPago().equals("Contado")) {
		        	fecha1 = c.getFechaPrimeraCuota().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
			        fecha2 = new Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
			        
			     // Calcula el período entre las dos fechas
			        Period periodo = Period.between(fecha1, fecha2);
			        
			        // Calcula los meses transcurridos
			        mesesTranscurridos = periodo.getYears() * 12 + periodo.getMonths();	
		        }else {
		        	System.out.println("aqui");
		        }

		        

		       			
				List<Cuota> lstcuotas = cuotaService.findByContratoAndEstadoOrderById(c, true);
				List<Cuota> lstcuotasPendientes = new ArrayList<>();
				List<Cuota> lstcuotasPagadas = new ArrayList<>();
				
				System.out.println("tmaño cuota: "+lstcuotas.size());
				if(!lstcuotas.isEmpty()) {
					for(Cuota cuota : lstcuotas) {
						if(cuota.getNroCuota()!=0) {
							numCuotasProg++;
							
							if(cuota.getPagoTotal().equals("S") && !cuota.isPrepago()) {
								numCuotasPagadas++;
								montoPagado = montoPagado.add(cuota.getCuotaTotal());
							}
							
							if(cuota.getPagoTotal().equals("N") && !cuota.isPrepago()) {
								numCuotasPendientes++;
								montoPendiente = montoPendiente.add(cuota.getCuotaTotal().subtract(cuota.getAdelanto()));
								
								
								if(fechaProxCuota==null) {
									fechaProxCuota = cuota.getFechaPago();
									montoProxCuota = cuota.getCuotaTotal();
								}
								
								if(cuota.getFechaPago().before(new Date())) {
									numCuotasAtrasadas++;
									montoAtrasado = montoAtrasado.add(cuota.getCuotaTotal().subtract(cuota.getAdelanto()));
								}
							}
							
							if(cuota.getPagoTotal().equals("S") && cuota.isPrepago()) {
								montoPagado = montoPagado.add(cuota.getCuotaTotal());
							}
						}
					}
				}
				
				total = total.add(montoPendiente);
				
				
				rowSubTitulo = sheet.createRow(index);
				cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(c.getLote().getProject().getName());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(c.getLote().getManzana().getName());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(c.getLote().getNumberLote());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(c.getPersonVenta().getSurnames()+" "+ c.getPersonVenta().getNames());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(c.getPersonVenta().getDni());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(c.getTipoPago());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(sdf.format(c.getFechaVenta()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(c.getFechaPrimeraCuota() == null ? "" : sdf.format(c.getFechaPrimeraCuota()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(fechaProxCuota==null?"": sdf.format(fechaProxCuota));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(montoProxCuota+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(numCuotasProg+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(mesesTranscurridos+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(numCuotasPagadas+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(numCuotasAtrasadas+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(montoPagado.doubleValue());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(montoAtrasado.doubleValue());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(montoPendiente.doubleValue());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue(c.getUsuarioCobranza() == null? "": c.getUsuarioCobranza().getUsername());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(18);cellSub1.setCellValue(c.isFirma()?"SI":"NO");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(19);cellSub1.setCellValue(c.isMinutaLegalizada()?"SI":"NO");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(20);cellSub1.setCellValue(c.isMinutaAutorizada()?"SI":"NO");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(21);cellSub1.setCellValue(c.isEscritura()?"SI":"NO");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(22);cellSub1.setCellValue(c.isIndependizacion()?"SI":"NO");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(23);cellSub1.setCellValue(c.isInscripcionPredio()?"SI":"NO");cellSub1.setCellStyle(styleBorder);

				index++;
			}
		}
		
		rowSubTitulo = sheet.createRow(index);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(total.doubleValue());cellSub1.setCellStyle(styleBorder);
		
		
		for (int j = 0; j <= 23; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreArchivoReporte);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes = DefaultStreamedContent.builder().name(nombreArchivoReporte).contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreArchivoReporte))
					.build();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void procesarExcelVoucher() {		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Reporte Voucher");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("N° CUENTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("MONTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("BANCO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("FECHA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("N° OPERACION");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("DOCUMENTO DE VENTA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("DETALLE DOCUMENTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("COMENTARIO");cellSub1.setCellStyle(styleTitulo);
		
		
		int index = 1;
		for(Imagen c : lstImagenVoucher) {
			rowSubTitulo = sheet.createRow(index);
			cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(c.getCuentaBancaria().getNumero());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(c.getMonto()+"");cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(c.getCuentaBancaria().getBanco().getNombre());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(c.getFecha()==null ? "" : sdfFull.format(c.getFecha()));cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(c.getNumeroOperacion());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(c.getDocumentoVenta() !=null? c.getDocumentoVenta().getSerie()+"-"+c.getDocumentoVenta().getNumero():"");cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(c.getDocumentoVenta() !=null? obtenerDetalleBoleta(c.getDocumentoVenta()): "");cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(c.getComentario() !=null? c.getComentario() : "");cellSub1.setCellStyle(styleBorder);
			
			
			index++;
		}
		
		
		rowSubTitulo = sheet.createRow(index);
		
		
		for (int j = 0; j <= 7; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreArchivoReporteVoucher);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDesVoucher = DefaultStreamedContent.builder().name(nombreArchivoReporteVoucher).contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreArchivoReporteVoucher))
					.build();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void cambiarEstadoFirma(Contrato contrato) {
		if(contrato.isFirma()) {
			contrato.setFirma(false);
		}else {
			contrato.setFirma(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la firma del contrato correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar la firma del contrato.");
		}
	}
	
	public void cambiarEstadoMinutaLegalizada(Contrato contrato) {
		if(contrato.isMinutaLegalizada()) {
			contrato.setMinutaLegalizada(false);
		}else {
			contrato.setMinutaLegalizada(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la minuta legalizada del contrato correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar el contrato.");
		}
	}
	
	public void cambiarEstadoMinutaAutorizada(Contrato contrato) {
		if(contrato.isMinutaAutorizada()) {
			contrato.setMinutaAutorizada(false);
		}else {
			contrato.setMinutaAutorizada(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la minuta autorizada del contrato correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar el contrato.");
		}
	}
	
	public void cambiarEstadoEscritura(Contrato contrato) {
		if(contrato.isEscritura()) {
			contrato.setEscritura(false);
		}else {
			contrato.setEscritura(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la escritura del contrato correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar el contrato.");
		}
	}
	
	public void cambiarEstadoIndependizacion(Contrato contrato) {
		if(contrato.isIndependizacion()) {
			contrato.setIndependizacion(false);
		}else {
			contrato.setIndependizacion(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la independizacion del contrato correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar el contrato.");
		}
	}
	
	public void cambiarIP(Contrato contrato) {
		if(contrato.isInscripcionPredio()) {
			contrato.setInscripcionPredio(false);
		}else {
			contrato.setInscripcionPredio(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la inscrpcion de predio del contrato correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar el contrato.");
		}
	}
	
	public void cambiarEstadoPagoIndependizacion(Contrato contrato) {
		if(contrato.isPagoIndependizacion()) {
			contrato.setPagoIndependizacion(false);
		}else {
			contrato.setPagoIndependizacion(true);
		}
		Contrato cambioFirma = contratoService.save(contrato);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó el pago de Independización correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar la firma del contrato.");
		}
	}
	
	public void cambiarPagoTotalCuota(Cuota cuota) {
		if(cuota.getPagoTotal().equals("S")) {
			cuota.setPagoTotal("N");
		}else {
			cuota.setPagoTotal("S");
		}
		Cuota cambioFirma = cuotaService.save(cuota);
		if(cambioFirma!=null) {
			addInfoMessage("Se actualizó la cuota correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar la cuota.");
		}
	}
	
	public void eliminarFilaCronograma(Cuota cuota) {
		cuota.setEstado(false);
		Cuota cambioFirma = cuotaService.save(cuota);
		if(cambioFirma!=null) {
			Cuota ultimaCuota = cuotaService.findTopByContratoAndEstadoOrderByNroCuotaDesc(contratoSelected, true);
			if(ultimaCuota != null) {
				contratoSelected.setNumeroCuota(ultimaCuota.getNroCuota());
				contratoService.save(contratoSelected);
			}
			
			verCronogramaPago();
			addInfoMessage("Se actualizó la cuota correctamente.");
		}else {
			addErrorMessage("No se pudo actualizar la cuota.");
		}
	}
	
	public void deleteObs() {
		
		obsSelected.setEstado(false);
		observacionContratoService.save(obsSelected);
		addInfoMessage("Observación eliminado.");
		cargarListaObservacion();
	}
	
	public void cargarListaObservacion() {
		lstObservacionContrato = observacionContratoService.findByEstadoAndContratoOrderByFechaRegistroDesc(true, contratoSelected);
	}
	
	public void anadirObsContrato() {
		
		if(observacion.equals("")) {
			addErrorMessage("Agrege una observación.");
			return;
		}
		
		ObservacionContrato obs = new ObservacionContrato(); 
		obs.setContrato(contratoSelected);
		obs.setUsuario(navegacionBean.getUsuarioLogin());
		obs.setObservacion(observacion);
		obs.setFechaRegistro(new Date());
		obs.setEstado(true);
		ObservacionContrato observ =  observacionContratoService.save(obs);
			
		if(observ!=null) {
			cargarListaObservacion();
			addInfoMessage("Se guardó correctamente.");
			observacion="";
			
		}else {
			addErrorMessage("No se pudo guardar.");
		}
		
		
	}
	
	public void editarFecha(Cuota cuota) {
		if(cuota.getFechaPago()!=null) {
			cuotaService.save(cuota);
			
            addInfoMessage("Se cambió la fecha correctamente.");
		}
		verCronogramaPago();
	}
	
	public void editarNumeroCuota(Cuota cuota) {
		if(cuota.getNroCuota() != null) {
			cuotaService.save(cuota);
			
            addInfoMessage("Se cambió el número de cuota correctamente.");
		}else {
			addErrorMessage("Debes ingresar un número.");
		}
		verCronogramaPago();
	}
	
	public void editarInteres(Cuota cuota) {
		if(cuota.getInteres()!=null) {
			cuota.setCuotaTotal(cuota.getCuotaSI().add(cuota.getInteres()));
			cuotaService.save(cuota);
			
            addInfoMessage("Se cambió el interés correctamente.");
		}
		verCronogramaPago();
	}
	
	public void editarTotalCuota(Cuota cuota) {
		if(cuota.getCuotaTotal()!=null) {
			cuotaService.save(cuota);
			
            addInfoMessage("Se cambió el total correctamente.");
		}
		verCronogramaPago();
	}
	
	public void editarAdelanto(Cuota cuota) {
		if(cuota.getAdelanto()!=null) {
			cuotaService.save(cuota);
			
            addInfoMessage("Se cambió el adelanto correctamente.");
		}
		verCronogramaPago();
	}
	
	public void onCellEdit(CellEditEvent event) throws ParseException {
		
		Cuota cuota = lstCuotaVista.get(event.getRowIndex());
//		Cuota cuotasiguiente = null;
//		if(event.getRowIndex()!= (lstCuotaVista.size()-1)) {
//			cuotasiguiente = lstCuotaVista.get(event.getRowIndex()+1);
//		}
		Column column = (Column) event.getColumn();
		
		if (column.getId().equals("idCuotaSI")) {
			BigDecimal montoOld = new BigDecimal(event.getOldValue().toString());
						
			if(event.getNewValue()==null) {
				cuota.setCuotaSI(montoOld);
				addErrorMessage("Ingresar monto.");
				return;
			}
			
			BigDecimal monto = new BigDecimal(event.getNewValue().toString());
			
			
//			if(monto.compareTo(BigDecimal.ZERO)==-1) {
//				cuota.setCuotaSI(montoOld);
//				addErrorMessage("El monto tiene que se mayor a 0.");
//				return;
//			}
//			if(monto.compareTo(BigDecimal.ZERO)==0) {
//				cuota.setCuotaSI(montoOld);
//				addErrorMessage("El monto tiene que se mayor a 0.");
//				return;
//			}
			
		
//			BigDecimal diferencia = BigDecimal.ZERO;   
//			if(monto.compareTo(montoOld)==-1) {
//				diferencia = montoOld.subtract(monto);
//				if(cuotasiguiente!=null)cuotasiguiente.setCuotaSI(cuotasiguiente.getCuotaSI().add(diferencia));
//			}else if(monto.compareTo(montoOld)==1){
//				diferencia = monto.subtract(montoOld);
//				if(cuotasiguiente!=null)cuotasiguiente.setCuotaSI(cuotasiguiente.getCuotaSI().subtract(diferencia));
//			}
			
			cuota.setCuotaTotal(cuota.getCuotaSI().add(cuota.getInteres()));
//			if(cuotasiguiente!=null)cuotasiguiente.setCuotaTotal(cuotasiguiente.getCuotaSI().add(cuotasiguiente.getInteres()));
			
			cuotaService.save(cuota);
//			if(cuotasiguiente!=null)cuotaService.save(cuotasiguiente);
			verCronogramaPago();
			addInfoMessage("Se cambió correctamente el monto");
		}
			
    }

	public void generarPdfCronograma() {
		if (lstCuotaVista == null || lstCuotaVista.isEmpty()) {
			addInfoMessage("No hay datos para mostrar");
		} else {
					
			dt = new DataSourceCronogramaPago();
			for (int i = 0; i < lstCuotaVista.size(); i++) {

				lstCuotaVista.get(i).setContrato(contratoSelected);
				
				dt.addResumenDetalle(lstCuotaVista.get(i));
			}

			parametros = new HashMap<String, Object>();
			parametros.put("MZ-LT", contratoSelected.getLote().getManzana().getName() + "-"	+ contratoSelected.getLote().getNumberLote());
			parametros.put("PROYECTO", contratoSelected.getLote().getProject().getName());
			parametros.put("RUTAIMAGEN", getRutaGrafico("/recursos/images/LOGO.png"));

			parametros.put("CLIENTE", contratoSelected.getPersonVenta().getNames() + " "+ contratoSelected.getPersonVenta().getSurnames());
			parametros.put("DNI", contratoSelected.getPersonVenta().getDni());
			parametros.put("SALDO_PENDIENTE", String.format("%.2f", (totalSaldoCapital)));

			String path = "secured/view/modulos/contrato/reportes/jasper/repCronogramaPago.jasper";
			reportGenBo.exportByFormatNotConnectDb(dt, path, "pdf", parametros, "CRONOGRAMA DE PAGO ", "");
			dt = null;
			parametros = null;

		}
	}
	
	public void modificarCalculoDescuento() {
		habilitarCambioDescuento = false;
	}
	
	public void verCronogramaPago() {
		habilitarCambioDescuento = true;
		
		lstCuotaVista = cuotaService.findByContratoAndEstadoOrderById(contratoSelected, true);
		
		sumaCuotaSI = BigDecimal.ZERO; sumaInteres = BigDecimal.ZERO; sumaCuotaTotal = BigDecimal.ZERO;
		
		totalSaldoCapital = BigDecimal.ZERO;
		totalInteresPendiente = BigDecimal.ZERO;
		
		for(Cuota c:lstCuotaVista) {
			if(c.getPagoTotal().equals("N")) { 
				totalSaldoCapital = totalSaldoCapital.add(c.getCuotaSI());
				totalInteresPendiente = totalInteresPendiente.add(c.getInteres());
			}
			
			if(c.getNroCuota()!=0 && c.isPrepago()==false) {
				
				sumaCuotaSI = sumaCuotaSI.add(c.getCuotaSI());
				sumaInteres = sumaInteres.add(c.getInteres());
				sumaCuotaTotal = sumaCuotaTotal.add(c.getCuotaTotal());
			}
			
			if(c.isPrepago()) {
				sumaCuotaSI = sumaCuotaSI.add(c.getCuotaSI());
				sumaInteres = sumaInteres.add(c.getInteres());
				sumaCuotaTotal = sumaCuotaTotal.add(c.getCuotaTotal());
			}
			
		}
		
		descuento = BigDecimal.TEN;
		calcularDescuentoContrato();
		
	}
	
	public void calcularDescuentoContrato() {
		BigDecimal porc = descuento;
		BigDecimal porcMin = (porc.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
		calculoDescuento = totalSaldoCapital.multiply(porcMin);
		pagoConDescuento = totalSaldoCapital.subtract(calculoDescuento);
		
		pagoSinDescuento = totalSaldoCapital.add(totalInteresPendiente);
		ahorro = totalInteresPendiente.add(calculoDescuento);
	}
	
	public void cambiarTipoPago() {
		if(tipoPago.equals("Contado")) {
			montoInicial=null;
			nroCuotas=0;
			interes=null;

		}
	}
	
	public void botonVerCuota(boolean agregaBD, Contrato contrato) {
		PrimeRequestContext context = PrimeRequestContext.getCurrentInstance(); 
		if(fechaVenta==null) {
			addErrorMessage("Ingresar Fecha de Venta.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		if(montoVenta==null) {
			addErrorMessage("Ingresar Monto de Venta.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}else if(montoVenta==BigDecimal.ZERO) {
			addErrorMessage("El monto de venta debe ser mayor a 0.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		if(montoInicial==null) {
			addErrorMessage("Ingresar Monto Inicial.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}else if(montoInicial==BigDecimal.ZERO) {
			addErrorMessage("El monto inicial debe ser mayor a 0.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		if(nroCuotas==0) {
			addErrorMessage("El número de cuotas debe ser mayor a 0.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		if(interes==null) {
			addErrorMessage("Ingresar Interés.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		if(fechaPrimeraCuota==null) {
			addErrorMessage("Ingresar Fecha de Primera Cuota.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		if(persona1==null) {
			addErrorMessage("Ingresar Persona de Venta.");
			context.getCallbackParams().put("noEsValido", false);
			return;
		}
		
		if(cuotaEspecial) {
			if(montoCuotaEspecial==null) {
				addErrorMessage("Ingresar un monto de cuota especial.");
				context.getCallbackParams().put("noEsValido", false);
				return;
			}else {
				if(montoCuotaEspecial.compareTo(BigDecimal.ZERO) < 1) {
					addErrorMessage("El monto de la cuota especial tiene que ser mayor que cero.");
					context.getCallbackParams().put("noEsValido", false);
					return;
				}
			}
			
			if(hastaCuotaEspecial==null) {
				addErrorMessage("Ingresar una duración de la cuota especial.");
				context.getCallbackParams().put("noEsValido", false);
				return;
			}else {
				if(hastaCuotaEspecial<=0) {
					addErrorMessage("La duración de la cuota especial tiene que ser mayor que cero.");
					context.getCallbackParams().put("noEsValido", false);
					return;
				}
			}
		}
		
		lstSimuladorPrevio.clear();
		
		Simulador filaInicio = new Simulador();
		filaInicio.setNroCuota("0");
		filaInicio.setFechaPago(fechaVenta);
		filaInicio.setInicial(montoInicial);
		filaInicio.setCuotaSI(BigDecimal.ZERO);
		filaInicio.setInteres(BigDecimal.ZERO);
		filaInicio.setCuotaTotal(BigDecimal.ZERO);
		lstSimuladorPrevio.add(filaInicio);
		
		if(agregaBD) {
			Cuota cuotaCero = new Cuota();
			cuotaCero.setNroCuota(0);
			cuotaCero.setFechaPago(fechaVenta);
			cuotaCero.setCuotaSI(montoInicial);
			cuotaCero.setInteres(BigDecimal.ZERO);
			cuotaCero.setCuotaTotal(montoInicial);
			cuotaCero.setAdelanto(BigDecimal.ZERO);
			cuotaCero.setCuotaFuerte(false); 
			
						
			List<PlantillaVenta> lstPlantilla = plantillaVentaService.findByEstadoAndLote("Aprobado", contrato.getLote());
			if(!lstPlantilla.isEmpty()) {
				PlantillaVenta p = lstPlantilla.get(lstPlantilla.size()-1);
				p.setRealizoContrato(true);
				plantillaVentaService.save(p);
									
				if(p.getRequerimientoSeparacion()!=null) {
					p.getRequerimientoSeparacion().setContrato(contrato);
					cuotaCero.setAdelanto(p.getRequerimientoSeparacion().getMonto());
					
					requerimientoSeparacionService.save(p.getRequerimientoSeparacion());
				} 
			}
			

//			RequerimientoSeparacion requerimiento = requerimientoSeparacionService.findAllByLoteAndEstado(contrato.getLote(), "Aprobado");
//			if(requerimiento!=null) {
//				List<DetalleDocumentoVenta> detalle = detalleDocumentoVentaService.findByRequerimientoSeparacionAndDocumentoVentaEstado(requerimiento, true);
//				if(!detalle.isEmpty()) {
//					for(DetalleDocumentoVenta d: detalle) {
//						if(d.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("F") || d.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("B")) {
//							cuotaCero.setAdelanto(d.getImporteVenta());
//						}
//					}
//				}
//			} 
			
			cuotaCero.setPagoTotal("N");
			cuotaCero.setContrato(contrato);
			cuotaCero.setEstado(true);
			cuotaCero.setOriginal(true);
			cuotaService.save(cuotaCero);
		}
		
		
		BigDecimal montoInteres=BigDecimal.ZERO;
		BigDecimal montoDeuda = montoVenta.subtract(montoInicial);
		BigDecimal sumaDecimales = BigDecimal.ZERO;
		BigDecimal sumaCuotaSI = BigDecimal.ZERO;
		BigDecimal cuota = montoDeuda.divide(new BigDecimal(nroCuotas), 0, RoundingMode.HALF_UP);
		
		if(interes.compareTo(BigDecimal.ZERO)==0) {
			
			for(int i=0; i<nroCuotas;i++) {
				Simulador filaCouta = new Simulador();
				if(i==0) {
					filaCouta.setFechaPago(fechaPrimeraCuota);
				}else {
					filaCouta.setFechaPago(sumarRestarMeses(fechaPrimeraCuota, i));
				}
				filaCouta.setNroCuota((i+1)+"");
				filaCouta.setInicial(BigDecimal.ZERO);
				filaCouta.setCuotaSI(cuota);
				filaCouta.setInteres(BigDecimal.ZERO);
				filaCouta.setCuotaTotal(cuota);
				
				String decimalCuotaTotal = filaCouta.getCuotaTotal().toString();
				String separador = Pattern.quote(".");
				String[] partes = decimalCuotaTotal.split(separador);
				if(partes.length>1) {
					String enteroTexto = partes[0];
					BigDecimal entero = new  BigDecimal(enteroTexto);
					BigDecimal decimal = cuota.subtract(entero);
					sumaDecimales = sumaDecimales.add(decimal);
					filaCouta.setCuotaSI(filaCouta.getCuotaSI().subtract(decimal));
					filaCouta.setCuotaTotal(filaCouta.getCuotaSI());
				}
				sumaCuotaSI = sumaCuotaSI.add(filaCouta.getCuotaSI());
				lstSimuladorPrevio.add(filaCouta);
			}
			for(Simulador s:lstSimuladorPrevio) {
				if(s.getNroCuota().equals("1")) {
					BigDecimal decimales = sumaCuotaSI.subtract(montoDeuda);
					s.setCuotaSI(s.getCuotaSI().subtract(decimales));
					s.setCuotaTotal(s.getCuotaSI());
					
				}
			}
			
			for(Simulador filaCuota:lstSimuladorPrevio) {
				if(agregaBD) {
					if(!filaCuota.getNroCuota().equals("0")) {
						Cuota cuotaBD = new Cuota();
						cuotaBD.setNroCuota(Integer.parseInt(filaCuota.getNroCuota()) );
						cuotaBD.setFechaPago(filaCuota.getFechaPago());
						cuotaBD.setCuotaSI(filaCuota.getCuotaSI());
						cuotaBD.setInteres(filaCuota.getInteres());
						cuotaBD.setCuotaTotal(filaCuota.getCuotaTotal());
						cuotaBD.setAdelanto(filaCuota.getInicial());
						cuotaBD.setPagoTotal("N");
						cuotaBD.setContrato(contrato);
						cuotaBD.setEstado(true);
						cuotaBD.setOriginal(true);
						cuotaBD.setCuotaFuerte(false); 
						cuotaService.save(cuotaBD);
					}
				}
			}
			
			Simulador filaTotal = new Simulador();
			filaTotal.setNroCuota("TOTAL");
			filaTotal.setInicial(montoInicial);
			filaTotal.setCuotaSI(montoDeuda);
			filaTotal.setInteres(BigDecimal.ZERO);
			filaTotal.setCuotaTotal(montoDeuda);
			lstSimuladorPrevio.add(filaTotal);
			
		}else {
			
			BigDecimal porc = interes;
			BigDecimal porcMin = (porc.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
			BigDecimal totalInteres = montoDeuda.multiply(porcMin);
//			montoInteres = montoDeuda.multiply(porcMin);     
			montoInteres = totalInteres.divide(new BigDecimal(nroCuotas), 0, RoundingMode.HALF_UP); 
			
			

			for(int i=0; i<nroCuotas;i++) {
				Simulador filaCouta = new Simulador();
				if(i==0) {
					filaCouta.setFechaPago(fechaPrimeraCuota);
					filaCouta.setCuotaSI(montoDeuda.subtract(cuota.multiply(new BigDecimal(nroCuotas-1))));
					filaCouta.setInteres(totalInteres.subtract(montoInteres.multiply(new BigDecimal(nroCuotas-1))));
				}else {
					filaCouta.setFechaPago(sumarRestarMeses(fechaPrimeraCuota, i));
					filaCouta.setCuotaSI(cuota);
					filaCouta.setInteres(montoInteres);
				}
				filaCouta.setNroCuota((i+1)+"");
				filaCouta.setInicial(BigDecimal.ZERO);
				
				filaCouta.setCuotaTotal(filaCouta.getCuotaSI().add(filaCouta.getInteres()));
				
				String decimalCuotaTotal = filaCouta.getCuotaTotal().toString();
				String separador = Pattern.quote(".");
				String[] partes = decimalCuotaTotal.split(separador);
				if(partes.length>1) {
					String enteroTexto = partes[0];
					BigDecimal entero = new  BigDecimal(enteroTexto);
					BigDecimal decimal = cuota.add(montoInteres).subtract(entero);
					sumaDecimales = sumaDecimales.add(decimal);
					
					filaCouta.setCuotaSI(filaCouta.getCuotaSI().subtract(decimal));
					filaCouta.setCuotaTotal(filaCouta.getCuotaSI().add(filaCouta.getInteres()));
				}
				sumaCuotaSI = sumaCuotaSI.add(filaCouta.getCuotaSI());
				lstSimuladorPrevio.add(filaCouta);
				
			}
			
			for(Simulador s:lstSimuladorPrevio) {
				if(s.getNroCuota().equals("1")) {
					BigDecimal decimales = sumaCuotaSI.subtract(montoDeuda);
					s.setCuotaSI(s.getCuotaSI().subtract(decimales));
					s.setCuotaTotal(s.getCuotaSI().add(s.getInteres()));
					
				}
			}
			
			if(cuotaEspecial) {
				BigDecimal sumaSI = BigDecimal.ZERO;
				BigDecimal sumaInteres = BigDecimal.ZERO;
				
				int cont = 1;
				for(Simulador filaCouta:lstSimuladorPrevio) {
					if(!filaCouta.getNroCuota().equals("0")) {
						if(cont <= hastaCuotaEspecial) {
							
							if(cont== hastaCuotaEspecial ) {
								filaCouta.setCuotaSI(filaCouta.getCuotaSI().add(sumaSI)); 
								filaCouta.setInteres(filaCouta.getInteres().add(sumaInteres)); 
								
								filaCouta.setCuotaTotal(filaCouta.getCuotaSI().add(filaCouta.getInteres()));
								
							}else {
								sumaSI  = sumaSI.add(filaCouta.getCuotaSI().subtract(montoCuotaEspecial));
								filaCouta.setCuotaSI(montoCuotaEspecial);
								
								sumaInteres = sumaInteres.add(filaCouta.getInteres());
								filaCouta.setInteres(BigDecimal.ZERO);
								
								filaCouta.setCuotaTotal(montoCuotaEspecial); 
							}
							
							cont++;
							
							
						}
					
					}
				}
			}
			
			for(Simulador filaCouta:lstSimuladorPrevio) {
				if(agregaBD) {
					if(!filaCouta.getNroCuota().equals("0")) {
						Cuota cuotaBD = new Cuota();
						cuotaBD.setNroCuota(Integer.parseInt(filaCouta.getNroCuota()));
						cuotaBD.setFechaPago(filaCouta.getFechaPago());
						cuotaBD.setCuotaSI(filaCouta.getCuotaSI());
						cuotaBD.setInteres(filaCouta.getInteres());
						cuotaBD.setCuotaTotal(filaCouta.getCuotaTotal());
						cuotaBD.setAdelanto(filaCouta.getInicial());
						cuotaBD.setPagoTotal("N");
						cuotaBD.setContrato(contrato);
						cuotaBD.setEstado(true);
						cuotaBD.setOriginal(true);
						cuotaBD.setCuotaFuerte(false); 
						cuotaService.save(cuotaBD);
					}
				}
			}
			
			BigDecimal sumaInicial = BigDecimal.ZERO;
			BigDecimal sumaSI = BigDecimal.ZERO;
			BigDecimal sumaInteres = BigDecimal.ZERO;
			BigDecimal sumaTotal = BigDecimal.ZERO;
			
			for(Simulador sim:lstSimuladorPrevio) {
				sumaInicial=sumaInicial.add(sim.getInicial());
				sumaSI=sumaSI.add(sim.getCuotaSI());
				sumaInteres=sumaInteres.add(sim.getInteres());
				sumaTotal=sumaTotal.add(sim.getCuotaTotal());
			}
			
			Simulador filaTotal = new Simulador();
			filaTotal.setNroCuota("TOTAL");
			filaTotal.setInicial(sumaInicial);
			filaTotal.setCuotaSI(sumaSI);
			filaTotal.setInteres(sumaInteres);
			filaTotal.setCuotaTotal(sumaTotal);
			lstSimuladorPrevio.add(filaTotal);
			
		}
		
		context.getCallbackParams().put("noEsValido", true);
	}
	
	public void anularContrato() {
		
		List<Cuota> lstCuotas = cuotaService.findByContrato(contratoSelected);
		for(Cuota c:lstCuotas) {
			if(c.isPrepago()) {
				List<DetalleDocumentoVenta> lstD = detalleDocumentoVentaService.findByDocumentoVentaEstadoAndCuota(true, c);
				if(!lstD.isEmpty()) {
					
					for(DetalleDocumentoVenta detalle : lstD) {
						if(!detalle.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("C") && !detalle.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("D")) {
							DocumentoVenta docuemento = documentoVentaService.findByDocumentoVentaRefAndEstado(detalle.getDocumentoVenta(), true);
							if(docuemento==null) {
								addErrorMessage("No se puede anular el contrato porque existe boletas/facturas de Pre-pago Activas o necesitan generar nota de crédito.");
								return;
							}
						}
					}
					
					
				}
			}else {
				List<DetalleDocumentoVenta> lstD = detalleDocumentoVentaService.findByDocumentoVentaEstadoAndCuota(true, c);
				if(!lstD.isEmpty()) {
					for(DetalleDocumentoVenta detalle : lstD) {
						if(!detalle.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("C") && !detalle.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("D")) {
							DocumentoVenta docuemento = documentoVentaService.findByDocumentoVentaRefAndEstado(detalle.getDocumentoVenta(), true);
							if(docuemento==null) {
								addErrorMessage("No se puede anular el contrato porque existe boletas/facturas de Pre-pago Activas o necesitan generar nota de crédito.");
								return;
							}
						}
						
					}
				}
			}
			
		}
		
		
		contratoSelected.setEstado(EstadoContrato.ANULADO.getName());
		contratoService.save(contratoSelected);
		contratoSelected.getLote().setRealizoContrato("N");
		contratoSelected.getLote().setStatus(EstadoLote.DISPONIBLE.getName()); 
		loteService.save(contratoSelected.getLote());
		
		
		if(contratoSelected.getTipoPago().equals("Crédito")) {
			List<Cuota> lstcuota = cuotaService.findByContratoAndEstadoOrderById(contratoSelected, true);
			for(Cuota c:lstcuota) {
				c.setEstado(false);
				c.setOriginal(false);
				cuotaService.save(c);
			}
		}
		
		List<PlantillaVenta> lstPlantilla = plantillaVentaService.findByEstadoAndLote("Aprobado", contratoSelected.getLote());
		if(!lstPlantilla.isEmpty()) {
			for(PlantillaVenta p : lstPlantilla) {
				p.setRealizoContrato(false);
				plantillaVentaService.save(p);
			}
		}
		
		addInfoMessage("Contrato Anulado Correctamente.");
	}
	
	public void terminarContrato() {
		
		List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(contratoSelected, true);
		for(Cuota c:lstCuotas) {
			if(c.getPagoTotal().equals("N")) {
				addErrorMessage("No se puede terminar el contrato porque aun tiene pagos pendientes.");
				return;
			}
			
		}
		
		contratoSelected.setEstado(EstadoContrato.TERMINADO.getName());
		contratoService.save(contratoSelected);
	
		addInfoMessage("Contrato Terminado Correctamente.");
	}
	
	public void terminarContratoCorreo() {
		
		List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(contratoSelected, true);
		for(Cuota c:lstCuotas) {
			if(c.getPagoTotal().equals("N")) {
				addErrorMessage("No se puede terminar el contrato porque aun tiene pagos pendientes.");
				return;
			}
			
		}
		
		contratoSelected.setEstado(EstadoContrato.TERMINADO.getName());
		contratoService.save(contratoSelected);
		
		enviarCorreo("cobranzas@aldasainmobiliaria.com", "administracion@aldasainmobiliaria.com;arealegal@aldasainmobiliaria.com;sistemas@aldasainmobiliaria.com;sedesanignacio@aldasainmobiliaria.com;minuta.escritura@aldasainmobiliaria.com", 
				"GESTION CULMUNADA PARA MINUTA Y/O ESCRITURA / "+contratoSelected.getPersonVenta().getSurnames()+" "+contratoSelected.getPersonVenta().getNames()+", DNI "+contratoSelected.getPersonVenta().getDni()+" / "+ contratoSelected.getLote().getManzana().getName()+"-"+contratoSelected.getLote().getNumberLote()+" " + contratoSelected.getLote().getProject().getName());
	
		addInfoMessage("Contrato Terminado Correctamente.");
	}
	
	
	public void enviarCorreo(String destinatario, String cc, String asunto) {
		
		List<StreamedContent> adjuntos = new ArrayList<>();
		
		verVouchersPago();
		List<Imagen> lstImagenCorreo = new ArrayList<>(); 
		if(!lstImagenVoucher.isEmpty()) {
			for(Imagen c : lstImagenVoucher) {
				if(c.isIncluirCorreo()) {
					lstImagenCorreo.add(c);
				}
			}
		}
		
		if(!lstImagenCorreo.isEmpty()) {
			lstImagenVoucher.clear();
			lstImagenVoucher.addAll(lstImagenCorreo);
			procesarExcelVoucher();
			descargarImagenesWord();
			
			adjuntos.add(fileDesVoucher);
			adjuntos.add(fileDesImagenes);
		}
		
		List<ContratoArchivo> lstArchivos = contratoArchivoService.findByEstadoAndContratoAndIncluirCorreo(true, contratoSelected, true);
		List<String> rutasArchivosServidor = new ArrayList<>();
		for(ContratoArchivo c : lstArchivos) {
			String ruta = navegacionBean.getSucursalLogin().getEmpresa().getRutaArchivoContrato()+ c.getNombreArchivo();
			rutasArchivosServidor.add(ruta);
		}
		
		

		Properties props = new Properties();
		props.put("mail.smtp.auth", "true");
		props.put("mail.smtp.starttls.enable", "true");
		props.put("mail.smtp.host", "smtp.office365.com");
		props.put("mail.smtp.port", "587");

		Session session = Session.getInstance(props, new Authenticator() {
			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication("cobranzas@aldasainmobiliaria.com", "2022@@cobran");
			}
		});

		try {
			Message message = new MimeMessage(session);
			message.setFrom(new InternetAddress("cobranzas@aldasainmobiliaria.com"));

			// TO
			message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario.replace(";", ",")));

			// CC
			if (cc != null && !cc.trim().isEmpty()) {
				message.setRecipients(Message.RecipientType.CC, InternetAddress.parse(cc.replace(";", ",")));
			}

			message.setSubject(asunto);

			/* ================= CUERPO DEL CORREO ================= */

			String cuerpo = "Buenos días con todos.<br><br>" + "Envío el expediente del cliente(s):<br><br>";
			cuerpo = cuerpo + "<b>  -Nombre   :</b> " + contratoSelected.getPersonVenta().getSurnames()+" "+ contratoSelected.getPersonVenta().getNames() + "<br>" 
							+ "<b>  -DNI      :</b> " + contratoSelected.getPersonVenta().getDni() + "<br>" 
							+ "<b>  -Lotes    :</b> " + contratoSelected.getLote().getManzana().getName()+"-"+ contratoSelected.getLote().getNumberLote() + "<br>"
							+ "<b>  -Proyecto :</b> " + contratoSelected.getLote().getProject().getName() + "<br>" 
							+ "<b>  -Número   :</b> " + contratoSelected.getPersonVenta().getCellphone() + "<br><br><br>";
							
			
			
			if(contratoSelected.getPersonVenta2() != null) {
				cuerpo = cuerpo + "<b>  -Nombre   :</b> " + contratoSelected.getPersonVenta2().getSurnames()+" "+ contratoSelected.getPersonVenta2().getNames() + "<br>" 
						+ "<b>  -DNI      :</b> " + contratoSelected.getPersonVenta2().getDni() + "<br>" 
						+ "<b>  -Lotes    :</b> " + contratoSelected.getLote().getManzana().getName()+"-"+ contratoSelected.getLote().getNumberLote() + "<br>"
						+ "<b>  -Proyecto :</b> " + contratoSelected.getLote().getProject().getName() + "<br>" 
						+ "<b>  -Número   :</b> " + contratoSelected.getPersonVenta2().getCellphone() + "<br><br><br>";
			}
			
			if(contratoSelected.getPersonVenta3() != null) {
				cuerpo = cuerpo + "<b>  -Nombre   :</b> " + contratoSelected.getPersonVenta3().getSurnames()+" "+ contratoSelected.getPersonVenta3().getNames() + "<br>" 
						+ "<b>  -DNI      :</b> " + contratoSelected.getPersonVenta3().getDni() + "<br>" 
						+ "<b>  -Lotes    :</b> " + contratoSelected.getLote().getManzana().getName()+"-"+ contratoSelected.getLote().getNumberLote() + "<br>"
						+ "<b>  -Proyecto :</b> " + contratoSelected.getLote().getProject().getName() + "<br>" 
						+ "<b>  -Número   :</b> " + contratoSelected.getPersonVenta3().getCellphone() + "<br><br><br>";
			}
			
			if(contratoSelected.getPersonVenta4() != null) {
				cuerpo = cuerpo + "<b>  -Nombre   :</b> " + contratoSelected.getPersonVenta4().getSurnames()+" "+ contratoSelected.getPersonVenta4().getNames() + "<br>" 
						+ "<b>  -DNI      :</b> " + contratoSelected.getPersonVenta4().getDni() + "<br>" 
						+ "<b>  -Lotes    :</b> " + contratoSelected.getLote().getManzana().getName()+"-"+ contratoSelected.getLote().getNumberLote() + "<br>"
						+ "<b>  -Proyecto :</b> " + contratoSelected.getLote().getProject().getName() + "<br>" 
						+ "<b>  -Número   :</b> " + contratoSelected.getPersonVenta4().getCellphone() + "<br><br><br>";
			}
			
			if(contratoSelected.getPersonVenta5() != null) {
				cuerpo = cuerpo + "<b>  -Nombre   :</b> " + contratoSelected.getPersonVenta5().getSurnames()+" "+ contratoSelected.getPersonVenta5().getNames() + "<br>" 
						+ "<b>  -DNI      :</b> " + contratoSelected.getPersonVenta5().getDni() + "<br>" 
						+ "<b>  -Lotes    :</b> " + contratoSelected.getLote().getManzana().getName()+"-"+ contratoSelected.getLote().getNumberLote() + "<br>"
						+ "<b>  -Proyecto :</b> " + contratoSelected.getLote().getProject().getName() + "<br>" 
						+ "<b>  -Número   :</b> " + contratoSelected.getPersonVenta5().getCellphone()  + "<br><br><br>";
			}
			
			
			cuerpo = cuerpo + "para gestionar su Minuta y/o Escritura Pública.<br><br>" + "¡Saludos!"+ "<br><br><br><br>";
			cuerpo = cuerpo + "Asesor(a) Cobranza: "+ navegacionBean.getUsuarioLogin().getPerson().getNames()+" "+ navegacionBean.getUsuarioLogin().getPerson().getSurnames()+"<br> **Correo generado desde el sistema";

			Multipart multipart = new MimeMultipart();

			// Cuerpo HTML
			MimeBodyPart bodyPart = new MimeBodyPart();
			bodyPart.setContent(cuerpo, "text/html; charset=UTF-8");
			multipart.addBodyPart(bodyPart);
			
			
			
			/* ========== ADJUNTOS DESDE SERVIDOR ========== */
		    if (rutasArchivosServidor != null) {
		        for (String ruta : rutasArchivosServidor) {

		            File archivo = new File(ruta);
		            if (archivo.exists() && archivo.isFile()) {

		                MimeBodyPart adjunto = new MimeBodyPart();
		                adjunto.setDataHandler(
		                    new DataHandler(new FileDataSource(archivo))
		                );
		                adjunto.setFileName(archivo.getName());
		                multipart.addBodyPart(adjunto);
		            }
		        }
		    }

			/* ================= ADJUNTOS ================= */
			if (adjuntos != null) {
			    for (StreamedContent sc : adjuntos) {
			        if (sc != null && sc.getStream() != null) {

			            MimeBodyPart adjunto = new MimeBodyPart();

			            InputStream is = sc.getStream();

			            ByteArrayDataSource dataSource =
			                new ByteArrayDataSource(is, sc.getContentType());

			            adjunto.setDataHandler(new DataHandler(dataSource));
			            adjunto.setFileName(sc.getName());

			            multipart.addBodyPart(adjunto);
			        }
			    }
			}


			message.setContent(multipart);
			Transport.send(message);

			addInfoMessage("Correo enviado con éxito");

		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al enviar el correo", e.getMessage()));
			e.printStackTrace();
		}
	}
	
//	public void enviarCorreo(String destinatario, String asunto, String cuerpo) {
//        Properties props = new Properties();
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.smtp.host", "smtp.office365.com"); // Servidor SMTP de Outlook para Office 365
//        props.put("mail.smtp.port", "587");
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication("cobranzas@aldasainmobiliaria.com", "2022@@cobran");
//            }
//        });
//
//        try {
//            Message message = new MimeMessage(session);
//            message.setFrom(new InternetAddress("cobranzas@aldasainmobiliaria.com"));
//            
//         // Dividir las direcciones de correo electrónico
//            String[] toAddresses = destinatario.split(";");
//            InternetAddress[] recipients = new InternetAddress[toAddresses.length];
//            for (int i = 0; i < toAddresses.length; i++) {
//                recipients[i] = new InternetAddress(toAddresses[i].trim());
//            }
//
//            // Establecer destinatarios
//            message.setRecipients(Message.RecipientType.TO, recipients);
//            
//            
//            message.setSubject(asunto);
//            message.setText(cuerpo);
//
//            Transport.send(message);
//
//            FacesMessage facesMessage = new FacesMessage("Correo enviado con éxito");
//            FacesContext.getCurrentInstance().addMessage(null, facesMessage);
//
//        } catch (MessagingException e) {
//            FacesMessage facesMessage = new FacesMessage("Error al enviar el correo: " + e.getMessage());
//            FacesContext.getCurrentInstance().addMessage(null, facesMessage);
//            e.printStackTrace();
//        }
//    }
	
	public void resolverContrato() {
		contratoSelected.setEstado(EstadoContrato.RESUELTO.getName());
		contratoService.save(contratoSelected);
		
		contratoSelected.getLote().setStatus(EstadoLote.INACTIVO.getName());
		contratoSelected.getLote().setRealizoContrato("N");
		loteService.save(contratoSelected.getLote());
		
//		List<Cuota> lstCuotas = cuotaService.findByContratoAndEstado(contratoSelected, true);
//		for(Cuota c : lstCuotas) {
//			c.setEstado(false);
//			cuotaService.save(c);
//		}
		
		verVouchersPago();
		
		for(Imagen imagen: lstImagenVoucher) {
			imagen.setResuelto(true);
			imagenService.save(imagen);
		}
		
		
	
		addInfoMessage("Contrato Resuelto Correctamente.");
	}
	
	public void activarContrato() {
		contratoSelected.setEstado(EstadoContrato.ACTIVO.getName());
		contratoService.save(contratoSelected);
		
		contratoSelected.getLote().setStatus(EstadoLote.VENDIDO.getName());
		contratoSelected.getLote().setRealizoContrato("S");
		loteService.save(contratoSelected.getLote());
		
//		List<Cuota> lstCuotas = cuotaService.findByContratoAndEstado(contratoSelected, true);
//		for(Cuota c : lstCuotas) {
//			c.setEstado(false);
//			cuotaService.save(c);
//		}
		
		verVouchersPago();
		
		for(Imagen imagen: lstImagenVoucher) {
			imagen.setResuelto(false);
			imagenService.save(imagen);
		}
		
		
	
		addInfoMessage("Contrato Activado Correctamente.");
	}
	
	public void liberarContrato() {
		if(!contratoSelected.getLote().getStatus().equals(EstadoLote.INACTIVO.getName())) {
			addErrorMessage("El lote ya se encuentra liberado...");
			return;
		}
		
		contratoSelected.getLote().setStatus(EstadoLote.DISPONIBLE.getName());
		contratoSelected.getLote().setRealizoContrato("N");
		loteService.save(contratoSelected.getLote());
			
		addInfoMessage("Contrato Liberado Correctamente.");
	}
	
	public void listarPersonas() {
		lstPerson=personService.findByStatusOrderBySurnames(true);
	}
	
	public void generarCartaNoAdeudo() {
		
	}
	
	public void generarContrato() throws IOException, XmlException, InvalidFormatException {
		if(contratoSelected.getTipoPago().equals("Crédito")) {
			if(contratoSelected.getLote().getProject().getId() ==1) { 
				generarContratoBean.formatoCredito(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==2) { 
				generarContratoBean.formatoCredito(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==3) { 
				generarContratoBean.formatoCredito(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==4) { 
				// HIGAL 3 ETAPA 1
				generarContratoBean.formatoCredito_higal3_etapa1(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==5) { 
				generarContratoBean.formatoCredito(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==6) { 
				// HIGAL 3 ETAPA 3
				generarContratoBean.formatoCredito_higal3_etapa3(contratoSelected);		
			}
			if(contratoSelected.getLote().getProject().getId() ==7) { 
				// HIGAL 3 ETAPA 4
				generarContratoBean.formatoCredito_higal3_etapa4(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==8 || contratoSelected.getLote().getProject().getId() ==9) { 
				// VALLE DEL AGUILA
				generarContratoBean.formatoCredito_VDA(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==10) { 
				generarContratoBean.formatoCredito_ASR_IV(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==11) { 
				generarContratoBean.formatoCredito(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==12) { 
				generarContratoBean.formatoCredito(contratoSelected);	
			}
			if(contratoSelected.getLote().getProject().getId() ==13) { 
				generarContratoBean.formatoCredito_ASR_V(contratoSelected);
			}
			
			if(contratoSelected.getLote().getProject().getId() ==17 || contratoSelected.getLote().getProject().getId() ==18 || contratoSelected.getLote().getProject().getId() ==19 || contratoSelected.getLote().getProject().getId() ==20 || contratoSelected.getLote().getProject().getId() ==21) { 
				generarContratoBean.formatoCredito_ASRII_NUEVO(contratoSelected);
			}
			
			
		}else {
			if(contratoSelected.getLote().getProject().getId() ==1) { 
				generarContratoBean.formatoContado(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==2) { 
				generarContratoBean.formatoContado(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==3) { 
				generarContratoBean.formatoContado(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==4) { 
				// HIGAL 3 ETAPA 1
				generarContratoBean.formatoContado_higal3_etapa1(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==5) { 
				generarContratoBean.formatoContado(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==6) { 
				// HIGAL 3 ETAPA 3
				generarContratoBean.formatoContado_higal3_etapa3(contratoSelected);	
			}
			if(contratoSelected.getLote().getProject().getId() ==7) {
				// HIGAL 3 ETAPA 4
				generarContratoBean.formatoContado_higal3_etapa4(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==8 || contratoSelected.getLote().getProject().getId() ==9) { 
				generarContratoBean.formatoContado_VDA(contratoSelected);
			}
			
			if(contratoSelected.getLote().getProject().getId() ==10) { 
				generarContratoBean.formatoContado_ASR_IV(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==11) { 
				generarContratoBean.formatoContado(contratoSelected);
			}
			if(contratoSelected.getLote().getProject().getId() ==12) { 
				generarContratoBean.formatoContado(contratoSelected);			
			}
			if(contratoSelected.getLote().getProject().getId() ==13) { 
				generarContratoBean.formatoContado_ASR_V(contratoSelected);
			}
			
			if(contratoSelected.getLote().getProject().getId() ==17 || contratoSelected.getLote().getProject().getId() ==18 || contratoSelected.getLote().getProject().getId() ==19 || contratoSelected.getLote().getProject().getId() ==20 || contratoSelected.getLote().getProject().getId() ==21 ) { 
				generarContratoBean.formatoContado_ASRII_NUEVO(contratoSelected);
			}
			
		}
	}

	 
	
	
	
	
	
	public void descargarImagenesWord() {
	    // Crear el documento Word
	    XWPFDocument document = new XWPFDocument();
	    
	    try {
	        // Título del documento
	        XWPFParagraph titleParagraph = document.createParagraph();
	        titleParagraph.setAlignment(ParagraphAlignment.CENTER);
	        XWPFRun titleRun = titleParagraph.createRun();
	        titleRun.setText("IMAGENES: MANZANA "+ contratoSelected.getLote().getManzana().getName()+", LOTE "+ contratoSelected.getLote().getNumberLote()+", PROYECTO "+ contratoSelected.getLote().getProject().getName());
	        titleRun.setBold(true);
	        titleRun.setFontFamily("Century Gothic");
	        titleRun.setFontSize(12);
	        
	        // Agregar imágenes al documento
	        for (Imagen imagen : lstImagenVoucher) {
	            String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaDocumentoVenta() + imagen.getNombre();
	            
	            try (FileInputStream imageStream = new FileInputStream(imagePath)) {
	                XWPFParagraph imageParagraph = document.createParagraph();
	                XWPFRun imageRun = imageParagraph.createRun();
	                imageRun.addPicture(imageStream, XWPFDocument.PICTURE_TYPE_PNG, imagen.getNombre(), Units.toEMU(400), Units.toEMU(400));
	            } catch (Exception e) {
	                e.printStackTrace();
	            }
	        }
	        
	        // Crear un archivo temporal para el documento Word
	        String tempFileName = "contrato_imagenes.docx";
	        Path tempFilePath = Files.createTempFile(tempFileName, null);
	        
	        try (FileOutputStream out = new FileOutputStream(tempFilePath.toFile())) {
	            document.write(out);
	        }
	        
	        // Preparar el archivo para la descarga
	        fileDesImagenes = DefaultStreamedContent.builder()
	                .name(tempFileName)
	                .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                .stream(() -> {
	                    try {
	                        return new FileInputStream(tempFilePath.toFile());
	                    } catch (FileNotFoundException e) {
	                        e.printStackTrace();
	                        return null;
	                    }
	                })
	                .build();
	        
	    } catch (IOException e) {
	        e.printStackTrace();
	    } finally {
	        try {
	            document.close();
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }
	}
		
	
	public void iniciarLotesSinContratoLazy() {

		lstLotesSinContratoLazy = new LazyDataModel<Lote>() {
			private List<Lote> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public Lote getRowData(String rowKey) {
                int intRowKey = Integer.parseInt(rowKey);
                for (Lote lote : datasource) {
                    if (lote.getId() == intRowKey) {
                        return lote;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(Lote lote) {
                return String.valueOf(lote.getId());
            }

			@Override
			public List<Lote> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
				String lote = "%" + (filterBy.get("numberLote") != null ? filterBy.get("numberLote").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String manzana = "%" + (filterBy.get("manzana.name") != null ? filterBy.get("manzana.name").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String project = "%" + (filterBy.get("project.name") != null ? filterBy.get("project.nema").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";

				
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
               
                Page<Lote> pageLote=null;
                
                
                if(projectFilterLote != null) {
                    pageLote= loteService.findByStatusAndProjectSucursalAndNumberLoteLikeAndManzanaNameLikeAndProjectNameLikeAndProject(EstadoLote.VENDIDO.getName(), navegacionBean.getSucursalLogin(), lote, manzana, project, projectFilterLote, pageable);

				}else {
	                pageLote= loteService.findByStatusAndProjectSucursalAndNumberLoteLikeAndManzanaNameLikeAndProjectNameLike(EstadoLote.VENDIDO.getName(), navegacionBean.getSucursalLogin(), lote, manzana, project, pageable);
	                
				}
                
                setRowCount((int) pageLote.getTotalElements());
                return datasource = pageLote.getContent();
            }
		};
	}
	
	public void seleccionarLote() {
		Contrato contratoActivo = contratoService.findByLoteAndEstado(loteSelected, EstadoContrato.ACTIVO.getName());
		Contrato contratoTerminado = contratoService.findByLoteAndEstado(loteSelected, EstadoContrato.TERMINADO.getName());
		
		if(contratoActivo!= null || contratoTerminado != null) {
			addErrorMessage("Ya existe un contrato ACTIVO o TERMINADO con el lote seleccionado");
			loteSelected=null;
			return;
		}
		
		
		nombreLoteSelected = loteSelected.getNumberLote()+" -  MZ "+loteSelected.getManzana().getName()+" / "+ loteSelected.getProject().getName();
		
		List<PlantillaVenta> lstPlantillaAprobada = plantillaVentaService.findByEstadoAndLote("Aprobado", loteSelected);
		
		if(!lstPlantillaAprobada.isEmpty()) {
			PlantillaVenta plantillaVenta = lstPlantillaAprobada.get(0);
			
			if(plantillaVenta.getTipoPago().equals("Crédito")) {
				montoInicial = plantillaVenta.getMontoInicial();
				nroCuotas = plantillaVenta.getNumeroCuota();
				interes = plantillaVenta.getInteres();
			}else {
				montoInicial = BigDecimal.ZERO;
				nroCuotas = 0 ;
				interes = BigDecimal.ZERO;
			}
			
			fechaVenta = plantillaVenta.getFechaVenta();
			montoVenta = plantillaVenta.getMontoVenta();
			tipoPago = plantillaVenta.getTipoPago();
			persona1 = plantillaVenta.getPersonVenta1();
			persona2 = plantillaVenta.getPersonVenta2();
			persona3 = plantillaVenta.getPersonVenta3();
			persona4 = plantillaVenta.getPersonVenta4();
			persona5 = plantillaVenta.getPersonVenta5();
		}
		
	}
	
	public void eliminarLoteSelected() {
		loteSelected=null;
		
		fechaVenta=null;
		montoVenta = null;
		tipoPago = null;
		montoInicial = null;
		nroCuotas = 0;
		interes = null;
		persona1 = null;
		persona2=null;
		persona3 = null;
		persona4 = null; 
		persona5 = null;
		fechaPrimeraCuota=null;
		cuotaEspecial= false;
	}
	
	public void saveContrato() {
	
		if(loteSelected == null) {
			addErrorMessage("Seleccionar un lote.");
			return ;  
		}
		if(fechaVenta==null) {
			addErrorMessage("Seleccionar fecha de venta.");
			return ;  
		}
		if(montoVenta==null) {
			addErrorMessage("Ingresar monto de venta.");
			return ;  
		}else if(montoVenta==BigDecimal.ZERO){
			addErrorMessage("Monto venta debe ser mayor a 0.");
			return ;
		}
		
		if(tipoPago.equals("")) {
			addErrorMessage("Seleccionar tipo de pago.");
			return ;  
		}else if(tipoPago.equals("Crédito")){
			if(montoInicial==null) {
				addErrorMessage("Ingresar monto inicial.");
				return ;  
			}else if (montoInicial==BigDecimal.ZERO){
				addErrorMessage("Monto inicial debe ser mayor a 0.");
				return ;
			}
			if(nroCuotas==0){
				addErrorMessage("Número de cuotas debe ser mayor a 0.");
				return ;
			}
			if(interes==null) {
				addErrorMessage("Ingresar interes.");
				return ;  
			}
			if(fechaPrimeraCuota==null) {
				addErrorMessage("Ingresar la fecha de primera cuota.");
				return ;  
			}
		}
		
		if(persona1==null && persona2==null && persona3==null && persona4==null && persona5==null ) {
			addErrorMessage("Seleccionar al menos una persona de venta.");
			return ;  
		}
		Contrato contrato = new Contrato();
		contrato.setLote(loteSelected);
		contrato.setEstado(EstadoContrato.ACTIVO.getName());
		contrato.setFechaVenta(fechaVenta);
		contrato.setMontoVenta(montoVenta);
		contrato.setTipoPago(tipoPago);
		
		if(contrato.getTipoPago().equals("Contado")) {
			contrato.setMontoInicial(null);
			contrato.setNumeroCuota(null); 
			contrato.setInteres(null);
		}else {
			contrato.setMontoInicial(montoInicial);
			contrato.setNumeroCuota(nroCuotas); 
			contrato.setInteres(interes);
			contrato.setFechaPrimeraCuota(fechaPrimeraCuota); 
		}
		
		contrato.setPersonVenta(persona1);
		contrato.setPersonVenta2(persona2);
		contrato.setPersonVenta3(persona3);
		contrato.setPersonVenta4(persona4);
		contrato.setPersonVenta5(persona5);
		contrato.setFirma(false);
		contrato.setPagoIndependizacion(false);
		contrato.setInscripcionPredio(false);
		contrato.setCuotaEspecial(cuotaEspecial);
		contrato.setCompromisoPago("NO");
		contrato.setFechaVencimientoComp(null); 
		
		if(cuotaEspecial) {
			if(montoCuotaEspecial==null) {
				addErrorMessage("Ingresar un monto de cuota especial.");
				return;
			}else {
				if(montoCuotaEspecial.compareTo(BigDecimal.ZERO) < 1) {
					addErrorMessage("El monto de la cuota especial tiene que ser mayor que cero.");
					return;
				}
			}
			
			if(hastaCuotaEspecial==null) {
				addErrorMessage("Ingresar una duración de la cuota especial.");
				return;
			}else {
				if(hastaCuotaEspecial<=0) {
					addErrorMessage("La duración de la cuota especial tiene que ser mayor que cero.");
					return;
				}
			}
		}
		
		contrato.setUsuarioRegistro(navegacionBean.getUsuarioLogin());
		contrato.setFechaRegistro(new Date()); 
		contrato.setMesesDeuda(0);
		contrato.setCuotasPagadas(0);
		
		List<PlantillaVenta> lstPlan = plantillaVentaService.findByEstadoAndLote("Aprobado", contrato.getLote());
		if(!lstPlan.isEmpty()) {
			contrato.setPersonaAsesor(lstPlan.get(0).getPersonAsesor());
			contrato.setPersonaSupervisor(lstPlan.get(0).getPersonSupervisor()); 
			contrato.setPlantillaVenta(lstPlan.get(0));
			contratoService.save(contrato);
		}
		
		
		Contrato contratoSave = contratoService.save(contrato);
		
		if(contratoSave!= null) {
			if(contratoSave.getTipoPago().equals("Crédito")) {
				botonVerCuota(true, contratoSave); 
			}else {
				Cuota cuota = new Cuota();
				cuota.setNroCuota(0);
				cuota.setFechaPago(fechaVenta);
				cuota.setCuotaSI(montoVenta);
				cuota.setInteres(BigDecimal.ZERO);
				cuota.setCuotaTotal(montoVenta);
				cuota.setAdelanto(BigDecimal.ZERO);
				
				
				List<PlantillaVenta> lstPlantilla = plantillaVentaService.findByEstadoAndLote("Aprobado", contratoSave.getLote());
				if(!lstPlantilla.isEmpty()) {
					PlantillaVenta p = lstPlantilla.get(lstPlantilla.size()-1);
					p.setRealizoContrato(true);
					plantillaVentaService.save(p);
										
					if(p.getRequerimientoSeparacion()!=null) {
						p.getRequerimientoSeparacion().setContrato(contrato);
						cuota.setAdelanto(p.getRequerimientoSeparacion().getMonto());
						
						requerimientoSeparacionService.save(p.getRequerimientoSeparacion());
					}
					
				}
				
//				RequerimientoSeparacion requerimiento = requerimientoSeparacionService.findAllByLoteAndEstado(contrato.getLote(), "Aprobado");
//				if(requerimiento!=null) {
//					List<DetalleDocumentoVenta> detalle = detalleDocumentoVentaService.findByRequerimientoSeparacionAndDocumentoVentaEstado(requerimiento, true); 
//					if(!detalle.isEmpty()) {
//						for(DetalleDocumentoVenta d: detalle) {
//							if(d.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("F") || d.getDocumentoVenta().getTipoDocumento().getAbreviatura().equals("B")) {
//								cuota.setAdelanto(d.getImporteVenta());
//							}
//						}
//						
//					}
//				} 
				
				cuota.setPagoTotal("N");
				cuota.setContrato(contrato);
				cuota.setEstado(true);
				cuota.setOriginal(true);
				cuota.setCuotaFuerte(false);
				cuotaService.save(cuota);
			}
			
			
//			List<PlantillaVenta> lstPlantilla = plantillaVentaService.findByEstadoAndLote("Aprobado", contratoSave.getLote());
//			if(!lstPlantilla.isEmpty()) {
//				PlantillaVenta p = lstPlantilla.get(lstPlantilla.size()-1);
//				p.setRealizoContrato(true);
//				plantillaVentaService.save(p);
//			}
			
			
		}
		
		loteSelected.setRealizoContrato("S"); 
		loteService.save(loteSelected);
		eliminarLoteSelected();
		addInfoMessage("Se guardó correctamente el contrato"); 
		
	
		

	}
	
	public void iniciarLazy() {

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
                for (Contrato contrato : datasource) {
                    if (contrato.getId() == intRowKey) {
                        return contrato;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(Contrato contrato) {
                return String.valueOf(contrato.getId());
            }

			@Override
			public List<Contrato> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
				String persona = "%" + (filterBy.get("personVenta.surnames") != null ? filterBy.get("personVenta.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String dni = "%" + (filterBy.get("personVenta.dni") != null ? filterBy.get("personVenta.dni").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String persona2 = "%" + (filterBy.get("personVenta2.surnames") != null ? filterBy.get("personVenta2.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String dni2 = "%" + (filterBy.get("personVenta2.dni") != null ? filterBy.get("personVenta2.dni").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
				String manzana = "%" + (filterBy.get("lote.manzana.name") != null ? filterBy.get("lote.manzana.name").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String numLote = "%" + (filterBy.get("lote.numberLote") != null ? filterBy.get("lote.numberLote").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String usuCobranza = "%" + (filterBy.get("usuarioCobranza.username") != null ? filterBy.get("usuarioCobranza.username").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
	
				
               Sort sort=Sort.by("fechaVenta").ascending();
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
                
                Page<Contrato> pageContrato=null;
               
                if(busquedaPersona == null) {                
	                if(projectFilter != null) {
	                	if(cuotaEspecialFilter) {
	                		if(!usuCobranza.equals("%%")) {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCuotaEspecialAndCompromisoPagoLikeAndUsuarioCobranzaUsernameLike(estado, navegacionBean.getSucursalLogin(),projectFilter, manzana, numLote, persona, cuotaEspecialFilter, compromisoPagoFilter, usuCobranza,pageable);
	                		}else {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCuotaEspecialAndCompromisoPagoLike(estado, navegacionBean.getSucursalLogin(),projectFilter, manzana, numLote, persona, cuotaEspecialFilter, compromisoPagoFilter,pageable);
	                		}
	                	}else {
	                		if(!usuCobranza.equals("%%")) {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCompromisoPagoLikeAndUsuarioCobranzaUsernameLike(estado, navegacionBean.getSucursalLogin(),projectFilter, manzana, numLote, persona, compromisoPagoFilter, usuCobranza,pageable);

	                		}else {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteProjectAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCompromisoPagoLike(estado, navegacionBean.getSucursalLogin(),projectFilter, manzana, numLote, persona, compromisoPagoFilter,pageable);
	                		}
	                	}
	
					}else {
						if(cuotaEspecialFilter) {
							if(!usuCobranza.equals("%%")) {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCuotaEspecialAndCompromisoPagoLikeAndUsuarioCobranzaUsernameLike(estado, navegacionBean.getSucursalLogin(), manzana, numLote, persona, cuotaEspecialFilter,compromisoPagoFilter,usuCobranza,pageable);

	                		}else {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCuotaEspecialAndCompromisoPagoLike(estado, navegacionBean.getSucursalLogin(), manzana, numLote, persona, cuotaEspecialFilter,compromisoPagoFilter,pageable);
	                		}
						}else {
							if(!usuCobranza.equals("%%")) {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCompromisoPagoLikeAndUsuarioCobranzaUsernameLike(estado, navegacionBean.getSucursalLogin(), manzana, numLote, persona, compromisoPagoFilter, usuCobranza,pageable);

	                		}else {
	                			pageContrato= contratoService.findByEstadoAndLoteProjectSucursalAndLoteManzanaNameLikeAndLoteNumberLoteLikeAndPersonVentaSurnamesLikeAndCompromisoPagoLike(estado, navegacionBean.getSucursalLogin(), manzana, numLote, persona, compromisoPagoFilter,pageable);
	                		}
						}
		                
					}
                } else {
                	if(!usuCobranza.equals("%%")) {
                		pageContrato = contratoService.findByClienteAndUsuarioCobranza(estado, navegacionBean.getSucursalLogin(), manzana, numLote, busquedaPersona, usuCobranza,pageable);
            		}else {
            			pageContrato = contratoService.findByCliente(estado, navegacionBean.getSucursalLogin(), manzana, numLote, busquedaPersona, pageable);
                
            		}
                }
                
                setRowCount((int) pageContrato.getTotalElements());
                return datasource = pageContrato.getContent();
            }
		};
	}
		
	public Date sumarRestarMeses(Date fecha, int meses) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(fecha);
		calendar.add(Calendar.MONTH, meses);
		return calendar.getTime();
	}
	
	public void simularCuotas (Contrato contrato) {
		lstSimulador.clear();
		
//		Simulador filaInicio = new Simulador();
//		filaInicio.setNroCuota("0");
//		filaInicio.setFechaPago(contrato.getFechaVenta());
//		filaInicio.setInicial(contrato.getMontoInicial());
//		filaInicio.setCuotaSI(BigDecimal.ZERO);
//		filaInicio.setInteres(BigDecimal.ZERO);
//		filaInicio.setCuotaTotal(BigDecimal.ZERO);
//		lstSimulador.add(filaInicio);
//		
//		// una pista
		BigDecimal totalSI=BigDecimal.ZERO;
		BigDecimal totalInteres=BigDecimal.ZERO;
		BigDecimal totalCuotaTotal=BigDecimal.ZERO;
		
		List<Cuota> lstCuotaContrato = cuotaService.findByContratoAndOriginal(contrato, true);
		int contador = 0;
		for(Cuota c:lstCuotaContrato) {
			Simulador simulador = new Simulador();
			simulador.setNroCuota(c.getNroCuota()+"");
			simulador.setFechaPago(c.getFechaPago()); 
			if(contador==0) {
				simulador.setInicial(contrato.getMontoInicial());
				simulador.setCuotaSI(BigDecimal.ZERO);
			}else {
				simulador.setInicial(BigDecimal.ZERO);
				simulador.setCuotaSI(c.getCuotaSI());
			}
			
			simulador.setInteres(c.getInteres());
			simulador.setCuotaTotal(c.getCuotaTotal());
			lstSimulador.add(simulador);
			
			totalSI = totalSI.add(simulador.getCuotaSI()); //totalSI+simulador.getCuotaSI(); lo sbigdecimal se sunan de estam manera
			totalInteres = totalInteres.add(simulador.getInteres());
			totalCuotaTotal = totalCuotaTotal.add(simulador.getCuotaTotal());
			contador++;
		}
			
		Simulador filaTotal = new Simulador();
		filaTotal.setNroCuota("TOTAL");
		filaTotal.setInicial(contrato.getMontoInicial());
		filaTotal.setCuotaSI(totalSI);
		filaTotal.setInteres(totalInteres);
		filaTotal.setCuotaTotal(totalCuotaTotal); 
		lstSimulador.add(filaTotal);
			
		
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
		
	public Converter getConversorPersonSurnames() {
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
	
	public Converter getConversorProyectoCambio() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                    Project c = null;
                    for (Project si : lstProyectosCambio) {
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
	
	public Converter getConversorProyectoGerencial() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                    Project c = null;
                    for (Project si : lstProyectoGerencial) {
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
	
	public Converter getConversorManzanaCambio() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Manzana c = null;
                    for (Manzana si : lstManzanasCambio) {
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
	
	public Converter getConversorLoteCambio() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Lote c = null;
                    for (Lote si : lstLotesCambio) {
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
                    return ((Lote) value).getId() + "";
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
		
	public LoteService getLoteService() {
		return loteService;
	}
	public void setLoteService(LoteService loteService) {
		this.loteService = loteService;
	}
	
	public Lote getLoteSelected() {
		return loteSelected;
	}
	public void setLoteSelected(Lote loteSelected) {
		this.loteSelected = loteSelected;
	}
	public String getNombreLoteSelected() {
		return nombreLoteSelected;
	}
	public void setNombreLoteSelected(String nombreLoteSelected) {
		this.nombreLoteSelected = nombreLoteSelected;
	}
	public Date getFechaVenta() {
		return fechaVenta;
	}
	public void setFechaVenta(Date fechaVenta) {
		this.fechaVenta = fechaVenta;
	}
	public Date getFechaPrimeraCuota() {
		return fechaPrimeraCuota;
	}
	public void setFechaPrimeraCuota(Date fechaPrimeraCuota) {
		this.fechaPrimeraCuota = fechaPrimeraCuota;
	}
	public Person getPersona1() {
		return persona1;
	}
	public void setPersona1(Person persona1) {
		this.persona1 = persona1;
	}
	public Person getPersona2() {
		return persona2;
	}
	public void setPersona2(Person persona2) {
		this.persona2 = persona2;
	}
	public Person getPersona3() {
		return persona3;
	}
	public void setPersona3(Person persona3) {
		this.persona3 = persona3;
	}
	public Person getPersona4() {
		return persona4;
	}
	public void setPersona4(Person persona4) {
		this.persona4 = persona4;
	}
	public Person getPersona5() {
		return persona5;
	}
	public void setPersona5(Person persona5) {
		this.persona5 = persona5;
	}
	public BigDecimal getMontoVenta() {
		return montoVenta;
	}
	public void setMontoVenta(BigDecimal montoVenta) {
		this.montoVenta = montoVenta;
	}
	public BigDecimal getMontoInicial() {
		return montoInicial;
	}
	public void setMontoInicial(BigDecimal montoInicial) {
		this.montoInicial = montoInicial;
	}
	public BigDecimal getInteres() {
		return interes;
	}
	public void setInteres(BigDecimal interes) {
		this.interes = interes;
	}
	public String getTipoPago() {
		return tipoPago;
	}
	public void setTipoPago(String tipoPago) {
		this.tipoPago = tipoPago;
	}
	public Integer getNroCuotas() {
		return nroCuotas;
	}
	public void setNroCuotas(Integer nroCuotas) {
		this.nroCuotas = nroCuotas;
	}
	public List<Person> getLstPerson() {
		return lstPerson;
	}
	public void setLstPerson(List<Person> lstPerson) {
		this.lstPerson = lstPerson;
	}
	public PersonService getPersonService() {
		return personService;
	}
	public void setPersonService(PersonService personService) {
		this.personService = personService;
	}
	public ContratoService getContratoService() {
		return contratoService;
	}
	public void setContratoService(ContratoService contratoService) {
		this.contratoService = contratoService;
	}
	public LazyDataModel<Contrato> getLstContratoLazy() {
		return lstContratoLazy;
	}
	public void setLstContratoLazy(LazyDataModel<Contrato> lstContratoLazy) {
		this.lstContratoLazy = lstContratoLazy;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Contrato getContratoSelected() {
		return contratoSelected;
	}
	public void setContratoSelected(Contrato contratoSelected) {
		this.contratoSelected = contratoSelected;
	}
	public List<Simulador> getLstSimulador() {
		return lstSimulador;
	}
	public void setLstSimulador(List<Simulador> lstSimulador) {
		this.lstSimulador = lstSimulador;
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
	public NumeroALetra getNumeroAletra() {
		return numeroAletra;
	}
	public void setNumeroAletra(NumeroALetra numeroAletra) {
		this.numeroAletra = numeroAletra;
	}
	public SimpleDateFormat getSdf() {
		return sdf;
	}
	public void setSdf(SimpleDateFormat sdf) {
		this.sdf = sdf;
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
	public SimpleDateFormat getSdfY2() {
		return sdfY2;
	}
	public void setSdfY2(SimpleDateFormat sdfY2) {
		this.sdfY2 = sdfY2;
	}
	public SimpleDateFormat getSdfDay() {
		return sdfDay;
	}
	public void setSdfDay(SimpleDateFormat sdfDay) {
		this.sdfDay = sdfDay;
	}
	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	public List<Simulador> getLstSimuladorPrevio() {
		return lstSimuladorPrevio;
	}
	public void setLstSimuladorPrevio(List<Simulador> lstSimuladorPrevio) {
		this.lstSimuladorPrevio = lstSimuladorPrevio;
	}
	public CuotaService getCuotaService() {
		return cuotaService;
	}
	public void setCuotaService(CuotaService cuotaService) {
		this.cuotaService = cuotaService;
	}
	public RequerimientoSeparacionService getRequerimientoSeparacionService() {
		return requerimientoSeparacionService;
	}
	public void setRequerimientoSeparacionService(RequerimientoSeparacionService requerimientoSeparacionService) {
		this.requerimientoSeparacionService = requerimientoSeparacionService;
	}
	public void setNroCuotas(int nroCuotas) {
		this.nroCuotas = nroCuotas;
	}
	public VoucherService getVoucherService() {
		return voucherService;
	}
	public void setVoucherService(VoucherService voucherService) {
		this.voucherService = voucherService;
	}
	public DetalleDocumentoVentaService getDetalleDocumentoVentaService() {
		return detalleDocumentoVentaService;
	}
	public void setDetalleDocumentoVentaService(DetalleDocumentoVentaService detalleDocumentoVentaService) {
		this.detalleDocumentoVentaService = detalleDocumentoVentaService;
	}
	public List<Cuota> getLstCuotaVista() {
		return lstCuotaVista;
	}
	public void setLstCuotaVista(List<Cuota> lstCuotaVista) {
		this.lstCuotaVista = lstCuotaVista;
	}
	public DataSourceCronogramaPago getDt() {
		return dt;
	}
	public void setDt(DataSourceCronogramaPago dt) {
		this.dt = dt;
	}
	public Map<String, Object> getParametros() {
		return parametros;
	}
	public void setParametros(Map<String, Object> parametros) {
		this.parametros = parametros;
	}
	public ReportGenBo getReportGenBo() {
		return reportGenBo;
	}
	public void setReportGenBo(ReportGenBo reportGenBo) {
		this.reportGenBo = reportGenBo;
	}
	public BigDecimal getSumaCuotaSI() {
		return sumaCuotaSI;
	}
	public void setSumaCuotaSI(BigDecimal sumaCuotaSI) {
		this.sumaCuotaSI = sumaCuotaSI;
	}
	public BigDecimal getSumaInteres() {
		return sumaInteres;
	}
	public void setSumaInteres(BigDecimal sumaInteres) {
		this.sumaInteres = sumaInteres;
	}
	public BigDecimal getSumaCuotaTotal() {
		return sumaCuotaTotal;
	}
	public void setSumaCuotaTotal(BigDecimal sumaCuotaTotal) {
		this.sumaCuotaTotal = sumaCuotaTotal;
	}
	public List<ObservacionContrato> getLstObservacionContrato() {
		return lstObservacionContrato;
	}
	public void setLstObservacionContrato(List<ObservacionContrato> lstObservacionContrato) {
		this.lstObservacionContrato = lstObservacionContrato;
	}
	public String getObservacion() {
		return observacion;
	}
	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}
	public ObservacionContratoService getObservacionContratoService() {
		return observacionContratoService;
	}
	public void setObservacionContratoService(ObservacionContratoService observacionContratoService) {
		this.observacionContratoService = observacionContratoService;
	}
	public ObservacionContrato getObsSelected() {
		return obsSelected;
	}
	public void setObsSelected(ObservacionContrato obsSelected) {
		this.obsSelected = obsSelected;
	}
	public PlantillaVentaService getPlantillaVentaService() {
		return plantillaVentaService;
	}
	public void setPlantillaVentaService(PlantillaVentaService plantillaVentaService) {
		this.plantillaVentaService = plantillaVentaService;
	}
	public UsuarioService getUsuarioService() {
		return usuarioService;
	}
	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	public String getNombreArchivoReporte() {
		return nombreArchivoReporte;
	}
	public void setNombreArchivoReporte(String nombreArchivoReporte) {
		this.nombreArchivoReporte = nombreArchivoReporte;
	}
	public List<Usuario> getLstUsuarioCobranza() {
		return lstUsuarioCobranza;
	}
	public void setLstUsuarioCobranza(List<Usuario> lstUsuarioCobranza) {
		this.lstUsuarioCobranza = lstUsuarioCobranza;
	}
	public Project getProjectFilter() {
		return projectFilter;
	}
	public void setProjectFilter(Project projectFilter) {
		this.projectFilter = projectFilter;
	}
	public List<Project> getLstProject() {
		return lstProject;
	}
	public void setLstProject(List<Project> lstProject) {
		this.lstProject = lstProject;
	}
	public ProjectService getProjectService() {
		return projectService;
	}
	public void setProjectService(ProjectService projectService) {
		this.projectService = projectService;
	}
	public LazyDataModel<Lote> getLstLotesSinContratoLazy() {
		return lstLotesSinContratoLazy;
	}
	public void setLstLotesSinContratoLazy(LazyDataModel<Lote> lstLotesSinContratoLazy) {
		this.lstLotesSinContratoLazy = lstLotesSinContratoLazy;
	}
	public Project getProjectFilterLote() {
		return projectFilterLote;
	}
	public void setProjectFilterLote(Project projectFilterLote) {
		this.projectFilterLote = projectFilterLote;
	}

	public ImagenService getImagenService() {
		return imagenService;
	}
	public void setImagenService(ImagenService imagenService) {
		this.imagenService = imagenService;
	}
	public List<Imagen> getLstImagenVoucher() {
		return lstImagenVoucher;
	}
	public void setLstImagenVoucher(List<Imagen> lstImagenVoucher) {
		this.lstImagenVoucher = lstImagenVoucher;
	}
	public LoadImageDocumentoBean getLoadImageDocumentoBean() {
		return loadImageDocumentoBean;
	}
	public void setLoadImageDocumentoBean(LoadImageDocumentoBean loadImageDocumentoBean) {
		this.loadImageDocumentoBean = loadImageDocumentoBean;
	}
	public StreamedContent getFileDesVoucher() {
		return fileDesVoucher;
	}
	public void setFileDesVoucher(StreamedContent fileDesVoucher) {
		this.fileDesVoucher = fileDesVoucher;
	}
	public SimpleDateFormat getSdfFull() {
		return sdfFull;
	}
	public void setSdfFull(SimpleDateFormat sdfFull) {
		this.sdfFull = sdfFull;
	}
	public ProyectoPartidaService getProyectoPartidaService() {
		return proyectoPartidaService;
	}
	public void setProyectoPartidaService(ProyectoPartidaService proyectoPartidaService) {
		this.proyectoPartidaService = proyectoPartidaService;
	}
	public String getNombreArchivoReporteVoucher() {
		return nombreArchivoReporteVoucher;
	}
	public void setNombreArchivoReporteVoucher(String nombreArchivoReporteVoucher) {
		this.nombreArchivoReporteVoucher = nombreArchivoReporteVoucher;
	}
	public ImagenPlantillaVentaService getImagenPlantillaVentaService() {
		return imagenPlantillaVentaService;
	}
	public void setImagenPlantillaVentaService(ImagenPlantillaVentaService imagenPlantillaVentaService) {
		this.imagenPlantillaVentaService = imagenPlantillaVentaService;
	}
	public DocumentoVentaService getDocumentoVentaService() {
		return documentoVentaService;
	}
	public void setDocumentoVentaService(DocumentoVentaService documentoVentaService) {
		this.documentoVentaService = documentoVentaService;
	}
	public List<ObservacionContrato> getLstObsContrato() {
		return lstObsContrato;
	}
	public void setLstObsContrato(List<ObservacionContrato> lstObsContrato) {
		this.lstObsContrato = lstObsContrato;
	}
	public String getNombreArchivoObsContrato() {
		return nombreArchivoObsContrato;
	}
	public void setNombreArchivoObsContrato(String nombreArchivoObsContrato) {
		this.nombreArchivoObsContrato = nombreArchivoObsContrato;
	}
	public Date getFechaIniObs() {
		return fechaIniObs;
	}
	public void setFechaIniObs(Date fechaIniObs) {
		this.fechaIniObs = fechaIniObs;
	}
	public Date getFechaFinObs() {
		return fechaFinObs;
	}
	public void setFechaFinObs(Date fechaFinObs) {
		this.fechaFinObs = fechaFinObs;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public DetalleImagenLoteService getDetalleImagenLoteService() {
		return detalleImagenLoteService;
	}
	public void setDetalleImagenLoteService(DetalleImagenLoteService detalleImagenLoteService) {
		this.detalleImagenLoteService = detalleImagenLoteService;
	}
	public ContratoArchivoService getContratoArchivoService() {
		return contratoArchivoService;
	}
	public void setContratoArchivoService(ContratoArchivoService contratoArchivoService) {
		this.contratoArchivoService = contratoArchivoService;
	}
	public List<ContratoArchivo> getLstContratoArchivoSelected() {
		return lstContratoArchivoSelected;
	}
	public void setLstContratoArchivoSelected(List<ContratoArchivo> lstContratoArchivoSelected) {
		this.lstContratoArchivoSelected = lstContratoArchivoSelected;
	}
	public ContratoArchivo getArchivoSelected() {
		return archivoSelected;
	}
	public void setArchivoSelected(ContratoArchivo archivoSelected) {
		this.archivoSelected = archivoSelected;
	}
	public UploadedFile getFile() {
		return file;
	}
	public void setFile(UploadedFile file) {
		this.file = file;
	}
	public String getNombreArchivoUpload() {
		return nombreArchivoUpload;
	}
	public void setNombreArchivoUpload(String nombreArchivoUpload) {
		this.nombreArchivoUpload = nombreArchivoUpload;
	}
	public boolean isCuotaEspecial() {
		return cuotaEspecial;
	}
	public void setCuotaEspecial(boolean cuotaEspecial) {
		this.cuotaEspecial = cuotaEspecial;
	}
	public int getTotalCuotaEspecial() {
		return totalCuotaEspecial;
	}
	public void setTotalCuotaEspecial(int totalCuotaEspecial) {
		this.totalCuotaEspecial = totalCuotaEspecial;
	}
	public boolean isCuotaEspecialFilter() {
		return cuotaEspecialFilter;
	}
	public void setCuotaEspecialFilter(boolean cuotaEspecialFilter) {
		this.cuotaEspecialFilter = cuotaEspecialFilter;
	}
	public BigDecimal getMontoCuotaEspecial() {
		return montoCuotaEspecial;
	}
	public void setMontoCuotaEspecial(BigDecimal montoCuotaEspecial) {
		this.montoCuotaEspecial = montoCuotaEspecial;
	}
	public Integer getHastaCuotaEspecial() {
		return hastaCuotaEspecial;
	}
	public void setHastaCuotaEspecial(Integer hastaCuotaEspecial) {
		this.hastaCuotaEspecial = hastaCuotaEspecial;
	}
	public boolean isCompromisoPago() {
		return compromisoPago;
	}
	public void setCompromisoPago(boolean compromisoPago) {
		this.compromisoPago = compromisoPago;
	}
	public Date getFechaCompromiso() {
		return fechaCompromiso;
	}
	public void setFechaCompromiso(Date fechaCompromiso) {
		this.fechaCompromiso = fechaCompromiso;
	}
	public String getCompromisoPagoFilter() {
		return compromisoPagoFilter;
	}
	public void setCompromisoPagoFilter(String compromisoPagoFilter) {
		this.compromisoPagoFilter = compromisoPagoFilter;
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
	public StreamedContent getFileResumen() {
		return fileResumen;
	}
	public void setFileResumen(StreamedContent fileResumen) {
		this.fileResumen = fileResumen;
	}
	public String getNombreResumenContrato() {
		return nombreResumenContrato;
	}
	public void setNombreResumenContrato(String nombreResumenContrato) {
		this.nombreResumenContrato = nombreResumenContrato;
	}
	public List<Project> getLstProyectosCambio() {
		return lstProyectosCambio;
	}
	public void setLstProyectosCambio(List<Project> lstProyectosCambio) {
		this.lstProyectosCambio = lstProyectosCambio;
	}
	public List<Manzana> getLstManzanasCambio() {
		return lstManzanasCambio;
	}
	public void setLstManzanasCambio(List<Manzana> lstManzanasCambio) {
		this.lstManzanasCambio = lstManzanasCambio;
	}
	public List<Lote> getLstLotesCambio() {
		return lstLotesCambio;
	}
	public void setLstLotesCambio(List<Lote> lstLotesCambio) {
		this.lstLotesCambio = lstLotesCambio;
	}
	public Lote getLoteCambio() {
		return loteCambio;
	}
	public void setLoteCambio(Lote loteCambio) {
		this.loteCambio = loteCambio;
	}
	public Project getProyectoCambio() {
		return proyectoCambio;
	}
	public void setProyectoCambio(Project proyectoCambio) {
		this.proyectoCambio = proyectoCambio;
	}
	public Manzana getManzanaCambio() {
		return manzanaCambio;
	}
	public void setManzanaCambio(Manzana manzanaCambio) {
		this.manzanaCambio = manzanaCambio;
	}
	public SimpleDateFormat getSdfQuery() {
		return sdfQuery;
	}
	public void setSdfQuery(SimpleDateFormat sdfQuery) {
		this.sdfQuery = sdfQuery;
	}
	public ManzanaService getManzanaService() {
		return manzanaService;
	}
	public void setManzanaService(ManzanaService manzanaService) {
		this.manzanaService = manzanaService;
	}
	public DetalleRequerimientoSeparacionService getDetalleRequerimientoSeparacionService() {
		return detalleRequerimientoSeparacionService;
	}
	public void setDetalleRequerimientoSeparacionService(DetalleRequerimientoSeparacionService detalleRequerimientoSeparacionService) {
		this.detalleRequerimientoSeparacionService = detalleRequerimientoSeparacionService;
	}
	public BigDecimal getTotalSaldoCapital() {
		return totalSaldoCapital;
	}
	public void setTotalSaldoCapital(BigDecimal totalSaldoCapital) {
		this.totalSaldoCapital = totalSaldoCapital;
	}
	public Person getBusquedaPersona() {
		return busquedaPersona;
	}
	public void setBusquedaPersona(Person busquedaPersona) {
		this.busquedaPersona = busquedaPersona;
	}
	public List<Project> getLstProyectoGerencial() {
		return lstProyectoGerencial;
	}
	public void setLstProyectoGerencial(List<Project> lstProyectoGerencial) {
		this.lstProyectoGerencial = lstProyectoGerencial;
	}
	public Project getProyectoGerencial() {
		return proyectoGerencial;
	}
	public void setProyectoGerencial(Project proyectoGerencial) {
		this.proyectoGerencial = proyectoGerencial;
	}
	public List<Lote> getLstLotesGerencial() {
		return lstLotesGerencial;
	}
	public void setLstLotesGerencial(List<Lote> lstLotesGerencial) {
		this.lstLotesGerencial = lstLotesGerencial;
	}
	public List<Manzana> getLstManzanaGerencial() {
		return lstManzanaGerencial;
	}
	public void setLstManzanaGerencial(List<Manzana> lstManzanaGerencial) {
		this.lstManzanaGerencial = lstManzanaGerencial;
	}
	public int getCantidadLotes() {
		return cantidadLotes;
	}
	public void setCantidadLotes(int cantidadLotes) {
		this.cantidadLotes = cantidadLotes;
	}
	public String getMontoLetra() {
		return montoLetra;
	}
	public void setMontoLetra(String montoLetra) {
		this.montoLetra = montoLetra;
	}
	public SimpleDateFormat getSdfCompleto() {
		return sdfCompleto;
	}
	public void setSdfCompleto(SimpleDateFormat sdfCompleto) {
		this.sdfCompleto = sdfCompleto;
	}
	public static int getDefaultBufferSize() {
		return DEFAULT_BUFFER_SIZE;
	}
	public List<DetalleDocumentoVenta> getLstDetalleDocumentoVentaSelected() {
		return lstDetalleDocumentoVentaSelected;
	}
	public void setLstDetalleDocumentoVentaSelected(List<DetalleDocumentoVenta> lstDetalleDocumentoVentaSelected) {
		this.lstDetalleDocumentoVentaSelected = lstDetalleDocumentoVentaSelected;
	}
	public Imagen getImagenSelected() {
		return imagenSelected;
	}
	public void setImagenSelected(Imagen imagenSelected) {
		this.imagenSelected = imagenSelected;
	}
	public StreamedContent getFileDesImagenes() {
		return fileDesImagenes;
	}
	public void setFileDesImagenes(StreamedContent fileDesImagenes) {
		this.fileDesImagenes = fileDesImagenes;
	}
	public DataSourceDocumentoVenta getDtd() {
		return dtd;
	}
	public void setDtd(DataSourceDocumentoVenta dtd) {
		this.dtd = dtd;
	}
	public String getNombreArchivoImagen() {
		return nombreArchivoImagen;
	}
	public void setNombreArchivoImagen(String nombreArchivoImagen) {
		this.nombreArchivoImagen = nombreArchivoImagen;
	}
	public int getTotalTerminados() {
		return totalTerminados;
	}
	public void setTotalTerminados(int totalTerminados) {
		this.totalTerminados = totalTerminados;
	}
	public int getTotalDisponibles() {
		return totalDisponibles;
	}
	public void setTotalDisponibles(int totalDisponibles) {
		this.totalDisponibles = totalDisponibles;
	}
	public int getTotalAlDia() {
		return totalAlDia;
	}
	public void setTotalAlDia(int totalAlDia) {
		this.totalAlDia = totalAlDia;
	}
	public int getTotalAtrasados3a4() {
		return totalAtrasados3a4;
	}
	public void setTotalAtrasados3a4(int totalAtrasados3a4) {
		this.totalAtrasados3a4 = totalAtrasados3a4;
	}
	public int getTotalAtrasados5a6() {
		return totalAtrasados5a6;
	}
	public void setTotalAtrasados5a6(int totalAtrasados5a6) {
		this.totalAtrasados5a6 = totalAtrasados5a6;
	}
	public int getTotalAtrasados7aMas() {
		return totalAtrasados7aMas;
	}
	public void setTotalAtrasados7aMas(int totalAtrasados7aMas) {
		this.totalAtrasados7aMas = totalAtrasados7aMas;
	}
	public double getPorcTerminado() {
		return porcTerminado;
	}
	public void setPorcTerminado(double porcTerminado) {
		this.porcTerminado = porcTerminado;
	}
	public double getPorcDisponible() {
		return porcDisponible;
	}
	public void setPorcDisponible(double porcDisponible) {
		this.porcDisponible = porcDisponible;
	}
	public double getPorcAlDia() {
		return porcAlDia;
	}
	public void setPorcAlDia(double porcAlDia) {
		this.porcAlDia = porcAlDia;
	}
	public double getPorc3a4() {
		return porc3a4;
	}
	public void setPorc3a4(double porc3a4) {
		this.porc3a4 = porc3a4;
	}
	public double getPorc5a6() {
		return porc5a6;
	}
	public void setPorc5a6(double porc5a6) {
		this.porc5a6 = porc5a6;
	}
	public double getPorc7aMas() {
		return porc7aMas;
	}
	public void setPorc7aMas(double porc7aMas) {
		this.porc7aMas = porc7aMas;
	}
	public int getTotalLotes() {
		return totalLotes;
	}
	public void setTotalLotes(int totalLotes) {
		this.totalLotes = totalLotes;
	}
	public GenerarContratoBean getGenerarContratoBean() {
		return generarContratoBean;
	}
	public void setGenerarContratoBean(GenerarContratoBean generarContratoBean) {
		this.generarContratoBean = generarContratoBean;
	}
	public DataSourceEstadoCuentaContrato getDtc() {
		return dtc;
	}
	public void setDtc(DataSourceEstadoCuentaContrato dtc) {
		this.dtc = dtc;
	}
	public int getTotalResueltos() {
		return totalResueltos;
	}
	public void setTotalResueltos(int totalResueltos) {
		this.totalResueltos = totalResueltos;
	}
	public double getPorcResuelto() {
		return porcResuelto;
	}
	public void setPorcResuelto(double porcResuelto) {
		this.porcResuelto = porcResuelto;
	}
	public BigDecimal getTotalInteresPendiente() {
		return totalInteresPendiente;
	}
	public void setTotalInteresPendiente(BigDecimal totalInteresPendiente) {
		this.totalInteresPendiente = totalInteresPendiente;
	}
	public BigDecimal getDescuento() {
		return descuento;
	}
	public void setDescuento(BigDecimal descuento) {
		this.descuento = descuento;
	}
	public BigDecimal getCalculoDescuento() {
		return calculoDescuento;
	}
	public void setCalculoDescuento(BigDecimal calculoDescuento) {
		this.calculoDescuento = calculoDescuento;
	}
	public BigDecimal getPagoConDescuento() {
		return pagoConDescuento;
	}
	public void setPagoConDescuento(BigDecimal pagoConDescuento) {
		this.pagoConDescuento = pagoConDescuento;
	}
	public BigDecimal getPagoSinDescuento() {
		return pagoSinDescuento;
	}
	public void setPagoSinDescuento(BigDecimal pagoSinDescuento) {
		this.pagoSinDescuento = pagoSinDescuento;
	}
	public BigDecimal getAhorro() {
		return ahorro;
	}
	public void setAhorro(BigDecimal ahorro) {
		this.ahorro = ahorro;
	}
	public boolean isHabilitarCambioDescuento() {
		return habilitarCambioDescuento;
	}
	public void setHabilitarCambioDescuento(boolean habilitarCambioDescuento) {
		this.habilitarCambioDescuento = habilitarCambioDescuento;
	}
	public String getTipoReporte() {
		return tipoReporte;
	}
	public void setTipoReporte(String tipoReporte) {
		this.tipoReporte = tipoReporte;
	}
	public List<Project> getLstProyectoLoteLibre() {
		return lstProyectoLoteLibre;
	}
	public void setLstProyectoLoteLibre(List<Project> lstProyectoLoteLibre) {
		this.lstProyectoLoteLibre = lstProyectoLoteLibre;
	}
	public Project getProyectoLoteLibre() {
		return proyectoLoteLibre;
	}
	public void setProyectoLoteLibre(Project proyectoLoteLibre) {
		this.proyectoLoteLibre = proyectoLoteLibre;
	}
	public StreamedContent getFileRepLotesLibres() {
		return fileRepLotesLibres;
	}
	public void setFileRepLotesLibres(StreamedContent fileRepLotesLibres) {
		this.fileRepLotesLibres = fileRepLotesLibres;
	}
	
}
