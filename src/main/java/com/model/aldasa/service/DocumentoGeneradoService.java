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

public interface DocumentoGeneradoService {

	Optional<DocumentoGenerado> findById(Integer id);
	DocumentoGenerado save(DocumentoGenerado entity, List<Contrato> lstContrato);
	DocumentoGenerado save(DocumentoGenerado entity);
	void delete(DocumentoGenerado entity);
	
	   
	DocumentoGenerado findByNumeroAndEstadoInAndSucursal(String numero, List<String> lstEstado, Sucursal sucursal);
  
	Page<DocumentoGenerado> findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(Sucursal sucursal, String estado, char tipo, String numero, String username, String cliente , String dni, Pageable pageable);

	
}
