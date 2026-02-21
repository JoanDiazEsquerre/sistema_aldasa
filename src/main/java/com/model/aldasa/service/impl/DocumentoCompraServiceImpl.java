package com.model.aldasa.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.DetalleDocumentoCompra;
import com.model.aldasa.entity.DocumentoCompra;
import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.Proveedor;
import com.model.aldasa.entity.TipoDocumento;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.repository.DetalleDocumentoCompraRepository;
import com.model.aldasa.repository.DocumentoCompraRepository;
import com.model.aldasa.service.DocumentoCompraService;

@Service("documentoCompraService")
public class DocumentoCompraServiceImpl implements DocumentoCompraService{
	
	@Autowired
	private DocumentoCompraRepository documentoCompraRepository;
	
	@Autowired
	private DetalleDocumentoCompraRepository detalleDocumentoCompraRepository;

	@Override
	public Optional<DocumentoCompra> findById(Integer id) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.findById(id);
	}

	@Override
	public DocumentoCompra save(DocumentoCompra entity) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.save(entity);
	}

	@Override
	public void delete(DocumentoCompra entity) {
		// TODO Auto-generated method stub
		documentoCompraRepository.delete(entity);
	}

	@Override
	public Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLike(
			boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLike(estado, empresa, razonSocial, ruc, serie, numero, pageable);
	}
	
	@Override
	public Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndProveedor(
			boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero,
			Proveedor proveedor, Pageable pageable) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndProveedor(estado, empresa, razonSocial, ruc, serie, numero, proveedor, pageable);
	}

	@Override
	public DocumentoCompra save(DocumentoCompra entity, List<DetalleDocumentoCompra> lstDetalle) {
		// TODO Auto-generated method stub
		entity.setFechaRegistro(new Date());
		documentoCompraRepository.save(entity);
		
		for(DetalleDocumentoCompra detalle:lstDetalle) {
			detalle.setDocumentoCompra(entity);
			detalleDocumentoCompraRepository.save(detalle);
		}
		
		
		return entity;
	}

	@Override
	public Page<DocumentoCompra> findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndTipoDocumento(
			boolean estado, Empresa empresa, String razonSocial, String ruc, String serie, String numero,
			TipoDocumento tipoDocumento, Pageable pageable) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.findByEstadoAndSucursalEmpresaAndRazonSocialLikeAndRucLikeAndSerieLikeAndNumeroLikeAndTipoDocumento(estado, empresa, razonSocial, ruc, serie, numero, tipoDocumento, pageable);
	}

	@Override
	public List<DocumentoCompra> findByEstadoAndFechaEmisionBetweenAndSucursalEmpresa(boolean estado, Date fechaIni,
			Date fechaFin, Empresa empresa) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.findByEstadoAndFechaEmisionBetweenAndSucursalEmpresa(estado, fechaIni, fechaFin, empresa);
	}

	@Override
	public DocumentoCompra findByEstadoAndTipoDocumentoAndDocumentoCompraRef(boolean estado,
			TipoDocumento tipoDocumento, DocumentoCompra documentoCompraRef) {
		// TODO Auto-generated method stub
		return documentoCompraRepository.findByEstadoAndTipoDocumentoAndDocumentoCompraRef(estado, tipoDocumento, documentoCompraRef);
	}
	
	

	
}
