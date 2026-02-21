package com.model.aldasa.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.model.aldasa.entity.Cliente;
import com.model.aldasa.entity.DetalleDocumentoVenta;
import com.model.aldasa.entity.DetalleRequerimientoCompra;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.RequerimientoCompra;
import com.model.aldasa.entity.SerieDocumento;
import com.model.aldasa.entity.Sucursal;
import com.model.aldasa.entity.Usuario;
import com.model.aldasa.repository.DetalleRequerimientoCompraRepository;
import com.model.aldasa.repository.RequerimientoCompraRepository;
import com.model.aldasa.repository.SerieDocumentoRepository;
import com.model.aldasa.service.RequerimientoCompraService;

@Service("requerimientoCompraService")
public class RequerimientoCompraServiceImpl implements RequerimientoCompraService {

	@Autowired
	private RequerimientoCompraRepository requerimientoCompraRepository;
	
	@Autowired
	private DetalleRequerimientoCompraRepository detalleRequerimientoCompraRepository;
	
	@Autowired
	private SerieDocumentoRepository serieDocumentoRepository;

	@Override
	public Optional<RequerimientoCompra> findById(Integer id) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findById(id);
	}

	@Override
	public RequerimientoCompra save(RequerimientoCompra entity) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.save(entity);
	}
	
	@Transactional
	@Override
	public RequerimientoCompra save(RequerimientoCompra entity, List<DetalleRequerimientoCompra> lstDetalle, SerieDocumento serieDocumento) {
		SerieDocumento serie = serieDocumentoRepository.findById(serieDocumento.getId()).get();
		String numeroActual = String.format("%0" + serie.getTamanioNumero() + "d", Integer.valueOf(serie.getNumero()));
		Integer aumento = Integer.parseInt(serie.getNumero())+1;
		
		entity.setNumero(serie.getSerie()+"-"+numeroActual); 
		requerimientoCompraRepository.save(entity);
		
		for(DetalleRequerimientoCompra d:lstDetalle) {
			d.setRequerimientoCompra(entity);
			d.setEstado(true);
			detalleRequerimientoCompraRepository.save(d);
		}
		
		serie.setNumero(aumento+"");
		serieDocumentoRepository.save(serie);
		
		return entity;
	}

	@Override
	public void delete(RequerimientoCompra entity) {
		// TODO Auto-generated method stub
		requerimientoCompraRepository.delete(entity);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLike(String estado, String numero, String observacion, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndNumeroLikeAndObservacionLike(estado, numero, observacion, pageable);
	}
	
	@Override
	public Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Person cliente, String numero, String observacion, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLike(estado, cliente, numero, observacion, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLike(String estado, Boolean confirmar, String numero, String observacion, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLike(estado, confirmar, numero, observacion, pageable);
	}
	
	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Boolean confirmar, Person cliente, String numero, String observacion,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLike(estado, confirmar, cliente, numero, observacion, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(String estado, Date fechaIni, Date fechaFin, String numero, String observacion,	Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(estado, fechaIni, fechaFin, numero, observacion, pageable);
	}
	
	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(estado, fechaIni, fechaFin, cliente, numero, observacion, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(String estado,
			Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLike(estado, confirmar, fechaIni, fechaFin, numero, observacion, pageable);
	}
	
	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(String estado,
			Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLike(estado, confirmar, fechaIni, fechaFin, cliente, numero, observacion, pageable);
	}

	@Override
	public List<RequerimientoCompra> findByEstado(String estado) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstado(estado);
	}

	@Override
	public List<RequerimientoCompra> findByEstadoAndConfirmarIdentificacion(String estado, Boolean confirmar) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacion(estado, confirmar);
	}

	@Override
	public List<RequerimientoCompra> findByEstadoAndFechaRegistroBetween(String estado, Date fechaIni, Date fechaFin) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetween(estado, fechaIni, fechaFin);
	}

	@Override
	public List<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetween(String estado,
			Boolean confirmar, Date fechaIni, Date fechaFin) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetween(estado, confirmar, fechaIni, fechaFin);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLikeAndUsuario(String estado, String numero,
			String observacion, Usuario usuario, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndNumeroLikeAndObservacionLikeAndUsuario(estado, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Person cliente, String numero, String observacion, Usuario usuario, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, cliente, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Boolean confirmar, String numero, String observacion, Usuario usuario, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuario(estado, confirmar, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Boolean confirmar, Person cliente, String numero, String observacion, Usuario usuario,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, confirmar, cliente, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Date fechaIni, Date fechaFin, String numero, String observacion, Usuario usuario,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(estado, fechaIni, fechaFin, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion,
			Usuario usuario, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, fechaIni, fechaFin, cliente, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion,
			Usuario usuario, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuario(estado, confirmar, fechaIni, fechaFin, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(
			String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero,
			String observacion, Usuario usuario, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuario(estado, confirmar, fechaIni, fechaFin, cliente, numero, observacion, usuario, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLikeAndSucursal(String estado,
			String numero, String observacion, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndNumeroLikeAndObservacionLikeAndSucursal(estado, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Person cliente, String numero, String observacion, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, cliente, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Boolean confirmar, String numero, String observacion, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndSucursal(estado, confirmar, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Boolean confirmar, Person cliente, String numero, String observacion, Sucursal sucursal,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, confirmar, cliente, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Date fechaIni, Date fechaFin, String numero, String observacion, Sucursal sucursal,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(estado, fechaIni, fechaFin, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion,
			Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, fechaIni, fechaFin, cliente, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion,
			Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndSucursal(estado, confirmar, fechaIni, fechaFin, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(
			String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero,
			String observacion, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndSucursal(estado, confirmar, fechaIni, fechaFin, cliente, numero, observacion, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(String estado,
			String numero, String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Person cliente, String numero, String observacion, Usuario usuario, Sucursal sucursal,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, cliente, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Boolean confirmar, String numero, String observacion, Usuario usuario, Sucursal sucursal,
			Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, confirmar, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Boolean confirmar, Person cliente, String numero, String observacion, Usuario usuario,
			Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, confirmar, cliente, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Date fechaIni, Date fechaFin, String numero, String observacion, Usuario usuario,
			Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, fechaIni, fechaFin, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Date fechaIni, Date fechaFin, Person cliente, String numero, String observacion,
			Usuario usuario, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, fechaIni, fechaFin, cliente, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Boolean confirmar, Date fechaIni, Date fechaFin, String numero, String observacion,
			Usuario usuario, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, confirmar, fechaIni, fechaFin, numero, observacion, usuario, sucursal, pageable);
	}

	@Override
	public Page<RequerimientoCompra> findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(
			String estado, Boolean confirmar, Date fechaIni, Date fechaFin, Person cliente, String numero,
			String observacion, Usuario usuario, Sucursal sucursal, Pageable pageable) {
		// TODO Auto-generated method stub
		return requerimientoCompraRepository.findByEstadoAndConfirmarIdentificacionAndFechaRegistroBetweenAndClientePersonAndNumeroLikeAndObservacionLikeAndUsuarioAndSucursal(estado, confirmar, fechaIni, fechaFin, cliente, numero, observacion, usuario, sucursal, pageable);
	}


	

	
}
