package com.model.aldasa.service;

import java.util.List;
import java.util.Optional;

import com.model.aldasa.entity.CorrelativoDocumento;

public interface CorrelativoDocumentoService {
	
	Optional<CorrelativoDocumento> findById(Integer id);
	CorrelativoDocumento save(CorrelativoDocumento entity);
	void delete(CorrelativoDocumento entity);
	

}
