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
@Table(name = "detallerequerimientocompra")
public class DetalleRequerimientoCompra {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name="idrequerimientocompra")
	private RequerimientoCompra requerimientoCompra;
	
	private BigDecimal monto;
	
	private String descripcion;
	
	private boolean estado;

	@ManyToOne
	@JoinColumn(name="idcategoriacompra")
	private CategoriaCompra categoriaCompra;
	

	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public RequerimientoCompra getRequerimientoCompra() {
		return requerimientoCompra;
	}
	public void setRequerimientoCompra(RequerimientoCompra requerimientoCompra) {
		this.requerimientoCompra = requerimientoCompra;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	public BigDecimal getMonto() {
		return monto;
	}
	public void setMonto(BigDecimal monto) {
		this.monto = monto;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public CategoriaCompra getCategoriaCompra() {
		return categoriaCompra;
	}
	public void setCategoriaCompra(CategoriaCompra categoriaCompra) {
		this.categoriaCompra = categoriaCompra;
	}
	

	
	
}
