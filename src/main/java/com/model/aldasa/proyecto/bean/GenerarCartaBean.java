package com.model.aldasa.proyecto.bean;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.servlet.ServletContext;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.xwpf.usermodel.Borders;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.UnderlinePatterns;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.XmlException;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTbl;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STVerticalJc;
import org.primefaces.PrimeFaces;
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

import com.model.aldasa.entity.DocumentoGenerado;
import com.model.aldasa.contrato.bean.CorreoService;
import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.DetalleDocumentoGenerado;
import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.Project;
import com.model.aldasa.entity.ProyectoPartida;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.proyecto.jrdatasource.DataSourceCronogramaPago;
import com.model.aldasa.service.ContratoService;
import com.model.aldasa.service.CuotaService;
import com.model.aldasa.service.DetalleDocumentoGeneradoService;
import com.model.aldasa.service.DocumentoGeneradoService;
import com.model.aldasa.service.EmpresaService;
import com.model.aldasa.service.PersonService;
import com.model.aldasa.service.ProyectoPartidaService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.EstadoContrato;
import com.model.aldasa.util.EstadoDocumentoGenerado;
import com.model.aldasa.util.NumeroALetra;
import com.model.aldasa.ventas.jrdatasource.DataSourceDocumentoVenta;

@ManagedBean
@ViewScoped
public class GenerarCartaBean extends BaseBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{contratoService}")
	private ContratoService contratoService;
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	@ManagedProperty(value = "#{personService}")
	private PersonService personService;
	
	@ManagedProperty(value = "#{cuotaService}")
	private CuotaService cuotaService;
	
	@ManagedProperty(value = "#{proyectoPartidaService}")
	private ProyectoPartidaService proyectoPartidaService;

//	@ManagedProperty(value = "#{correlativoDocumentoService}")
//	private CorrelativoDocumentoService correlativoDocumentoService;
	
	@ManagedProperty(value = "#{empresaService}")
	private EmpresaService empresaService;
	
	@ManagedProperty(value = "#{documentoGeneradoService}")
	private DocumentoGeneradoService documentoGeneradoService;
	
	@ManagedProperty(value = "#{detalleDocumentoGeneradoService}")
	private DetalleDocumentoGeneradoService detalleDocumentoGeneradoService;
	
	
	private LazyDataModel<Contrato> lstContratoLazy;
	
	private List<Contrato> lstContratoGenerar;
	private List<Person> lstPerson;

	private Contrato contratoSelected;
	private Person busquedaPersona;
	
	private NumeroALetra numeroAletra = new NumeroALetra();
	private String nombreArchivo = "Carta Notarial.docx";
	private String nombreArchivo2 = "Carta de No Adeudo.docx";
	private String nombreArchivo3 = "Minuta.docx";
	private String tipo = "R", tipoFilter = "R", mensajeExisteResolucion="";
	private String textoCorrelativo = "", estadoResolucion = EstadoDocumentoGenerado.PENDIENTE.getName(), estadoNoAdeudo = EstadoDocumentoGenerado.ACTIVO.getName(), estadoMinuta = EstadoDocumentoGenerado.ACTIVO.getName();
	private int numeroCorrelativo;
//	private boolean generar;
	
	private Map<String, Object> parametros;
	private List<String> lstEstadoBusqueda = new ArrayList<>();
	
	private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private DataSourceCronogramaPago dt; 
    private DataSourceDocumentoVenta dtd; 
    private UploadedFile file;
    
    private StreamedContent fileDes;
    
    private LazyDataModel<DocumentoGenerado> lstDocGeneradoResolucionLazy;
    private LazyDataModel<DocumentoGenerado> lstDocGeneradoAdeudoLazy;
    private LazyDataModel<DocumentoGenerado> lstDocGeneradoMinutaLazy;
    
    private DocumentoGenerado documentoGeneradoSelected;
    
    private List<DetalleDocumentoGenerado> lstDetalleDocGenSelected;
	
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
	SimpleDateFormat sdfM = new SimpleDateFormat("MM");  
	SimpleDateFormat sdfY = new SimpleDateFormat("yyyy");  
	SimpleDateFormat sdfY2 = new SimpleDateFormat("yy"); 
	SimpleDateFormat sdfDay = new SimpleDateFormat("dd"); 
	SimpleDateFormat sdfFull = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	SimpleDateFormat sdfQuery = new SimpleDateFormat("yyyy-MM-dd");  
    SimpleDateFormat sdfCompleto = new SimpleDateFormat("dd 'de' MMMM 'del' yyyy", new Locale("es", "ES"));
    SimpleDateFormat sdfCompleto2 = new SimpleDateFormat("dd 'dias del mes de' MMMM 'del' yyyy", new Locale("es", "ES"));
	
	@PostConstruct
	public void init() {
		lstEstadoBusqueda.add("Pendiente");
		lstEstadoBusqueda.add("Gestionado");
		lstEstadoBusqueda.add("Activo");
		lstPerson=personService.findByStatusOrderBySurnames(true);
		
		cambiarTipo();
		
		iniciarDocResolucionLazy();
		iniciarDocNoAdeudoLazy();
		iniciarDocMinutaLazy();
	}
	
	public void gestionarCartaResolucion() {
		documentoGeneradoSelected.setEstado(EstadoDocumentoGenerado.GESTIONADO.getName());
		documentoGeneradoService.save(documentoGeneradoSelected);		
		
		addInfoMessage("Se gestionó la carta notarial correctamente."); 
		PrimeFaces.current().executeScript("PF('detalleDialog').hide();"); 

	}
	
	public void anularDocumentoGenerado() {
		documentoGeneradoSelected.setEstado(EstadoDocumentoGenerado.ANULADO.getName());
		documentoGeneradoSelected.setUsuarioAnula(navegacionBean.getUsuarioLogin());
		documentoGeneradoSelected.setFechaAnula(new Date());
		documentoGeneradoService.save(documentoGeneradoSelected);
		
		List<DetalleDocumentoGenerado> lstDet = detalleDocumentoGeneradoService.findByDocumentoGenerado(documentoGeneradoSelected);
		for(DetalleDocumentoGenerado det : lstDet) {
			det.setEstado(false);
			detalleDocumentoGeneradoService.save(det);
		}
		
		addInfoMessage("Se Anuló el documento correctamente."); 
		PrimeFaces.current().executeScript("PF('detalleDialog').hide();"); 

	}
	
	public void listarDetalleDocumentoGenerado() {
		lstDetalleDocGenSelected = detalleDocumentoGeneradoService.findByDocumentoGenerado(documentoGeneradoSelected);
	}
	
	public String convertirHoraFull(Date hora) {
		String a = "";
		if(hora != null) {
			a = sdfFull.format(hora);
		}
		
		return a;
	}
	
	public void iniciarDocResolucionLazy() {

		lstDocGeneradoResolucionLazy = new LazyDataModel<DocumentoGenerado>() {
			private List<DocumentoGenerado> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public DocumentoGenerado getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (DocumentoGenerado docGen : datasource) {
                    if (docGen.getId() == intRowKey) {
                        return docGen;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(DocumentoGenerado docGen) {
                return String.valueOf(docGen.getId());
            }

			@Override
			public List<DocumentoGenerado> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               	
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String username = "%" + (filterBy.get("usuario.username") != null ? filterBy.get("usuario.username").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String cliente = "%" + (filterBy.get("personVenta.surnames") != null ? filterBy.get("personVenta.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String dni = "%" + (filterBy.get("personVenta.dni") != null ? filterBy.get("personVenta.dni").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
	
				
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
                
                Page<DocumentoGenerado> pageDocGen=null;
               
                pageDocGen= documentoGeneradoService.findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(navegacionBean.getSucursalLogin(), estadoResolucion, tipoFilter.charAt(0), numero, username,cliente,dni, pageable);
                		
                		
                setRowCount((int) pageDocGen.getTotalElements());
                return datasource = pageDocGen.getContent();
            }
		};
	}
	
	public void iniciarDocNoAdeudoLazy() {

		lstDocGeneradoAdeudoLazy = new LazyDataModel<DocumentoGenerado>() {
			private List<DocumentoGenerado> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public DocumentoGenerado getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (DocumentoGenerado docGen : datasource) {
                    if (docGen.getId() == intRowKey) {
                        return docGen;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(DocumentoGenerado docGen) {
                return String.valueOf(docGen.getId());
            }

			@Override
			public List<DocumentoGenerado> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               	
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String username = "%" + (filterBy.get("usuario.username") != null ? filterBy.get("usuario.username").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String cliente = "%" + (filterBy.get("personVenta.surnames") != null ? filterBy.get("personVenta.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String dni = "%" + (filterBy.get("personVenta.dni") != null ? filterBy.get("personVenta.dni").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
	
	
				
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
                
                Page<DocumentoGenerado> pageDocGen=null;
               
                pageDocGen= documentoGeneradoService.findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(navegacionBean.getSucursalLogin(), estadoNoAdeudo, tipoFilter.charAt(0), numero, username, cliente,dni, pageable);
                		
                		
                setRowCount((int) pageDocGen.getTotalElements());
                return datasource = pageDocGen.getContent();
            }
		};
	}
	
	public void iniciarDocMinutaLazy() {

		lstDocGeneradoMinutaLazy = new LazyDataModel<DocumentoGenerado>() {
			private List<DocumentoGenerado> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public DocumentoGenerado getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (DocumentoGenerado docGen : datasource) {
                    if (docGen.getId() == intRowKey) {
                        return docGen;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(DocumentoGenerado docGen) {
                return String.valueOf(docGen.getId());
            }

			@Override
			public List<DocumentoGenerado> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               	
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String username = "%" + (filterBy.get("usuario.username") != null ? filterBy.get("usuario.username").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String cliente = "%" + (filterBy.get("personVenta.surnames") != null ? filterBy.get("personVenta.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String dni = "%" + (filterBy.get("personVenta.dni") != null ? filterBy.get("personVenta.dni").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
	
	
				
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
                
                Page<DocumentoGenerado> pageDocGen=null;
               
                pageDocGen= documentoGeneradoService.findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(navegacionBean.getSucursalLogin(), estadoMinuta, tipoFilter.charAt(0), numero, username,cliente,dni, pageable);
                		
                		
                setRowCount((int) pageDocGen.getTotalElements());
                return datasource = pageDocGen.getContent();
            }
		};
	}
	
	public void cambiarTipo() {
		lstContratoGenerar = new ArrayList<>();
		busquedaPersona = null;
	
		obtenerCorrelativo();
		
		
	}
	
	public void obtenerCorrelativo() {
//		Optional<CorrelativoDocumento> c = correlativoDocumentoService.findById(1);
		Optional<Empresa> empresa = empresaService.findById(navegacionBean.getSucursalLogin().getEmpresa().getId());
		
		numeroCorrelativo = 0;
		textoCorrelativo = "";
		
		if(tipo.equals("R")) {
			numeroCorrelativo = empresa.get().getCorrelativoResolucion();
			textoCorrelativo = "-"+sdfY.format(new Date());
			
		}else if(tipo.equals("A")) {
			numeroCorrelativo = empresa.get().getCorrelativoNoAdeudo();
			textoCorrelativo = "-"+sdfY.format(new Date())+" / "+ empresa.get().getCodigoNoAdeudo();
		}
	}
	
	public void actualizarCorrelativo() {
		if(tipo.equals("R") || tipo.equals("A")) {
			Optional<Empresa> empresa = empresaService.findById(navegacionBean.getSucursalLogin().getEmpresa().getId());
			
			if(tipo.equals("R")) empresa.get().setCorrelativoResolucion(numeroCorrelativo+1);		
			if(tipo.equals("A")) empresa.get().setCorrelativoNoAdeudo(numeroCorrelativo+1);
			
			numeroCorrelativo++;
		
			empresaService.save(empresa.get());
		}
	}
	
	public void validarGeneracion () {
		if(busquedaPersona == null) {
			addErrorMessage("Debes seleccionar un cliente");
			return;
		}
		
		if(lstContratoGenerar.isEmpty()) {
			addErrorMessage("Debe seleccionar un contrato.");
//			generar = false;
			return;
		}
		
		
		if(tipo.equals("R") || tipo.equals("A")) {
			DocumentoGenerado docBusqueda = documentoGeneradoService.findByNumeroAndEstadoInAndSucursal(numeroCorrelativo+textoCorrelativo, lstEstadoBusqueda, navegacionBean.getSucursalLogin());
			if(docBusqueda!= null) {
				addErrorMessage("Ya existe un documento "+docBusqueda.getEstado().toUpperCase()+" generado con el mismo número.");
				return;
			}
		}
		
		mensajeExisteResolucion = "";
		for(Contrato c : lstContratoGenerar) {
			List<DetalleDocumentoGenerado> busqueda = detalleDocumentoGeneradoService.findByContratoAndEstadoAndDocumentoGeneradoTipoAndDocumentoGeneradoEstadoIn(c, true, tipo.charAt(0), lstEstadoBusqueda);
			if(!busqueda.isEmpty()) {				
				for( DetalleDocumentoGenerado dt : busqueda) {
					if(tipo.equals("A")) {
						mensajeExisteResolucion = mensajeExisteResolucion + "Existe CARTA DE NO ADUEDO "+dt.getDocumentoGenerado().getEstado()+" generado con el contrato "+ c.getLote().getManzana().getName()+"-"+ c.getLote().getNumberLote()+" "+c.getLote().getProject().getName()+", con el correlativo "+ dt.getDocumentoGenerado().getNumero()+". \n";
					}else if (tipo.equals("R")) {
						mensajeExisteResolucion = mensajeExisteResolucion + "Existe CARTA DE RESOLUCION "+dt.getDocumentoGenerado().getEstado()+" generado con el contrato "+ c.getLote().getManzana().getName()+"-"+ c.getLote().getNumberLote()+" "+c.getLote().getProject().getName()+", con el correlativo "+ dt.getDocumentoGenerado().getNumero()+". \n";
					}else {
						mensajeExisteResolucion = mensajeExisteResolucion + "Existe MINUTA con el contrato "+ c.getLote().getManzana().getName()+"-"+ c.getLote().getNumberLote()+" "+c.getLote().getProject().getName()+". \n";
					}
				}
			}
		}
		
		
		
		
		PrimeFaces.current().executeScript("PF('generarDoc').show();"); 
		
	}
	
	public void saveDocumentoGenerado() throws XmlException, InvalidFormatException, IOException {
		
		DocumentoGenerado docNew = new DocumentoGenerado();
		docNew.setSucursal(navegacionBean.getSucursalLogin());
		docNew.setUsuario(navegacionBean.getUsuarioLogin());
		docNew.setFechaRegistro(new Date());
		docNew.setPersonVenta(busquedaPersona);
		
		if(tipo.equals("R") || tipo.equals("A")) {
			DocumentoGenerado docBusqueda = documentoGeneradoService.findByNumeroAndEstadoInAndSucursal(numeroCorrelativo+textoCorrelativo, lstEstadoBusqueda, navegacionBean.getSucursalLogin());
			if(docBusqueda!= null) {
				addErrorMessage("Ya existe un documento "+docBusqueda.getEstado().toUpperCase()+" generado con el mismo número.");
				return;
			}
			
			
			docNew.setNumero(numeroCorrelativo+textoCorrelativo);
			docNew.setSucursal(navegacionBean.getSucursalLogin());
			
			if(tipo.equals("R")) {
				
				docNew.setEstado(EstadoDocumentoGenerado.PENDIENTE.getName());
				
				docNew.setTipo('R');
				if(navegacionBean.getSucursalLogin().getEmpresa().getId().equals(4)) {
					generarDocumentoResolucion_ASRII_NUEVO();
				} else {
					generarDocumentoResolucion();
				}
				
//				enviarCorreo();
			}
			
			if (tipo.equals("A")) {
				docNew.setTipo('A');
				docNew.setEstado(EstadoDocumentoGenerado.ACTIVO.getName());
				generarDocumentoNoAdeudo();
			}

		}else {
			generarMinuta();
			docNew.setNumero("-");
			docNew.setTipo('M');
			docNew.setEstado(EstadoDocumentoGenerado.ACTIVO.getName());
		}
		//crear metodo que guarde detalles
		
		DocumentoGenerado nuuevo = documentoGeneradoService.save(docNew, lstContratoGenerar);
		if(nuuevo!= null) {
			addInfoMessage("Se registró el documento correctamente.");
			
		}
		
		
		actualizarCorrelativo();
			
	}
	
	public void enviarCorreo() {
        try {
            CorreoService servicio = new CorreoService();
            String destinatario = "arealegal@aldasainmobiliaria.com";
            String[] cc = {"ventas.online@aldasainmobiliaria.com"};
            String asunto = "ESTO ES UNA PRUEBA DE ENVIO DE CORREO DEL SISTEMA";
            String cuerpo = "Hola, esto es una prueba.";

            servicio.enviarCorreoConAdjunto(destinatario, cc, asunto, cuerpo, fileDes);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Correo enviado correctamente"));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al enviar correo", e.getMessage()));
            System.out.println("ERROR: " + e.getMessage());
        }
    }

	
	public void estiloNegritaMinuta(String texto,XWPFRun run, XWPFParagraph paragraph) {
		run = paragraph.createRun();
		run.setText(texto);
		run.setBold(true); run.setFontFamily("Arial");run.setFontSize(9);
	}
	
	public void estiloNormalMinuta(String texto,XWPFRun run, XWPFParagraph paragraph) {
		run = paragraph.createRun();
		run.setText(texto);
		run.setFontFamily("Arial");run.setFontSize(9);
	}
	
	public void generarMinuta() {
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);

		XWPFRun run = paragraph.createRun();
		run = paragraph.createRun();
		run.setText("MINUTA COMPRAVENTA");
		run.setBold(true); run.setFontFamily("Arial");run.setFontSize(9);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.LEFT);
		estiloNegritaMinuta("SEÑOR NOTARIO:", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.LEFT);
		estiloNormalMinuta("SÍRVASE USTED EXTENDER EN SU REGISTRO DE ESCRITURA PÚBLICA UNA DE COMPRAVENTA QUE CELEBREN DE UNA PARTE:", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		estiloNegritaMinuta(navegacionBean.getSucursalLogin().getEmpresa().getNombre().toUpperCase(), run, paragraph);
		estiloNormalMinuta(", CON RUC ", run, paragraph);
		estiloNegritaMinuta("Nº "+navegacionBean.getSucursalLogin().getRuc(), run, paragraph);
		estiloNormalMinuta(", E INSCRITA EN LA PARTIDA N° ", run, paragraph);
		estiloNegritaMinuta(navegacionBean.getSucursalLogin().getEmpresa().getNumeroPartida()+" ", run, paragraph);
		estiloNormalMinuta("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA OFICINA SUNARP-CHICLAYO, CON DOMICILIO FISCAL EN AV. SANTA VICTORIA NRO. 719 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO Y DEPARTAMENTO DE LAMBAYEQUE, DEBIDAMENTE REPRESENTADA POR SU GERENTE DON ", run, paragraph);
		estiloNegritaMinuta("ALAN CRUZADO BALCAZAR, ", run, paragraph);
		estiloNormalMinuta("PERUANO, MAYOR DE EDAD, NATURAL DE CHICLAYO, OCUPACIÓN EMPRESARIO, ESTADO CIVIL DIVORCIADO, IDENTIFICADO CON DOCUMENTO NACIONAL DE IDENTIDAD N° 44922055, SUFRAGANTE, A QUIEN EN ADELANTE SE LE DENOMINARÁ ", run, paragraph);
		estiloNegritaMinuta("LA PARTE VENDEDORA;", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.LEFT);
		estiloNormalMinuta("A FAVOR DE: ", run, paragraph);
		
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		estiloNegritaMinuta(lstContratoGenerar.get(0).getPersonVenta().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta().getSurnames().toUpperCase()+" ", run, paragraph);
		estiloNormalMinuta("PERUANO(A), DE OCUPACIÓN "+lstContratoGenerar.get(0).getPersonVenta().getOccupation()+", IDENTIFICADO CON ", run, paragraph);
		estiloNegritaMinuta("DNI N° "+lstContratoGenerar.get(0).getPersonVenta().getDni()+", ", run, paragraph);
		estiloNormalMinuta("ESTADO CIVIL "+ lstContratoGenerar.get(0).getPersonVenta().getCivilStatus()+" CON DOMICILIO EN "
				+lstContratoGenerar.get(0).getPersonVenta().getAddress().toUpperCase()+", DISTRITO DE " + lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getDepartment().getName()
				+", PROVINCIA DE "+ lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getName()+", DISTRITO DE "+lstContratoGenerar.get(0).getPersonVenta().getDistrict().getName() , run, paragraph);
				
		if(lstContratoGenerar.get(0).getPersonVenta2()!= null) {
			estiloNegritaMinuta(", "+lstContratoGenerar.get(0).getPersonVenta2().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta2().getSurnames().toUpperCase()+" ", run, paragraph);
			estiloNormalMinuta("PERUANO(A), DE OCUPACIÓN "+lstContratoGenerar.get(0).getPersonVenta2().getOccupation()+", IDENTIFICADA CON ", run, paragraph);
			estiloNegritaMinuta("DNI N° "+lstContratoGenerar.get(0).getPersonVenta2().getDni()+", ", run, paragraph);
			estiloNormalMinuta("ESTADO CIVIL "+ lstContratoGenerar.get(0).getPersonVenta2().getCivilStatus()+" CON DOMICILIO EN "
					+lstContratoGenerar.get(0).getPersonVenta2().getAddress().toUpperCase()+", DISTRITO DE " + lstContratoGenerar.get(0).getPersonVenta2().getDistrict().getProvince().getDepartment().getName()
					+", PROVINCIA DE "+ lstContratoGenerar.get(0).getPersonVenta2().getDistrict().getProvince().getName()+", DISTRITO DE "+lstContratoGenerar.get(0).getPersonVenta2().getDistrict().getName(), run, paragraph);
			
		}
		if(lstContratoGenerar.get(0).getPersonVenta3()!= null) {
			estiloNegritaMinuta(", "+lstContratoGenerar.get(0).getPersonVenta3().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta3().getSurnames().toUpperCase()+" ", run, paragraph);
			estiloNormalMinuta("PERUANOA(A), DE OCUPACIÓN "+lstContratoGenerar.get(0).getPersonVenta3().getOccupation()+", IDENTIFICADA CON ", run, paragraph);
			estiloNegritaMinuta("DNI N° "+lstContratoGenerar.get(0).getPersonVenta3().getDni()+", ", run, paragraph);
			estiloNormalMinuta("ESTADO CIVIL "+ lstContratoGenerar.get(0).getPersonVenta3().getCivilStatus()+" CON DOMICILIO EN "
					+lstContratoGenerar.get(0).getPersonVenta3().getAddress().toUpperCase()+", DISTRITO DE " + lstContratoGenerar.get(0).getPersonVenta3().getDistrict().getProvince().getDepartment().getName()
					+", PROVINCIA DE "+ lstContratoGenerar.get(0).getPersonVenta3().getDistrict().getProvince().getName()+", DISTRITO DE "+lstContratoGenerar.get(0).getPersonVenta3().getDistrict().getName(), run, paragraph);
			
		}
		if(lstContratoGenerar.get(0).getPersonVenta4()!= null) {
			estiloNegritaMinuta(", "+lstContratoGenerar.get(0).getPersonVenta4().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta4().getSurnames().toUpperCase()+" ", run, paragraph);
			estiloNormalMinuta("PERUANO(A), DE OCUPACIÓN "+lstContratoGenerar.get(0).getPersonVenta4().getOccupation()+", IDENTIFICADA CON ", run, paragraph);
			estiloNegritaMinuta("DNI N° "+lstContratoGenerar.get(0).getPersonVenta4().getDni()+", ", run, paragraph);
			estiloNormalMinuta("ESTADO CIVIL "+ lstContratoGenerar.get(0).getPersonVenta4().getCivilStatus()+" CON DOMICILIO EN "
					+lstContratoGenerar.get(0).getPersonVenta4().getAddress().toUpperCase()+", DISTRITO DE " + lstContratoGenerar.get(0).getPersonVenta4().getDistrict().getProvince().getDepartment().getName()
					+", PROVINCIA DE "+ lstContratoGenerar.get(0).getPersonVenta4().getDistrict().getProvince().getName()+", DISTRITO DE "+lstContratoGenerar.get(0).getPersonVenta4().getDistrict().getName(), run, paragraph);
		
		}
		if(lstContratoGenerar.get(0).getPersonVenta5()!= null) {
			estiloNegritaMinuta(", "+lstContratoGenerar.get(0).getPersonVenta5().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta5().getSurnames().toUpperCase()+" ", run, paragraph);
			estiloNormalMinuta("PERUANO(A), DE OCUPACIÓN "+lstContratoGenerar.get(0).getPersonVenta5().getOccupation()+", IDENTIFICADA CON ", run, paragraph);
			estiloNegritaMinuta("DNI N° "+lstContratoGenerar.get(0).getPersonVenta5().getDni()+", ", run, paragraph);
			estiloNormalMinuta("ESTADO CIVIL "+ lstContratoGenerar.get(0).getPersonVenta5().getCivilStatus()+" CON DOMICILIO EN "
					+lstContratoGenerar.get(0).getPersonVenta5().getAddress().toUpperCase()+", DISTRITO DE " + lstContratoGenerar.get(0).getPersonVenta5().getDistrict().getProvince().getDepartment().getName()
					+", PROVINCIA DE "+ lstContratoGenerar.get(0).getPersonVenta5().getDistrict().getProvince().getName()+", DISTRITO DE "+lstContratoGenerar.get(0).getPersonVenta5().getDistrict().getName(), run, paragraph);
		}
		
		
		
		estiloNormalMinuta("; A QUIEN EN LO SUCESIVO SE LE DENOMINARÁ ", run, paragraph);
		estiloNegritaMinuta("LA PARTE COMPRADORA;", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.LEFT);
		estiloNormalMinuta("BAJO LOS TÉRMINOS Y CONDICIONES SIGUIENTES: ", run, paragraph);
		
		//AQUI VIENE LA VALIDACION PARA LA PRIMERA Y SEGUNDA CLAUSULA SEGUN LA SUCURSAL
		//ESTA VALIDACION ES PARA EL NUEVO PROYECTO ASR 2 CON TODAS SUS ETAPAS
		if(lstContratoGenerar.get(0).getLote().getProject().getSucursal().getId().equals(5)) {	
			List<Project> listaProyecto = new ArrayList<>();
			String nombreProyectos = "";
			for(Contrato c : lstContratoGenerar) {
				if(listaProyecto.isEmpty()) {
					listaProyecto.add(c.getLote().getProject());
					
					nombreProyectos = c.getLote().getProject().getName()+", ";
				}else {
					boolean encuentra = false;
					for(Project cc :  listaProyecto) {
						if(cc.getId().equals(c.getLote().getProject().getId())) {
							encuentra = true;
						}
					}
					
					if(!encuentra) {
						listaProyecto.add(c.getLote().getProject());
						nombreProyectos =nombreProyectos+ c.getLote().getProject().getName()+", ";
					}
				}
			}
			
			
			paragraph = document.createParagraph();
			paragraph.setAlignment(ParagraphAlignment.BOTH);
			estiloNegritaMinuta("PRIMERO: LA PARTE VENDEDORA, ", run, paragraph);
			estiloNormalMinuta("DECLARA QUE LA EMPRESA ", run, paragraph);
			estiloNegritaMinuta(navegacionBean.getSucursalLogin().getEmpresa().getNombre()+", ", run, paragraph);
			estiloNormalMinuta("ES PROPIETARIA DEL PROYECTO ", run, paragraph);
			estiloNegritaMinuta(nombreProyectos, run, paragraph);
			estiloNormalMinuta("DEL PREDIO FUNDO MUY FINCA, UBICADO EN: UBIC.RUR. PARCELACION FISCAL MUY FINCA C.P./PARC.11011 AREA HA. 18.84 - LAMBAYEQUE, DEL DISTRITO DE LAMBAYEQUE, PROVINCIA DE LAMBAYEQUE, DEPARTAMENTO DE LAMBAYEQUE, CUYO DOMINIO, AREAS, LINDEROS Y MEDIDAS PERIMÉTRICAS CORREN MÁS AMPLIAMENTE DESCRITAS EN LA PARTIDA ELECTRÓNICA N.º ", run, paragraph);
			estiloNegritaMinuta("02293684 ", run, paragraph);
			estiloNormalMinuta("DE LA ZONA REGISTRAL Nº II – SEDE CHICLAYO DE LA OFICINA REGISTRAL DE CHICLAYO.", run, paragraph);
			
			
			int contador = 1;
			for(Project proyecto :  listaProyecto) {
				paragraph = document.createParagraph();
				paragraph.setAlignment(ParagraphAlignment.BOTH);
				estiloNegritaMinuta(contador == 1 ?"SEGUNDO: " : "", run, paragraph);
				estiloNormalMinuta("MEDIANTE EL PRESENTE CONTRATO DE COMPRAVENTA ", run, paragraph);
				estiloNegritaMinuta("LA PARTE VENDEDORA ", run, paragraph);
				estiloNormalMinuta("DEBIDAMENTE FACULTADA EN VENTA REAL Y ENAJENACIÓN PERPETUA UNA PARTE DEL INMUEBLE MENCIONADO EN LA CLÁUSULA PRIMERA, A FAVOR DE ", run, paragraph);
				estiloNegritaMinuta("LA PARTE COMPRADORA, ", run, paragraph);
				estiloNormalMinuta("DE UNA ÁREA DE ", run, paragraph);
				
				int contador2 = 1;
				for(Contrato contrato : lstContratoGenerar) {
					if(proyecto.getId().equals(contrato.getLote().getProject().getId())) {
						if(contador2 > 1) {
							estiloNegritaMinuta(" Y ", run, paragraph);
						}
						estiloNegritaMinuta(String.format("%,.2f",contrato.getLote().getArea())+" M2", run, paragraph);
						contador2++;
					}
				}
				
				
				estiloNormalMinuta("; EL MISMO QUE FORMA PARTE DEL PREDIO FUNDO MUY FINCA, UBICADO EN PARCELACION FISCAL MUY FINCA C.P./PARC.11011 AREA HA. 18.84 - LAMBAYEQUE, "
						+ "DEL DISTRITO DE LAMBAYEQUE, PROVINCIA DE LAMBAYEQUE, DEPARTAMENTO DE LAMBAYEQUE, IDENTIFICANDO COMO EL LOTE ", run, paragraph);
				contador2 = 1;
				for(Contrato contrato : lstContratoGenerar) {
					if(proyecto.getId().equals(contrato.getLote().getProject().getId())) {
						if(contador2 > 1) {
							estiloNegritaMinuta("Y ", run, paragraph);
						}
						estiloNegritaMinuta(contrato.getLote().getNumberLote()+" DE LA MZ “"+contrato.getLote().getManzana().getName()+"” ", run, paragraph);
						contador2++;
					}
				}
				
				estiloNormalMinuta("CON LOS LINDEROS Y MEDIDAS PERIMÉTRICAS SIGUIENTES:", run, paragraph);
				
				for(Contrato contrato : lstContratoGenerar) {
					if(proyecto.getId().equals(contrato.getLote().getProject().getId())) {
						
						paragraph = document.createParagraph();
						paragraph.setIndentationLeft(500);
						estiloNegritaMinuta(contador +".	MANZANA “"+contrato.getLote().getManzana().getName()+"” LOTE "+contrato.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contrato.getLote().getArea())+" M2)",run, paragraph);
						
						paragraph = document.createParagraph();
						paragraph.setIndentationLeft(500);
						estiloNegritaMinuta("LINDEROS Y MEDIDAS PERIMÉTRICAS",run, paragraph);
						

						paragraph = document.createParagraph();
						paragraph.setIndentationLeft(500);
						run = paragraph.createRun();
						run.setText("ÁREA DEL LOTE: "+String.format("%,.2f",contrato.getLote().getArea())+" M2");run.setFontFamily("Arial");run.setFontSize(9);
						run.addBreak();
						run.setText("PERÍMETRO DEL LOTE: "+String.format("%,.2f",contrato.getLote().getPerimetro())+" ML ");run.setFontFamily("Arial");run.setFontSize(9);
						run.addBreak();
						run.addBreak();
						run.setText("LINDEROS");
						run.addBreak();
						run.setText("FRENTE         : "+ (contrato.getLote().getLimiteFrontal()== null?"":contrato.getLote().getLimiteFrontal().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
						run.addBreak();
						run.setText("FONDO          : "+(contrato.getLote().getLimiteFondo() == null ? "" : contrato.getLote().getLimiteFondo().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
						run.addBreak();
						run.setText("DERECHA      : "+(contrato.getLote().getLimiteDerecha() == null ? "" : contrato.getLote().getLimiteDerecha().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
						run.addBreak();
						run.setText("IZQUIERDA    : "+(contrato.getLote().getLimiteIzquierda() == null ? "" : contrato.getLote().getLimiteIzquierda().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
						
						
						contador++;
					}
				}	
			}
		}else {
			if(lstContratoGenerar.size() == 1) {
				paragraph = document.createParagraph();
				paragraph.setAlignment(ParagraphAlignment.BOTH);
				estiloNegritaMinuta("PRIMERO: LA PARTE VENDEDORA, ", run, paragraph);
				estiloNormalMinuta("DECLARA QUE LA EMPRESA "+navegacionBean.getSucursalLogin().getEmpresa().getNombre()+", ES PROPIETARIA DEL PREDIO " + lstContratoGenerar.get(0).getLote().getProject().getPredio()
						+", CON U.C. "+lstContratoGenerar.get(0).getLote().getProject().getUnidadCatastral()+", UBICADO EN EL SECTOR "+ lstContratoGenerar.get(0).getLote().getProject().getSector()+"- PREDIO "+ lstContratoGenerar.get(0).getLote().getProject().getPredio()
						+" - COD. PREDIO. "+ lstContratoGenerar.get(0).getLote().getProject().getCodigoPredio()+", "+  lstContratoGenerar.get(0).getLote().getProject().getUbicacion()+", DEPARTAMENTO DE "+ lstContratoGenerar.get(0).getLote().getProject().getDistrict().getProvince().getDepartment().getName()
						+", PROVINCIA DE " + lstContratoGenerar.get(0).getLote().getProject().getDistrict().getProvince().getName()+", DISTRITO DE "+  lstContratoGenerar.get(0).getLote().getProject().getDistrict().getName()+", CON UN ÁREA DE "
						+lstContratoGenerar.get(0).getLote().getProject().getAreaHectarea()+"; CUYOS LINDEROS, MEDIDAS PERIMÉTRICAS Y OTRAS ESPECIFICACIONES CORRE INSCRITA EN LA PARTIDA ", run, paragraph);
				estiloNegritaMinuta("N° "+lstContratoGenerar.get(0).getLote().getProject().getNumPartidaElectronica()+" ", run, paragraph);
				estiloNormalMinuta("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+ lstContratoGenerar.get(0).getLote().getProject().getZonaRegistral()+".", run, paragraph);
				
				paragraph = document.createParagraph();
				paragraph.setAlignment(ParagraphAlignment.BOTH);
				estiloNegritaMinuta("SEGUNDO: ", run, paragraph);
				estiloNormalMinuta("MEDIANTE EL PRESENTE CONTRATO DE COMPRAVENTA ", run, paragraph);
				estiloNegritaMinuta("LA PARTE VENDEDORA ", run, paragraph);
				estiloNormalMinuta("DEBIDAMENTE FACULTADA EN VENTA REAL Y ENAJENACIÓN PERPETUA UNA PARTE DEL INMUEBLE MENCIONADO EN LA CLÁUSULA PRIMERA, A FAVOR DE ", run, paragraph);
				estiloNegritaMinuta("LA PARTE COMPRADORA, ", run, paragraph);
				estiloNormalMinuta("DE UNA ÁREA DE ", run, paragraph);
				estiloNegritaMinuta(lstContratoGenerar.get(0).getLote().getArea()+" M2; ", run, paragraph);
				estiloNormalMinuta("EL MISMO QUE FORMA PARTE DEL PREDIO " + lstContratoGenerar.get(0).getLote().getProject().getPredio()+", CON U.C "+ lstContratoGenerar.get(0).getLote().getProject().getUnidadCatastral()+", UBICADO EN EL SECTOR "
						+ lstContratoGenerar.get(0).getLote().getProject().getSector()+" - PREDIO " + lstContratoGenerar.get(0).getLote().getProject().getPredio()+ " -  COD. PREDIO " + lstContratoGenerar.get(0).getLote().getProject().getCodigoPredio()
						+", "+ lstContratoGenerar.get(0).getLote().getProject().getUbicacion()+", DEPARTAMENTO DE "+ lstContratoGenerar.get(0).getLote().getProject().getDistrict().getProvince().getDepartment().getName()
						+", PROVINCIA DE " + lstContratoGenerar.get(0).getLote().getProject().getDistrict().getProvince().getName()+", DISTRITO DE "+  lstContratoGenerar.get(0).getLote().getProject().getDistrict().getName()
						+", IDENTIFICÁNDO COMO EL LOTE "+ lstContratoGenerar.get(0).getLote().getNumberLote()+" DE LA MZ “"+lstContratoGenerar.get(0).getLote().getManzana().getName()+"” CON LOS LINDEROS Y MEDIDAS PERIMÉTRICAS SIGUIENTES:", run, paragraph);
				
				
				
				paragraph = document.createParagraph();
				paragraph.setIndentationLeft(500);
				run = paragraph.createRun();
				estiloNegritaMinuta("1. MANZANA "+lstContratoGenerar.get(0).getLote().getManzana().getName()+" LOTE "+lstContratoGenerar.get(0).getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",lstContratoGenerar.get(0).getLote().getArea()) +" M2)",run, paragraph);
				
				paragraph = document.createParagraph();
				paragraph.setIndentationLeft(500);
				estiloNegritaMinuta("LINDEROS Y MEDIDAS PERIMÉTRICAS",run, paragraph);
				
	
				paragraph = document.createParagraph();
				paragraph.setIndentationLeft(500);
				run = paragraph.createRun();
				run.setText("ÁREA DEL LOTE: "+String.format("%,.2f",lstContratoGenerar.get(0).getLote().getArea())+" M2");run.setFontFamily("Arial");run.setFontSize(9);
				run.addBreak();
				run.setText("PERÍMETRO DEL LOTE: "+String.format("%,.2f",lstContratoGenerar.get(0).getLote().getPerimetro())+" ML ");run.setFontFamily("Arial");run.setFontSize(9);
				run.addBreak();
				run.addBreak();
				run.setText("LINDEROS");
				run.addBreak();
				run.setText("FRENTE         : "+ (lstContratoGenerar.get(0).getLote().getLimiteFrontal()== null?"":lstContratoGenerar.get(0).getLote().getLimiteFrontal().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
				run.addBreak();
				run.setText("FONDO          : "+(lstContratoGenerar.get(0).getLote().getLimiteFondo() == null ? "" : lstContratoGenerar.get(0).getLote().getLimiteFondo().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
				run.addBreak();
				run.setText("DERECHA      : "+(lstContratoGenerar.get(0).getLote().getLimiteDerecha() == null ? "" : lstContratoGenerar.get(0).getLote().getLimiteDerecha().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
				run.addBreak();
				run.setText("IZQUIERDA    : "+(lstContratoGenerar.get(0).getLote().getLimiteIzquierda() == null ? "" : lstContratoGenerar.get(0).getLote().getLimiteIzquierda().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
				
				
			}else {
				List<Project> listaProyecto = new ArrayList<>();
				for(Contrato c : lstContratoGenerar) {
					if(listaProyecto.isEmpty()) {
						listaProyecto.add(c.getLote().getProject());
						paragraph = document.createParagraph();
						paragraph.setAlignment(ParagraphAlignment.BOTH);
						estiloNegritaMinuta("PRIMERO: LA PARTE VENDEDORA, ", run, paragraph);
						estiloNormalMinuta("DECLARA QUE LA EMPRESA "+navegacionBean.getSucursalLogin().getEmpresa().getNombre()+", ES PROPIETARIA DEL PREDIO " + c.getLote().getProject().getPredio()
								+", CON U.C. "+c.getLote().getProject().getUnidadCatastral()+", UBICADO EN EL SECTOR "+ c.getLote().getProject().getSector()+"- PREDIO "+ c.getLote().getProject().getPredio()
								+" - COD. PREDIO. "+ c.getLote().getProject().getCodigoPredio()+", "+  c.getLote().getProject().getUbicacion()+", DEPARTAMENTO DE "+ c.getLote().getProject().getDistrict().getProvince().getDepartment().getName()
								+", PROVINCIA DE " + c.getLote().getProject().getDistrict().getProvince().getName()+", DISTRITO DE "+  c.getLote().getProject().getDistrict().getName()+", CON UN ÁREA DE "
								+c.getLote().getProject().getAreaHectarea()+"; CUYOS LINDEROS, MEDIDAS PERIMÉTRICAS Y OTRAS ESPECIFICACIONES CORRE INSCRITA EN LA PARTIDA ", run, paragraph);
						estiloNegritaMinuta("N° "+c.getLote().getProject().getNumPartidaElectronica()+" ", run, paragraph);
						estiloNormalMinuta("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+ c.getLote().getProject().getZonaRegistral()+".", run, paragraph);
						
					}else {
						boolean encuentra = false;
						for(Project cc :  listaProyecto) {
							if(cc.getId().equals(c.getLote().getProject().getId())) {
								encuentra = true;
							}
						}
						
						if(!encuentra) {
							listaProyecto.add(c.getLote().getProject());
							paragraph = document.createParagraph();
							paragraph.setAlignment(ParagraphAlignment.BOTH);
							estiloNegritaMinuta("LA PARTE VENDEDORA, ", run, paragraph);
							estiloNormalMinuta("DECLARA QUE LA EMPRESA "+navegacionBean.getSucursalLogin().getEmpresa().getNombre()+", ES PROPIETARIA DEL PREDIO " + c.getLote().getProject().getPredio()
									+", CON U.C. "+c.getLote().getProject().getUnidadCatastral()+", UBICADO EN EL SECTOR "+ c.getLote().getProject().getSector()+"- PREDIO "+ c.getLote().getProject().getPredio()
									+" - COD. PREDIO. "+ c.getLote().getProject().getCodigoPredio()+", "+  c.getLote().getProject().getUbicacion()+", DEPARTAMENTO DE "+ c.getLote().getProject().getDistrict().getProvince().getDepartment().getName()
									+", PROVINCIA DE " + c.getLote().getProject().getDistrict().getProvince().getName()+", DISTRITO DE "+  c.getLote().getProject().getDistrict().getName()+", CON UN ÁREA DE "
									+c.getLote().getProject().getAreaHectarea()+"; CUYOS LINDEROS, MEDIDAS PERIMÉTRICAS Y OTRAS ESPECIFICACIONES CORRE INSCRITA EN LA PARTIDA ", run, paragraph);
							estiloNegritaMinuta("N° "+c.getLote().getProject().getNumPartidaElectronica()+" ", run, paragraph);
							estiloNormalMinuta("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+ c.getLote().getProject().getZonaRegistral()+".", run, paragraph);
						}
					}
				}
				
				
				int contador = 1;
				for(Project proyecto :  listaProyecto) {
					paragraph = document.createParagraph();
					paragraph.setAlignment(ParagraphAlignment.BOTH);
					estiloNegritaMinuta(contador == 1 ?"SEGUNDO: " : "", run, paragraph);
					estiloNormalMinuta("MEDIANTE EL PRESENTE CONTRATO DE COMPRAVENTA ", run, paragraph);
					estiloNegritaMinuta("LA PARTE VENDEDORA ", run, paragraph);
					estiloNormalMinuta("DEBIDAMENTE FACULTADA EN VENTA REAL Y ENAJENACIÓN PERPETUA UNA PARTE DEL INMUEBLE MENCIONADO EN LA CLÁUSULA PRIMERA, A FAVOR DE ", run, paragraph);
					estiloNegritaMinuta("LA PARTE COMPRADORA, ", run, paragraph);
					estiloNormalMinuta("DE UNA ÁREA DE ", run, paragraph);
					
					int contador2 = 1;
					for(Contrato contrato : lstContratoGenerar) {
						if(proyecto.getId().equals(contrato.getLote().getProject().getId())) {
							if(contador2 > 1) {
								estiloNegritaMinuta(" Y ", run, paragraph);
							}
							estiloNegritaMinuta(String.format("%,.2f",contrato.getLote().getArea())+" M2", run, paragraph);
							contador2++;
						}
					}
					
					
					estiloNormalMinuta("; EL MISMO QUE FORMA PARTE DEL PREDIO "+proyecto.getPredio()+" CON U.C "+ proyecto.getUnidadCatastral()+", UBICADO EN EL SECTOR " + proyecto.getSector()+" - PREDIO "+proyecto.getPredio()+" - COD. PREDIO "
							+ proyecto.getCodigoPredio()+", "+ proyecto.getUbicacion()+ ", DISTRITO DE "+ proyecto.getDistrict().getName()+", PROVINCIA DE "+proyecto.getDistrict().getProvince().getName()
							+", DEPARTAMENTO DE "+proyecto.getDistrict().getProvince().getDepartment().getName()+" IDENTIFICANDO COMO EL LOTE ", run, paragraph);
					contador2 = 1;
					for(Contrato contrato : lstContratoGenerar) {
						if(proyecto.getId().equals(contrato.getLote().getProject().getId())) {
							if(contador2 > 1) {
								estiloNegritaMinuta(" Y ", run, paragraph);
							}
							estiloNegritaMinuta(contrato.getLote().getNumberLote()+" DE LA MZ “"+contrato.getLote().getManzana().getName()+"” ", run, paragraph);
							contador2++;
						}
					}
					
					estiloNormalMinuta("CON LOS LINDEROS Y MEDIDAS PERIMÉTRICAS SIGUIENTES:", run, paragraph);
					
					
					
					
					
					for(Contrato contrato : lstContratoGenerar) {
						if(proyecto.getId().equals(contrato.getLote().getProject().getId())) {
							
							paragraph = document.createParagraph();
							paragraph.setIndentationLeft(500);
							estiloNegritaMinuta(contador +".	MANZANA “"+contrato.getLote().getManzana().getName()+"” LOTE "+contrato.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contrato.getLote().getArea())+" M2)",run, paragraph);
							
							paragraph = document.createParagraph();
							paragraph.setIndentationLeft(500);
							estiloNegritaMinuta("LINDEROS Y MEDIDAS PERIMÉTRICAS",run, paragraph);
							
	
							paragraph = document.createParagraph();
							paragraph.setIndentationLeft(500);
							run = paragraph.createRun();
							run.setText("ÁREA DEL LOTE: "+String.format("%,.2f",contrato.getLote().getArea())+" M2");run.setFontFamily("Arial");run.setFontSize(9);
							run.addBreak();
							run.setText("PERÍMETRO DEL LOTE: "+String.format("%,.2f",contrato.getLote().getPerimetro())+" ML ");run.setFontFamily("Arial");run.setFontSize(9);
							run.addBreak();
							run.addBreak();
							run.setText("LINDEROS");
							run.addBreak();
							run.setText("FRENTE         : "+ (contrato.getLote().getLimiteFrontal()== null?"":contrato.getLote().getLimiteFrontal().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
							run.addBreak();
							run.setText("FONDO          : "+(contrato.getLote().getLimiteFondo() == null ? "" : contrato.getLote().getLimiteFondo().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
							run.addBreak();
							run.setText("DERECHA      : "+(contrato.getLote().getLimiteDerecha() == null ? "" : contrato.getLote().getLimiteDerecha().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
							run.addBreak();
							run.setText("IZQUIERDA    : "+(contrato.getLote().getLimiteIzquierda() == null ? "" : contrato.getLote().getLimiteIzquierda().toUpperCase()));run.setFontFamily("Arial");run.setFontSize(9);
							
							
							contador++;
						}
					}	
				}
			}
		}
		
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNormalMinuta("LA PRESENTE DESCRIPCIÓN SE REALIZA DE ACUERDO A LA DOCUMENTACIÓN PRESENTADA POR LA PARTE VENDEDORA. ", run, paragraph);
		estiloNegritaMinuta("LA PARTE COMPRADORA ", run, paragraph);
		estiloNormalMinuta("DECLARA CONOCER QUE EL PREDIO MATERIA DE TRANSFERENCIA SE ENCUENTRA PENDIENTE DE INDEPENDIZACIÓN TANTO EN LA MUNICIPALIDAD COMO EL DE LA PARTIDA MATRIZ EN SUNARP.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("LA PARTE COMPRADORA ", run, paragraph);
		estiloNormalMinuta("DECLARA RECIBIR EL BIEN A SU ENTERA Y COMPLETA SATISFACCIÓN DECLARANDO CONOCER EL BIEN ADQUIRIDO TANTO COMO EL ÁREA Y LINDEROS, QUIEN TOMARÁ POSESIÓN AL MOMENTO DE LA FIRMA DEL PRESENTE ACTO JURÍDICO.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("TERCERO: ", run, paragraph);
		estiloNormalMinuta("EL INMUEBLE DADO EN VENTA COMPRENDE ADEMÁS DEL ÁREA SUPERFICIAL DESCRITA SUS AIRES, USOS, ENTRADAS, SALIDAS, COSTUMBRES, Y TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE, SIN RESERVA NI LIMITACIÓN ALGUNA.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("CUARTO: ", run, paragraph);
		estiloNormalMinuta("EL PRECIO TOTAL POR LOS LOTE ES ", run, paragraph);
		BigDecimal total = BigDecimal.ZERO;
		for(Contrato c : lstContratoGenerar) {
			List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(c, true);
			for(Cuota cuota : lstCuotas) {
				total = total.add(cuota.getCuotaTotal());
			}
			
		}
		estiloNegritaMinuta("S/."+String.format("%,.2f",total)+" ("+numeroAletra.Convertir(total+"", true, "")+"SOLES), ", run, paragraph);
		estiloNormalMinuta("PACTADO DE COMÚN ACUERDO POR CADA LOTE ES:", run, paragraph);

		
		for(Contrato c : lstContratoGenerar) {
			BigDecimal totalContrato = BigDecimal.ZERO;
			List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(c, true);
			for(Cuota cuota : lstCuotas) {
				totalContrato = totalContrato.add(cuota.getCuotaTotal());
			}
			
			
			paragraph = document.createParagraph();
			paragraph.setIndentationLeft(500);
			run = paragraph.createRun();run.setText("-	LA MZ ");run.setFontFamily("Arial");run.setFontSize(9);
			run = paragraph.createRun();run.setText("“"+c.getLote().getManzana().getName()+"” ");run.setFontFamily("Arial");run.setFontSize(9);run.setBold(true);
			run = paragraph.createRun();run.setText("LOTE ");run.setFontFamily("Arial");run.setFontSize(9);
			run = paragraph.createRun();run.setText(c.getLote().getNumberLote()+" ");run.setFontFamily("Arial");run.setFontSize(9);run.setBold(true);
			run = paragraph.createRun();run.setText("POR LA SUMA DE ");run.setFontFamily("Arial");run.setFontSize(9);
			run = paragraph.createRun();run.setText("S/. "+String.format("%,.2f",totalContrato)+" ("+numeroAletra.Convertir(totalContrato+"", true, "")+"SOLES). ");run.setFontFamily("Arial");run.setFontSize(9);run.setBold(true);
		}
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNormalMinuta("LA PARTE VENDEDORA DECLARA HABERLO RECIBIDO CON ANTERIORIDAD MEDIANTE DEPÓSITOS EN CUENTA, MEDIOS DE PAGO QUE SERÁN INSERTOS EN LA ESCRITURA PÚBLICA QUE ESTA MINUTA GENERE. ", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("QUINTO: ", run, paragraph);
		estiloNormalMinuta("LA EMPRESA ", run, paragraph);
		estiloNegritaMinuta(navegacionBean.getSucursalLogin().getEmpresa().getNombre()+", ", run, paragraph);
		estiloNormalMinuta("SE OBLIGA A REALIZAR LA INSTALACIÓN DE LAS TRONCALES DE AGUA Y LUZ, MAS NO EN LOS LOTES, CONSTRUCCIÓN E INSTALACIÓN DEL PÓRTICO DE ENTRADA Y AFIRMAMIENTO DE CALLES PRINCIPALES EN EL PROYECTO ", run, paragraph);
		
		int contador=1;
		List<Contrato> listaContrato = new ArrayList<>();
		for(Contrato c : lstContratoGenerar) {
			if(listaContrato.isEmpty()) {
				listaContrato.add(c);
				estiloNormalMinuta(c.getLote().getProject().getName(), run, paragraph);
				if(contador == lstContratoGenerar.size()) {
					estiloNormalMinuta(".", run, paragraph);
				}else {
					estiloNormalMinuta(", ", run, paragraph);
				}
			}else {
				boolean encuentra = false;
				for(Contrato cc :  listaContrato) {
					if(cc.getLote().getProject().getId().equals(c.getLote().getProject().getId())) {
						encuentra = true;
					}
				}
				
				if(!encuentra) {
					listaContrato.add(c);
					estiloNormalMinuta(c.getLote().getProject().getName(), run, paragraph);
					if(contador == lstContratoGenerar.size()) {
						estiloNormalMinuta(".", run, paragraph);
					}else {
						estiloNormalMinuta(", ", run, paragraph);
					}
				}
			}
		}
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("SEXTO: LA PARTE VENDEDORA ", run, paragraph);
		estiloNormalMinuta("DECLARA QUE EL INMUEBLE DADO EN VENTA SE ENCUENTRA LIBRE DE GRAVÁMENES ES DECIR QUE NO PESA NINGÚN ACTO, CONTRATO, MEDIDA JUDICIAL NI EXTRAJUDICIAL (HIPOTECA, ANTICRESIS, ETC) "
				+ "NI DE NINGÚN OTRO ACTO QUE PRETENDA LIMITAR LA LIBRE DISPOSICIÓN DEL MISMO; NO OBSTANTE, A LA PRESENTE DECLARACIÓN ", run, paragraph);
		estiloNegritaMinuta("LA PARTE VENDEDORA ", run, paragraph);
		estiloNormalMinuta("DECLARA OBLIGARSE A LA EVICCIÓN Y SANEAMIENTO CONFORME A LEY.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNormalMinuta("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL Y POSTERIOR, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. SIN EMBARGO, EL VENDEDOR SE OBLIGA AL "
				+ "SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.", run, paragraph);
	
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("SÉTIMO: ", run, paragraph);
		estiloNormalMinuta("AMBAS PARTES DECLARAN QUE LA PRESENTE MINUTA DE COMPRAVENTA LO SUSCRIBEN POR SU PROPIA Y ESPONTÁNEA VOLUNTAD SIN QUE HAYA MEDIADO NINGÚN ACTO DE DOLO, ERROR, FUERZA, VIOLENCIA, "
				+ "LESIÓN, INTIMIDACIÓN, NI DE NINGÚN OTRO ACTO QUE PRETENDA IMPEDIR O LIMITAR LA VALIDEZ JURÍDICA LEGAL DEL PRESENTE CONTRATO.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("OCTAVO: LA PARTE COMPRADORA ", run, paragraph);
		estiloNormalMinuta("DECLARA ASUMIR EL PAGO DE TODOS LOS GASTOS TANTOS NOTARIALES, REGISTRALES, ADMINISTRATIVOS Y EN GENERAL CON TODO PAGO QUE SE REQUIERA PARA LA FORMALIZACIÓN DEL PRESENTE CONTRATO DE COMPRAVENTA.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("NOVENO: ", run, paragraph);
		estiloNormalMinuta("TODO LO NO PREVISTO POR ESTE CONTRATO, SE RIGE POR LAS DISPOSICIONES DEL CÓDIGO CIVIL Y DEMAS NORMAS DEL ORDENAMIENTO JURIDICO.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNormalMinuta("AGREGUE USTED SEÑOR NOTARIO LO QUE FUERA DE LEY.", run, paragraph);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		estiloNegritaMinuta("CHICLAYO, " +  sdfCompleto.format(new Date()), run, paragraph);
		
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
		
		
		List<String> lstTexto = new ArrayList<>();
		String textF1 = "___________________________________/ALAN CRUZADO BALCAZAR/EN REPRESENTACION DE/"+navegacionBean.getSucursalLogin().getEmpresa().getNombre();lstTexto.add(textF1);
		String textF2="";
		String textF3="";
		String textF4="";
		String textF5="";
		String textF6="";
		
		int contF = 1;
		if(lstContratoGenerar.get(0).getPersonVenta()!=null) {
			textF2="___________________________________/"+lstContratoGenerar.get(0).getPersonVenta().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta().getSurnames().toUpperCase()+"/DNI N° "+lstContratoGenerar.get(0).getPersonVenta().getDni().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta2()!=null) {
			textF3="___________________________________/"+lstContratoGenerar.get(0).getPersonVenta2().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta2().getSurnames().toUpperCase()+"/DNI N° "+lstContratoGenerar.get(0).getPersonVenta2().getDni().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta3()!=null) {
			textF4="___________________________________/"+lstContratoGenerar.get(0).getPersonVenta3().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta3().getSurnames().toUpperCase()+"/DNI N° "+lstContratoGenerar.get(0).getPersonVenta3().getDni().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta4()!=null) {
			textF5="___________________________________/"+lstContratoGenerar.get(0).getPersonVenta4().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta4().getSurnames().toUpperCase()+"/DNI N° "+lstContratoGenerar.get(0).getPersonVenta4().getDni().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta5()!=null) {
			textF6="___________________________________/"+lstContratoGenerar.get(0).getPersonVenta5().getNames().toUpperCase()+" "+lstContratoGenerar.get(0).getPersonVenta5().getSurnames().toUpperCase()+"/DNI N° "+lstContratoGenerar.get(0).getPersonVenta5().getDni().toUpperCase();
		}
		
		
		lstTexto.add(textF2);
		lstTexto.add(textF3);
		lstTexto.add(textF4);
		lstTexto.add(textF5);
		lstTexto.add(textF6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "9000");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = table1.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTexto.get(priColumn).split("/");
            for(String texto: parts) {
            	run1.setText(texto);run1.setFontFamily("Arial");run1.setFontSize(9);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumn++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTexto.get(priColumn).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);run2.setFontFamily("Arial");run2.setFontSize(9);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumn++;
        }
		
		
		
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + nombreArchivo3);
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			document.write(out);
			out.close();
			fileDes = null;
			fileDes = DefaultStreamedContent.builder().name(nombreArchivo3)
					.contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + nombreArchivo3))
					.build();

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	
	public void generarDocumentoNoAdeudo() throws XmlException, InvalidFormatException, IOException {
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun run = paragraph.createRun();
		run.setText("“AÑO DE LA ESPERANZA Y EL FORTALECIMIENTO DE LA DEMOCRACIA”");
		run.setBold(true);
		run.setFontFamily("Verdana");
		run.setFontSize(11);
		run.addBreak();

		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		run = paragraph.createRun();
		run.setText("CONSTANCIA DE NO ADEUDO");
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setBold(true);
		run.setFontFamily("Verdana");
		run.setFontSize(16);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		run = paragraph.createRun();
		run.setText("Nº "+ numeroCorrelativo+textoCorrelativo);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setBold(true);
		run.setFontFamily("Verdana");
		run.setFontSize(12);
		run.addBreak();
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.LEFT);
		run = paragraph.createRun();run.setText("Quien suscribe, Gerente de "); run.setFontFamily("Verdana"); run.setFontSize(11);
		run = paragraph.createRun();run.setText(navegacionBean.getSucursalLogin().getEmpresa().getNombre().toUpperCase()); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);
		run = paragraph.createRun();run.setText(", identificada tributariamente con "); run.setFontFamily("Verdana"); run.setFontSize(11);
		run = paragraph.createRun();run.setText("RUC "+navegacionBean.getSucursalLogin().getRuc().toUpperCase()); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Conste por el presente documento que el Sr./Sra. "); run.setFontFamily("Verdana"); run.setFontSize(11);
		run = paragraph.createRun();run.setText(lstContratoGenerar.get(0).getPersonVenta().getSurnames().toUpperCase()+" "+ lstContratoGenerar.get(0).getPersonVenta().getNames().toUpperCase()); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);
		run = paragraph.createRun();run.setText(", identificado(a) con "); run.setFontFamily("Verdana"); run.setFontSize(11);
		run = paragraph.createRun();run.setText("DNI "+lstContratoGenerar.get(0).getPersonVenta().getDni()); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);
		run = paragraph.createRun();run.setText(", con domicilio en "); run.setFontFamily("Verdana"); run.setFontSize(11);
		run = paragraph.createRun();run.setText(lstContratoGenerar.get(0).getPersonVenta().getAddress().trim()); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);
		run = paragraph.createRun();run.setText(", del distrito de "+lstContratoGenerar.get(0).getPersonVenta().getDistrict().getName()+", provincia de "+ lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getName()+", departamento de "+lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getDepartment().getName()+", "); run.setFontFamily("Verdana"); run.setFontSize(11);
		run = paragraph.createRun();run.setText("NO REGISTRA "); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);run.setUnderline(UnderlinePatterns.SINGLE);
		run = paragraph.createRun();run.setText("deuda o cuotas por pagar a nuestra empresa, "); run.setFontFamily("Verdana"); run.setFontSize(11); run.setBold(true);
		run = paragraph.createRun();run.setText("por la compra del lote que a continuación se detalla:"); run.setFontFamily("Verdana"); run.setFontSize(11);
		run.addBreak();
		paragraph = document.createParagraph();
		
		int cantRowsPagos = lstContratoGenerar.size()+2;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 7);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,6);
//        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("LISTA DE LOTES CANCELADOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("PROYECTO");
            	row2.getCell(1).setText("MZ");
            	row2.getCell(2).setText("LOTE");
            	row2.getCell(3).setText("AREA");
            	row2.getCell(4).setText("Nº DE CUOTAS");
            	row2.getCell(5).setText("VALOR DE VENTA");
            	row2.getCell(6).setText("ESTADO");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            	estiloCentrarCeldaTabla(row2.getCell(6));
            }else {
            	Contrato contrato = lstContratoGenerar.get(index);
            	
            	List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(contrato, true);
            	BigDecimal montoVenta = BigDecimal.ZERO;
            	for(Cuota c : lstCuotas) {
            		montoVenta = montoVenta.add(c.getCuotaTotal());
            	}
            	
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(contrato.getLote().getProject().getName());
            	rowContenido.getCell(1).setText(contrato.getLote().getManzana().getName()); 
            	rowContenido.getCell(2).setText(contrato.getLote().getNumberLote());
            	rowContenido.getCell(3).setText(contrato.getLote().getArea() == null ? "" : contrato.getLote().getArea()+"");
            	rowContenido.getCell(4).setText(contrato.getNumeroCuota()+"");
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",montoVenta));
            	rowContenido.getCell(6).setText("CANCELADO");
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	estiloCentrarCeldaTabla(rowContenido.getCell(6));
            	
            	index++;
            	
            }
        }
        
        paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Se expide el presente documento para los fines que estime pertinente en la ciudad de Chiclayo, a los "+sdfCompleto2.format(new Date()));
		run.setFontFamily("Verdana");
		run.setFontSize(11);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Atentamente;");
		run.setFontFamily("Verdana");
		run.setFontSize(11);
        
        
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo2);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo2)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo2))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void generarDocumentoResolucion() throws XmlException, InvalidFormatException, IOException {		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun run = paragraph.createRun();
		run.setText("CARTA NOTARIAL N° "+ numeroCorrelativo+textoCorrelativo);
		run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(12);

		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		run = paragraph.createRun();
		run.setText(navegacionBean.getSucursalLogin().getEmpresa().getNombre().toUpperCase()+ "- ÁREA LEGAL");
		run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(12);
		
		run.addBreak();
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.RIGHT);
		run = paragraph.createRun();
		run.setText("Chiclayo, "+ sdfCompleto.format(new Date()));
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "  SEÑOR (ES)	";lstTexto.add(text1);
		String text2= ": "+lstContratoGenerar.get(0).getPersonVenta().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta().getSurnames().toUpperCase();
		String text3="  DIRECCIÓN";
		String text4=": "+lstContratoGenerar.get(0).getPersonVenta().getAddress().toUpperCase().trim()+", DISTRITO DE "+ lstContratoGenerar.get(0).getPersonVenta().getDistrict().getName().toUpperCase()+", "
				+ "PROVINCIA DE " + lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+ lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getDepartment().getName().toUpperCase()
				+ " / CELULAR "+ lstContratoGenerar.get(0).getPersonVenta().getCellphone()+ (lstContratoGenerar.get(0).getPersonVenta().getEmail()!= null?" / E-MAIL" +lstContratoGenerar.get(0).getPersonVenta().getEmail():"");
		String text5="  ASUNTO";
		String text6=": COMUNICO DECISIÓN DE HACER EFECTIVO LA CLÁUSULA DE RESOLUCIÓN DE CONTRATO POR INCUMPLIMIENTO DE PAGO.";
		
		if(lstContratoGenerar.get(0).getPersonVenta2() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta2().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta2().getSurnames().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta3() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta3().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta3().getSurnames().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta4() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta4().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta4().getSurnames().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta5() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta5().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta5().getSurnames().toUpperCase();
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "8800");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        int detectarEspacio = 0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row = table1.getRow(rowIndex);
            row.setHeight(1);

            for (int col = 0; col < 2; col++) {
                XWPFTableCell cell = row.getCell(col);

                // Párrafo sin márgenes
                paragraph = cell.getParagraphs().get(0);
                if (detectarEspacio>1){
                	paragraph.setAlignment(ParagraphAlignment.BOTH);
                }else {
                	paragraph.setAlignment(ParagraphAlignment.LEFT);
                }
                
                paragraph.setSpacingBefore(0);
                paragraph.setSpacingAfter(0);

                run = paragraph.createRun();
                run.setFontFamily("Tahoma");
                run.setFontSize(11);
                run.setBold(true);

                String[] parts = lstTexto.get(priColumn).split("!");
                for (int i = 0; i < parts.length; i++) {
                    
                    run.setText(parts[i]);
                    if (detectarEspacio==1 || detectarEspacio==3) {
                    	run.addBreak(); // Opcional si quieres líneas
                    }
                }
                detectarEspacio++;
                priColumn++;
            }
        }
        
        XWPFParagraph divider = document.createParagraph();
        divider.setBorderBottom(Borders.SINGLE); // Línea simple como borde
        
        
        paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();
		run.setText("Presente. -");
		run.setBold(true);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();
		run.setText("Nos complace saludarlo y a la vez comunicarle que habiendo agotado previamente las vías de comunicación alternativas como llamadas y mensajes de texto a los "
				+ "números telefónicos brindados por usted, sin respuesta alguna; cumplimos con informarle que procedemos a resolver el contrato de compra venta de bien inmueble que "
				+ "adquirió en el Proyecto ");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		
		List<Contrato> listaContrato = new ArrayList<>();
		for(Contrato c : lstContratoGenerar) {
			if(listaContrato.isEmpty()) {
				String numPartida = c.getLote().getProject().getNumPartidaElectronica();
				ProyectoPartida proyectoPartida = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, c.getLote().getProject(), c.getLote().getManzana());
				if(proyectoPartida != null) {
					numPartida = proyectoPartida.getNumPartidaElectronica();
				}
				
				
				listaContrato.add(c);
				run = paragraph.createRun();run.setText(c.getLote().getProject().getName().toUpperCase());
				run.setFontFamily("Tahoma");
				run.setFontSize(11);
				run.setBold(true);
				
				run = paragraph.createRun();run.setText(" inscrita en la partida registral ");
				run.setFontFamily("Tahoma");
				run.setFontSize(11);
				
				run = paragraph.createRun();run.setText(numPartida+", ");
				run.setFontFamily("Tahoma");
				run.setFontSize(11);
				run.setBold(true);
			}else {
				boolean encuentra = false;
				for(Contrato cc :  listaContrato) {
					if(cc.getLote().getProject().getId().equals(c.getLote().getProject().getId())) {
						encuentra = true;
					}
				}
				
				if(!encuentra) {
					String numPartida = c.getLote().getProject().getNumPartidaElectronica();
					ProyectoPartida proyectoPartida = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, c.getLote().getProject(), c.getLote().getManzana());
					if(proyectoPartida != null) {
						numPartida = proyectoPartida.getNumPartidaElectronica();
					}
					
					listaContrato.add(c);
					run = paragraph.createRun();run.setText(c.getLote().getProject().getName().toUpperCase());
					run.setFontFamily("Tahoma");
					run.setFontSize(11);
					run.setBold(true);
					
					run = paragraph.createRun();run.setText(" inscrita en la partida registral ");
					run.setFontFamily("Tahoma");
					run.setFontSize(11);
					
					run = paragraph.createRun();run.setText(numPartida+", ");
					run.setFontFamily("Tahoma");
					run.setFontSize(11);
					run.setBold(true);
				}
			}
		}
		
		
		run = paragraph.createRun();run.setText("del registro de predios de la Zona Registral N° II- sede Chiclayo de nuestra empresa, los cuales se detallaran a continuación:");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
				
		int index = 1;
		for(Contrato contrato : lstContratoGenerar) {
			paragraph = document.createParagraph();
			run = paragraph.createRun();
			
			paragraph = document.createParagraph();
			paragraph.setAlignment(ParagraphAlignment.BOTH);
			paragraph.setIndentationLeft(500);
			run = paragraph.createRun();
			run.setText( index +". ");
			run.setBold(true);
			run = paragraph.createRun();run.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CREDITO:");run.setBold(true);
			run.setUnderline(UnderlinePatterns.SINGLE);
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			
			
			int cuotasPagadas=0;
			int cuotasPendientes=0;
			int cuotasAtrasadas=0;
			BigDecimal montoPagado = BigDecimal.ZERO;
			BigDecimal montoPendiente = BigDecimal.ZERO;
			BigDecimal montoAtrasado = BigDecimal.ZERO;
			int contador = 0;
			
			List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(contrato, true);
			
			for(Cuota cuota : lstCuotas) {
				
				if(cuota.getNroCuota() != 0 && contador != 0) {
					if(cuota.getPagoTotal().equals("S")) {
						if(!cuota.isPrepago()) {
							cuotasPagadas++;
						}
						
						montoPagado = montoPagado.add(cuota.getCuotaTotal());
						
					}else {
						if(!cuota.isPrepago()) {
							cuotasPendientes++;
						}
						
						montoPendiente = montoPendiente.add(cuota.getCuotaTotal());
						if(cuota.getAdelanto().compareTo(BigDecimal.ZERO)>0) {
							montoPendiente= montoPendiente.subtract(cuota.getAdelanto());
							montoPagado = montoPagado.add(cuota.getAdelanto());
						}
						
						if(cuota.getFechaPago().before(new Date())) {
							cuotasAtrasadas++;
							montoAtrasado = montoAtrasado.add(cuota.getCuotaTotal().subtract(cuota.getAdelanto()));
						}
						
					}
						
				}
				
				contador++;
			}
			
			run.addBreak();
			run.addBreak();
			run = paragraph.createRun();run.setText("Suscrito el "+sdfCompleto.format(contrato.getFechaVenta())+", por el lote ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText(contrato.getLote().getNumberLote());run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText(" de la Mz ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText("“"+contrato.getLote().getManzana().getName()+"”");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText(", por el precio de ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText("S/. "+ String.format("%,.2f",contrato.getMontoVenta())+" ("+numeroAletra.Convertir(contrato.getMontoVenta()+"", true, "")+"SOLES), ");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText("establecidos en ("+contrato.getNumeroCuota()+") cuotas según su cronograma de pago; de la cual solo ha cancelado ("+cuotasPagadas+") cuotas más la inicial de S/. "+ String.format("%,.2f",contrato.getMontoInicial())+" ("+numeroAletra.Convertir(contrato.getMontoInicial()+"", true, "")+"SOLES). ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run.addBreak();
			
			paragraph = document.createParagraph();
			paragraph.setAlignment(ParagraphAlignment.BOTH);
			run = paragraph.createRun();run.setText("Asimismo, informarle que hasta la fecha tiene ("+cuotasAtrasadas+") cuotas vencidas y Ud., no ha llegado a cancelar lo acordado en el contrato "
					+ "principal, quedando como deuda la suma de ");
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			
			run = paragraph.createRun();run.setText("S/. "+String.format("%,.2f", montoAtrasado)+" ("+numeroAletra.Convertir(montoAtrasado+"", true, "")+"SOLES). ");
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			run.setBold(true);
			
			run = paragraph.createRun();run.setText("equivalente a "+cuotasAtrasadas+" cuotas atrasadas que incluye intereses por el referido lote y manzana.");
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			
			
			index++;
		}
		
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Por lo tanto, la referida resolución es consecuencia por el incumplimiento de pago a nuestra empresa y contar con cuotas vencidas hasta la fecha "
				+ "y en concordancia a lo señalado en la cláusula Décimo cuarto del contrato suscrito, cuyo texto citamos a continuación: ");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		run.addBreak();
		
		paragraph = document.createParagraph();
		paragraph.setPageBreak(true);
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		run = paragraph.createRun();
		run.setBold(true);
		run = paragraph.createRun();run.setText("DÉCIMO CUARTO: RESOLUCIÓN DE CONTRATO");run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		paragraph = document.createParagraph();
		run = paragraph.createRun();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		
		run = paragraph.createRun();run.setText("“Las partes establecen mediante esta cláusula que: "); run.setFontFamily("Arial Narrow"); run.setFontSize(11);run.setItalic(true);
		run = paragraph.createRun();run.setText("ante el incumplimiento "); run.setFontFamily("Arial Narrow"); run.setFontSize(11);run.setBold(true);run.setUnderline(UnderlinePatterns.SINGLE);run.setItalic(true);
		run = paragraph.createRun();run.setText("de El (La) (Los) Comprador(a) (es) de tres (03) cuotas sucesivas o no "); run.setFontFamily("Arial Narrow"); run.setFontSize(11);run.setItalic(true);
		run = paragraph.createRun();run.setText("de los pagos en los plazos establecidos de las cuotas consignadas en la tercera cláusula de este contrato, El vendedor, puede unilateralmente resolver el contrato; "); run.setFontFamily("Arial Narrow"); run.setFontSize(11);run.setBold(true);run.setUnderline(UnderlinePatterns.SINGLE);run.setItalic(true);
		run = paragraph.createRun();run.setText("o en su defecto; exigir el pago total del saldo deudor a el comprador (…)”. "); run.setFontFamily("Arial Narrow"); run.setFontSize(11);run.setItalic(true);
		run = paragraph.createRun();run.setText("(El negreado y subrayado es nuestro). "); run.setFontFamily("Arial Narrow"); run.setFontSize(11);

		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.addBreak();

		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Por consiguiente, la empresa ");run.setFontFamily("Tahoma");run.setFontSize(11);
		run = paragraph.createRun();run.setText(navegacionBean.getSucursalLogin().getEmpresa().getNombre().toUpperCase());run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
		
		run = paragraph.createRun();run.setText(", resuelve el contrato y que lo abonado El/Los Comprador(es) por los lotes adquiridos, pasan a consignarse inmediatamente como indemnización a favor de la empresa.");run.setFontFamily("Tahoma");run.setFontSize(11);

		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();
		run.setBold(true);
		run = paragraph.createRun();run.setText("Adjunto:");run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		for(Contrato c : lstContratoGenerar) {
			paragraph = document.createParagraph();
			paragraph.setIndentationLeft(500);
			run = paragraph.createRun();run.setText("-	Estado de cuenta de saldo deudor ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText("Mz “"+c.getLote().getManzana().getName()+"” ");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText("lote");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText(c.getLote().getNumberLote()+", "+c.getLote().getProject().getName().toUpperCase()+".");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);

		}
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.addBreak();
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Atentamente;");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
	                    
	                
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void generarDocumentoResolucion_ASRII_NUEVO() throws XmlException, InvalidFormatException, IOException {
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun run = paragraph.createRun();
		run.setText("CARTA NOTARIAL N° "+ numeroCorrelativo+textoCorrelativo);
		run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(12);

		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		run = paragraph.createRun();
		run.setText(navegacionBean.getSucursalLogin().getEmpresa().getNombre().toUpperCase()+ "- ÁREA LEGAL");
		run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(12);
		
		run.addBreak();
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.RIGHT);
		run = paragraph.createRun();
		run.setText("Chiclayo, "+ sdfCompleto.format(new Date()));
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "  SEÑOR (ES)	";lstTexto.add(text1);
		String text2= ": "+lstContratoGenerar.get(0).getPersonVenta().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta().getSurnames().toUpperCase();
		String text3="  DIRECCIÓN";
		String text4=": "+lstContratoGenerar.get(0).getPersonVenta().getAddress().toUpperCase().trim()+", DISTRITO DE "+ lstContratoGenerar.get(0).getPersonVenta().getDistrict().getName().toUpperCase()+", "
				+ "PROVINCIA DE " + lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+ lstContratoGenerar.get(0).getPersonVenta().getDistrict().getProvince().getDepartment().getName().toUpperCase()
				+ " / CELULAR "+ lstContratoGenerar.get(0).getPersonVenta().getCellphone()+ (lstContratoGenerar.get(0).getPersonVenta().getEmail()!= null?" / E-MAIL" +lstContratoGenerar.get(0).getPersonVenta().getEmail():"");
		String text5="  ASUNTO";
		String text6=": COMUNICO DECISIÓN DE HACER EFECTIVO LA CLÁUSULA DE RESOLUCIÓN DE CONTRATO POR INCUMPLIMIENTO DE PAGO.";
		
		if(lstContratoGenerar.get(0).getPersonVenta2() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta2().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta2().getSurnames().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta3() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta3().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta3().getSurnames().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta4() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta4().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta4().getSurnames().toUpperCase();
		}
		if(lstContratoGenerar.get(0).getPersonVenta5() != null) {
			text2 = text2+"!"+lstContratoGenerar.get(0).getPersonVenta5().getNames().toUpperCase()+" " + lstContratoGenerar.get(0).getPersonVenta5().getSurnames().toUpperCase();
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "8900");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        int detectarEspacio = 0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row = table1.getRow(rowIndex);
            row.setHeight(1);

            for (int col = 0; col < 2; col++) {
                XWPFTableCell cell = row.getCell(col);

                // Párrafo sin márgenes
                paragraph = cell.getParagraphs().get(0);
                if (detectarEspacio>1){
                	paragraph.setAlignment(ParagraphAlignment.BOTH);
                }else {
                	paragraph.setAlignment(ParagraphAlignment.LEFT);
                }
                paragraph.setSpacingBefore(0);
                paragraph.setSpacingAfter(0);

                run = paragraph.createRun();
                run.setFontFamily("Tahoma");
                run.setFontSize(11);
                run.setBold(true);

                String[] parts = lstTexto.get(priColumn).split("!");
                for (int i = 0; i < parts.length; i++) {
                    
                    run.setText(parts[i]);
                    if (detectarEspacio==1 || detectarEspacio==3) {
                    	run.addBreak(); // Opcional si quieres líneas
                    }
                }
                detectarEspacio++;
                priColumn++;
            }
        }
        
        XWPFParagraph divider = document.createParagraph();
        divider.setBorderBottom(Borders.SINGLE); // Línea simple como borde
        
        
        paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.LEFT);
		run = paragraph.createRun();
		run.setText("Presente. -");
		run.setBold(true);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();
		run.setText("Nos complace saludarlo y a la vez comunicarle que habiendo agotado previamente las vías de comunicación alternativas como llamadas y mensajes de texto a los "
				+ "números telefónicos brindados por usted, sin respuesta alguna; cumplimos con informarle que procedemos a resolver el contrato de compra venta de bien inmueble que "
				+ "adquirió en el Proyecto ");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		
		List<Contrato> listaContrato = new ArrayList<>();
		for(Contrato c : lstContratoGenerar) {
			if(listaContrato.isEmpty()) {
					
				listaContrato.add(c);
				run = paragraph.createRun();run.setText(c.getLote().getProject().getName().toUpperCase()+", ");
				run.setFontFamily("Tahoma");
				run.setFontSize(11);
				run.setBold(true);
				
			}else {
				boolean encuentra = false;
				for(Contrato cc :  listaContrato) {
					if(cc.getLote().getProject().getId().equals(c.getLote().getProject().getId())) {
						encuentra = true;
					}
				}
				
				if(!encuentra) {
					listaContrato.add(c);
					run = paragraph.createRun();run.setText(c.getLote().getProject().getName().toUpperCase()+", ");
					run.setFontFamily("Tahoma");
					run.setFontSize(11);
					run.setBold(true);
				}
			}
		}
		
		run = paragraph.createRun();run.setText("inscrita en la partida registral ");run.setFontFamily("Tahoma");run.setFontSize(11);
		
		run = paragraph.createRun();run.setText("02293684 ");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
		
		run = paragraph.createRun();run.setText("del registro de predios de la Zona Registral N° II- sede Chiclayo de nuestra empresa, los cuales se detallaran a continuación:");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
				
		int index = 1;
		for(Contrato contrato : lstContratoGenerar) {
			paragraph = document.createParagraph();
			run = paragraph.createRun();
			
			paragraph = document.createParagraph();
			paragraph.setAlignment(ParagraphAlignment.BOTH);
			paragraph.setIndentationLeft(500);
			run = paragraph.createRun();
			run.setText( index +". ");
			run.setBold(true);
			run = paragraph.createRun();run.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CREDITO:");run.setBold(true);
			run.setUnderline(UnderlinePatterns.SINGLE);
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			
			
			int cuotasPagadas=0;
			int cuotasPendientes=0;
			int cuotasAtrasadas=0;
			BigDecimal montoPagado = BigDecimal.ZERO;
			BigDecimal montoPendiente = BigDecimal.ZERO;
			BigDecimal montoAtrasado = BigDecimal.ZERO;
			int contador = 0;
			
			List<Cuota> lstCuotas = cuotaService.findByContratoAndEstadoOrderById(contrato, true);
			
			for(Cuota cuota : lstCuotas) {
				
				if(cuota.getNroCuota() != 0 && contador != 0) {
					if(cuota.getPagoTotal().equals("S")) {
						if(!cuota.isPrepago()) {
							cuotasPagadas++;
						}
						
						montoPagado = montoPagado.add(cuota.getCuotaTotal());
						
					}else {
						if(!cuota.isPrepago()) {
							cuotasPendientes++;
						}
						
						montoPendiente = montoPendiente.add(cuota.getCuotaTotal());
						if(cuota.getAdelanto().compareTo(BigDecimal.ZERO)>0) {
							montoPendiente= montoPendiente.subtract(cuota.getAdelanto());
							montoPagado = montoPagado.add(cuota.getAdelanto());
						}
						
						if(cuota.getFechaPago().before(new Date())) {
							cuotasAtrasadas++;
							montoAtrasado = montoAtrasado.add(cuota.getCuotaTotal().subtract(cuota.getAdelanto()));
						}
						
					}
						
				}
				
				contador++;
			}
			
			run.addBreak();
			run.addBreak();
			run = paragraph.createRun();run.setText("Suscrito el "+sdfCompleto.format(contrato.getFechaVenta())+", por el lote ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText(contrato.getLote().getNumberLote());run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText(" de la Mz ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText("“"+contrato.getLote().getManzana().getName()+"”");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText(", por el precio de ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText("S/. "+ String.format("%,.2f",contrato.getMontoVenta())+" ("+numeroAletra.Convertir(contrato.getMontoVenta()+"", true, "")+"SOLES), ");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText("establecidos en ("+contrato.getNumeroCuota()+") cuotas según su cronograma de pago; de la cual solo ha cancelado ("+cuotasPagadas+") cuotas más la inicial de S/. "+ String.format("%,.2f",contrato.getMontoInicial())+" ("+numeroAletra.Convertir(contrato.getMontoInicial()+"", true, "")+"SOLES). ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run.addBreak();
			
			paragraph = document.createParagraph();
			paragraph.setAlignment(ParagraphAlignment.BOTH);
			run = paragraph.createRun();run.setText("Asimismo, informarle que hasta la fecha tiene ("+cuotasAtrasadas+") cuotas vencidas y Ud., no ha llegado a cancelar lo acordado en el contrato "
					+ "principal, quedando como deuda la suma de ");
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			
			run = paragraph.createRun();run.setText("S/. "+String.format("%,.2f", montoAtrasado)+" ("+numeroAletra.Convertir(montoAtrasado+"", true, "")+"SOLES). ");
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			run.setBold(true);
			
			run = paragraph.createRun();run.setText("equivalente a "+cuotasAtrasadas+" cuotas atrasadas que incluye intereses por el referido lote y manzana.");
			run.setFontFamily("Tahoma");
			run.setFontSize(11);
			
			
			index++;
		}
		
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Por lo tanto, la referida resolución es consecuencia por el incumplimiento de pago a nuestra empresa y contar con cuotas vencidas hasta la fecha "
				+ "y en concordancia a lo señalado en la cláusula Décimo cuarto del contrato suscrito, cuyo texto citamos a continuación: ");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		run.addBreak();
		
		
		paragraph = document.createParagraph();
		paragraph.setPageBreak(true);
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		run = paragraph.createRun();
		run.setBold(true);
		run = paragraph.createRun();run.setText("DÉCIMO SEXTO: RESOLUCIÓN DE CONTRATO");run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		paragraph = document.createParagraph();
		run = paragraph.createRun();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		
		run = paragraph.createRun();run.setText("“EN CASO DE INCUMPLIMIENTO POR PARTE DE LA PARTE COMPRADORA DE LAS OBLIGACIONES ESTABLECIDAS EN EL PRESENTE "
				+ "CONTRATO DE COMPRAVENTA AL CONTADO DE UN LOTE DE TERRENO, LAS PARTES ACUERDAN QUE EL PRESENTE CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO, "
				+ "CONFORME A LO DISPUESTO EN EL ARTÍCULO 1430° DEL CÓDIGO CIVIL PERUANO, SIN NECESIDAD DE INTERVENCIÓN JUDICIAL Y SIN PERJUICIO DEL DERECHO "
				+ "DE LA PARTE VENDEDORA A RETENER CUALQUIER SUMA PAGADA A CUENTA COMO PENALIDAD POR EL INCUMPLIMIENTO, ASÍ COMO A RECLAMAR INDEMNIZACIÓN POR "
				+ "DAÑOS Y PERJUICIOS."); run.setFontFamily("Tahoma"); run.setFontSize(11);run.setItalic(true); 

		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		run = paragraph.createRun();
		run.setBold(true);
		run = paragraph.createRun();run.setText("•	CAUSALES DE RESOLUCIÓN:");run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		
		paragraph = document.createParagraph();
		run = paragraph.createRun();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		
		run = paragraph.createRun();run.setText("A) SI LA PARTE COMPRADORA NO EFECTÚA EL PAGO TOTAL DEL PRECIO DEL LOTE DE TERRENO EN LA FECHA ACORDADA EN EL PRESENTE CONTRATO."); run.setFontFamily("Tahoma"); run.setFontSize(11);run.setItalic(true); 
		paragraph = document.createParagraph();paragraph.setIndentationLeft(500);
		run = paragraph.createRun();run.setText("(…)"); run.setFontFamily("Tahoma"); run.setFontSize(11);run.setItalic(true); 
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		run = paragraph.createRun();
		run.setBold(true);
		run = paragraph.createRun();run.setText("•	EFECTOS DE LA RESOLUCION:");run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		
		paragraph = document.createParagraph();
		run = paragraph.createRun();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		paragraph.setIndentationLeft(500);
		
		run = paragraph.createRun();run.setText("LA PARTE COMPRADORA DEBERÁ RESTITUIR INMEDIATAMENTE EL LOTE DE TERRENO A LA PARTE VENDEDORA, SIN DERECHO A REEMBOLSO DE "
				+ "LAS CANTIDADES YA PAGADAS, LAS CUALES SERÁN RETENIDAS COMO PENALIDAD POR EL INCUMPLIMIENTO.”. "); run.setFontFamily("Tahoma"); run.setFontSize(11);
		run = paragraph.createRun();run.setText("(El negreado y subrayado es nuestro)."); run.setFontFamily("Tahoma"); run.setFontSize(11);run.setItalic(true); 
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.addBreak();
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Por consiguiente, la empresa ");run.setFontFamily("Tahoma");run.setFontSize(11);
		run = paragraph.createRun();run.setText(navegacionBean.getSucursalLogin().getEmpresa().getNombre().toUpperCase());run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
		
		run = paragraph.createRun();run.setText(", resuelve el contrato y que lo abonado El/Los Comprador(es) por los lotes adquiridos, pasan a consignarse inmediatamente como indemnización a favor de la empresa.");run.setFontFamily("Tahoma");run.setFontSize(11);
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();
		run.setBold(true);
		run = paragraph.createRun();run.setText("Adjunto:");run.setBold(true);
		run.setUnderline(UnderlinePatterns.SINGLE);
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		for(Contrato c : lstContratoGenerar) {
			paragraph = document.createParagraph();
			paragraph.setIndentationLeft(500);
			run = paragraph.createRun();run.setText("-	Estado de cuenta de saldo deudor ");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText("Mz “"+c.getLote().getManzana().getName()+"” ");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);
			run = paragraph.createRun();run.setText("lote");run.setFontFamily("Tahoma");run.setFontSize(11);
			run = paragraph.createRun();run.setText(c.getLote().getNumberLote()+", "+c.getLote().getProject().getName().toUpperCase()+".");run.setFontFamily("Tahoma");run.setFontSize(11);run.setBold(true);


		}
		
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.addBreak();
		
		paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.BOTH);
		run = paragraph.createRun();run.setText("Atentamente;");
		run.setFontFamily("Tahoma");
		run.setFontSize(11);
		
		try {			
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
            File file = new File(filePath);
            FileOutputStream out = new FileOutputStream(file);
            document.write(out);
            out.close();
            fileDes=null;
            fileDes = DefaultStreamedContent.builder()
                    .name(nombreArchivo)
                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
                    .build();
            
		
            
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void setTableWidth(XWPFTable table,String width){  
        CTTbl ttbl = table.getCTTbl();  
        CTTblPr tblPr = ttbl.getTblPr() == null ? ttbl.addNewTblPr() : ttbl.getTblPr();  
        CTTblWidth tblWidth = tblPr.isSetTblW() ? tblPr.getTblW() : tblPr.addNewTblW();  
        CTJc cTJc=tblPr.addNewJc();  
        cTJc.setVal(STJc.Enum.forString("center"));  
        tblWidth.setW(new BigInteger(width));  
        tblWidth.setType(STTblWidth.DXA);  
    } 
	
	public void limpiarListaSeleccionada() {
		lstContratoGenerar = new ArrayList<>();
		addInfoMessage("Se limpió correctamente la lista seleccionada.");
	}
	
	public void seleccionarContrato() {
		if(contratoSelected!= null) {
			if(lstContratoGenerar.isEmpty()) {
				lstContratoGenerar.add(contratoSelected);
				addInfoMessage("Contrato seleccionado correctamente.");
				
			}else {
				for(Contrato c : lstContratoGenerar) {
					if(c.getId() == contratoSelected.getId()) {
						addErrorMessage("Ya seleccionó el contrato.");
						return;
					}
				
				}
				
				lstContratoGenerar.add(contratoSelected);
				addInfoMessage("Contrato seleccionado correctamente.");
			}
		}
	}
	
	public void eliminarContratoSeleccionado(Contrato c) {
		lstContratoGenerar.remove(c);
	}
		
	public void listarContratosPorCliente() {
		if(busquedaPersona != null) {
			iniciarLazy();
		}else {
			lstContratoLazy=null;
		}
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
               
                
                pageContrato = contratoService.findByCliente(tipo.equals("R")? EstadoContrato.ACTIVO.getName() : EstadoContrato.TERMINADO.getName(), navegacionBean.getSucursalLogin(), manzana, numLote, busquedaPersona, pageable);
                
                
                
                setRowCount((int) pageContrato.getTotalElements());
                return datasource = pageContrato.getContent();
            }
		};
	}
	
	public  void estiloCentrarCeldaTabla(XWPFTableCell cell) {  
        CTTc cttc = cell.getCTTc();  
        CTTcPr ctPr = cttc.addNewTcPr();  
        ctPr.addNewVAlign().setVal(STVerticalJc.CENTER);  
        cttc.getPList().get(0).addNewPPr().addNewJc().setVal(STJc.CENTER);  
    } 
	
	public  void mergeCellsHorizontal(XWPFTable table, int row, int fromCell, int toCell) {  
        for (int cellIndex = fromCell; cellIndex <= toCell; cellIndex++) {  
            XWPFTableCell cell = table.getRow(row).getCell(cellIndex);  
            if ( cellIndex == fromCell ) {  
                // The first merged cell is set with RESTART merge value  
                cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);  
            } else {  
                // Cells which join (merge) the first one, are set with CONTINUE  
                cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);  
            }  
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

	public ContratoService getContratoService() {
		return contratoService;
	}
	public void setContratoService(ContratoService contratoService) {
		this.contratoService = contratoService;
	}
	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	public List<Contrato> getLstContratoGenerar() {
		return lstContratoGenerar;
	}
	public void setLstContratoGenerar(List<Contrato> lstContratoGenerar) {
		this.lstContratoGenerar = lstContratoGenerar;
	}

	public List<Person> getLstPerson() {
		return lstPerson;
	}
	public void setLstPerson(List<Person> lstPerson) {
		this.lstPerson = lstPerson;
	}
	public Contrato getContratoSelected() {
		return contratoSelected;
	}
	public void setContratoSelected(Contrato contratoSelected) {
		this.contratoSelected = contratoSelected;
	}
	public Person getBusquedaPersona() {
		return busquedaPersona;
	}
	public void setBusquedaPersona(Person busquedaPersona) {
		this.busquedaPersona = busquedaPersona;
	}
	public NumeroALetra getNumeroAletra() {
		return numeroAletra;
	}
	public void setNumeroAletra(NumeroALetra numeroAletra) {
		this.numeroAletra = numeroAletra;
	}
	public Map<String, Object> getParametros() {
		return parametros;
	}
	public void setParametros(Map<String, Object> parametros) {
		this.parametros = parametros;
	}
	public DataSourceCronogramaPago getDt() {
		return dt;
	}
	public void setDt(DataSourceCronogramaPago dt) {
		this.dt = dt;
	}
	public DataSourceDocumentoVenta getDtd() {
		return dtd;
	}
	public void setDtd(DataSourceDocumentoVenta dtd) {
		this.dtd = dtd;
	}
	public UploadedFile getFile() {
		return file;
	}
	public void setFile(UploadedFile file) {
		this.file = file;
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
	public SimpleDateFormat getSdfFull() {
		return sdfFull;
	}
	public void setSdfFull(SimpleDateFormat sdfFull) {
		this.sdfFull = sdfFull;
	}
	public SimpleDateFormat getSdfQuery() {
		return sdfQuery;
	}
	public void setSdfQuery(SimpleDateFormat sdfQuery) {
		this.sdfQuery = sdfQuery;
	}
	public SimpleDateFormat getSdfCompleto() {
		return sdfCompleto;
	}
	public void setSdfCompleto(SimpleDateFormat sdfCompleto) {
		this.sdfCompleto = sdfCompleto;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public static int getDefaultBufferSize() {
		return DEFAULT_BUFFER_SIZE;
	}
	public PersonService getPersonService() {
		return personService;
	}
	public void setPersonService(PersonService personService) {
		this.personService = personService;
	}
	public LazyDataModel<Contrato> getLstContratoLazy() {
		return lstContratoLazy;
	}
	public void setLstContratoLazy(LazyDataModel<Contrato> lstContratoLazy) {
		this.lstContratoLazy = lstContratoLazy;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public CuotaService getCuotaService() {
		return cuotaService;
	}
	public void setCuotaService(CuotaService cuotaService) {
		this.cuotaService = cuotaService;
	}
	public String getTipo() {
		return tipo;
	}
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
	public String getNombreArchivo2() {
		return nombreArchivo2;
	}
	public void setNombreArchivo2(String nombreArchivo2) {
		this.nombreArchivo2 = nombreArchivo2;
	}
	public String getNombreArchivo3() {
		return nombreArchivo3;
	}
	public void setNombreArchivo3(String nombreArchivo3) {
		this.nombreArchivo3 = nombreArchivo3;
	}
	public SimpleDateFormat getSdfCompleto2() {
		return sdfCompleto2;
	}
	public void setSdfCompleto2(SimpleDateFormat sdfCompleto2) {
		this.sdfCompleto2 = sdfCompleto2;
	}
	public String getTextoCorrelativo() {
		return textoCorrelativo;
	}
	public void setTextoCorrelativo(String textoCorrelativo) {
		this.textoCorrelativo = textoCorrelativo;
	}
	public int getNumeroCorrelativo() {
		return numeroCorrelativo;
	}
	public void setNumeroCorrelativo(int numeroCorrelativo) {
		this.numeroCorrelativo = numeroCorrelativo;
	}
//	public CorrelativoDocumentoService getCorrelativoDocumentoService() {
//		return correlativoDocumentoService;
//	}
//	public void setCorrelativoDocumentoService(CorrelativoDocumentoService correlativoDocumentoService) {
//		this.correlativoDocumentoService = correlativoDocumentoService;
//	}
	public ProyectoPartidaService getProyectoPartidaService() {
		return proyectoPartidaService;
	}
	public void setProyectoPartidaService(ProyectoPartidaService proyectoPartidaService) {
		this.proyectoPartidaService = proyectoPartidaService;
	}
	public EmpresaService getEmpresaService() {
		return empresaService;
	}
	public void setEmpresaService(EmpresaService empresaService) {
		this.empresaService = empresaService;
	}
	public DocumentoGeneradoService getDocumentoGeneradoService() {
		return documentoGeneradoService;
	}
	public void setDocumentoGeneradoService(DocumentoGeneradoService documentoGeneradoService) {
		this.documentoGeneradoService = documentoGeneradoService;
	}
	public DetalleDocumentoGeneradoService getDetalleDocumentoGeneradoService() {
		return detalleDocumentoGeneradoService;
	}
	public void setDetalleDocumentoGeneradoService(DetalleDocumentoGeneradoService detalleDocumentoGeneradoService) {
		this.detalleDocumentoGeneradoService = detalleDocumentoGeneradoService;
	}
	public List<String> getLstEstadoBusqueda() {
		return lstEstadoBusqueda;
	}
	public void setLstEstadoBusqueda(List<String> lstEstadoBusqueda) {
		this.lstEstadoBusqueda = lstEstadoBusqueda;
	}
	public String getTipoFilter() {
		return tipoFilter;
	}
	public void setTipoFilter(String tipoFilter) {
		this.tipoFilter = tipoFilter;
	}
	public String getEstadoResolucion() {
		return estadoResolucion;
	}
	public void setEstadoResolucion(String estadoResolucion) {
		this.estadoResolucion = estadoResolucion;
	}
	public String getEstadoNoAdeudo() {
		return estadoNoAdeudo;
	}
	public void setEstadoNoAdeudo(String estadoNoAdeudo) {
		this.estadoNoAdeudo = estadoNoAdeudo;
	}
	public String getEstadoMinuta() {
		return estadoMinuta;
	}
	public void setEstadoMinuta(String estadoMinuta) {
		this.estadoMinuta = estadoMinuta;
	}
	public LazyDataModel<DocumentoGenerado> getLstDocGeneradoResolucionLazy() {
		return lstDocGeneradoResolucionLazy;
	}
	public void setLstDocGeneradoResolucionLazy(LazyDataModel<DocumentoGenerado> lstDocGeneradoResolucionLazy) {
		this.lstDocGeneradoResolucionLazy = lstDocGeneradoResolucionLazy;
	}
	public LazyDataModel<DocumentoGenerado> getLstDocGeneradoAdeudoLazy() {
		return lstDocGeneradoAdeudoLazy;
	}
	public void setLstDocGeneradoAdeudoLazy(LazyDataModel<DocumentoGenerado> lstDocGeneradoAdeudoLazy) {
		this.lstDocGeneradoAdeudoLazy = lstDocGeneradoAdeudoLazy;
	}
	public LazyDataModel<DocumentoGenerado> getLstDocGeneradoMinutaLazy() {
		return lstDocGeneradoMinutaLazy;
	}
	public void setLstDocGeneradoMinutaLazy(LazyDataModel<DocumentoGenerado> lstDocGeneradoMinutaLazy) {
		this.lstDocGeneradoMinutaLazy = lstDocGeneradoMinutaLazy;
	}
	public DocumentoGenerado getDocumentoGeneradoSelected() {
		return documentoGeneradoSelected;
	}
	public void setDocumentoGeneradoSelected(DocumentoGenerado documentoGeneradoSelected) {
		this.documentoGeneradoSelected = documentoGeneradoSelected;
	}

	public List<DetalleDocumentoGenerado> getLstDetalleDocGenSelected() {
		return lstDetalleDocGenSelected;
	}
	public void setLstDetalleDocGenSelected(List<DetalleDocumentoGenerado> lstDetalleDocGenSelected) {
		this.lstDetalleDocGenSelected = lstDetalleDocGenSelected;
	}
	public String getNombreArchivo() {
		return nombreArchivo;
	}
	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}
	public String getMensajeExisteResolucion() {
		return mensajeExisteResolucion;
	}
	public void setMensajeExisteResolucion(String mensajeExisteResolucion) {
		this.mensajeExisteResolucion = mensajeExisteResolucion;
	}
	
	

}
