package com.model.aldasa.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.model.aldasa.entity.DetalleRequerimientoCompra;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.RequerimientoCompra;
import com.model.aldasa.entity.SerieDocumento;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Usuario;

public interface RequerimientoCompraService {

	Optional<RequerimientoCompra> findById(Integer id);
	RequerimientoCompra save(RequerimientoCompra entity);
	RequerimientoCompra save(RequerimientoCompra entity, List<DetalleRequerimientoCompra> lstDetalle, SerieDocumento serieDocumento);
	void delete(RequerimientoCompra entity);
	
	Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLike(String estado, String numero, String observacion, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Person cliente, String numero, String observacion, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLike(String estado, Boolean confirmar, String numero, String observacion, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Boolean confirmar, Person cliente, String numero, String observacion, Pageable pageable);
	
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(String estado, Date fechaIni, Date fechaFin, String numero, String observacion,Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Pageable pageable);
	
	
	List<RequerimientoCompra> findByEstado(String estado);
	List<RequerimientoCompra> findByEstadoAndConfirmarIdentificacion(String estado, Boolean confirmar);
	List<RequerimientoCompra> findByEstadoAndFechaRegistroBetween(String estado, Date fechaIni, Date fechaFin);
	List<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetween(String estado, Boolean confirmar, Date fechaIni, Date fechaFin);
	
	
	Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLikeAndUsuario(String estado, String numero, String observacion, Usuario usuario, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Person cliente, String numero, String observacion, Usuario usuario, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Boolean confirmar, String numero, String observacion, Usuario usuario, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Boolean confirmar, Person cliente, String numero, String observacion, Usuario usuario, Pageable pageable);
	
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Date fechaIni, Date fechaFin, String numero, String observacion, Usuario usuario, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Usuario usuario, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion, Usuario usuario, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Usuario usuario, Pageable pageable);
	
	
	//busqueda sucursal
	
	Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLikeAndSucursal(String estado, String numero, String observacion, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Person cliente, String numero, String observacion, Sucursal sucursal,Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Boolean confirmar, String numero, String observacion, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Boolean confirmar, Person cliente, String numero, String observacion, Sucursal sucursal,Pageable pageable);
	
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Date fechaIni, Date fechaFin, String numero, String observacion, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Sucursal sucursal, Pageable pageable);
	
	Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Person cliente, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Boolean confirmar, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Boolean confirmar, Person cliente, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Date fechaIni, Date fechaFin, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable);
	
	

}
