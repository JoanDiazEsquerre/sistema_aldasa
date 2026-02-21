package com.model.aldasa.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model.aldasa.entity.CorrelativoDocumento;
import com.model.aldasa.repository.CorrelativoDocumentoRepository;
import com.model.aldasa.service.CorrelativoDocumentoService;

@Service("correlativoDocumentoService")
public class CorrelativoDocumentoServiceImpl implements CorrelativoDocumentoService{

	@Autowired
	private CorrelativoDocumentoRepository correlativoDocumentoRepository;

	@Override
	public Optional<CorrelativoDocumento> findById(Integer id) {
		// TODO Auto-generated method stub
		return correlativoDocumentoRepository.findById(id);
	}

	@Override
	public CorrelativoDocumento save(CorrelativoDocumento entity) {
		// TODO Auto-generated method stub
		return correlativoDocumentoRepository.save(entity);
	}

	@Override
	public void delete(CorrelativoDocumento entity) {
		// TODO Auto-generated method stub
		correlativoDocumentoRepository.delete(entity);
	}

	

}
