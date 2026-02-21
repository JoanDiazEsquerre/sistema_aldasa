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
import org.dom4j.dom.DOMEntityReference;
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

import com.model.aldasa.entity.Cliente;
import com.model.aldasa.entity.CuentaBancaria;
import com.model.aldasa.entity.DetalleDocumentoCompra;
import com.model.aldasa.entity.DetalleMovimientoBancario;
import com.model.aldasa.entity.DocumentoCompra;
import com.model.aldasa.entity.Imagen;
import com.model.aldasa.entity.MovimientoBancario;
import com.model.aldasa.entity.Proveedor;
import com.model.aldasa.entity.TipoDocumento;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.service.CuentaBancariaService;
import com.model.aldasa.service.DetalleDocumentoCompraService;
import com.model.aldasa.service.DetalleMovimientoBancarioService;
import com.model.aldasa.service.DocumentoCompraService;
import com.model.aldasa.service.ProveedorService;
import com.model.aldasa.service.TipoDocumentoService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.NumeroALetra;
import com.model.aldasa.util.TipoProductoType;
import com.model.aldasa.util.UtilXls;

@ManagedBean
@ViewScoped
public class DocumentoCompraBean extends BaseBean {
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	@ManagedProperty(value = "#{documentoCompraService}")
	private DocumentoCompraService documentoCompraService;
	
	@ManagedProperty(value = "#{tipoDocumentoService}")
	private TipoDocumentoService tipoDocumentoService;
	
	@ManagedProperty(value = "#{proveedorService}")
	private ProveedorService proveedorService;
	
	@ManagedProperty(value = "#{detalleDocumentoCompraService}")
	private DetalleDocumentoCompraService detalleDocumentoCompraService;
	
	@ManagedProperty(value = "#{detalleMovimientoBancarioService}")
	private DetalleMovimientoBancarioService detalleMovimientoBancarioService;
	
	@ManagedProperty(value = "#{cuentaBancariaService}")
	private CuentaBancariaService cuentaBancariaService;
	 
	
	
	private LazyDataModel<DocumentoCompra> lstDocumentoCompraLazy;
	private LazyDataModel<DocumentoCompra> lstDocumentoCompraRefLazy;
	private LazyDataModel<DetalleMovimientoBancario> lstDetalleMovimientoBancLazy;
	
	private List<TipoDocumento> lstTipoDocumento = new ArrayList<>();
	private List<Proveedor> lstProveedor;
	private List<DetalleDocumentoCompra> lstDetalleDocumentoCompraNew = new ArrayList<>();
	private List<DetalleDocumentoCompra> lstDetalleDocumentoCompraSelected;
	private List<CuentaBancaria> lstCuentaBancarias;
	
	private DocumentoCompra documentoCompraSelected, documentoCompraRefSelected;
	private DocumentoCompra documentoCompraNew;
	private TipoDocumento tipoDocumentoFilter;
	private Proveedor proveedorMant;
	private DetalleDocumentoCompra detalleDocumentoCompraSelected;
	private CuentaBancaria cuentaBancariaFilter;
	private DetalleMovimientoBancario detalleMovimientoSelected;
	
	private boolean estado;
	private String montoLetra;
	private Date fechaIni, fechaFin, fechaFilterMov;
	
	
	private NumeroALetra numeroALetra = new  NumeroALetra();
	
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
	
	private String nombreArchivo = "Reporte de Compras.xlsx";
	
	private StreamedContent fileDes;
	
	@PostConstruct
	public void init() {
		lstCuentaBancarias = cuentaBancariaService.findByEstadoAndSucursal(true, navegacionBean.getSucursalLogin());
		estado = true;
		
		fechaIni = new Date();
		fechaFin = new Date();

		lstTipoDocumento = tipoDocumentoService.findByEstadoOrderByCodigo(true);
		
		listarProveedor();
		
		iniciarLazy();
		
		inicialDatosDocumentoCompra();
	}
	
	public void verDetallesMovimientoBancario() {
		cuentaBancariaFilter = lstCuentaBancarias.get(0);
		fechaFilterMov = documentoCompraSelected.getFechaEmision();
		iniciarLazyDetalleMovimientoBancario();
	}
	
	public void iniciarLazyDetalleMovimientoBancario() {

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
               
                Page<DetalleMovimientoBancario> pageProfile= detalleMovimientoBancarioService.findByEstadoAndMovimientoBancarioCuentaBancariaAndFechaOperacion(true, cuentaBancariaFilter, fechaFilterMov, pageable);
                
                setRowCount((int) pageProfile.getTotalElements());
                return datasource = pageProfile.getContent();
            }
		};
	}
	
	public void seleccionarDocumentoRef() {
		if(documentoCompraRefSelected != null) {
			DocumentoCompra buscarRef = documentoCompraService.findByEstadoAndTipoDocumentoAndDocumentoCompraRef(true, documentoCompraNew.getTipoDocumento(), documentoCompraRefSelected);
			if(buscarRef!=null) {
				addErrorMessage("El documento seleccionado ya tiene " + documentoCompraNew.getTipoDocumento().getDescripcion());
			}else {
				documentoCompraNew.setDocumentoCompraRef(documentoCompraRefSelected);
			}
		}
		
	}
	
	public void eliminarDocumentoCompraRef() {
		documentoCompraNew.setDocumentoCompraRef(null);
		addErrorMessage("Eliminado correctamente"); 
	}
	
	public void procesarExcelSunat() {
		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Documento Venta");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("F.EMIS.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("F.VENCIM");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("F.IGV RET");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("F.IMP.BIE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("D.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("NUMERO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("R.U.C.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("RAZON SOCIAL");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("Base Imp. 1");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("Base Imp. 2");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("Base Imp. 3");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("No gravado");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("I.S.C.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("IGV 1");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("IGV 2");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("IGV 3");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("Otros T y C");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue("Total");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(18);cellSub1.setCellValue("C.NO DOMI.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(19);cellSub1.setCellValue("D. DETRAC.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(20);cellSub1.setCellValue("F.DETRAC.");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(21);cellSub1.setCellValue("N° NC/ND");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(22);cellSub1.setCellValue("");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(23);cellSub1.setCellValue("GLOSA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(24);cellSub1.setCellValue("T/C");cellSub1.setCellStyle(styleTitulo);
		
		fechaIni.setHours(0);
        fechaIni.setMinutes(0);
        fechaIni.setSeconds(0);
        fechaFin.setHours(23);
        fechaFin.setMinutes(59);
        fechaFin.setSeconds(59);

        List<DocumentoCompra> lstDocCompra = documentoCompraService.findByEstadoAndFechaEmisionBetweenAndSucursalEmpresa(true, fechaIni, fechaFin, navegacionBean.getSucursalLogin().getEmpresa());
        
		int index = 1;

		if (!lstDocCompra.isEmpty()) {
			for (DocumentoCompra d : lstDocCompra) {
				rowSubTitulo = sheet.createRow(index);
				cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(sdf.format(d.getFechaEmision()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(d.getFechaVencimiento() == null ? "": sdf.format(d.getFechaVencimiento()));cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(d.getDocumentoCompraRef()== null? "": sdf.format(d.getDocumentoCompraRef().getFechaEmision()) );cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(d.getTipoDocumento().getCodigo());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(d.getSerie()+"-"+d.getNumero());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(d.getRuc());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(d.getRazonSocial());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(d.getTipoDocumento().getCodigo().equals("07")? "-"+d.getSubTotal(): d.getSubTotal()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("0.00");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("0.00");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(d.getMontoNoGravado()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("0.00");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(d.getTipoDocumento().getCodigo().equals("07")? "-"+d.getIgv(): d.getIgv()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("0.00");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("0.00");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("0.00");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(17);cellSub1.setCellValue(d.getTipoDocumento().getCodigo().equals("07")? "-"+d.getTotal(): d.getTotal()+"");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(18);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(19);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(20);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(21);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(22);cellSub1.setCellValue("");cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(23);cellSub1.setCellValue(d.getGlosa());cellSub1.setCellStyle(styleBorder);
				cellSub1 = rowSubTitulo.createCell(24);cellSub1.setCellValue("1.0000");cellSub1.setCellStyle(styleBorder);
				
				index++;
			}
		}
		
		
		for (int j = 0; j <= 24; j++) {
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
	
	private void anularDocumentoCompra() {
		documentoCompraSelected.setEstado(false);
		
		DocumentoCompra doc = documentoCompraService.save(documentoCompraSelected);
		if(doc!=null) {
			addInfoMessage("Documento de Compra anulado.");	
		}else {
			addErrorMessage("No se pudo anular el documento.");
		}
	}
	
	public void listarDetalleDocumentoCompra() {
		montoLetra = numeroALetra.Convertir(documentoCompraSelected.getTotal()+"", true, "SOLES");
		lstDetalleDocumentoCompraSelected = detalleDocumentoCompraService.findByDocumentoCompraAndEstado(documentoCompraSelected, true);
	}
	
	public void validarFormularioDocumentoCompra() {
		if(documentoCompraNew.getSerie().equals("")) {
			addErrorMessage("Debes ingresar una serie.");
			return;
		}
		
		if(documentoCompraNew.getNumero().equals("")) {
			addErrorMessage("Debes ingresar el número del documento.");
			return;
		}
		
		if(lstDetalleDocumentoCompraNew.isEmpty()) { 
			addErrorMessage("Debes ingresar al menos un detalle.");
			return;
		}
		
		if(documentoCompraNew.getProveedor() == null) {
			addErrorMessage("Debes seleccionar un proveedor");
			return;
		}else {
			if(documentoCompraNew.getRazonSocial().equals("")) {
				addErrorMessage("Ingresar Razon Social para el proveedor");
				return;
			}
			
		}
		
		if(documentoCompraNew.getGlosa().equals("")) {
			addErrorMessage("Ingresar una glosa");
			return;
		}
		
		for(DetalleDocumentoCompra detalle: lstDetalleDocumentoCompraNew) {
			if(detalle.getDescripcion().equals("")) {
				addErrorMessage("Falta ingresar una descripcion en los detalles.");
				return;
			}
		}
		

		PrimeFaces.current().executeScript("PF('saveDocumento').show();");

	}
	
	public void saveDocumentoCompra() {
		DocumentoCompra saveDoc = documentoCompraService.save(documentoCompraNew, lstDetalleDocumentoCompraNew);
		lstDetalleDocumentoCompraNew = new ArrayList<>();
		
		inicialDatosDocumentoCompra();
		
		calcularTotales();
		
		
		addInfoMessage("Se guardó correctamente el documento de Compra"); 
	}
	
	public void saveProveedor() {
		if(proveedorMant.getRazonSocial().equals("")) {
			addErrorMessage("Ingresar la Razón Social");
			return;
		}
		
		if(proveedorMant.getRuc().equals("")) {
			addErrorMessage("Ingresar RUC");
			return;
		}else {
			if(proveedorMant.getRuc().length()!=11) {
				addErrorMessage("El RUC debe tener 11 dígitos.");
				return;
			}
			
			
			
			String primerosNumeros =proveedorMant.getRuc().substring(0,2);
			
			if(!primerosNumeros.equals("10") && !primerosNumeros.equals("15") && !primerosNumeros.equals("17") && !primerosNumeros.equals("20")) {
				addErrorMessage("Ruc incorrecto, debe iniciar con 10, 15, 17 o 20");
				return;
			}
		}
		
		proveedorMant.setRazonSocial(proveedorMant.getRazonSocial().trim());
		proveedorMant.setRuc(proveedorMant.getRuc().trim());
		
		Proveedor busquedaProveedor = proveedorService.findByEstadoAndRuc(true,proveedorMant.getRuc());
		if(busquedaProveedor!=null) {
			addErrorMessage("Ya existe un proveedor con el mismo RUC.");
			return;
		}
		
		proveedorService.save(proveedorMant);
		listarProveedor();
		iniciarDatosProveedor();
		
		PrimeFaces.current().executeScript("PF('proveedorDialog').hide();");
		addInfoMessage("Se guardo correctamente el proveedor");
	}
	
	public void calcularTotales() {
		documentoCompraNew.setSubTotal(BigDecimal.ZERO);
		documentoCompraNew.setIgv(BigDecimal.ZERO);
		documentoCompraNew.setTotal(BigDecimal.ZERO);
		
		if(!lstDetalleDocumentoCompraNew.isEmpty()) {
			for(DetalleDocumentoCompra d:lstDetalleDocumentoCompraNew) {
				if(d.getPrecioUnitario().compareTo(BigDecimal.ZERO) > 0) {
					if(d.getTipoOperacion().equals("GRAVADA")) {
						d.setValorUnitario(d.getPrecioUnitario().divide(new BigDecimal(1.18), 2, RoundingMode.HALF_UP));
						d.setTotal(d.getCantidad().multiply(d.getPrecioUnitario()));  
						
						BigDecimal subTotal = d.getTotal().divide(new BigDecimal(1.18), 2, RoundingMode.HALF_UP);
						d.setImporteVentaSinIgv(subTotal);
						
						
						documentoCompraNew.setIgv(documentoCompraNew.getIgv().add(d.getTotal().subtract(subTotal)));
						documentoCompraNew.setSubTotal(documentoCompraNew.getSubTotal().add(subTotal));
					}else {
						d.setValorUnitario(d.getPrecioUnitario());
						d.setTotal(d.getCantidad().multiply(d.getPrecioUnitario()));
						
						documentoCompraNew.setMontoNoGravado(documentoCompraNew.getMontoNoGravado().add(d.getTotal()));
					}
					
					documentoCompraNew.setTotal(d.getTotal()); 
					
				}
			}
			
			documentoCompraNew.setIgv(documentoCompraNew.getIgv().setScale(2, RoundingMode.HALF_UP));
			documentoCompraNew.setTotal(documentoCompraNew.getTotal().setScale(2, RoundingMode.HALF_UP));
		}
	} 
	
	public void agregarDetalle() {
		DetalleDocumentoCompra det = new DetalleDocumentoCompra();
		det.setDescripcion("");
		det.setCantidad(BigDecimal.ONE);
		det.setValorUnitario(BigDecimal.ZERO);
		det.setPrecioUnitario(BigDecimal.ZERO);
		det.setTotal(BigDecimal.ZERO);
		det.setEstado(true); 
		det.setImporteVentaSinIgv(BigDecimal.ZERO);
		det.setTipoOperacion("GRAVADA");
		lstDetalleDocumentoCompraNew.add(det);
	}
	
	public void eliminarDetalleVenta(int index) {
		lstDetalleDocumentoCompraNew.remove(index);
		calcularTotales();

		addInfoMessage("Detalle eliminado");
		
	}
	
	public void abrirPopupDocumentoRef() {
		if(documentoCompraNew.getTipoDocumento().getCodigo().equals("01") || documentoCompraNew.getTipoDocumento().getCodigo().equals("03")) {
			addErrorMessage("El tipo de documento debe ser nota de Crédito o Débito.");
			return;
		}
		
		if(documentoCompraNew.getProveedor() == null) {
			addErrorMessage("Debes seleccionar un Proveedor.");
			return;
		}
		PrimeFaces.current().executeScript("PF('moviePickerPrepago').show()"); 

		iniciarDocumentosRefLazy();
	}
	
	public void listarProveedor() {
		lstProveedor = proveedorService.findByEstado(true);
	}
	
	public void iniciarDatosProveedor() {
		proveedorMant = new Proveedor();
		proveedorMant.setRazonSocial("");
		proveedorMant.setRuc("");
		proveedorMant.setEstado(true);
	}
	
	public void inicialDatosDocumentoCompra() {
		documentoCompraNew = new DocumentoCompra();
		documentoCompraNew.setTipoDocumento(lstTipoDocumento.get(0));
		documentoCompraNew.setFechaEmision(new Date()); 
		documentoCompraNew.setSerie("");
		documentoCompraNew.setNumero(""); 
		documentoCompraNew.setEstado(true);
		documentoCompraNew.setSucursal(navegacionBean.getSucursalLogin());
		documentoCompraNew.setSubTotal(BigDecimal.ZERO);
		documentoCompraNew.setIgv(BigDecimal.ZERO);
		documentoCompraNew.setMontoNoGravado(BigDecimal.ZERO);
		documentoCompraNew.setTotal(BigDecimal.ZERO);
		documentoCompraNew.setUsuarioRegistro(navegacionBean.getUsuarioLogin()); 
	}
	
	public void onChangeProveedor() {
		if(documentoCompraNew.getProveedor() !=null) {
			documentoCompraNew.setRuc(documentoCompraNew.getProveedor().getRuc());
			documentoCompraNew.setRazonSocial(documentoCompraNew.getProveedor().getRazonSocial()); 
		}else {
			documentoCompraNew.setRuc("");
			documentoCompraNew.setRazonSocial(""); 
		}
	}

	public void iniciarLazy() {

		lstDocumentoCompraLazy = new LazyDataModel<DocumentoCompra>() {
			private List<DocumentoCompra> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public DocumentoCompra getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (DocumentoCompra contrato : datasource) {
                    if (contrato.getId() == intRowKey) {
                        return contrato;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(DocumentoCompra contrato) {
                return String.valueOf(contrato.getId());
            }

			@Override
			public List<DocumentoCompra> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
				String razonSocial = "%" + (filterBy.get("razonSocial") != null ? filterBy.get("razonSocial").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String ruc = "%" + (filterBy.get("ruc") != null ? filterBy.get("ruc").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String serie = "%" + (filterBy.get("serie") != null ? filterBy.get("serie").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
				
				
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
                
                Page<DocumentoCompra> pageDocs = null;
                
                
                if(tipoDocumentoFilter != null) {
                	pageDocs =documentoCompraService.findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndTipoDocumento(estado, navegacionBean.getSucursalLogin().getEmpresa(),razonSocial,ruc,serie,numero, tipoDocumentoFilter,pageable);

                }else {
                	pageDocs =documentoCompraService.findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLike(estado, navegacionBean.getSucursalLogin().getEmpresa(),razonSocial,ruc,serie,numero,pageable);

                }
                
                setRowCount((int) pageDocs.getTotalElements());
                return datasource = pageDocs.getContent();
            }
		};
	}
	
	public void iniciarDocumentosRefLazy() {

		lstDocumentoCompraRefLazy = new LazyDataModel<DocumentoCompra>() {
			private List<DocumentoCompra> datasource;

            @Override
            public void setRowIndex(int rowIndex) {
                if (rowIndex == -1 || getPageSize() == 0) {
                    super.setRowIndex(-1);
                } else {
                    super.setRowIndex(rowIndex % getPageSize());
                }
            }

            @Override
            public DocumentoCompra getRowData(String rowKey) {     
                int intRowKey = Integer.parseInt(rowKey);
                for (DocumentoCompra contrato : datasource) {
                    if (contrato.getId() == intRowKey) {
                        return contrato;
                    }
                }
                return null;
            }

            @Override
            public String getRowKey(DocumentoCompra contrato) {
                return String.valueOf(contrato.getId());
            }

			@Override
			public List<DocumentoCompra> load(int first, int pageSize, Map<String, SortMeta> sortBy, Map<String, FilterMeta> filterBy) {
               
				String razonSocial = "%" + (filterBy.get("razonSocial") != null ? filterBy.get("razonSocial").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String ruc = "%" + (filterBy.get("ruc") != null ? filterBy.get("ruc").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String serie = "%" + (filterBy.get("serie") != null ? filterBy.get("serie").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String numero = "%" + (filterBy.get("numero") != null ? filterBy.get("numero").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				
				
				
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
                
                Page<DocumentoCompra> pageDocs = documentoCompraService.findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndProveedor(estado, navegacionBean.getSucursalLogin().getEmpresa(),razonSocial,ruc, serie, numero,documentoCompraNew.getProveedor(),pageable);
                
                setRowCount((int) pageDocs.getTotalElements());
                return datasource = pageDocs.getContent();
            }
		};
	}
	
	public List<Proveedor> completeProveedor(String query) {
        List<Proveedor> lista = new ArrayList<>();
        for (Proveedor c : lstProveedor) {
    		if (c.getRuc().toUpperCase().contains(query.toUpperCase()) || c.getRazonSocial().toUpperCase().contains(query.toUpperCase()) ){
                lista.add(c);
    		}
        }
        return lista;
    
	}
	
	
	public Converter getConversorTipoDocumento() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	TipoDocumento c = null;
                    for (TipoDocumento si : lstTipoDocumento) {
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
                    return ((TipoDocumento) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorProveedor() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Proveedor c = null;
                    for (Proveedor si : lstProveedor) {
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
                    return ((Proveedor) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorCuentaBancaria() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	CuentaBancaria c = null;
                    for (CuentaBancaria si : lstCuentaBancarias) {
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
	
	
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	public DocumentoCompraService getDocumentoCompraService() {
		return documentoCompraService;
	}
	public void setDocumentoCompraService(DocumentoCompraService documentoCompraService) {
		this.documentoCompraService = documentoCompraService;
	}
	public LazyDataModel<DocumentoCompra> getLstDocumentoCompraLazy() {
		return lstDocumentoCompraLazy;
	}
	public void setLstDocumentoCompraLazy(LazyDataModel<DocumentoCompra> lstDocumentoCompraLazy) {
		this.lstDocumentoCompraLazy = lstDocumentoCompraLazy;
	}
	public DocumentoCompra getDocumentoCompraSelected() {
		return documentoCompraSelected;
	}
	public void setDocumentoCompraSelected(DocumentoCompra documentoCompraSelected) {
		this.documentoCompraSelected = documentoCompraSelected;
	}
	public TipoDocumento getTipoDocumentoFilter() {
		return tipoDocumentoFilter;
	}
	public void setTipoDocumentoFilter(TipoDocumento tipoDocumentoFilter) {
		this.tipoDocumentoFilter = tipoDocumentoFilter;
	}
	public TipoDocumentoService getTipoDocumentoService() {
		return tipoDocumentoService;
	}
	public void setTipoDocumentoService(TipoDocumentoService tipoDocumentoService) {
		this.tipoDocumentoService = tipoDocumentoService;
	}
	public List<TipoDocumento> getLstTipoDocumento() {
		return lstTipoDocumento;
	}
	public void setLstTipoDocumento(List<TipoDocumento> lstTipoDocumento) {
		this.lstTipoDocumento = lstTipoDocumento;
	}
	public DocumentoCompra getDocumentoCompraNew() {
		return documentoCompraNew;
	}
	public void setDocumentoCompraNew(DocumentoCompra documentoCompraNew) {
		this.documentoCompraNew = documentoCompraNew;
	}
	public Proveedor getProveedorMant() {
		return proveedorMant;
	}
	public void setProveedorMant(Proveedor proveedorMant) {
		this.proveedorMant = proveedorMant;
	}
	public ProveedorService getProveedorService() {
		return proveedorService;
	}
	public void setProveedorService(ProveedorService proveedorService) {
		this.proveedorService = proveedorService;
	}
	public List<Proveedor> getLstProveedor() {
		return lstProveedor;
	}
	public void setLstProveedor(List<Proveedor> lstProveedor) {
		this.lstProveedor = lstProveedor;
	}
	public LazyDataModel<DocumentoCompra> getLstDocumentoCompraRefLazy() {
		return lstDocumentoCompraRefLazy;
	}
	public void setLstDocumentoCompraRefLazy(LazyDataModel<DocumentoCompra> lstDocumentoCompraRefLazy) {
		this.lstDocumentoCompraRefLazy = lstDocumentoCompraRefLazy;
	}
	public DocumentoCompra getDocumentoCompraRefSelected() {
		return documentoCompraRefSelected;
	}
	public void setDocumentoCompraRefSelected(DocumentoCompra documentoCompraRefSelected) {
		this.documentoCompraRefSelected = documentoCompraRefSelected;
	}
	public List<DetalleDocumentoCompra> getLstDetalleDocumentoCompraNew() {
		return lstDetalleDocumentoCompraNew;
	}
	public void setLstDetalleDocumentoCompraNew(List<DetalleDocumentoCompra> lstDetalleDocumentoCompraNew) {
		this.lstDetalleDocumentoCompraNew = lstDetalleDocumentoCompraNew;
	}
	public DetalleDocumentoCompra getDetalleDocumentoCompraSelected() {
		return detalleDocumentoCompraSelected;
	}
	public void setDetalleDocumentoCompraSelected(DetalleDocumentoCompra detalleDocumentoCompraSelected) {
		this.detalleDocumentoCompraSelected = detalleDocumentoCompraSelected;
	}
	public DetalleDocumentoCompraService getDetalleDocumentoCompraService() {
		return detalleDocumentoCompraService;
	}
	public void setDetalleDocumentoCompraService(DetalleDocumentoCompraService detalleDocumentoCompraService) {
		this.detalleDocumentoCompraService = detalleDocumentoCompraService;
	}
	public List<DetalleDocumentoCompra> getLstDetalleDocumentoCompraSelected() {
		return lstDetalleDocumentoCompraSelected;
	}
	public void setLstDetalleDocumentoCompraSelected(List<DetalleDocumentoCompra> lstDetalleDocumentoCompraSelected) {
		this.lstDetalleDocumentoCompraSelected = lstDetalleDocumentoCompraSelected;
	}
	public String getMontoLetra() {
		return montoLetra;
	}
	public void setMontoLetra(String montoLetra) {
		this.montoLetra = montoLetra;
	}
	public NumeroALetra getNumeroALetra() {
		return numeroALetra;
	}
	public void setNumeroALetra(NumeroALetra numeroALetra) {
		this.numeroALetra = numeroALetra;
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
	public SimpleDateFormat getSdf() {
		return sdf;
	}
	public void setSdf(SimpleDateFormat sdf) {
		this.sdf = sdf;
	}
	public String getNombreArchivo() {
		return nombreArchivo;
	}
	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public DetalleMovimientoBancarioService getDetalleMovimientoBancarioService() {
		return detalleMovimientoBancarioService;
	}
	public void setDetalleMovimientoBancarioService(DetalleMovimientoBancarioService detalleMovimientoBancarioService) {
		this.detalleMovimientoBancarioService = detalleMovimientoBancarioService;
	}
	public LazyDataModel<DetalleMovimientoBancario> getLstDetalleMovimientoBancLazy() {
		return lstDetalleMovimientoBancLazy;
	}
	public void setLstDetalleMovimientoBancLazy(LazyDataModel<DetalleMovimientoBancario> lstDetalleMovimientoBancLazy) {
		this.lstDetalleMovimientoBancLazy = lstDetalleMovimientoBancLazy;
	}
	public CuentaBancaria getCuentaBancariaFilter() {
		return cuentaBancariaFilter;
	}
	public void setCuentaBancariaFilter(CuentaBancaria cuentaBancariaFilter) {
		this.cuentaBancariaFilter = cuentaBancariaFilter;
	}
	public CuentaBancariaService getCuentaBancariaService() {
		return cuentaBancariaService;
	}
	public void setCuentaBancariaService(CuentaBancariaService cuentaBancariaService) {
		this.cuentaBancariaService = cuentaBancariaService;
	}
	public Date getFechaFilterMov() {
		return fechaFilterMov;
	}
	public void setFechaFilterMov(Date fechaFilterMov) {
		this.fechaFilterMov = fechaFilterMov;
	}
	public List<CuentaBancaria> getLstCuentaBancarias() {
		return lstCuentaBancarias;
	}
	public void setLstCuentaBancarias(List<CuentaBancaria> lstCuentaBancarias) {
		this.lstCuentaBancarias = lstCuentaBancarias;
	}
	public DetalleMovimientoBancario getDetalleMovimientoSelected() {
		return detalleMovimientoSelected;
	}
	public void setDetalleMovimientoSelected(DetalleMovimientoBancario detalleMovimientoSelected) {
		this.detalleMovimientoSelected = detalleMovimientoSelected;
	}
		
	
}
