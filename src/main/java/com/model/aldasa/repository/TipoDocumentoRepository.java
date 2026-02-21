package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.TipoDocumento;

public interface TipoDocumentoRepository extends PagingAndSortingRepository<TipoDocumento, Integer>{

	List<TipoDocumento> findByEstadoOrderByCodigo(boolean estado);
	List<TipoDocumento> findByEstadoAndCodigoIn(boolean estado, List<String> codigo);
}
