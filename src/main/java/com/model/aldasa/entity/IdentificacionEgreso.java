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
@Table(name = "identificacionegreso")
public class IdentificacionEgreso {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name="iddetallemovimientobancario")
	private DetalleMovimientoBancario detalleMovimientoBancario;
	
	@ManyToOne
	@JoinColumn(name="idrequerimientocompra")
	private RequerimientoCompra requerimientoCompra;
	
	private BigDecimal monto;
	
	private boolean estado;

	
	
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public DetalleMovimientoBancario getDetalleMovimientoBancario() {
		return detalleMovimientoBancario;
	}
	public void setDetalleMovimientoBancario(DetalleMovimientoBancario detalleMovimientoBancario) {
		this.detalleMovimientoBancario = detalleMovimientoBancario;
	}
	public RequerimientoCompra getRequerimientoCompra() {
		return requerimientoCompra;
	}
	public void setRequerimientoCompra(RequerimientoCompra requerimientoCompra) {
		this.requerimientoCompra = requerimientoCompra;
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
