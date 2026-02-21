package com.model.aldasa.entity;


import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "empleado")
public class Empleado {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	
	@ManyToOne
	@JoinColumn(name="idperson")
	private Person person;
	
	@Column(name="sueldobasico")
	private BigDecimal sueldoBasico;
	
	private boolean estado;
	
	@ManyToOne
	@JoinColumn(name="idarea")
	private Area area;

	@Column(name="fechaingreso")
	private Date fechaIngreso;
	
	@Column(name="fechasalida")
	private Date fechaSalida;
		
	private boolean planilla;
	
	@ManyToOne
	@JoinColumn(name="idsucursal")
	private Sucursal sucursal;
	
	private boolean externo;
	
	@ManyToOne
	@JoinColumn(name="idteam")
	private Team team;
	
	@ManyToOne
	@JoinColumn(name="idcargo")
	private Cargo cargo;
	
	@ManyToOne
	@JoinColumn(name="idfondopension")
	private FondoPension fondoPension;
	
	private transient String nivel;
	
	private String cuspp;
	
	@Column(name="comisionvariable")
	private boolean comisionVariable;
	
	
	transient String nombreAsesor, nombreSupervisor;
	transient int ene, feb, mar, abr, may, jun, jul, ago, sep, oct, nov, dic, totalLotesVendidos, mesesVenta;
	
	transient int mes1, mes2, mes3;
	transient String calificacion, color;
	transient double promedio;
	
	
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Person getPerson() {
		return person;
	}
	public void setPerson(Person person) {
		this.person = person;
	}
	public boolean isEstado() {
		return estado;
	}
	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	public BigDecimal getSueldoBasico() {
		return sueldoBasico;
	}
	public void setSueldoBasico(BigDecimal sueldoBasico) {
		this.sueldoBasico = sueldoBasico;
	}
	public Area getArea() {
		return area;
	}
	public void setArea(Area area) {
		this.area = area;
	}
	public Date getFechaIngreso() {
		return fechaIngreso;
	}
	public void setFechaIngreso(Date fechaIngreso) {
		this.fechaIngreso = fechaIngreso;
	}
	public Date getFechaSalida() {
		return fechaSalida;
	}
	public void setFechaSalida(Date fechaSalida) {
		this.fechaSalida = fechaSalida;
	}
	public Sucursal getSucursal() {
		return sucursal;
	}
	public void setSucursal(Sucursal sucursal) {
		this.sucursal = sucursal;
	}
	public boolean isExterno() {
		return externo;
	}
	public void setExterno(boolean externo) {
		this.externo = externo;
	}
	public Team getTeam() {
		return team;
	}
	public void setTeam(Team team) {
		this.team = team;
	}
	public boolean isPlanilla() {
		return planilla;
	}
	public void setPlanilla(boolean planilla) {
		this.planilla = planilla;
	}
	public Cargo getCargo() {
		return cargo;
	}
	public void setCargo(Cargo cargo) {
		this.cargo = cargo;
	}
	public String getNivel() {
		return nivel;
	}
	public void setNivel(String nivel) {
		this.nivel = nivel;
	}
	public FondoPension getFondoPension() {
		return fondoPension;
	}
	public void setFondoPension(FondoPension fondoPension) {
		this.fondoPension = fondoPension;
	}
	public String getCuspp() {
		return cuspp;
	}
	public void setCuspp(String cuspp) {
		this.cuspp = cuspp;
	}
	public boolean isComisionVariable() {
		return comisionVariable;
	}
	public void setComisionVariable(boolean comisionVariable) {
		this.comisionVariable = comisionVariable;
	}
	public String getNombreAsesor() {
		return nombreAsesor;
	}
	public void setNombreAsesor(String nombreAsesor) {
		this.nombreAsesor = nombreAsesor;
	}
	public String getNombreSupervisor() {
		return nombreSupervisor;
	}
	public void setNombreSupervisor(String nombreSupervisor) {
		this.nombreSupervisor = nombreSupervisor;
	}
	public int getEne() {
		return ene;
	}
	public void setEne(int ene) {
		this.ene = ene;
	}
	public int getFeb() {
		return feb;
	}
	public void setFeb(int feb) {
		this.feb = feb;
	}
	public int getMar() {
		return mar;
	}
	public void setMar(int mar) {
		this.mar = mar;
	}
	public int getAbr() {
		return abr;
	}
	public void setAbr(int abr) {
		this.abr = abr;
	}
	public int getMay() {
		return may;
	}
	public void setMay(int may) {
		this.may = may;
	}
	public int getJun() {
		return jun;
	}
	public void setJun(int jun) {
		this.jun = jun;
	}
	public int getJul() {
		return jul;
	}
	public void setJul(int jul) {
		this.jul = jul;
	}
	public int getAgo() {
		return ago;
	}
	public void setAgo(int ago) {
		this.ago = ago;
	}
	public int getSep() {
		return sep;
	}
	public void setSep(int sep) {
		this.sep = sep;
	}
	public int getOct() {
		return oct;
	}
	public void setOct(int oct) {
		this.oct = oct;
	}
	public int getNov() {
		return nov;
	}
	public void setNov(int nov) {
		this.nov = nov;
	}
	public int getDic() {
		return dic;
	}
	public void setDic(int dic) {
		this.dic = dic;
	}
	public int getTotalLotesVendidos() {
		return totalLotesVendidos;
	}
	public void setTotalLotesVendidos(int totalLotesVendidos) {
		this.totalLotesVendidos = totalLotesVendidos;
	}
	public int getMes1() {
		return mes1;
	}
	public void setMes1(int mes1) {
		this.mes1 = mes1;
	}
	public int getMes2() {
		return mes2;
	}
	public void setMes2(int mes2) {
		this.mes2 = mes2;
	}
	public int getMes3() {
		return mes3;
	}
	public void setMes3(int mes3) {
		this.mes3 = mes3;
	}
	public String getCalificacion() {
		return calificacion;
	}
	public void setCalificacion(String calificacion) {
		this.calificacion = calificacion;
	}
	public String getColor() {
		return color;
	}
	public void setColor(String color) {
		this.color = color;
	}
	public double getPromedio() {
		return promedio;
	}
	public void setPromedio(double promedio) {
		this.promedio = promedio;
	}
	public int getMesesVenta() {
		return mesesVenta;
	}
	public void setMesesVenta(int mesesVenta) {
		this.mesesVenta = mesesVenta;
	}
	
	
	@Override
    public boolean equals(Object other) {
        return (other instanceof Empleado) && (id != null)
            ? id.equals(((Empleado) other).id)
            : (other == this);
    }

   @Override
    public int hashCode() {
        return (id != null)
            ? (this.getClass().hashCode() + id.hashCode())
            : super.hashCode();
    }
	
	
}
