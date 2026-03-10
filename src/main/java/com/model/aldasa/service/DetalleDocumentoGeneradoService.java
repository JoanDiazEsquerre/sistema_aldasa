package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.DocumentoGenerado;
import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.DetalleDocumentoGenerado;
import com.model.aldasa.entity.Sucursal;

public interface DetalleDocumentoGeneradoService {

	Optional<DetalleDocumentoGenerado> findById(Integer id);
	DetalleDocumentoGenerado save(DetalleDocumentoGenerado entity);
	void delete(DetalleDocumentoGenerado entity);
	
	   
	List<DetalleDocumentoGenerado> findByContratoAndEstadoAndDocumentoGeneradoTipoAndDocumentoGeneradoEstadoIn(Contrato contrato, boolean estado, char tipo, List<String> lstEstadosDocGen);
	
  
	List<DetalleDocumentoGenerado> findByDocumentoGenerado(DocumentoGenerado documentoGenerado);
	
}
