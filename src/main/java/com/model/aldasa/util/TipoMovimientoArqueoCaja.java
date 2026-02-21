package com.model.aldasa.util;

public enum TipoMovimientoArqueoCaja {
	
	INGRESO("INGRESO"),GASTO("GASTO"), EFECTIVO_TRANSITO("EFECTIVO TRANSITO"), VALE_PENDIENTE("VALE PENDIENTE");
	
	private String name;
	
	private TipoMovimientoArqueoCaja(String name) {
		this.name=name;
	}
	
	public String getName() {
		return name;
	}
}
