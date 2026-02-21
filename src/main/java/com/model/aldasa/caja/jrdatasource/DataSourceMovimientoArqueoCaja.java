package com.model.aldasa.caja.jrdatasource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import com.model.aldasa.entity.MovimientoArqueoCaja;
import com.model.aldasa.util.TipoMovimientoArqueoCaja;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;

/**
 *
 * @author Jhon
 */

public class DataSourceMovimientoArqueoCaja implements JRDataSource{
    private List<MovimientoArqueoCaja> listaDDV= new ArrayList<>();
    private int indice = -1;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    
    @Override
    public boolean next() throws JRException {
       return ++indice < listaDDV.size();
    }

    @Override
    public Object getFieldValue(JRField jrf) throws JRException {
        Object valor = null;  // busca el modelo de boleta el pdf
        
        if("TIPO_MOV".equals(jrf.getName())) { 
            valor = listaDDV.get(indice).getTipo();                        
        }else if("FECHA_MOV".equals(jrf.getName())) { 
            valor = sdf.format(listaDDV.get(indice).getFecha());                        
        }else if ("DESCRIPCION_MOV".equals(jrf.getName())){
            valor = listaDDV.get(indice).getDescripcion() == null ? "" : listaDDV.get(indice).getDescripcion(); 
        }else if ("RESPONSABLE_MOV".equals(jrf.getName())){
        	valor = "";
            if(listaDDV.get(indice).getPersonResponsable()!= null) {
                valor = listaDDV.get(indice).getPersonResponsable().getSurnames()+" "+listaDDV.get(indice).getPersonResponsable().getNames(); 
            }
        }else if ("DOCUMENTO_MOV".equals(jrf.getName())){
            valor =listaDDV.get(indice).getDocumento() == null ? "" : listaDDV.get(indice).getDocumento(); 
        }else if ("NUMERO_MOV".equals(jrf.getName())){
            valor = listaDDV.get(indice).getNumero() == null ? "" : listaDDV.get(indice).getNumero(); 
        }else if ("MONTO_MOV".equals(jrf.getName())){
            valor = listaDDV.get(indice).getMonto();
        } 
               
        return valor; 
    }
    
    
    public void addResumenDetalle(MovimientoArqueoCaja ddv){
        this.listaDDV.add(ddv);
    }

	


    
    
}
