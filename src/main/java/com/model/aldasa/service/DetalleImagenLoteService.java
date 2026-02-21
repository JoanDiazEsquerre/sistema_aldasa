package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.DetalleImagenLote;
import com.model.aldasa.entity.Imagen;
import com.model.aldasa.entity.Lote;

public interface DetalleImagenLoteService {

	Optional<DetalleImagenLote> findById(Integer id);
	DetalleImagenLote save(DetalleImagenLote entity);
	void delete(DetalleImagenLote entity);
	
	
	DetalleImagenLote findByEstadoAndImagenAndLote(boolean estado, Imagen imagen, Lote lote);
	DetalleImagenLote findByImagenAndLoteAndEstado(Imagen imagen, Lote lote, boolean estado);
	
	List<DetalleImagenLote> findByEstadoAndImagen(boolean estado, Imagen imagen);
	List<DetalleImagenLote> findByEstadoAndLoteAndImagenEstado(boolean estado, Lote lote, boolean estadoImagen); 

}
