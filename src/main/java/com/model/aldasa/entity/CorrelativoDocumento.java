package com.model.aldasa.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "correlativodocumento")
public class CorrelativoDocumento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
		
	@Column(name = "numeroresolucion")
	private int numeroResolucion;
	
	@Column(name = "numeronoadeudo")
	private int numeroNoAdeudo;


	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public int getNumeroResolucion() {
		return numeroResolucion;
	}
	public void setNumeroResolucion(int numeroResolucion) {
		this.numeroResolucion = numeroResolucion;
	}
	public int getNumeroNoAdeudo() {
		return numeroNoAdeudo;
	}
	public void setNumeroNoAdeudo(int numeroNoAdeudo) {
		this.numeroNoAdeudo = numeroNoAdeudo;
	}
	
	
	
}
