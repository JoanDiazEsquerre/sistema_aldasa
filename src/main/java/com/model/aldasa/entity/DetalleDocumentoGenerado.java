package com.model.aldasa.entity;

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
@Table(name = "detalledocumentogenerado")
public class DetalleDocumentoGenerado {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
		
	@ManyToOne
	@JoinColumn(name="iddocumentogenerado")
	private DocumentoGenerado documentoGenerado;
	
	@ManyToOne
	@JoinColumn(name="idcontrato")
	private Contrato contrato;
	
	
	private boolean estado;


	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public DocumentoGenerado getDocumentoGenerado() {
		return documentoGenerado;
	}
	public void setDocumentoGenerado(DocumentoGenerado documentoGenerado) {
		this.documentoGenerado = documentoGenerado;
	}
	public Contrato getContrato() {
		return contrato;
	}
	public void setContrato(Contrato contrato) {
		this.contrato = contrato;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	
}
