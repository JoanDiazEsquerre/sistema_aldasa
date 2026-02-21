package com.model.aldasa.util;

public enum EstadoDocumentoGenerado {
	
	PENDIENTE("Pendiente"),GESTIONADO("Gestionado"), ACTIVO("Activo"),ANULADO("Anulado"),;
	
	private String name;
	
	private EstadoDocumentoGenerado(String name) {
		this.name=name;
	}
	
	public String getName() {
		return name;
	}
}
