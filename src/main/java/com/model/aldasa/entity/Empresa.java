package com.model.aldasa.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "empresa")
public class Empresa {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String nombre;
	
	private boolean estado;
	
	@Column(name="rutavoucher")
	private String rutaVoucher;

	@Column(name="rutadocumentoventa")
	private String rutaDocumentoVenta;
	
	@Column(name="rutaplantillaventa")
	private String rutaPlantillaVenta;
	
	@Column(name="rutaarchivocontrato")
	private String rutaArchivoContrato;


	@Column(name="rutafe")
	private String rutaFe;
	
	@Column(name="tokenfe")
	private String tokenFe;
	
	@Column(name="numeropartida")
	private String numeroPartida;
	
	@Column(name="codigonoadeudo")
	private String codigoNoAdeudo;
	
	@Column(name="correlativonoadeudo")
	private int correlativoNoAdeudo;
	
	@Column(name="correlativoresolucion")
	private int correlativoResolucion;
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	public String getRutaVoucher() {
		return rutaVoucher;
	}
	public void setRutaVoucher(String rutaVoucher) {
		this.rutaVoucher = rutaVoucher;
	}
	public String getRutaDocumentoVenta() {
		return rutaDocumentoVenta;
	}
	public void setRutaDocumentoVenta(String rutaDocumentoVenta) {
		this.rutaDocumentoVenta = rutaDocumentoVenta;
	}
	public String getRutaFe() {
		return rutaFe;
	}
	public void setRutaFe(String rutaFe) {
		this.rutaFe = rutaFe;
	}
	public String getTokenFe() {
		return tokenFe;
	}
	public void setTokenFe(String tokenFe) {
		this.tokenFe = tokenFe;
	}
	public String getRutaPlantillaVenta() {
		return rutaPlantillaVenta;
	}
	public void setRutaPlantillaVenta(String rutaPlantillaVenta) {
		this.rutaPlantillaVenta = rutaPlantillaVenta;
	}
	public String getRutaArchivoContrato() {
		return rutaArchivoContrato;
	}
	public void setRutaArchivoContrato(String rutaArchivoContrato) {
		this.rutaArchivoContrato = rutaArchivoContrato;
	}
	public String getNumeroPartida() {
		return numeroPartida;
	}
	public void setNumeroPartida(String numeroPartida) {
		this.numeroPartida = numeroPartida;
	}
	public String getCodigoNoAdeudo() {
		return codigoNoAdeudo;
	}
	public void setCodigoNoAdeudo(String codigoNoAdeudo) {
		this.codigoNoAdeudo = codigoNoAdeudo;
	}
	public int getCorrelativoNoAdeudo() {
		return correlativoNoAdeudo;
	}
	public void setCorrelativoNoAdeudo(int correlativoNoAdeudo) {
		this.correlativoNoAdeudo = correlativoNoAdeudo;
	}
	public int getCorrelativoResolucion() {
		return correlativoResolucion;
	}
	public void setCorrelativoResolucion(int correlativoResolucion) {
		this.correlativoResolucion = correlativoResolucion;
	}
	
	

}
