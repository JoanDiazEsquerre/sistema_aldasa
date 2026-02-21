package com.model.aldasa.general.bean;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

import org.apache.commons.fileupload.RequestContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.model.aldasa.entity.ModuloSistema;
import com.model.aldasa.entity.PermisoPerfil;
import com.model.aldasa.entity.RequerimientoSeparacion;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.service.LoteService;
import com.model.aldasa.service.PermisoPerfilService;
import com.model.aldasa.service.RequerimientoSeparacionService;
import com.model.aldasa.service.UsuarioService;
import com.model.aldasa.util.EstadoLote;
import com.model.aldasa.util.EstadoRequerimientoSeparacionType;
import com.model.aldasa.util.Perfiles;

import org.primefaces.PrimeFaces;

@ManagedBean(name = "navegacionBean")
@SessionScoped
public class NavegacionBean implements Serializable  { 
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{usuarioService}")
	private UsuarioService usuarioService;
	
	@ManagedProperty(value = "#{requerimientoSeparacionService}")
	private RequerimientoSeparacionService requerimientoSeparacionService;
	
	@ManagedProperty(value = "#{loteService}")
	private LoteService loteService;
	
	@ManagedProperty(value = "#{permisoPerfilService}")
	private PermisoPerfilService permisoPerfilService;
	
	
	private String ruta, rutaLogo, rutaLogo2;
	private String username;                              
	private Usuario usuarioLogin = new Usuario();
	private Sucursal sucursalLogin;
	
	private int idAdministrador = Perfiles.ADMINISTRADOR.getId();
	private int idSupervisor = Perfiles.SUPERVISOR.getId();
	private int idAsesor = Perfiles.ASESOR.getId();
	private int idAsistentenAdmin = Perfiles.ASISTENTE_ADMINISTRATIVO.getId();
	private int idAsistencia = Perfiles.ASISTENCIA.getId();
	private int idRecursosHumanos = Perfiles.RECURSOS_HUMANOS.getId();
	private int idContabilidad = Perfiles.CONTABILIDAD.getId();
	private int idAsistenteVenta = Perfiles.ASISTENTE_VENTA.getId();

	
	private boolean menuProspeccion, menuProyecto, menuMantenimiento,menuReporte, menuAsistencia, menuVentas, menuAlmacen, menuRRHH, menucaja, menuCompra, menuContabilidad;
	private boolean subMenuEmpleado, subMenuPlanilla, subMenuComision, subMenuComisiones, subMenuManzanas, subMenuLotes, subMenuProspectos, subMenuProspeccion,subMenuAgenda, subMenuSimulador, subMenuPersonas,subMenuUsuarios,subMenuPerfiles, 
					subMenuProyectos,subMenuEquipos,subMenuCambiarContrasenia, subMenuReporteAcciones, subMenuAsistencia, subMenuReporteAsistencia, subMenuRequerimientoSeparacion, subMenuRankingVentas, subMenuContrato, subMenuDocumentoVentas, subMenuPlantillaVenta, 
					subMenuReporteDocumentoVenta, subMenuInventario, subMenuCliente, subMenuMapeoLote, subMenuVoucher, subMenuCaja, subMenuRequerimientoCompra, subMenuDocumentoCompra, subMenuReporteDeuda, subMenuMovimientosBanc, subMenuDocumentoGenerado;
	
	private boolean menuVentasReporte, menuContrato;

	@PostConstruct
	public void init() {
		sucursalLogin = (Sucursal)FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("sucursalLog"); 
		if(sucursalLogin==null) {
			cerrarSesion();
			return;
			
		}
		
		
		ruta = "modulos/general/mantenimientos/inicio.xhtml";
		username = SecurityContextHolder.getContext().getAuthentication().getName();
		usuarioLogin = usuarioService.findByUsername(username);
		
		permisoPantallas();
		
		if(sucursalLogin.getId().toString().equals("1")) {
			rutaLogo = "/recursos/images/LOGO.png";
			rutaLogo2 = "/recursos/images/LOGO2.png";
		}else if(sucursalLogin.getId().toString().equals("2")){
			rutaLogo = "/recursos/images/LOGO_ABARCA.png";
			rutaLogo2 = "/recursos/images/LOGO_ABARCA2.png";
		}else if(sucursalLogin.getId().toString().equals("3")) {
			rutaLogo = "/recursos/images/LOGO_CONSORCIO.png";
			rutaLogo2 = "/recursos/images/LOGO_CONSORCIO2.png";
		}else {
			rutaLogo = "/recursos/images/LOGO_ALDASA_BIENES_RAICES.png";
			rutaLogo2 = "/recursos/images/LOGO_ALDASA_BIENES_RAICES2.png";
		}
		
		if(usuarioLogin.getProfile().getId().equals(20)) {
			ruta = "modulos/proyecto/mantenimientos/mapeoLote.xhtml";
		}
	}
	
	public void permisoPantallas() {
		List<PermisoPerfil> lstPermisos = permisoPerfilService.findByEstadoAndPerfilOrderByModuloSistemaNombre(true, usuarioLogin.getProfile());
		
		for(PermisoPerfil pp : lstPermisos) {
			switch (pp.getModuloSistema().getId()) {
				case 1:
					subMenuProspectos = true;
					menuProspeccion = true;
					break;
				case 2:
					subMenuProspeccion = true;
					menuProspeccion=true;
					break;
				case 3:
					subMenuAgenda = true;
					menuProspeccion=true;
					break;
				case 4:
					subMenuSimulador = true;
					menuProspeccion=true;
					break;
				case 5:
					subMenuRequerimientoSeparacion = true;
					menuProspeccion=true;
					break;
				case 6:
					subMenuProyectos = true;
					menuProyecto = true;
					break;
				case 7:
					subMenuManzanas = true;
					menuProyecto = true;
					break;
				case 8:
					subMenuLotes = true;
					menuProyecto = true;
					break;
				case 9:
					subMenuComisiones = true;
					menuContrato = true;
					break;
				case 10:
					subMenuContrato = true;
					menuContrato = true;
					break;
				case 11:
					subMenuRankingVentas = true;
					menuVentas = true;
					break;
				case 12:
					subMenuDocumentoVentas = true;
					menuVentas = true;
					break;
				case 13:
					subMenuPersonas = true;
					menuMantenimiento = true;
					break;
				case 14:
					subMenuUsuarios = true;
					menuMantenimiento = true;
					break;
				case 15:
					subMenuPerfiles = true;
					menuMantenimiento = true;
					break;
				case 16:
					subMenuEquipos = true;
					menuMantenimiento = true;
					break;
				case 17:
					subMenuEmpleado = true;
					menuRRHH = true;
					break;
				case 18:
					subMenuComision = true;
					menuMantenimiento = true;
					break;
				case 19:
					subMenuCambiarContrasenia = true;
					menuMantenimiento = true;
					break;
				case 20:
					subMenuReporteAcciones = true;
					menuReporte = true;
					break;
				case 21:
					//ANULADO MENU 21
					break;
				case 22:
					subMenuReporteAsistencia = true;
					menuReporte = true;
					break;
				case 23:
					subMenuReporteDocumentoVenta = true;
					menuVentasReporte = true;
					menuVentas = true;
					break;
				case 24:
					subMenuAsistencia = true;
					menuAsistencia = true;
					break;
				case 25:
					subMenuInventario = true;
					menuAlmacen = true;
					break;
				case 26:
					subMenuCliente = true;
					menuMantenimiento = true;
					break;
				case 27:
					subMenuPlantillaVenta = true;
					menuVentas = true;
					break;
				case 28:
					subMenuMapeoLote = true;
					menuProyecto = true;
					break;
				case 29:
					subMenuVoucher = true;
					menuMantenimiento = true;
				case 30:
					subMenuPlanilla = true;
					menuRRHH = true;
					break;
				case 31:
					subMenuCaja = true;
					menucaja = true;
					break;
				case 32:
					subMenuRequerimientoCompra = true;
					menuCompra = true;
					break;
				case 33:
					subMenuDocumentoCompra = true;
					menuCompra = true;
					break;
				case 34:
					subMenuReporteDeuda = true;
					menuReporte = true;
					break;
				case 35:
					subMenuMovimientosBanc = true;
					menuContabilidad = true;
					break;
				case 36:
					subMenuDocumentoGenerado = true;
					menuContrato = true;
				
			}
		}
		
		
	}	

	
	
	public void getProcesoProspeccionPage() {
		ruta = "modulos/prospeccion/procesos/prospeccion.xhtml";
	}

	public void getProcesoSimuladorPage() {
		ruta = "modulos/prospeccion/procesos/simulador.xhtml";
	}

	public void getProcesoAgendaPage() {
		ruta = "modulos/prospeccion/procesos/agenda.xhtml";
	}

	public void getProcesoRequerimientoSeparacionPage() {
		ruta = "modulos/prospeccion/procesos/requerimientoSeparacion.xhtml";
	}

	public void getProspectosPage() {
		ruta = "modulos/prospeccion/mantenimientos/prospecto.xhtml";
	}

	public void getProcesoReporteProspeccionPage() {
		ruta = "modulos/prospeccion/procesos/reporteProspeccion.xhtml";
	}

	public void getMantenimientoProjectPage() {
		ruta = "modulos/proyecto/mantenimientos/project.xhtml";
	}

	public void getProyectoManzanasPage() {
		ruta = "modulos/proyecto/mantenimientos/manzana.xhtml";
	}

	public void getProyectoLotesPage() {
		ruta = "modulos/proyecto/mantenimientos/lote.xhtml";
	}
	
	public void getProyectoMapeoLotesPage() {
		ruta = "modulos/proyecto/mantenimientos/mapeoLote.xhtml";
	}

	public void getProyectoComisionesPage() {
		ruta = "modulos/contrato/procesos/comisiones.xhtml";
	}
	
	public void getDocumentosGeneradosPage() {
		ruta = "modulos/contrato/procesos/docNotarialesGenerados.xhtml";
	}

	public void getMantenimientoPersonasPage() {
		ruta = "modulos/general/mantenimientos/personas.xhtml";
	}

	public void getMantenimientoUsersPage() {
		ruta = "modulos/general/mantenimientos/users.xhtml";
	}

	public void getMantenimientoProfilePage() {
		ruta = "modulos/general/mantenimientos/profile.xhtml";
	}

	public void getMantenimientoTeamPage() {
		ruta = "modulos/general/mantenimientos/team.xhtml";
	}

	public void getRRHHEmpleadoPage() {
		ruta = "modulos/rrhh/mantenimientos/empleado.xhtml";
	}
	
	public void getRRHHPlanillaPage() {
		ruta = "modulos/rrhh/procesos/planilla.xhtml";
	}
	
	public void getMantenimientoClientePage() {
		ruta = "modulos/general/mantenimientos/cliente.xhtml";
	}

	public void getMantenimientoComisionPage() {
		ruta = "modulos/general/mantenimientos/comision.xhtml";
	}
	
	public void getMantenimientoVoucherPage() {
		ruta = "modulos/general/mantenimientos/voucher.xhtml";
	}

	public void getMantenimientoPasswordchangePage() {
		ruta = "modulos/general/mantenimientos/passwordchange.xhtml";
	}

	public void getAsistenciaAsistenciaPage() {
		ruta = "modulos/asistencia/mantenimientos/asistencia.xhtml";
	}

	public void getAsistenciaReporteAsistenciaPage() {
		ruta = "modulos/asistencia/procesos/reporteAsistencia.xhtml";
	}

	public void getVentasRankingVentasPage() {
		ruta = "modulos/ventas/mantenimientos/rankingVentas.xhtml";
	}
	
	public void getVentasDocumentoVentasPage() {
		ruta = "modulos/ventas/procesos/documentoVenta.xhtml";
	}
	
	public void getVentasPlantillaVentaPage() {
		ruta = "modulos/ventas/procesos/plantillaVenta.xhtml";
	}
	
	public void getVentasReporteDocumentoVentaPage() {
		ruta = "modulos/ventas/reportes/reporteDocumentoVenta.xhtml";
	}
	public void getVentasReporteDeudaPage() {
		ruta = "modulos/proyecto/reportes/reporteDeuda.xhtml";
	}
	public void getAlmacenInventarioPage() {
		ruta = "modulos/almacen/mantenimientos/inventario.xhtml";
	}

	public void getContratosPage() {
		ruta = "modulos/contrato/procesos/contrato.xhtml";
	}
	
	public void getProcesoCajaPage() {
		ruta = "modulos/caja/procesos/caja.xhtml";
	}
	
	public void getProcesoRequerimientoComprasPage() {
		ruta = "modulos/compra/procesos/requerimientoCompra.xhtml";
	}
	
	public void getProcesoDocumentoCompraPage() {
		ruta = "modulos/compra/procesos/documentoCompra.xhtml";
	}
	
	public void getProcesoMovBancarioPage() {
		ruta = "modulos/contabilidad/procesos/movimientosBanc.xhtml";
	}
	
	
	
	public void cerrarSesion() {
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
	}
	

	

	public String getRuta() {
		return ruta;
	}
	public void setRuta(String ruta) {
		this.ruta = ruta;
	}
	public String getUsername() {
		return this.username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public UsuarioService getUsuarioService() {
		return usuarioService;
	}
	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	public Usuario getUsuarioLogin() {
		return usuarioLogin;
	}
	public void setUsuarioLogin(Usuario usuarioLogin) {
		this.usuarioLogin = usuarioLogin;
	}
	public int getIdAdministrador() {
		return idAdministrador;
	}
	public void setIdAdministrador(int idAdministrador) {
		this.idAdministrador = idAdministrador;
	}
	public int getIdSupervisor() {
		return idSupervisor;
	}
	public void setIdSupervisor(int idSupervisor) {
		this.idSupervisor = idSupervisor;
	}
	public int getIdAsesor() {
		return idAsesor;
	}
	public void setIdAsesor(int idAsesor) {
		this.idAsesor = idAsesor;
	}
	public boolean isMenuProspeccion() {
		return menuProspeccion;
	}
	public void setMenuProspeccion(boolean menuProspeccion) {
		this.menuProspeccion = menuProspeccion;
	}
	public boolean isMenuMantenimiento() {
		return menuMantenimiento;
	}
	public void setMenuMantenimiento(boolean menuMantenimiento) {
		this.menuMantenimiento = menuMantenimiento;
	}
	public boolean isMenuReporte() {
		return menuReporte;
	}
	public void setMenuReporte(boolean menuReporte) {
		this.menuReporte = menuReporte;
	}
	public boolean isSubMenuProspectos() {
		return subMenuProspectos;
	}
	public void setSubMenuProspectos(boolean subMenuProspectos) {
		this.subMenuProspectos = subMenuProspectos;
	}
	public boolean isSubMenuProspeccion() {
		return subMenuProspeccion;
	}
	public void setSubMenuProspeccion(boolean subMenuProspeccion) {
		this.subMenuProspeccion = subMenuProspeccion;
	}
	public boolean isSubMenuAgenda() {
		return subMenuAgenda;
	}
	public void setSubMenuAgenda(boolean subMenuAgenda) {
		this.subMenuAgenda = subMenuAgenda;
	}
	public boolean isSubMenuPersonas() {
		return subMenuPersonas;
	}
	public void setSubMenuPersonas(boolean subMenuPersonas) {
		this.subMenuPersonas = subMenuPersonas;
	}
	public boolean isSubMenuUsuarios() {
		return subMenuUsuarios;
	}
	public void setSubMenuUsuarios(boolean subMenuUsuarios) {
		this.subMenuUsuarios = subMenuUsuarios;
	}
	public boolean isSubMenuPerfiles() {
		return subMenuPerfiles;
	}
	public void setSubMenuPerfiles(boolean subMenuPerfiles) {
		this.subMenuPerfiles = subMenuPerfiles;
	}
	public boolean isSubMenuProyectos() {
		return subMenuProyectos;
	}
	public void setSubMenuProyectos(boolean subMenuProyectos) {
		this.subMenuProyectos = subMenuProyectos;
	}
	public boolean isSubMenuEquipos() {
		return subMenuEquipos;
	}
	public void setSubMenuEquipos(boolean subMenuEquipos) {
		this.subMenuEquipos = subMenuEquipos;
	}
	public boolean isSubMenuCambiarContrasenia() {
		return subMenuCambiarContrasenia;
	}
	public void setSubMenuCambiarContrasenia(boolean subMenuCambiarContrasenia) {
		this.subMenuCambiarContrasenia = subMenuCambiarContrasenia;
	}
	public boolean isSubMenuReporteAcciones() {
		return subMenuReporteAcciones;
	}
	public void setSubMenuReporteAcciones(boolean subMenuReporteAcciones) {
		this.subMenuReporteAcciones = subMenuReporteAcciones;
	}
	public boolean isSubMenuSimulador() {
		return subMenuSimulador;
	}
	public void setSubMenuSimulador(boolean subMenuSimulador) {
		this.subMenuSimulador = subMenuSimulador;
	}
	public boolean isMenuProyecto() {
		return menuProyecto;
	}
	public void setMenuProyecto(boolean menuProyecto) {
		this.menuProyecto = menuProyecto;
	}
	public boolean isSubMenuManzanas() {
		return subMenuManzanas;
	}
	public void setSubMenuManzanas(boolean subMenuManzanas) {
		this.subMenuManzanas = subMenuManzanas;
	}
	public boolean isSubMenuLotes() {
		return subMenuLotes;
	}
	public void setSubMenuLotes(boolean subMenuLotes) {
		this.subMenuLotes = subMenuLotes;
	}
	public int getIdAsistentenAdmin() {
		return idAsistentenAdmin;
	}
	public void setIdAsistentenAdmin(int idAsistentenAdmin) {
		this.idAsistentenAdmin = idAsistentenAdmin;
	}
	public boolean isSubMenuComisiones() {
		return subMenuComisiones;
	}
	public void setSubMenuComisiones(boolean subMenuComisiones) {
		this.subMenuComisiones = subMenuComisiones;
	}
	public boolean isSubMenuComision() {
		return subMenuComision;
	}
	public void setSubMenuComision(boolean subMenuComision) {
		this.subMenuComision = subMenuComision;
	}
	public boolean isSubMenuEmpleado() {
		return subMenuEmpleado;
	}
	public void setSubMenuEmpleado(boolean subMenuEmpleado) {
		this.subMenuEmpleado = subMenuEmpleado;
	}
	public boolean isMenuAsistencia() {
		return menuAsistencia;
	}
	public void setMenuAsistencia(boolean menuAsistencia) {
		this.menuAsistencia = menuAsistencia;
	}
	public boolean isSubMenuAsistencia() {
		return subMenuAsistencia;
	}
	public void setSubMenuAsistencia(boolean subMenuAsistencia) {
		this.subMenuAsistencia = subMenuAsistencia;
	}
	public boolean isSubMenuReporteAsistencia() {
		return subMenuReporteAsistencia;
	}
	public void setSubMenuReporteAsistencia(boolean subMenuReporteAsistencia) {
		this.subMenuReporteAsistencia = subMenuReporteAsistencia;
	}
	public int getIdAsistencia() {
		return idAsistencia;
	}
	public void setIdAsistencia(int idAsistencia) {
		this.idAsistencia = idAsistencia;
	}
	public int getIdRecursosHumanos() {
		return idRecursosHumanos;
	}
	public void setIdRecursosHumanos(int idRecursosHumanos) {
		this.idRecursosHumanos = idRecursosHumanos;
	}
	public boolean isSubMenuRequerimientoSeparacion() {
		return subMenuRequerimientoSeparacion;
	}
	public void setSubMenuRequerimientoSeparacion(boolean subMenuRequerimientoSeparacion) {
		this.subMenuRequerimientoSeparacion = subMenuRequerimientoSeparacion;
	}
	public boolean isMenuVentas() {
		return menuVentas;
	}
	public void setMenuVentas(boolean menuVentas) {
		this.menuVentas = menuVentas;
	}
	public boolean isSubMenuRankingVentas() {
		return subMenuRankingVentas;
	}
	public void setSubMenuRankingVentas(boolean subMenuRankingVentas) {
		this.subMenuRankingVentas = subMenuRankingVentas;
	}
	public int getIdContabilidad() {
		return idContabilidad;
	}
	public void setIdContabilidad(int idContabilidad) {
		this.idContabilidad = idContabilidad;
	}
	public boolean isSubMenuContrato() {
		return subMenuContrato;
	}
	public void setSubMenuContrato(boolean subMenuContrato) {
		this.subMenuContrato = subMenuContrato;
	}
	public Sucursal getSucursalLogin() {
		return sucursalLogin;
	}
	public void setSucursalLogin(Sucursal sucursalLogin) {
		this.sucursalLogin = sucursalLogin;
	}
	public int getIdAsistenteVenta() {
		return idAsistenteVenta;
	}
	public void setIdAsistenteVenta(int idAsistenteVenta) {
		this.idAsistenteVenta = idAsistenteVenta;
	}
	public boolean isSubMenuDocumentoVentas() {
		return subMenuDocumentoVentas;
	}
	public void setSubMenuDocumentoVentas(boolean subMenuDocumentoVentas) {
		this.subMenuDocumentoVentas = subMenuDocumentoVentas;
	}
	public boolean isSubMenuReporteDocumentoVenta() {
		return subMenuReporteDocumentoVenta;
	}
	public void setSubMenuReporteDocumentoVenta(boolean subMenuReporteDocumentoVenta) {
		this.subMenuReporteDocumentoVenta = subMenuReporteDocumentoVenta;
	}
	public boolean isMenuAlmacen() {
		return menuAlmacen;
	}
	public void setMenuAlmacen(boolean menuAlmacen) {
		this.menuAlmacen = menuAlmacen;
	}
	public boolean isSubMenuInventario() {
		return subMenuInventario;
	}
	public void setSubMenuInventario(boolean subMenuInventario) {
		this.subMenuInventario = subMenuInventario;
	}
	public boolean isSubMenuCliente() {
		return subMenuCliente;
	}
	public void setSubMenuCliente(boolean subMenuCliente) {
		this.subMenuCliente = subMenuCliente;
	}
	public String getRutaLogo() {
		return rutaLogo;
	}
	public void setRutaLogo(String rutaLogo) {
		this.rutaLogo = rutaLogo;
	}
	public boolean isSubMenuPlantillaVenta() {
		return subMenuPlantillaVenta;
	}
	public void setSubMenuPlantillaVenta(boolean subMenuPlantillaVenta) {
		this.subMenuPlantillaVenta = subMenuPlantillaVenta;
	}
	public boolean isSubMenuMapeoLote() {
		return subMenuMapeoLote;
	}
	public void setSubMenuMapeoLote(boolean subMenuMapeoLote) {
		this.subMenuMapeoLote = subMenuMapeoLote;
	}
	public boolean isSubMenuVoucher() {
		return subMenuVoucher;
	}
	public void setSubMenuVoucher(boolean subMenuVoucher) {
		this.subMenuVoucher = subMenuVoucher;
	}
	public boolean isMenuRRHH() {
		return menuRRHH;
	}
	public void setMenuRRHH(boolean menuRRHH) {
		this.menuRRHH = menuRRHH;
	}
	public boolean isSubMenuPlanilla() {
		return subMenuPlanilla;
	}
	public void setSubMenuPlanilla(boolean subMenuPlanilla) {
		this.subMenuPlanilla = subMenuPlanilla;
	}
	public boolean isMenucaja() {
		return menucaja;
	}
	public void setMenucaja(boolean menucaja) {
		this.menucaja = menucaja;
	}
	public boolean isSubMenuCaja() {
		return subMenuCaja;
	}
	public void setSubMenuCaja(boolean subMenuCaja) {
		this.subMenuCaja = subMenuCaja;
	}
	public boolean isMenuCompra() {
		return menuCompra;
	}
	public void setMenuCompra(boolean menuCompra) {
		this.menuCompra = menuCompra;
	}
	public boolean isSubMenuRequerimientoCompra() {
		return subMenuRequerimientoCompra;
	}
	public void setSubMenuRequerimientoCompra(boolean subMenuRequerimientoCompra) {
		this.subMenuRequerimientoCompra = subMenuRequerimientoCompra;
	}
	public boolean isSubMenuDocumentoCompra() {
		return subMenuDocumentoCompra;
	}
	public void setSubMenuDocumentoCompra(boolean subMenuDocumentoCompra) {
		this.subMenuDocumentoCompra = subMenuDocumentoCompra;
	}
	public boolean isSubMenuReporteDeuda() {
		return subMenuReporteDeuda;
	}
	public void setSubMenuReporteDeuda(boolean subMenuReporteDeuda) {
		this.subMenuReporteDeuda = subMenuReporteDeuda;
	}
	public boolean isMenuContabilidad() {
		return menuContabilidad;
	}
	public void setMenuContabilidad(boolean menuContabilidad) {
		this.menuContabilidad = menuContabilidad;
	}
	public boolean isSubMenuMovimientosBanc() {
		return subMenuMovimientosBanc;
	}
	public void setSubMenuMovimientosBanc(boolean subMenuMovimientosBanc) {
		this.subMenuMovimientosBanc = subMenuMovimientosBanc;
	}
	public RequerimientoSeparacionService getRequerimientoSeparacionService() {
		return requerimientoSeparacionService;
	}
	public void setRequerimientoSeparacionService(RequerimientoSeparacionService requerimientoSeparacionService) {
		this.requerimientoSeparacionService = requerimientoSeparacionService;
	}
	public LoteService getLoteService() {
		return loteService;
	}
	public void setLoteService(LoteService loteService) {
		this.loteService = loteService;
	}
	public String getRutaLogo2() {
		return rutaLogo2;
	}
	public void setRutaLogo2(String rutaLogo2) {
		this.rutaLogo2 = rutaLogo2;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public boolean isMenuVentasReporte() {
		return menuVentasReporte;
	}
	public void setMenuVentasReporte(boolean menuVentasReporte) {
		this.menuVentasReporte = menuVentasReporte;
	}
	public boolean isMenuContrato() {
		return menuContrato;
	}
	public void setMenuContrato(boolean menuContrato) {
		this.menuContrato = menuContrato;
	}
	public boolean isSubMenuDocumentoGenerado() {
		return subMenuDocumentoGenerado;
	}
	public void setSubMenuDocumentoGenerado(boolean subMenuDocumentoGenerado) {
		this.subMenuDocumentoGenerado = subMenuDocumentoGenerado;
	}
	public PermisoPerfilService getPermisoPerfilService() {
		return permisoPerfilService;
	}
	public void setPermisoPerfilService(PermisoPerfilService permisoPerfilService) {
		this.permisoPerfilService = permisoPerfilService;
	}
	
	
	
}
