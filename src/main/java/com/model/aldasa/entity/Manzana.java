package com.model.aldasa.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "manzana")
public class Manzana {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String name;
	private boolean status;
	
	
	private transient int terminados, alDia, disponibles, atrasados1, atrasados2, atrasados3, resueltos;
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public boolean isStatus() {
		return status;
	}
	public void setStatus(boolean status) {
		this.status = status;
	}
	public int getTerminados() {
		return terminados;
	}
	public void setTerminados(int terminados) {
		this.terminados = terminados;
	}
	public int getAlDia() {
		return alDia;
	}
	public void setAlDia(int alDia) {
		this.alDia = alDia;
	}
	public int getDisponibles() {
		return disponibles;
	}
	public void setDisponibles(int disponibles) {
		this.disponibles = disponibles;
	}
	public int getAtrasados1() {
		return atrasados1;
	}
	public void setAtrasados1(int atrasados1) {
		this.atrasados1 = atrasados1;
	}
	public int getAtrasados2() {
		return atrasados2;
	}
	public void setAtrasados2(int atrasados2) {
		this.atrasados2 = atrasados2;
	}
	public int getAtrasados3() {
		return atrasados3;
	}
	public void setAtrasados3(int atrasados3) {
		this.atrasados3 = atrasados3;
	}
	public int getResueltos() {
		return resueltos;
	}
	public void setResueltos(int resueltos) {
		this.resueltos = resueltos;
	}
	
	
	
	@Override
    public boolean equals(Object other) {
        return (other instanceof Manzana) && (id != null)
            ? id.equals(((Manzana) other).id)
            : (other == this);
    }

   @Override
    public int hashCode() {
        return (id != null)
            ? (this.getClass().hashCode() + id.hashCode())
            : super.hashCode();
    }
}
