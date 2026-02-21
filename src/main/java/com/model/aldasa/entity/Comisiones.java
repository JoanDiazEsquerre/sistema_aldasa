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
@Table(name = "comisiones")
public class Comisiones {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
    @JoinColumn(name="idpersonaasesor")
    private Person personaAsesor;
	
	@ManyToOne
    @JoinColumn(name="idmetasupervisor")
    private MetaSupervisor metaSupervisor;
	
	@Column(name="bono")
	private BigDecimal bono;
	
	@Column(name="bonoextraordinario")
	private BigDecimal bonoExtraordinario;
	
	private boolean estado;
	
	
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Person getPersonaAsesor() {
		return personaAsesor;
	}
	public void setPersonaAsesor(Person personaAsesor) {
		this.personaAsesor = personaAsesor;
	}
	public MetaSupervisor getMetaSupervisor() {
		return metaSupervisor;
	}
	public void setMetaSupervisor(MetaSupervisor metaSupervisor) {
		this.metaSupervisor = metaSupervisor;
	}
	public BigDecimal getBono() {
		return bono;
	}
	public void setBono(BigDecimal bono) {
		this.bono = bono;
	}
	public BigDecimal getBonoExtraordinario() {
		return bonoExtraordinario;
	}
	public void setBonoExtraordinario(BigDecimal bonoExtraordinario) {
		this.bonoExtraordinario = bonoExtraordinario;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	
	
}
