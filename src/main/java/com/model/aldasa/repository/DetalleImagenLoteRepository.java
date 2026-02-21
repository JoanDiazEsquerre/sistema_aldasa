package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.DetalleImagenLote;
import com.model.aldasa.entity.Imagen;
import com.model.aldasa.entity.Lote;

public interface DetalleImagenLoteRepository extends JpaRepository<DetalleImagenLote, Integer>{
	
	DetalleImagenLote findByEstadoAndImagenAndLote(boolean estado, Imagen imagen, Lote lote);
	DetalleImagenLote findByImagenAndLoteAndEstado(Imagen imagen, Lote lote, boolean estado);
	
	List<DetalleImagenLote> findByEstadoAndImagen(boolean estado, Imagen imagen);
	List<DetalleImagenLote> findByEstadoAndLoteAndImagenEstado(boolean estado, Lote lote, boolean estadoImagen); 
}
