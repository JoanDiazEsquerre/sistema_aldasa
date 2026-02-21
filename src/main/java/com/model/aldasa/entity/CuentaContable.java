package com.model.aldasa.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "cuentacontable")
public class CuentaContable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String cuenta, descripcion;

	
	@ManyToOne
	@JoinColumn(name="idcuentabalance")
	private CuentaBalance idCuentaBalance;
	
	@ManyToOne
	@JoinColumn(name="idcuentacontabledebe")
	private CuentaContable cuentaContableDebe;
	
	@ManyToOne
	@JoinColumn(name="idcuentacontablehaber")
	private CuentaContable cuentaContableHaber;
	
	@ManyToOne
	@JoinColumn(name="idtipocuentacontable")
	private TipoCuentaContable tipoCuentaContable;
	
	@ManyToOne
	@JoinColumn(name="idanalisiscuentacontable")
	private AnalisisCuentaContable analisisCuentaContable;
	
	@ManyToOne
	@JoinColumn(name="idcentrocosto")
	private CentroCosto centroCosto;
	

	private boolean estado;


	
	

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getCuenta() {
		return cuenta;
	}
	public void setCuenta(String cuenta) {
		this.cuenta = cuenta;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public CuentaBalance getIdCuentaBalance() {
		return idCuentaBalance;
	}
	public void setIdCuentaBalance(CuentaBalance idCuentaBalance) {
		this.idCuentaBalance = idCuentaBalance;
	}
	public CuentaContable getCuentaContableDebe() {
		return cuentaContableDebe;
	}
	public void setCuentaContableDebe(CuentaContable cuentaContableDebe) {
		this.cuentaContableDebe = cuentaContableDebe;
	}
	public CuentaContable getCuentaContableHaber() {
		return cuentaContableHaber;
	}
	public void setCuentaContableHaber(CuentaContable cuentaContableHaber) {
		this.cuentaContableHaber = cuentaContableHaber;
	}
	public TipoCuentaContable getTipoCuentaContable() {
		return tipoCuentaContable;
	}
	public void setTipoCuentaContable(TipoCuentaContable tipoCuentaContable) {
		this.tipoCuentaContable = tipoCuentaContable;
	}
	public AnalisisCuentaContable getAnalisisCuentaContable() {
		return analisisCuentaContable;
	}
	public void setAnalisisCuentaContable(AnalisisCuentaContable analisisCuentaContable) {
		this.analisisCuentaContable = analisisCuentaContable;
	}
	public CentroCosto getCentroCosto() {
		return centroCosto;
	}
	public void setCentroCosto(CentroCosto centroCosto) {
		this.centroCosto = centroCosto;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	
}
