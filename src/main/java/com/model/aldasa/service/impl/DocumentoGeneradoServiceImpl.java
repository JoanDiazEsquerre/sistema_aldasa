package com.model.aldasa.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.DocumentoGenerado;
import com.model.aldasa.entity.DetalleCaja;
import com.model.aldasa.entity.DetalleDocumentoGenerado;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.repository.CajaRepository;
import com.model.aldasa.repository.DocumentoGeneradoRepository;
import com.model.aldasa.repository.DetalleCajaRepository;
import com.model.aldasa.repository.DetalleDocumentoGeneradoRepository;
import com.model.aldasa.service.CajaService;
import com.model.aldasa.service.DocumentoGeneradoService;

@Service("documentoGeneradoService")
public class DocumentoGeneradoServiceImpl implements DocumentoGeneradoService {

	@Autowired
	private  DocumentoGeneradoRepository documentoGeneradoRepository;
	
	@Autowired
	private  DetalleDocumentoGeneradoRepository detalleDocumentoGeneradoRepository;

	@Override
	public Optional<DocumentoGenerado> findById(Integer id) {
		// TODO Auto-generated method stub
		return documentoGeneradoRepository.findById(id);
	}

	@Transactional
	@Override
	public DocumentoGenerado save(DocumentoGenerado entity, List<Contrato> lstContrato) {
		documentoGeneradoRepository.save(entity);
		
		for(Contrato c : lstContrato) {
			DetalleDocumentoGenerado detalle = new DetalleDocumentoGenerado();
			detalle.setDocumentoGenerado(entity);
			detalle.setContrato(c);
			detalle.setEstado(true);
			detalleDocumentoGeneradoRepository.save(detalle);
		}
		
		return entity;
	}

	@Override
	public DocumentoGenerado save(DocumentoGenerado entity) {
		// TODO Auto-generated method stub
		return documentoGeneradoRepository.save(entity);
	}

	@Override
	public void delete(DocumentoGenerado entity) {
		// TODO Auto-generated method stub
		documentoGeneradoRepository.delete(entity);
	}

	@Override
	public DocumentoGenerado findByNumeroAndEstadoInAndSucursal(String numero, List<String> lstEstado, Sucursal sucursal) {
		// TODO Auto-generated method stub
		return documentoGeneradoRepository.findByNumeroAndEstadoInAndSucursal(numero, lstEstado, sucursal);
	}

	@Override
	public Page<DocumentoGenerado> findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(
			Sucursal sucursal, String estado, char tipo, String numero, String username, String cliente, String dni,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return documentoGeneradoRepository.findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(sucursal, estado, tipo, numero, username, cliente, dni, pageable);
	}


	
	
}
