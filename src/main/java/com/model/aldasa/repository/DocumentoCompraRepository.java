package com.model.aldasa.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.DocumentoCompra;
import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.Proveedor;
import com.model.aldasa.entity.TipoDocumento;

public interface DocumentoCompraRepository  extends JpaRepository<DocumentoCompra, Integer>   {
	
	DocumentoCompra findByEstadoAndTipoDocumentoAndDocumentoCompraRef(boolean estado, TipoDocumento tipoDocumento, DocumentoCompra documentoCompraRef);
	
	List<DocumentoCompra> findByEstadoAndFechaEmisionBetweenAndSucursalEmpresa(boolean estado, Date fechaIni, Date fechaFin, Empresa empresa);
	
	Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndTipoDocumento(boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero, TipoDocumento tipoDocumento, Pageable pageable);

	Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLike(boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero, Pageable pageable);
	
	Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndProveedor(boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero, Proveedor proveedor, Pageable pageable);
	
}
