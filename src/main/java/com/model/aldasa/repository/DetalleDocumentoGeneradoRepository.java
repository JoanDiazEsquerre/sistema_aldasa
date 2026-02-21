package com.model.aldasa.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.DocumentoGenerado;
import com.model.aldasa.entity.DetalleDocumentoGenerado;
import com.model.aldasa.entity.Sucursal;

public interface DetalleDocumentoGeneradoRepository extends JpaRepository<DetalleDocumentoGenerado, Integer> {

	DetalleDocumentoGenerado findByContratoAndEstado(Contrato numero, boolean lstEstado);
	
	List<DetalleDocumentoGenerado> findByDocumentoGenerado(DocumentoGenerado documentoGenerado);
}
