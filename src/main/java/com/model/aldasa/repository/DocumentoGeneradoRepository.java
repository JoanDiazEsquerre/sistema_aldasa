package com.model.aldasa.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.model.aldasa.entity.Caja;
import com.model.aldasa.entity.DocumentoGenerado;
import com.model.aldasa.entity.Sucursal;

public interface DocumentoGeneradoRepository extends JpaRepository<DocumentoGenerado, Integer> {

	DocumentoGenerado findByNumeroAndEstadoInAndSucursal(String numero,List<String> lstEstado, Sucursal sucursal);
	  
	Page<DocumentoGenerado> findBySucursalAndEstadoAndTipoAndNumeroLikeAndUsuarioUsernameLikeAndPersonVentaSurnamesLikeAndPersonVentaDniLike(Sucursal sucursal, String estado, char tipo, String numero, String username, String cliente , String dni, Pageable pageable);

}
