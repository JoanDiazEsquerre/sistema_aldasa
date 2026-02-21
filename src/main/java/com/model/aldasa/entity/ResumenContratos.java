package com.model.aldasa.entity;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

public class ResumenContratos {
	
	private String nombreProyecto;
	private int totalLotes, totalTerminados, totalDisponibles, totalAlDia, totalAtrasados2a5, totalAtrasados6a9, totalAtrasados10aMas;
	private BigDecimal totalDeuda;
	private double porcTerminado, porcDisponible, porcAlDia, porc2a5, porc6a9, porc10aMas; 
	
	
	
	public int getTotalLotes() {
		return totalLotes;
	}
	public void setTotalLotes(int totalLotes) {
		this.totalLotes = totalLotes;
	}
	public int getTotalTerminados() {
		return totalTerminados;
	}
	public void setTotalTerminados(int totalTerminados) {
		this.totalTerminados = totalTerminados;
	}
	public int getTotalDisponibles() {
		return totalDisponibles;
	}
	public void setTotalDisponibles(int totalDisponibles) {
		this.totalDisponibles = totalDisponibles;
	}
	public int getTotalAlDia() {
		return totalAlDia;
	}
	public void setTotalAlDia(int totalAlDia) {
		this.totalAlDia = totalAlDia;
	}
	public int getTotalAtrasados2a5() {
		return totalAtrasados2a5;
	}
	public void setTotalAtrasados2a5(int totalAtrasados2a5) {
		this.totalAtrasados2a5 = totalAtrasados2a5;
	}
	public int getTotalAtrasados6a9() {
		return totalAtrasados6a9;
	}
	public void setTotalAtrasados6a9(int totalAtrasados6a9) {
		this.totalAtrasados6a9 = totalAtrasados6a9;
	}
	public int getTotalAtrasados10aMas() {
		return totalAtrasados10aMas;
	}
	public void setTotalAtrasados10aMas(int totalAtrasados10aMas) {
		this.totalAtrasados10aMas = totalAtrasados10aMas;
	}
	public BigDecimal getTotalDeuda() {
		return totalDeuda;
	}
	public void setTotalDeuda(BigDecimal totalDeuda) {
		this.totalDeuda = totalDeuda;
	}
	public double getPorcTerminado() {
		return porcTerminado;
	}
	public void setPorcTerminado(double porcTerminado) {
		this.porcTerminado = porcTerminado;
	}
	public double getPorcDisponible() {
		return porcDisponible;
	}
	public void setPorcDisponible(double porcDisponible) {
		this.porcDisponible = porcDisponible;
	}
	public double getPorcAlDia() {
		return porcAlDia;
	}
	public void setPorcAlDia(double porcAlDia) {
		this.porcAlDia = porcAlDia;
	}
	public double getPorc2a5() {
		return porc2a5;
	}
	public void setPorc2a5(double porc2a5) {
		this.porc2a5 = porc2a5;
	}
	public double getPorc6a9() {
		return porc6a9;
	}
	public void setPorc6a9(double porc6a9) {
		this.porc6a9 = porc6a9;
	}
	public double getPorc10aMas() {
		return porc10aMas;
	}
	public void setPorc10aMas(double porc10aMas) {
		this.porc10aMas = porc10aMas;
	}
	public String getNombreProyecto() {
		return nombreProyecto;
	}
	public void setNombreProyecto(String nombreProyecto) {
		this.nombreProyecto = nombreProyecto;
	}
	
	
	
	
	

}
