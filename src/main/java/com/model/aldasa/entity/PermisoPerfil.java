package com.model.aldasa.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "permisoperfil")
public class PermisoPerfil {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	@JoinColumn(name="idperfil")
	private Profile perfil;

	@ManyToOne
	@JoinColumn(name="idmodulosistema")
	private ModuloSistema moduloSistema;
	
	private boolean estado;

	
	
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Profile getPerfil() {
		return perfil;
	}
	public void setPerfil(Profile perfil) {
		this.perfil = perfil;
	}
	public ModuloSistema getModuloSistema() {
		return moduloSistema;
	}
	public void setModuloSistema(ModuloSistema moduloSistema) {
		this.moduloSistema = moduloSistema;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	@Override
    public boolean equals(Object other) {
        return (other instanceof PermisoPerfil) && (id != null)
            ? id.equals(((PermisoPerfil) other).id)
            : (other == this);
    }

   @Override
    public int hashCode() {
        return (id != null)
            ? (this.getClass().hashCode() + id.hashCode())
            : super.hashCode();
    }
}
