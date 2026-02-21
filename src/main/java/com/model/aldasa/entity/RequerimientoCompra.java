package com.model.aldasa.entity;

import java.math.BigDecimal;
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
@Table(name = "requerimientocompra")
public class RequerimientoCompra {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String estado, numero;
	
	@ManyToOne
	@JoinColumn(name="idusuario")
	private Usuario usuario;
	
	@Column(name="fecharegistro")
	private Date fechaRegistro;
	
	private String observacion;
	
	private String tipo;
	
	private BigDecimal total;
	
	@ManyToOne
	@JoinColumn(name="idusuarioaprueba")
	private Usuario usuarioAprueba;
	
	@ManyToOne
	@JoinColumn(name="idusuariorechaza")
	private Usuario usuarioRechaza;
	
	@Column(name="fechaaprueba")
	private Date fechaAprueba;
	
	@Column(name="fecharechaza")
	private Date fechaRechaza;

	@ManyToOne
	@JoinColumn(name="idpersonasesor")
	private Person personaAsesor;
	
	@ManyToOne
	@JoinColumn(name="idpersonsupervisor")
	private Person personaSupervisor;
	
	@ManyToOne
	@JoinColumn(name="idcliente")
	private Cliente cliente;
	
	
	@ManyToOne
	@JoinColumn(name="idrequerimientoseparacion")
	private RequerimientoSeparacion requerimientoSeparacion;
	
	@Column(name="confirmaridentificacion")
	private boolean confirmarIdentificacion;
	
	@ManyToOne
	@JoinColumn(name="idusuarioconfirmar")
	private Usuario usuarioConfirmar;
	
	@Column(name="fechaconfirmar")
	private Date fechaConfirmar;
	
	@ManyToOne
	@JoinColumn(name="idarea")
	private Area area;
	
	@ManyToOne
	@JoinColumn(name="idsucursal")
	private Sucursal sucursal;
	
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public Usuario getUsuario() {
		return usuario;
	}
	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
	public Date getFechaRegistro() {
		return fechaRegistro;
	}
	public void setFechaRegistro(Date fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}
	public String getObservacion() {
		return observacion;
	}
	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public Usuario getUsuarioRechaza() {
		return usuarioRechaza;
	}
	public void setUsuarioRechaza(Usuario usuarioRechaza) {
		this.usuarioRechaza = usuarioRechaza;
	}
	public Usuario getUsuarioAprueba() {
		return usuarioAprueba;
	}
	public void setUsuarioAprueba(Usuario usuarioAprueba) {
		this.usuarioAprueba = usuarioAprueba;
	}
	public Date getFechaAprueba() {
		return fechaAprueba;
	}
	public void setFechaAprueba(Date fechaAprueba) {
		this.fechaAprueba = fechaAprueba;
	}
	public Date getFechaRechaza() {
		return fechaRechaza;
	}
	public void setFechaRechaza(Date fechaRechaza) {
		this.fechaRechaza = fechaRechaza;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public Person getPersonaAsesor() {
		return personaAsesor;
	}
	public void setPersonaAsesor(Person personaAsesor) {
		this.personaAsesor = personaAsesor;
	}
	public Person getPersonaSupervisor() {
		return personaSupervisor;
	}
	public void setPersonaSupervisor(Person personaSupervisor) {
		this.personaSupervisor = personaSupervisor;
	}
	public Cliente getCliente() {
		return cliente;
	}
	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}
	public RequerimientoSeparacion getRequerimientoSeparacion() {
		return requerimientoSeparacion;
	}
	public void setRequerimientoSeparacion(RequerimientoSeparacion requerimientoSeparacion) {
		this.requerimientoSeparacion = requerimientoSeparacion;
	}
	public String getTipo() {
		return tipo;
	}
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
	public boolean isConfirmarIdentificacion() {
		return confirmarIdentificacion;
	}
	public void setConfirmarIdentificacion(boolean confirmarIdentificacion) {
		this.confirmarIdentificacion = confirmarIdentificacion;
	}
	public Usuario getUsuarioConfirmar() {
		return usuarioConfirmar;
	}
	public void setUsuarioConfirmar(Usuario usuarioConfirmar) {
		this.usuarioConfirmar = usuarioConfirmar;
	}
	public Date getFechaConfirmar() {
		return fechaConfirmar;
	}
	public void setFechaConfirmar(Date fechaConfirmar) {
		this.fechaConfirmar = fechaConfirmar;
	}
	public Area getArea() {
		return area;
	}
	public void setArea(Area area) {
		this.area = area;
	}
	public Sucursal getSucursal() {
		return sucursal;
	}
	public void setSucursal(Sucursal sucursal) {
		this.sucursal = sucursal;
	}
	
}
