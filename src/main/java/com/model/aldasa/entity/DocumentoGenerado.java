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
@Table(name = "documentogenerado")
public class DocumentoGenerado {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String numero;
	
	private char tipo;
	
	@ManyToOne
	@JoinColumn(name="idpersonventa")
	private Person personVenta;
	
	@ManyToOne
	@JoinColumn(name="idusuario")
	private Usuario usuario;
	
	@Column(name = "fecharegistro")
	private Date fechaRegistro;
	
	private String estado;

	@ManyToOne
	@JoinColumn(name="idsucursal")
	private Sucursal sucursal;

	
	@ManyToOne
	@JoinColumn(name="idusuariogestion")
	private Usuario usuarioGestion;
	
	@Column(name = "fechagestion")
	private Date fechaGestion;
	
	@ManyToOne
	@JoinColumn(name="idusuarioanula")
	private Usuario usuarioAnula;
	
	@Column(name = "fechaanula")
	private Date fechaAnula;
	
	
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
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
	public Sucursal getSucursal() {
		return sucursal;
	}
	public void setSucursal(Sucursal sucursal) {
		this.sucursal = sucursal;
	}
	public char getTipo() {
		return tipo;
	}
	public void setTipo(char tipo) {
		this.tipo = tipo;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public Usuario getUsuarioGestion() {
		return usuarioGestion;
	}
	public void setUsuarioGestion(Usuario usuarioGestion) {
		this.usuarioGestion = usuarioGestion;
	}
	public Date getFechaGestion() {
		return fechaGestion;
	}
	public void setFechaGestion(Date fechaGestion) {
		this.fechaGestion = fechaGestion;
	}
	public Usuario getUsuarioAnula() {
		return usuarioAnula;
	}
	public void setUsuarioAnula(Usuario usuarioAnula) {
		this.usuarioAnula = usuarioAnula;
	}
	public Date getFechaAnula() {
		return fechaAnula;
	}
	public void setFechaAnula(Date fechaAnula) {
		this.fechaAnula = fechaAnula;
	}
	public Person getPersonVenta() {
		return personVenta;
	}
	public void setPersonVenta(Person personVenta) {
		this.personVenta = personVenta;
	}
	
}
