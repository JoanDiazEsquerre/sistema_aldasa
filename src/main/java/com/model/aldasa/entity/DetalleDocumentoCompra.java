package com.model.aldasa.entity;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "detalledocumentocompra")
public class DetalleDocumentoCompra{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name="iddocumentocompra")
	private DocumentoCompra documentoCompra;
	
	private String descripcion;
	
	private BigDecimal cantidad, total;
	
	@Column(name="valorunitario")
	private BigDecimal valorUnitario;

	@Column(name="preciounitario")
	private BigDecimal precioUnitario;
	
	@Column(name="importeventasinigv")
	private BigDecimal importeVentaSinIgv;
	
	private boolean estado;
	
	@Column(name="tipooperacion")
	private String tipoOperacion;

	
	
	

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public DocumentoCompra getDocumentoCompra() {
		return documentoCompra;
	}
	public void setDocumentoCompra(DocumentoCompra documentoCompra) {
		this.documentoCompra = documentoCompra;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public BigDecimal getCantidad() {
		return cantidad;
	}
	public void setCantidad(BigDecimal cantidad) {
		this.cantidad = cantidad;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public BigDecimal getValorUnitario() {
		return valorUnitario;
	}
	public void setValorUnitario(BigDecimal valorUnitario) {
		this.valorUnitario = valorUnitario;
	}
	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}
	public void setPrecioUnitario(BigDecimal precioUnitario) {
		this.precioUnitario = precioUnitario;
	}
	public BigDecimal getImporteVentaSinIgv() {
		return importeVentaSinIgv;
	}
	public void setImporteVentaSinIgv(BigDecimal importeVentaSinIgv) {
		this.importeVentaSinIgv = importeVentaSinIgv;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	public String getTipoOperacion() {
		return tipoOperacion;
	}
	public void setTipoOperacion(String tipoOperacion) {
		this.tipoOperacion = tipoOperacion;
	}
	
	
	
	
}
