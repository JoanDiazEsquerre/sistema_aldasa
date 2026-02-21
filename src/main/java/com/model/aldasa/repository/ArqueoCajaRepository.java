package com.model.aldasa.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

import com.model.aldasa.entity.ArqueoCaja;
import com.model.aldasa.entity.Sucursal;


public interface ArqueoCajaRepository extends PagingAndSortingRepository<ArqueoCaja, Integer> {
	
	ArqueoCaja findByCajaSucursalAndTemporalAndEstado(Sucursal sucursal, boolean temporal, boolean estado);
	
	Page<ArqueoCaja> findByCajaSucursalAndTemporalAndNumeroLikeAndCajaNumeroLike(Sucursal sucursal, boolean temporal, String numero, String numeroCaja,Pageable pageable);
	
	@Query(nativeQuery = true,value = "SELECT COUNT(*) from arqueocaja ac LEFT JOIN caja c on c.id = ac.idCaja where c.idSucursal = :idSucursal and ac.estado = 1 and YEAR(ac.fechaInicio) = :anio AND ac.temporal = 0")
    int contadorArqueo(int idSucursal, int anio);
}
