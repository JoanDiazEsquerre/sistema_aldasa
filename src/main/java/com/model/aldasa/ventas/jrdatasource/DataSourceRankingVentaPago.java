package com.model.aldasa.ventas.jrdatasource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.model.aldasa.entity.Empleado;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;

public class DataSourceRankingVentaPago implements JRDataSource{
 	private List<Empleado> lstEmpleado= new ArrayList<>();
    private int indice = -1;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    
    @Override
    public boolean next() throws JRException {
       return ++indice < lstEmpleado.size();
    }

    @Override
    public Object getFieldValue(JRField jrf) throws JRException {
        Object valor = null;  // busca el modelo de boleta el pdf

            if("NRO".equals(jrf.getName())) { 
            	valor = indice+1;
            }else if ("ASESOR".equals(jrf.getName())){
                valor = lstEmpleado.get(indice).getPerson().getNames() + " " + lstEmpleado.get(indice).getPerson().getSurnames() + (lstEmpleado.get(indice).isExterno() ?" - (EXTERNO)":"") ; 
            }else if ("MES3".equals(jrf.getName())){
                valor = lstEmpleado.get(indice).getMes3(); 
            }else if ("MES2".equals(jrf.getName())){
                valor =lstEmpleado.get(indice).getMes2(); 
            }else if ("MES1".equals(jrf.getName())){
            	valor = lstEmpleado.get(indice).getMes1(); 
            } else if ("PROMEDIO".equals(jrf.getName())){
            	valor = lstEmpleado.get(indice).getPromedio();
            } else if ("CALIFICACION".equals(jrf.getName())){
                valor = lstEmpleado.get(indice).getCalificacion(); 
            }
            return valor; 
    }
    
    public void addResumenDetalle(Empleado ddv){
        this.lstEmpleado.add(ddv);
    }

}
