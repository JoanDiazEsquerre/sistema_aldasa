package com.model.aldasa.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


@Entity
@Table(name = "inventariobienes")
public class InventarioBienes {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String codigo;
	
	@ManyToOne
	@JoinColumn(name="idempleadoresponsable")
	private Empleado empleadoResponsable;
	
	@ManyToOne
	@JoinColumn(name="idarea")
	private Area area;
	
	@ManyToOne
	@JoinColumn(name="idcategoriainventario")
	private CategoriaInventario categoriaInventario;
	
	private String marca;
	private String modelo;
	private String serie;
	private String color;
	private String observacion;
	
	@Column(name="estadoproducto")
	private String estadoProducto;
	
	private boolean estado;
	
	@ManyToOne
	@JoinColumn(name="idusarioregistro")
	private Usuario usuarioRegistro;
	
	@Column(name="fecharegistro")
	private Date fechaRegistro;
	
	@ManyToOne
	@JoinColumn(name="idusuarioinventario")
	private Usuario usuarioInventario;
	
	@Column(name="fechainventario")
	private Date fechaInventario;
	
	@ManyToOne
	@JoinColumn(name="idusuarioinventarioanterior")
	private Usuario usuarioInventarioAnterior;
	
	@Column(name="fechainventarioanterior")
	private Date fechaInventarioAnterior;

	private boolean confirmacion;

	private String ubicacion;
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getCodigo() {
		return codigo;
	}
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	public Empleado getEmpleadoResponsable() {
		return empleadoResponsable;
	}
	public void setEmpleadoResponsable(Empleado empleadoResponsable) {
		this.empleadoResponsable = empleadoResponsable;
	}
	public Area getArea() {
		return area;
	}
	public void setArea(Area area) {
		this.area = area;
	}
	public CategoriaInventario getCategoriaInventario() {
		return categoriaInventario;
	}
	public void setCategoriaInventario(CategoriaInventario categoriaInventario) {
		this.categoriaInventario = categoriaInventario;
	}
	public String getMarca() {
		return marca;
	}
	public void setMarca(String marca) {
		this.marca = marca;
	}
	public String getModelo() {
		return modelo;
	}
	public void setModelo(String modelo) {
		this.modelo = modelo;
	}
	public String getSerie() {
		return serie;
	}
	public void setSerie(String serie) {
		this.serie = serie;
	}
	public String getColor() {
		return color;
	}
	public void setColor(String color) {
		this.color = color;
	}
	public String getObservacion() {
		return observacion;
	}
	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}
	public String getEstadoProducto() {
		return estadoProducto;
	}
	public void setEstadoProducto(String estadoProducto) {
		this.estadoProducto = estadoProducto;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	public Usuario getUsuarioRegistro() {
		return usuarioRegistro;
	}
	public void setUsuarioRegistro(Usuario usuarioRegistro) {
		this.usuarioRegistro = usuarioRegistro;
	}
	public Date getFechaRegistro() {
		return fechaRegistro;
	}
	public void setFechaRegistro(Date fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}
	public Usuario getUsuarioInventario() {
		return usuarioInventario;
	}
	public void setUsuarioInventario(Usuario usuarioInventario) {
		this.usuarioInventario = usuarioInventario;
	}
	public Date getFechaInventario() {
		return fechaInventario;
	}
	public void setFechaInventario(Date fechaInventario) {
		this.fechaInventario = fechaInventario;
	}
	public Usuario getUsuarioInventarioAnterior() {
		return usuarioInventarioAnterior;
	}
	public void setUsuarioInventarioAnterior(Usuario usuarioInventarioAnterior) {
		this.usuarioInventarioAnterior = usuarioInventarioAnterior;
	}
	public Date getFechaInventarioAnterior() {
		return fechaInventarioAnterior;
	}
	public void setFechaInventarioAnterior(Date fechaInventarioAnterior) {
		this.fechaInventarioAnterior = fechaInventarioAnterior;
	}
	public boolean isConfirmacion() {
		return confirmacion;
	}
	public void setConfirmacion(boolean confirmacion) {
		this.confirmacion = confirmacion;
	}
	public String getUbicacion() {
		return ubicacion;
	}
	public void setUbicacion(String ubicacion) {
		this.ubicacion = ubicacion;
	}

}
