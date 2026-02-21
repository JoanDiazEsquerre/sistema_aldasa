package com.model.aldasa.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.model.aldasa.entity.Empresa;
import com.model.aldasa.entity.InventarioBienes;

public interface InventarioBienesRepository extends JpaRepository<InventarioBienes, Integer>{
	
	List<InventarioBienes> findByEstado(boolean estado);

	Page<InventarioBienes> findByEstadoAndCodigoLikeAndCategoriaInventarioNombreLikeAndEmpleadoResponsablePersonSurnamesLikeAndAreaNombreLikeAndMarcaLikeAndModeloLikeAndSerieLikeAndEstadoProductoLikeAndUbicacionLike(boolean estado, String codigo, String categoria, String empleadoSurnames, String area, String marca, String modelo, String serie, String estadoProduct, String ubicacion,Pageable pageable);

	
	@Modifying
    @Transactional
	@Query(nativeQuery = true,value = "UPDATE inventariobienes SET idUsuarioInventarioAnterior= idUsuarioInventario, fechaInventarioAnterior= fechaInventario, confirmacion=0, idUsuarioInventario = null, fechaInventario = null WHERE estado = 1 and confirmacion = 1" )
	int iniciarInventarioUpdate();
	

}



