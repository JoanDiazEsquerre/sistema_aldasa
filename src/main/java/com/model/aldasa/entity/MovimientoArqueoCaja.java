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
@Table(name = "movimientoarqueocaja")
public class MovimientoArqueoCaja {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name="idarqueocaja")
	private ArqueoCaja arqueoCaja;
	
	private String tipo, descripcion, documento, numero;
	
	private Date fecha;
	
	@ManyToOne
	@JoinColumn(name="idpersonresponsable")
	private Person personResponsable;
	
	private BigDecimal monto;
	

	private boolean estado;


	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public ArqueoCaja getArqueoCaja() {
		return arqueoCaja;
	}
	public void setArqueoCaja(ArqueoCaja arqueoCaja) {
		this.arqueoCaja = arqueoCaja;
	}
	public String getTipo() {
		return tipo;
	}
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public String getDocumento() {
		return documento;
	}
	public void setDocumento(String documento) {
		this.documento = documento;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public Date getFecha() {
		return fecha;
	}
	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}
	public Person getPersonResponsable() {
		return personResponsable;
	}
	public void setPersonResponsable(Person personResponsable) {
		this.personResponsable = personResponsable;
	}
	public BigDecimal getMonto() {
		return monto;
	}
	public void setMonto(BigDecimal monto) {
		this.monto = monto;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	

	
	
	
}
