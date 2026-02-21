package com.model.aldasa.almacen.bean;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import org.primefaces.event.RowEditEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.StreamedContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.entity.Area;
import com.model.aldasa.entity.CategoriaInventario;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.DetalleRequerimientoCompra;
import com.model.aldasa.entity.Distribucion;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.Inventario;
import com.model.aldasa.entity.InventarioBienes;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.RequerimientoCompra;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.service.AreaService;
import com.model.aldasa.service.CategoriaInventarioService;
import com.model.aldasa.service.DistribucionService;
import com.model.aldasa.service.EmpleadoService;
import com.model.aldasa.service.InventarioBienesService;
import com.model.aldasa.service.InventarioService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.UtilXls;

@ManagedBean
@ViewScoped
public class InventarioBean extends BaseBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{inventarioService}")
	private InventarioService inventarioService;
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	@ManagedProperty(value = "#{areaService}")
	private AreaService areaService; 
	
	@ManagedProperty(value = "#{inventarioBienesService}")
	private InventarioBienesService inventarioBienesService;
	
	@ManagedProperty(value = "#{empleadoService}")
	private EmpleadoService empleadoService;
	
	@ManagedProperty(value = "#{categoriaInventarioService}")
	private CategoriaInventarioService categoriaInventarioService;
	
	private LazyDataModel<InventarioBienes> lstInventarioBienesLazy;

	private List<Distribucion> lstDistribucion = new ArrayList<>();
	private List<Area> lstArea;
	private List<Empleado> lstEmpleados;
	private List<CategoriaInventario> lstCategorias;

	
	private Boolean estado = true;
	private String estadoProducto = "";
	private Boolean identificadoFilter;
	
	private StreamedContent fileDes;
	
	private InventarioBienes inventarioBienesNew, inventarioBienesSelected;

	SimpleDateFormat sdf = new SimpleDateFormat("dd 'de'  MMMMM 'del' yyyy");
	SimpleDateFormat sdf2 = new SimpleDateFormat("dd/MM/yyyy");
	SimpleDateFormat sdfYear = new SimpleDateFormat("yyyy");
	SimpleDateFormat sdfFull = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	SimpleDateFormat sdfFullQuery = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
	
	@PostConstruct
	public void init() {
		lstArea=areaService.findByEstadoOrderByNombreAsc(true);
		lstEmpleados = empleadoService.findByEstado(true);
		lstCategorias = categoriaInventarioService.findByEstado(true);
		
		iniciarLazyInventarioBienes();
		iniciarDatosInventario();
	}
	
	public void anularProducto() {
		inventarioBienesSelected.setEstado(false);
		inventarioBienesService.save(inventarioBienesSelected);
		addInfoMessage("Se eliminó correctamente.");
	}
	
	public void iniciarInventario() {
		inventarioBienesService.iniciarInventarioUpdate();
	}
	
	public void procesarExcel() {		
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet sheet = workbook.createSheet("Reporte");

		CellStyle styleBorder = UtilXls.styleCell(workbook, 'B',-1,-1,-1);
		CellStyle styleTitulo = UtilXls.styleCell(workbook, 'A',-1,-1,-1);
		
		Row rowSubTitulo = sheet.createRow(0);
		Cell cellSub1 = null;
		cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue("CODIGO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue("CATEGORIA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue("EMPLEADO RESPONSABLE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue("AREA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue("MARCA");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue("MODELO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue("SERIE");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue("COLOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue("ESTADO PRODUCTO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue("OBSERVACION");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue("UBICACION");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue("USUARIO REGISTRO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue("FECHA REGISTRO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue("USUARIO INVENTARIO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue("FECHA INVENTARIO");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue("USUARIO INVENTARIO ANTERIOR");cellSub1.setCellStyle(styleTitulo);
		cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue("FECHA INVENTARIO ANTERIOR");cellSub1.setCellStyle(styleTitulo);
		
		List<InventarioBienes> lstInventarioBienes = inventarioBienesService.findByEstado(estado); 
		int index = 1;
		
		for (InventarioBienes i : lstInventarioBienes) {
			
			rowSubTitulo = sheet.createRow(index);
			cellSub1 = rowSubTitulo.createCell(0);cellSub1.setCellValue(i.getCodigo());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(1);cellSub1.setCellValue(i.getCategoriaInventario().getNombre());cellSub1.setCellStyle(styleBorder); 
			cellSub1 = rowSubTitulo.createCell(2);cellSub1.setCellValue(i.getEmpleadoResponsable().getPerson().getSurnames()+" "+i.getEmpleadoResponsable().getPerson().getNames());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(3);cellSub1.setCellValue(i.getArea().getNombre());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(4);cellSub1.setCellValue(i.getMarca());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(5);cellSub1.setCellValue(i.getModelo());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(6);cellSub1.setCellValue(i.getSerie());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(7);cellSub1.setCellValue(i.getColor());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(8);cellSub1.setCellValue(i.getEstadoProducto());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(9);cellSub1.setCellValue(i.getObservacion() == null ? "" : i.getObservacion());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(10);cellSub1.setCellValue(i.getUbicacion());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(11);cellSub1.setCellValue(i.getUsuarioRegistro().getPerson().getSurnames() + " "+ i.getUsuarioRegistro().getPerson().getNames());cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(12);cellSub1.setCellValue(i.getFechaRegistro() == null ? "" : sdfFull.format(i.getFechaRegistro()));cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(13);cellSub1.setCellValue(i.getUsuarioInventario() != null ? i.getUsuarioInventario().getPerson().getSurnames() + " " + i.getUsuarioInventario().getPerson().getNames() : "");cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(14);cellSub1.setCellValue(i.getFechaInventario() == null ? "" : sdfFull.format(i.getFechaInventario()));cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(15);cellSub1.setCellValue(i.getUsuarioInventarioAnterior() != null ? i.getUsuarioInventarioAnterior().getPerson().getSurnames() + " " + i.getUsuarioInventarioAnterior().getPerson().getNames() : "");cellSub1.setCellStyle(styleBorder);
			cellSub1 = rowSubTitulo.createCell(16);cellSub1.setCellValue(i.getFechaInventarioAnterior() == null ? "" : sdfFull.format(i.getFechaInventarioAnterior()));cellSub1.setCellStyle(styleBorder);
			
			index++;
			
		}

		for (int j = 0; j <= 16; j++) {
			sheet.autoSizeColumn(j);
			
		}
		try {
			ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext()
					.getContext();
			String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/" + "Reporte Inventario.xlsx");
			File file = new File(filePath);
			FileOutputStream out = new FileOutputStream(file);
			workbook.write(out);
			out.close();
			fileDes = DefaultStreamedContent.builder().name("Reporte Inventario.xlsx").contentType("aplication/xls")
					.stream(() -> FacesContext.getCurrentInstance().getExternalContext()
							.getResourceAsStream("/WEB-INF/fileAttachments/" + "Reporte Inventario.xlsx"))
					.build();
			
			// Eliminar el archivo PDF después de la descarga
//            File pdfFile = new File("/opt/tomcat9/webapps/aldasa/DOCUMENTO_" + documentoVentaSelected.getSerie() + "-" + documentoVentaSelected.getNumero() + ".pdf");
//            File pdfFile = new File("D:\\PROYECTOS\\PROYECTO ALDASA\\sistema_aldasa\\src\\main\\webapp\\WEB-INF\\fileAttachments\\Reporte Inventario.xlsx");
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
	
	public void saveInventarioUpdate() {
		if(inventarioBienesSelected.getEmpleadoResponsable() == null) {
			addErrorMessage("Seleccionar un empleado responsable."); 
			return;
		}
		
		if(inventarioBienesSelected.getArea() == null) {
			addErrorMessage("Seleccionar un área."); 
			return;
		}
		
		if(inventarioBienesSelected.getCategoriaInventario() == null) {
			addErrorMessage("Seleccionar una categoria."); 
			return;
		}
		
		if(inventarioBienesSelected.getEstadoProducto() == null || inventarioBienesSelected.getEstadoProducto().equals("")) {
			addErrorMessage("Seleccionar un estado del producto."); 
			return;
		}
		
		if(inventarioBienesSelected.getUbicacion() == null || inventarioBienesSelected.getUbicacion().equals("")) {
			addErrorMessage("Seleccionar una ubicación."); 
			return;
		}
		
		InventarioBienes save = inventarioBienesService.save(inventarioBienesSelected);
		if(save!= null) {
			PrimeFaces.current().executeScript("PF('inventarioBienesUpdateDialog').hide();"); 
			
			addInfoMessage("Se guardó correctamente");
		}else {
			addErrorMessage("No se pudo guardar el registro.");
		}
	}
	
	public void saveInventarioNew() {
		if(inventarioBienesNew.getEmpleadoResponsable() == null) {
			addErrorMessage("Seleccionar un empleado responsable."); 
			return;
		}
		
		if(inventarioBienesNew.getArea() == null) {
			addErrorMessage("Seleccionar un área."); 
			return;
		}
		
		if(inventarioBienesNew.getCategoriaInventario() == null) {
			addErrorMessage("Seleccionar una categoria."); 
			return;
		}
		
		if(inventarioBienesNew.getEstadoProducto() == null || inventarioBienesNew.getEstadoProducto().equals("")) {
			addErrorMessage("Seleccionar un estado del producto."); 
			return;
		}
		
		if(inventarioBienesNew.getUbicacion() == null || inventarioBienesNew.getUbicacion().equals("")) {
			addErrorMessage("Seleccionar una ubicación."); 
			return;
		}
		
		inventarioBienesNew.setUsuarioRegistro(navegacionBean.getUsuarioLogin());
		inventarioBienesNew.setFechaRegistro(new Date());
		inventarioBienesNew.setConfirmacion(true);
		inventarioBienesNew.setUsuarioInventario(navegacionBean.getUsuarioLogin());
		inventarioBienesNew.setFechaInventario(new Date());
		inventarioBienesNew.setCodigo("");
		
		InventarioBienes save = inventarioBienesService.save2(inventarioBienesNew);
		if(save!= null) {
			iniciarDatosInventario();
			
			addInfoMessage("Se guardó correctamente con el codigo: "+save.getCodigo());
		}else {
			addErrorMessage("No se pudo guardar el registro.");
		}
	}
	
	public void iniciarLazyInventarioBienes() {
		lstInventarioBienesLazy = new LazyDataModel<InventarioBienes>() {
			private List<InventarioBienes> datasource;

			@Override
			public void setRowIndex(int rowIndex) {
				if (rowIndex == -1 || getPageSize() == 0) {
					super.setRowIndex(-1);
				} else {
					super.setRowIndex(rowIndex % getPageSize());
				}
			}

			@Override
			public InventarioBienes getRowData(String rowKey) {
				int intRowKey = Integer.parseInt(rowKey);
				for (InventarioBienes inventarioBienes : datasource) {
					if (inventarioBienes.getId() == intRowKey) {
						return inventarioBienes;
					}
				}
				return null;
			}

			@Override
			public String getRowKey(InventarioBienes inventarioBienes) {
				return String.valueOf(inventarioBienes.getId());
			}

			@Override
			public List<InventarioBienes> load(int first, int pageSize, Map<String, SortMeta> sortBy,
					Map<String, FilterMeta> filterBy) {
				
				String codigo = "%" + (filterBy.get("codigo") != null ? filterBy.get("codigo").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String categoria = "%" + (filterBy.get("categoriaInventario.nombre") != null ? filterBy.get("categoriaInventario.nombre").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String empleado = "%" + (filterBy.get("empleadoResponsable.person.surnames") != null ? filterBy.get("empleadoResponsable.person.surnames").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String area = "%" + (filterBy.get("area.nombre") != null ? filterBy.get("area.nombre").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String marca = "%" + (filterBy.get("marca") != null ? filterBy.get("marca").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String modelo = "%" + (filterBy.get("modelo") != null ? filterBy.get("modelo").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String serie = "%" + (filterBy.get("serie") != null ? filterBy.get("serie").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String estadoProducto = "%" + (filterBy.get("estadoProducto") != null ? filterBy.get("estadoProducto").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";
				String ubicacion = "%" + (filterBy.get("ubicacion") != null ? filterBy.get("ubicacion").getFilterValue().toString().trim().replaceAll(" ", "%") : "") + "%";

				Sort sort = Sort.by("id").descending();
				if (sortBy != null) {
					for (Map.Entry<String, SortMeta> entry : sortBy.entrySet()) {
						System.out.println(entry.getKey() + "/" + entry.getValue());
						if (entry.getValue().getOrder().isAscending()) {
							sort = Sort.by(entry.getKey()).descending();
						} else {
							sort = Sort.by(entry.getKey()).ascending();

						}

					}
				}

				Pageable pageable = PageRequest.of(first / pageSize, pageSize, sort);
				Page<InventarioBienes> pageInventarioBienes = null;
				
				pageInventarioBienes = inventarioBienesService.findByEstadoAndCodigoLikeAndCategoriaInventarioNombreLikeAndEmpleadoResponsablePersonSurnamesLikeAndAreaNombreLikeAndMarcaLikeAndModeloLikeAndSerieLikeAndEstadoProductoLikeAndUbicacionLike(estado, codigo, categoria, empleado, area, marca, modelo, serie, estadoProducto, ubicacion, pageable);

				
						
				setRowCount((int) pageInventarioBienes.getTotalElements());
				return datasource = pageInventarioBienes.getContent();
			}
		};
	}
	
	public void iniciarDatosInventario() {
		inventarioBienesNew = new InventarioBienes();
		inventarioBienesNew.setEstado(true);
	}
	
	public String convertirHora(Date hora) {
		String a = "";
		if(hora != null) {
			a = sdf2.format(hora);
		}
		
		return a;
	}
    
    public String convertirHoraFull(Date hora) {
		String a = "";
		if(hora != null) {
			a = sdfFull.format(hora);
		}
		
		return a;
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
	
	public Converter getConversorEmpleado() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	Empleado c = null;
                    for (Empleado si : lstEmpleados) {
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
                    return ((Empleado) value).getId() + "";
                }
            }
        };
    }
	
	public Converter getConversorCategoria() {
        return new Converter() {
            @Override
            public Object getAsObject(FacesContext context, UIComponent component, String value) {
                if (value.trim().equals("") || value == null || value.trim().equals("null")) {
                    return null;
                } else {
                	CategoriaInventario c = null;
                    for (CategoriaInventario si : lstCategorias) {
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
                    return ((CategoriaInventario) value).getId() + "";
                }
            }
        };
    }

	
	
	
	
	public InventarioService getInventarioService() {
		return inventarioService;
	}
	public void setInventarioService(InventarioService inventarioService) {
		this.inventarioService = inventarioService;
	}
	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	public AreaService getAreaService() {
		return areaService;
	}
	public void setAreaService(AreaService areaService) {
		this.areaService = areaService;
	}
	public EmpleadoService getEmpleadoService() {
		return empleadoService;
	}
	public void setEmpleadoService(EmpleadoService empleadoService) {
		this.empleadoService = empleadoService;
	}
	public List<Empleado> getLstEmpleados() {
		return lstEmpleados;
	}
	public void setLstEmpleados(List<Empleado> lstEmpleados) {
		this.lstEmpleados = lstEmpleados;
	}
	public InventarioBienesService getInventarioBienesService() {
		return inventarioBienesService;
	}
	public void setInventarioBienesService(InventarioBienesService inventarioBienesService) {
		this.inventarioBienesService = inventarioBienesService;
	}
	public LazyDataModel<InventarioBienes> getLstInventarioBienesLazy() {
		return lstInventarioBienesLazy;
	}
	public void setLstInventarioBienesLazy(LazyDataModel<InventarioBienes> lstInventarioBienesLazy) {
		this.lstInventarioBienesLazy = lstInventarioBienesLazy;
	}
	public List<Distribucion> getLstDistribucion() {
		return lstDistribucion;
	}
	public void setLstDistribucion(List<Distribucion> lstDistribucion) {
		this.lstDistribucion = lstDistribucion;
	}
	public List<Area> getLstArea() {
		return lstArea;
	}
	public void setLstArea(List<Area> lstArea) {
		this.lstArea = lstArea;
	}
	public Boolean getEstado() {
		return estado;
	}
	public void setEstado(Boolean estado) {
		this.estado = estado;
	}
	public String getEstadoProducto() {
		return estadoProducto;
	}
	public void setEstadoProducto(String estadoProducto) {
		this.estadoProducto = estadoProducto;
	}
	public InventarioBienes getInventarioBienesNew() {
		return inventarioBienesNew;
	}
	public void setInventarioBienesNew(InventarioBienes inventarioBienesNew) {
		this.inventarioBienesNew = inventarioBienesNew;
	}
	public InventarioBienes getInventarioBienesSelected() {
		return inventarioBienesSelected;
	}
	public void setInventarioBienesSelected(InventarioBienes inventarioBienesSelected) {
		this.inventarioBienesSelected = inventarioBienesSelected;
	}
	public CategoriaInventarioService getCategoriaInventarioService() {
		return categoriaInventarioService;
	}
	public void setCategoriaInventarioService(CategoriaInventarioService categoriaInventarioService) {
		this.categoriaInventarioService = categoriaInventarioService;
	}
	public List<CategoriaInventario> getLstCategorias() {
		return lstCategorias;
	}
	public void setLstCategorias(List<CategoriaInventario> lstCategorias) {
		this.lstCategorias = lstCategorias;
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
	
	
}
