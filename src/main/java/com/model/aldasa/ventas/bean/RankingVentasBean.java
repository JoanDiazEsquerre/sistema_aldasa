package com.model.aldasa.ventas.bean;

import java.io.File;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.model.aldasa.entity.Area;
import com.model.aldasa.entity.Empleado;
import com.model.aldasa.entity.Lote;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.Team;
import com.model.aldasa.entity.TipoDocumento;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.reporteBo.ReportGenBo;
import com.model.aldasa.ventas.jrdatasource.DataSourceRankingVentaPago;
import com.model.aldasa.service.AreaService;
import com.model.aldasa.service.EmpleadoService;
import com.model.aldasa.service.LoteService;
import com.model.aldasa.service.PlantillaVentaService;
import com.model.aldasa.service.TeamService;
import com.model.aldasa.service.UsuarioService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.EstadoLote;

@ManagedBean
@ViewScoped
public class RankingVentasBean extends BaseBean implements Serializable {

	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{empleadoService}")
	private EmpleadoService empleadoService;
		
//	@ManagedProperty(value = "#{comisionService}")
//	private ComisionService comisionService;
	
	@ManagedProperty(value = "#{loteService}")
	private LoteService loteService;
	
	@ManagedProperty(value = "#{usuarioService}")
	private UsuarioService usuarioService;
	
	@ManagedProperty(value = "#{areaService}")
	private AreaService areaService;
	
	@ManagedProperty(value = "#{plantillaVentaService}")
	private PlantillaVentaService plantillaVentaService;
	
	@ManagedProperty(value = "#{reportGenBo}")
	private ReportGenBo reportGenBo;
	
		
	private List<Empleado> lstEmpleados, lstEmpleados2;
	private List<Area> lstAreas;
	
	private Area areaSelected;
	private Empleado empleadoSelected;
	
	private int anio, anioActual, mesActual;
	private boolean estadoEmpleado = true, verTablaPromedio = false;;
	private boolean verEne, verFeb, verMar, verAbr, verMay, verJun, verJul, verAgo, verSep, verOct, verNov, verDic; 
	private String titMes1, titMes2, titMes3;
	
	private int year, month;
	
	SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
	SimpleDateFormat sdfY = new SimpleDateFormat("yyyy");
	SimpleDateFormat sdfM = new SimpleDateFormat("MM");
	SimpleDateFormat sdfMY = new SimpleDateFormat("MM/yyyy");

	private DataSourceRankingVentaPago dt;
	private Map<String, Object> parametros;
	
	@PostConstruct
	public void init() {
		anio= Integer.parseInt(sdfY.format(new Date()));
		anioActual = anio;
		
		Calendar cal = Calendar.getInstance();
		mesActual = cal.get(Calendar.MONTH) + 1; // +1 porque enero = 0
		
		lstAreas = areaService.findByEstadoOrderByNombreAsc(true);
		areaSelected = new Area();
		areaSelected.setId(8); 
		
		listarEmpleados();
		
		month = 0;
		year = 0;
		
	}
	
	public void generarPdf() {
		if (lstEmpleados2 == null || lstEmpleados2.isEmpty()) {
			addInfoMessage("No hay datos para mostrar");
		} else {
			
			lstEmpleados2.sort(Comparator.comparing(Empleado::getPromedio).reversed());

					
			dt = new DataSourceRankingVentaPago();
			for (int i = 0; i < lstEmpleados2.size(); i++) {				
				dt.addResumenDetalle(lstEmpleados2.get(i));
			}

			parametros = new HashMap<String, Object>();
			parametros.put("RUTAIMAGEN", getRutaGrafico("/recursos/images/LOGO.png"));

			parametros.put("MES3", titMes3);
			parametros.put("MES2", titMes2);
			parametros.put("MES1", titMes1);

			String path = "secured/view/modulos/ventas/reportes/jasper/repRankingPromedio.jasper";
			reportGenBo.exportByFormatNotConnectDb(dt, path, "pdf", parametros, "RANKING DE ASESORES", "");
			dt = null;
			parametros = null;
			
			// Eliminar el archivo PDF después de la descarga
            File pdfFile = new File("/opt/tomcat/webapps/aldasa/RANKING DE ASESORES.pdf");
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
	
	public void generarPdfPuestos() {
		if(year == 0) {
			addErrorMessage("Seleccionar un año.");
			return;
		}
		
		if(month == 0) {
			addErrorMessage("Seleccionar un mes.");
			return;
		}
		
		if (lstEmpleados2 == null || lstEmpleados2.isEmpty()) {
			addInfoMessage("No hay datos para mostrar");
		} else {
			
			List<Empleado> empleadosConVentas = new ArrayList<>();
			
			for(Empleado e : lstEmpleados2) {
				int numVenta = plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), month, year);
				if(numVenta!=0) {
					e.setMes1(numVenta);
					
					empleadosConVentas.add(e);
				}
				
				
			}
			
			if(empleadosConVentas.isEmpty()) {
				addErrorMessage("No hay datos para mostrar");
				return;
			}
			
			
			empleadosConVentas.sort(Comparator.comparing(Empleado::getMes1).reversed());
			
			
			
					
			dt = new DataSourceRankingVentaPago();
			for (int i = 0; i < empleadosConVentas.size(); i++) {				
				dt.addResumenDetalle(empleadosConVentas.get(i));
			}
			
			
			

			parametros = new HashMap<String, Object>();
			parametros.put("RUTAIMAGEN", getRutaGrafico("/recursos/images/LOGO.png"));

			parametros.put("MES3", "");
			parametros.put("MES2", "");
			parametros.put("MES1", month +"-"+year);

			String path = "secured/view/modulos/ventas/reportes/jasper/repRankingPuestos.jasper";
			reportGenBo.exportByFormatNotConnectDb(dt, path, "pdf", parametros, "PUESTOS DE ASESORES", "");
			dt = null;
			parametros = null;
			
			// Eliminar el archivo PDF después de la descarga
            File pdfFile = new File("/opt/tomcat/webapps/aldasa/PUESTOS DE ASESORES.pdf");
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
	
	public void listarEmpleadosPromedio() {
		List<YearMonth> meses = obtenerUltimosTresMeses();
		titMes1 = meses.get(2).getMonthValue()+"-"+ meses.get(2).getYear();
		titMes2 = meses.get(1).getMonthValue()+"-"+ meses.get(1).getYear();
		titMes3 = meses.get(0).getMonthValue()+"-"+ meses.get(0).getYear();
		
		if(areaSelected == null) {
			lstEmpleados2 = empleadoService.findByEstado(estadoEmpleado);
		}else {
			lstEmpleados2 = empleadoService.findByEstadoAndArea(estadoEmpleado, areaSelected);
		}
		
		
		for(Empleado e : lstEmpleados2) {
			e.setMes1(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(),  meses.get(2).getMonthValue(), meses.get(2).getYear()));
			e.setMes2(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(),  meses.get(1).getMonthValue(), meses.get(1).getYear()));
			e.setMes3(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(),  meses.get(0).getMonthValue(), meses.get(0).getYear()));
			
			double promedio = 0.00;
			promedio = (e.getMes1()+e.getMes2()+e.getMes3())/ (double) 3;
			e.setPromedio(Math.round(promedio * 100.0) / 100.0);
			
			if(promedio <= 1.50) {
				e.setCalificacion("BAJO");
			}else if(promedio <= 4.40) {
				e.setCalificacion("MEDIO");
			}else {
				e.setCalificacion("ALTO");
			}
			
			
		}
	}
	

	public static List<YearMonth> obtenerUltimosTresMeses() {
	    List<YearMonth> meses = new ArrayList<>();
	
	    YearMonth mesActual = YearMonth.now();
	
	    for (int i = 0; i < 4; i++) {
	    	if(i!=0) meses.add(mesActual.minusMonths(i));
	    }
	
	    return meses;
	}
	
	
	public void listarEmpleados() {
		verEne= true; verFeb= true; verMar= true; verAbr= true; verMay= true; verJun= true; verJul= true; verAgo= true; verSep= true; verOct= true; verNov= true; verDic= true;
		
		if(anioActual == anio) {
			switch (mesActual) {
				case 1:
					verFeb= false; verMar= false; verAbr= false; verMay= false; verJun= false; verJul= false; verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
	
				case 2:
					verMar= false; verAbr= false; verMay= false; verJun= false; verJul= false; verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
					
				case 3:
					verAbr= false; verMay= false; verJun= false; verJul= false; verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
					
				case 4:
					verMay= false; verJun= false; verJul= false; verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
					
				case 5:
					verJun= false; verJul= false; verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
	
				case 6:
					verJul= false; verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
					
				case 7:
					verAgo= false; verSep= false; verOct= false; verNov= false; verDic= false;
					break;
					
				case 8:
					verSep= false; verOct= false; verNov= false; verDic= false;
					break;
					
				case 9:
					verOct= false; verNov= false; verDic= false;
					break;
	
				case 10:
					verNov= false; verDic= false;
					break;
					
				case 11:
					verDic= false;
					break;
					
				case 12:
			}
		}
		
		
		if(areaSelected == null) {
			lstEmpleados = empleadoService.findByEstado(estadoEmpleado);
		}else {
			lstEmpleados = empleadoService.findByEstadoAndArea(estadoEmpleado, areaSelected);
		}
		
		for(Empleado e : lstEmpleados) {
			if(verEne) e.setEne(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 1, anio));
			if(verFeb) e.setFeb(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 2, anio));
			if(verMar) e.setMar(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 3, anio));
			if(verAbr) e.setAbr(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 4, anio));
			if(verMay) e.setMay(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 5, anio));
			if(verJun) e.setJun(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 6, anio));
			if(verJul) e.setJul(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 7, anio));
			if(verAgo) e.setAgo(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 8, anio));
			if(verSep) e.setSep(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 9, anio));
			if(verOct) e.setOct(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 10, anio));
			if(verNov) e.setNov(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 11, anio));
			if(verDic) e.setDic(plantillaVentaService.findBySumaVentaPorMesAnio(e.getPerson().getId(), 12, anio));
			
			e.setTotalLotesVendidos(plantillaVentaService.findByTotalLotesVendidosPorAsesor(e.getPerson().getId())); 
			e.setMesesVenta(plantillaVentaService.obtenerMesesQueVendioAsesor(e.getPerson().getId()));
		}
		
		listarEmpleadosPromedio();
	}
	
	public  Date sumarDiasAFecha(Date fecha, int dias){
	      if (dias==0) return fecha;
	      Calendar calendar = Calendar.getInstance();
	      calendar.setTime(fecha); 
	      calendar.add(Calendar.DAY_OF_YEAR, dias);  
	      Date date= calendar.getTime(); 
	      date.setHours(0);
	      date.setMinutes(0); 
	      date.setSeconds(0);
	      return date; 
	}
	
	
	
	public int totalLotesVendido(Usuario usuario) {
		int lot = 0;
		Empleado empleado = empleadoService.findByPersonId(usuario.getPerson().getId());
		if(empleado!=null) {
			List<Lote> lstLotesVendidos = loteService.findByStatusAndPersonAssessorDniAndFechaVendidoBetween(EstadoLote.VENDIDO.getName(),usuario.getPerson().getDni() ,empleado.getFechaIngreso(), new Date());
			if(!lstLotesVendidos.isEmpty()) {
				return lstLotesVendidos.size();
			}
		}
		return lot;
	}
	
	public int mesesTrabajados(Usuario usuario) {
		int meses = 0;
		Empleado empleado = empleadoService.findByPersonId(usuario.getPerson().getId());
		if(empleado != null) {
			int anioIngreso = empleado.getFechaIngreso().getYear();
			int anioSalida = empleado.getFechaSalida().getYear();
			int anioActual= new Date().getYear(); 
			int aniosDiferencia = anioActual-anioIngreso;
			
			int mesIngreso=empleado.getFechaIngreso().getMonth();
			int mesSalida = empleado.getFechaSalida().getMonth();
			int mesActual=new Date().getMonth();
			int mesDiferencia=0;
			if(mesIngreso> mesActual) {
				mesDiferencia = mesIngreso-mesActual;
			}else if (mesActual>mesIngreso) {
				mesDiferencia = mesActual-mesIngreso;
			} 
			if (mesActual>mesSalida) {
				return 0;
			}
			
			
			if(aniosDiferencia != 0) {
					meses = (aniosDiferencia*12)-mesDiferencia;
				 if (mesActual>mesIngreso) {
					meses = (aniosDiferencia*12)+mesDiferencia;
				}
				 if(anioActual>anioSalida) {
						return 0;
					}
				
			}else  {
				meses = mesDiferencia;
				
			}
			meses++;
		}
		
		return meses;
	}
	
	public boolean validarMesNoTrabajado(Usuario usuario, String mes, String anio) {
		boolean valor = false;
		Empleado empleado = empleadoService.findByPersonId(usuario.getPerson().getId());
		
		if(empleado!=null) {
			String anioMesEnviadoText = anio+mes;
			int anioMesEnviado = Integer.parseInt(anioMesEnviadoText);

			String anioMesIngresoText  =sdfY.format(empleado.getFechaIngreso())+ sdfM.format(empleado.getFechaIngreso()) ;
			int anioMesIngreso =Integer.parseInt(anioMesIngresoText);
			
			if(anioMesEnviado < anioMesIngreso ) {
				return true;
			}
			
		}	
		return valor;
	}
	
	public double promedioMensualVentas(Usuario usuario) {
		double prom = 0.0;
		Empleado empleado = empleadoService.findByPersonId(usuario.getPerson().getId());
		if(totalLotesVendido(usuario)>0) {
			double tlv = totalLotesVendido(usuario) ;
			double mt = mesesTrabajados(usuario);
			return Math.round(tlv/mt * 100.0) / 100.0;
		}
		
		return prom;
	}
	
	public double promedio3UltimosMenses(Usuario usuario) {
		double prom = 0.0;
//
//		Date fechaActual= new Date();
//		fechaActual.setDate(1);
//		
//		String mesActual=sdfM.format(fechaActual);
//		String anioActual=sdfY.format(fechaActual);
//		int ventaMesActual=lotesVendidoMes(mesActual, anioActual, usuario);
//
//		Date mesAnterior = sumaRestaMeses(fechaActual,-1);
//		
//		String mesPasado=sdfM.format(mesAnterior);
//		String anioMesPasado=sdfY.format(mesAnterior);
//		
//		int ventaMesAnterior= lotesVendidoMes(mesPasado, anioMesPasado, usuario);
//		
//		Date mesAnterior2 = sumaRestaMeses(fechaActual,-2);
//		
//		String mesAntePasado=sdfM.format(mesAnterior2);
//		String anioMesAntePasado=sdfY.format(mesAnterior2);
//		
//		int ventaMesAnteAnterior= lotesVendidoMes(mesAntePasado, anioMesAntePasado, usuario);
//		
//		double suma3UltimosMeses = ventaMesActual + ventaMesAnterior + ventaMesAnteAnterior;
//		if(suma3UltimosMeses != 0) {
//			return Math.round(suma3UltimosMeses/3 * 100.0) / 100.0;
//		}
		
		return prom;
	}
	
	public Date sumaRestaMeses(Date fecha, int mes) {
		
		Calendar calendar = Calendar.getInstance(); 
		calendar.setLenient(false);

		calendar.setTime(fecha); // Configuramos la fecha que se recibe
		
		
		calendar.add(calendar.MONTH, mes);  
		return calendar.getTime();
	}
	
	public String rendimiento (Usuario usuario) {
		String a = "";
		double promedio = promedio3UltimosMenses(usuario);
		
		if (promedio >= 5.0) {
			String alto = String.format("ALTO", promedio);
			return alto;
		}
		if (promedio >= 1.5) {
			String medio = String.format("MEDIO", promedio);
			return medio;
		}
		if (promedio >= 0.0) {
			String bajo = String.format("BAJO", promedio);
			return bajo;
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
                    for (Area si : lstAreas) {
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
	
	
	
	public EmpleadoService getEmpleadoService() {
		return empleadoService;
	}
	public void setEmpleadoService(EmpleadoService empleadoService) {
		this.empleadoService = empleadoService;
	}
	public SimpleDateFormat getSdf2() {
		return sdf2;
	}
	public void setSdf2(SimpleDateFormat sdf2) {
		this.sdf2 = sdf2;
	}
	public SimpleDateFormat getSdfY() {
		return sdfY;
	}
	public void setSdfY(SimpleDateFormat sdfY) {
		this.sdfY = sdfY;
	}
	public LoteService getLoteService() {
		return loteService;
	}
	public void setLoteService(LoteService loteService) {
		this.loteService = loteService;
	}
	public SimpleDateFormat getSdf() {
		return sdf;
	}
	public void setSdf(SimpleDateFormat sdf) {
		this.sdf = sdf;
	}
	public UsuarioService getUsuarioService() {
		return usuarioService;
	}
	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	public SimpleDateFormat getSdfM() {
		return sdfM;
	}
	public void setSdfM(SimpleDateFormat sdfM) {
		this.sdfM = sdfM;
	}
	public AreaService getAreaService() {
		return areaService;
	}
	public void setAreaService(AreaService areaService) {
		this.areaService = areaService;
	}
	public List<Empleado> getLstEmpleados() {
		return lstEmpleados;
	}
	public void setLstEmpleados(List<Empleado> lstEmpleados) {
		this.lstEmpleados = lstEmpleados;
	}
	public List<Area> getLstAreas() {
		return lstAreas;
	}
	public void setLstAreas(List<Area> lstAreas) {
		this.lstAreas = lstAreas;
	}
	public Area getAreaSelected() {
		return areaSelected;
	}
	public void setAreaSelected(Area areaSelected) {
		this.areaSelected = areaSelected;
	}
	public Empleado getEmpleadoSelected() {
		return empleadoSelected;
	}
	public void setEmpleadoSelected(Empleado empleadoSelected) {
		this.empleadoSelected = empleadoSelected;
	}
	public boolean isEstadoEmpleado() {
		return estadoEmpleado;
	}
	public void setEstadoEmpleado(boolean estadoEmpleado) {
		this.estadoEmpleado = estadoEmpleado;
	}
	public PlantillaVentaService getPlantillaVentaService() {
		return plantillaVentaService;
	}
	public void setPlantillaVentaService(PlantillaVentaService plantillaVentaService) {
		this.plantillaVentaService = plantillaVentaService;
	}
	public int getAnio() {
		return anio;
	}
	public void setAnio(int anio) {
		this.anio = anio;
	}
	public int getAnioActual() {
		return anioActual;
	}
	public void setAnioActual(int anioActual) {
		this.anioActual = anioActual;
	}
	public int getMesActual() {
		return mesActual;
	}
	public void setMesActual(int mesActual) {
		this.mesActual = mesActual;
	}
	public boolean isVerEne() {
		return verEne;
	}
	public void setVerEne(boolean verEne) {
		this.verEne = verEne;
	}
	public boolean isVerFeb() {
		return verFeb;
	}
	public void setVerFeb(boolean verFeb) {
		this.verFeb = verFeb;
	}
	public boolean isVerMar() {
		return verMar;
	}
	public void setVerMar(boolean verMar) {
		this.verMar = verMar;
	}
	public boolean isVerAbr() {
		return verAbr;
	}
	public void setVerAbr(boolean verAbr) {
		this.verAbr = verAbr;
	}
	public boolean isVerMay() {
		return verMay;
	}
	public void setVerMay(boolean verMay) {
		this.verMay = verMay;
	}
	public boolean isVerJun() {
		return verJun;
	}
	public void setVerJun(boolean verJun) {
		this.verJun = verJun;
	}
	public boolean isVerJul() {
		return verJul;
	}
	public void setVerJul(boolean verJul) {
		this.verJul = verJul;
	}
	public boolean isVerAgo() {
		return verAgo;
	}
	public void setVerAgo(boolean verAgo) {
		this.verAgo = verAgo;
	}
	public boolean isVerSep() {
		return verSep;
	}
	public void setVerSep(boolean verSep) {
		this.verSep = verSep;
	}
	public boolean isVerOct() {
		return verOct;
	}
	public void setVerOct(boolean verOct) {
		this.verOct = verOct;
	}
	public boolean isVerNov() {
		return verNov;
	}
	public void setVerNov(boolean verNov) {
		this.verNov = verNov;
	}
	public boolean isVerDic() {
		return verDic;
	}
	public void setVerDic(boolean verDic) {
		this.verDic = verDic;
	}
	public boolean isVerTablaPromedio() {
		return verTablaPromedio;
	}
	public void setVerTablaPromedio(boolean verTablaPromedio) {
		this.verTablaPromedio = verTablaPromedio;
	}
	public List<Empleado> getLstEmpleados2() {
		return lstEmpleados2;
	}
	public void setLstEmpleados2(List<Empleado> lstEmpleados2) {
		this.lstEmpleados2 = lstEmpleados2;
	}
	public String getTitMes1() {
		return titMes1;
	}
	public void setTitMes1(String titMes1) {
		this.titMes1 = titMes1;
	}
	public String getTitMes2() {
		return titMes2;
	}
	public void setTitMes2(String titMes2) {
		this.titMes2 = titMes2;
	}
	public String getTitMes3() {
		return titMes3;
	}
	public void setTitMes3(String titMes3) {
		this.titMes3 = titMes3;
	}
	public SimpleDateFormat getSdfMY() {
		return sdfMY;
	}
	public void setSdfMY(SimpleDateFormat sdfMY) {
		this.sdfMY = sdfMY;
	}
	public ReportGenBo getReportGenBo() {
		return reportGenBo;
	}
	public void setReportGenBo(ReportGenBo reportGenBo) {
		this.reportGenBo = reportGenBo;
	}
	public DataSourceRankingVentaPago getDt() {
		return dt;
	}
	public void setDt(DataSourceRankingVentaPago dt) {
		this.dt = dt;
	}
	public Map<String, Object> getParametros() {
		return parametros;
	}
	public void setParametros(Map<String, Object> parametros) {
		this.parametros = parametros;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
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
	
	
}
