package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.DetalleDocumentoCompra;
import com.model.aldasa.entity.DocumentoCompra;
import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.Proveedor;
import com.model.aldasa.entity.TipoDocumento;
import com.model.aldasa.entity.Usuario;

public interface DocumentoCompraService {

	Optional<DocumentoCompra> findById(Integer id);
	DocumentoCompra save(DocumentoCompra entity);
	DocumentoCompra save(DocumentoCompra entity, List<DetalleDocumentoCompra> lstDetalle);
	void delete(DocumentoCompra entity);
	
	DocumentoCompra findByEstadoAndTipoDocumentoAndDocumentoCompraRef(boolean estado, TipoDocumento tipoDocumento, DocumentoCompra documentoCompraRef);
	
	List<DocumentoCompra> findByEstadoAndFechaEmisionBetweenAndSucursalEmpresa(boolean estado, Date fechaIni, Date fechaFin, Empresa empresa);

	Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndTipoDocumento(boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero, TipoDocumento tipoDocumento, Pageable pageable);

	Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLike(boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero, Pageable pageable);
	
	Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndProveedor(boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero, Proveedor proveedor, Pageable pageable);
	
}
