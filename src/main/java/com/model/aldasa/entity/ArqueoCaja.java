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
@Table(name = "arqueocaja")
public class ArqueoCaja {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name="idcaja")
	private Caja caja;
	
	private String numero, lugar;
	
	@ManyToOne
	@JoinColumn(name="idusuarioauditor")
	private Usuario usuarioAuditor;
	
	@ManyToOne
	@JoinColumn(name="idusuarioresponsable")
	private Usuario usuarioResponsable;
	
	@Column(name = "fechainicio")
	private Date fechaInicio;
	
	@Column(name = "fechafin")
	private Date fechaFin;
	
	@Column(name = "saldoinicial")
	private BigDecimal saldoInicial;
	
	@Column(name = "saldofinal")
	private BigDecimal saldoFinal;
	
	private int billete200, billete100, billete50, billete20, billete10;
	private int moneda5, moneda2, moneda1, moneda050, moneda020, moneda010;
	
	private BigDecimal diferencia;

	private boolean temporal, estado;
	
	

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Caja getCaja() {
		return caja;
	}
	public void setCaja(Caja caja) {
		this.caja = caja;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public String getLugar() {
		return lugar;
	}
	public void setLugar(String lugar) {
		this.lugar = lugar;
	}
	public Usuario getUsuarioAuditor() {
		return usuarioAuditor;
	}
	public void setUsuarioAuditor(Usuario usuarioAuditor) {
		this.usuarioAuditor = usuarioAuditor;
	}
	public Usuario getUsuarioResponsable() {
		return usuarioResponsable;
	}
	public void setUsuarioResponsable(Usuario usuarioResponsable) {
		this.usuarioResponsable = usuarioResponsable;
	}
	public Date getFechaInicio() {
		return fechaInicio;
	}
	public void setFechaInicio(Date fechaInicio) {
		this.fechaInicio = fechaInicio;
	}
	public Date getFechaFin() {
		return fechaFin;
	}
	public void setFechaFin(Date fechaFin) {
		this.fechaFin = fechaFin;
	}
	public BigDecimal getSaldoInicial() {
		return saldoInicial;
	}
	public void setSaldoInicial(BigDecimal saldoInicial) {
		this.saldoInicial = saldoInicial;
	}
	public BigDecimal getSaldoFinal() {
		return saldoFinal;
	}
	public void setSaldoFinal(BigDecimal saldoFinal) {
		this.saldoFinal = saldoFinal;
	}
	public int getBillete200() {
		return billete200;
	}
	public void setBillete200(int billete200) {
		this.billete200 = billete200;
	}
	public int getBillete100() {
		return billete100;
	}
	public void setBillete100(int billete100) {
		this.billete100 = billete100;
	}
	public int getBillete50() {
		return billete50;
	}
	public void setBillete50(int billete50) {
		this.billete50 = billete50;
	}
	public int getBillete20() {
		return billete20;
	}
	public void setBillete20(int billete20) {
		this.billete20 = billete20;
	}
	public int getBillete10() {
		return billete10;
	}
	public void setBillete10(int billete10) {
		this.billete10 = billete10;
	}
	public int getMoneda5() {
		return moneda5;
	}
	public void setMoneda5(int moneda5) {
		this.moneda5 = moneda5;
	}
	public int getMoneda2() {
		return moneda2;
	}
	public void setMoneda2(int moneda2) {
		this.moneda2 = moneda2;
	}
	public int getMoneda1() {
		return moneda1;
	}
	public void setMoneda1(int moneda1) {
		this.moneda1 = moneda1;
	}
	public int getMoneda050() {
		return moneda050;
	}
	public void setMoneda050(int moneda050) {
		this.moneda050 = moneda050;
	}
	public int getMoneda020() {
		return moneda020;
	}
	public void setMoneda020(int moneda020) {
		this.moneda020 = moneda020;
	}
	public int getMoneda010() {
		return moneda010;
	}
	public void setMoneda010(int moneda010) {
		this.moneda010 = moneda010;
	}
	public BigDecimal getDiferencia() {
		return diferencia;
	}
	public void setDiferencia(BigDecimal diferencia) {
		this.diferencia = diferencia;
	}
	public boolean isTemporal() {
		return temporal;
	}
	public void setTemporal(boolean temporal) {
		this.temporal = temporal;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	
	
}
