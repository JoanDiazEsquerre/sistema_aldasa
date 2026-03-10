package com.model.aldasa.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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
import com.model.aldasa.service.DetalleDocumentoGeneradoService;

@Service("detalleDocumentoGeneradoService")
public class DetalleDocumentoGeneradoServiceImpl implements DetalleDocumentoGeneradoService {

	@Autowired
	private  DetalleDocumentoGeneradoRepository detalleCartaNotarialRepository;

	@Override
	public Optional<DetalleDocumentoGenerado> findById(Integer id) {
		// TODO Auto-generated method stub
		return detalleCartaNotarialRepository.findById(id);
	}

	@Override
	public DetalleDocumentoGenerado save(DetalleDocumentoGenerado entity) {
		// TODO Auto-generated method stub
		return detalleCartaNotarialRepository.save(entity);
	}

	@Override
	public void delete(DetalleDocumentoGenerado entity) {
		// TODO Auto-generated method stub
		detalleCartaNotarialRepository.delete(entity);
	}

	@Override
	public List<DetalleDocumentoGenerado> findByDocumentoGenerado(DocumentoGenerado documentoGenerado) {
		// TODO Auto-generated method stub
		return detalleCartaNotarialRepository.findByDocumentoGenerado(documentoGenerado);
	}

	@Override
	public List<DetalleDocumentoGenerado> findByContratoAndEstadoAndDocumentoGeneradoTipoAndDocumentoGeneradoEstadoIn(
			Contrato contrato, boolean estado, char tipo, List<String> lstEstadosDocGen) {
		// TODO Auto-generated method stub
		return detalleCartaNotarialRepository.findByContratoAndEstadoAndDocumentoGeneradoTipoAndDocumentoGeneradoEstadoIn(contrato, estado, tipo, lstEstadosDocGen);
	}


	
}
