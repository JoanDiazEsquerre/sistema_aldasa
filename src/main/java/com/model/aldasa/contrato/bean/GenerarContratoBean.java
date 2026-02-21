package com.model.aldasa.contrato.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.UnderlinePatterns;
import org.apache.poi.xwpf.usermodel.XWPFAbstractNum;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFNumbering;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFPicture;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.xmlbeans.XmlException;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTAbstractNum;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTNumbering;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTbl;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STVerticalJc;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

import com.model.aldasa.entity.Contrato;
import com.model.aldasa.entity.CuentaBancaria;
import com.model.aldasa.entity.Cuota;
import com.model.aldasa.entity.ImagenPlantillaVenta;
import com.model.aldasa.entity.Person;
import com.model.aldasa.entity.PlantillaVenta;
import com.model.aldasa.entity.ProyectoPartida;
import com.model.aldasa.entity.Simulador;
import com.model.aldasa.general.bean.NavegacionBean;
import com.model.aldasa.proyecto.jrdatasource.DataSourceCronogramaPago;
import com.model.aldasa.service.CuentaBancariaService;
import com.model.aldasa.service.CuotaService;
import com.model.aldasa.service.ImagenPlantillaVentaService;
import com.model.aldasa.service.PlantillaVentaService;
import com.model.aldasa.service.ProyectoPartidaService;
import com.model.aldasa.util.BaseBean;
import com.model.aldasa.util.NumeroALetra;
import com.model.aldasa.ventas.jrdatasource.DataSourceDocumentoVenta;

@ManagedBean
@ViewScoped
public class GenerarContratoBean extends BaseBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	@ManagedProperty(value = "#{cuotaService}")
	private CuotaService cuotaService;
	
	@ManagedProperty(value = "#{cuentaBancariaService}")
	private CuentaBancariaService cuentaBancariaService;
	
	@ManagedProperty(value = "#{proyectoPartidaService}")
	private ProyectoPartidaService proyectoPartidaService;
	
	@ManagedProperty(value = "#{imagenPlantillaVentaService}")
	private ImagenPlantillaVentaService imagenPlantillaVentaService;
	
	@ManagedProperty(value = "#{plantillaVentaService}")
	private PlantillaVentaService plantillaVentaService;
	
	@ManagedProperty(value = "#{navegacionBean}")
	private NavegacionBean navegacionBean;
	
	
	private LazyDataModel<Contrato> lstContratoLazy;
	
	private List<CuentaBancaria> lstCuentaBancaria = new ArrayList<>();
	private List<Simulador> lstSimulador = new ArrayList<>();
	
	private String meses[]= {"ENERO","FEBRERO","MARZO","ABRIL", "MAYO", "JUNIO", "JULIO", "AGOSTO", "SEPTIEMBRE", "OCTUBRE", "NOVIEMBRE","DICIEMBRE"};

	
	private NumeroALetra numeroAletra = new NumeroALetra();
	private String nombreArchivo = "Contrato.docx";
	
	private Map<String, Object> parametros;
	
	private static final int DEFAULT_BUFFER_SIZE = 10240; // 10KB.

    private DataSourceCronogramaPago dt; 
    private DataSourceDocumentoVenta dtd; 
    private UploadedFile file;
    
    private StreamedContent fileDes;
	
	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
	SimpleDateFormat sdfM = new SimpleDateFormat("MM");  
	SimpleDateFormat sdfY = new SimpleDateFormat("yyyy");  
	SimpleDateFormat sdfY2 = new SimpleDateFormat("yy"); 
	SimpleDateFormat sdfDay = new SimpleDateFormat("dd"); 
	SimpleDateFormat sdfFull = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	SimpleDateFormat sdfQuery = new SimpleDateFormat("yyyy-MM-dd");  
    SimpleDateFormat sdfCompleto = new SimpleDateFormat("dd 'de' MMMM 'del' yyyy", new Locale("es", "ES"));
	
	@PostConstruct
	public void init() {
		lstCuentaBancaria = cuentaBancariaService.findByEstado(true);
	}
	
	public void formatoCredito_ASRII_NUEVO(Contrato contratoSelected) throws IOException, XmlException, InvalidFormatException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA BIENES RAÍCES S.A.C., ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("CON ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("RUC Nº 20612330507, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("44922055, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11465333 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA)(LOS)SR. (A.) (ES.) ");estiloNormalTexto(run);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("RUC Nº 20607274526, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
	
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);
		
		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("GENERALIDADES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LOS TÉRMINOS Y CONDICIONES QUE SE DETALLAN A CONTINUACIÓN PREVALECEN RESPECTO DE CUALQUIER COMUNICACIÓN VERBAL O ESCRITA ANTERIOR QUE PUDIERA HABERSE DADO ENTRE LAS PARTES DURANTE LA NEGOCIACIÓN PREVIA A LA FIRMA DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UBIC, RUR.PARCELACION FISCAL MUY FINCA C.P./PARC. 11011, ÁREA HA. 18.84, DISTRITO, PROVINCIA Y DEPARTAMENTO DE LAMBAYEQUE, EN LO SUCESIVO DENOMINADO EL BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N°02293684, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° II- SEDE CHICLAYO.");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN " + contratoSelected.getLote().getProject().getName().toUpperCase()+ " Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA SEGUNDA DE "
				+ "ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA SEGUNDA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N°02293684.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA-VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, EL MONTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES) ");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("CON DEPÓSITO(S) EN CÓDIGO CUENTA RECAUDO DE CAJA PIURA Nª ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("14277, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
	
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN CÓDIGO CUENTA RECAUDO DE CAJA PIURA Nª ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("14277, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y DOCUMENTOS EMITIDOS POR ÉL.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE ESTA CLÁUSULA CUARTA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA, PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA.");estiloNormalTexto(run);

		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE(LOS)LOTE(S), COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A EL (LOS)LOTE(S), SIN RESERVA NI LIMITACIÓN ALGUNA, "
				+ "INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A EL (LOS)LOTE(S).");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y EL (LOS)LOTE(S)QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE "
				+ "ALGUNA DIFERENCIA DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR EL PRESENTE "
				+ "CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODA DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, "
				+ "REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, "
				+ "DE TODO ACTO JURÍDICO, PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. SIN EMBARGO, EL VENDEDOR SE OBLIGA AL "
				+ "SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run);	
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE ASI COMO A REALIZAR EL MISMO PROCEDIMIENTO ANTE LA OFICINA RE REGISTROS PUBLICOS.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA "
				+ "OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES.");estiloNormalTexto(run);
		
				
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
//		paragrapha = document.createParagraph();
//		run = paragrapha.createRun();
//		run.addBreak();run.addBreak();
//		run.setText("NOVENO.");estiloNegritaTexto(run); 
//		run.setUnderline(UnderlinePatterns.SINGLE);
//		
//		paragrapha = document.createParagraph();
//		paragrapha.setNumID(numID);
//		run = paragrapha.createRun(); 
//		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
//		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
//		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, "
//				+ "ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA CUAL "
//				+ "SERÁN DE CARGO DE ");estiloNormalTexto(run);
//		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR "
				+ "PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y "
				+ "COMPRADOR) RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE "
				+ "CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE "
				+ "LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO "
				+ "AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO, CORREO ELECTRONICO Y WHATSAPP COMO MEDIO DE NOTIFICACIONES.-");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O "
				+ "NOTIFICACIONES A QUE HUBIERA LUGAR. CONFORME AL ARTÍCULO 40° DEL CÓDIGO CIVIL PERUANO, CUALQUIER CAMBIO DE DOMICILIO DEBERÁ SER COMUNICADO A LA OTRA PARTE MEDIANTE CARTA CURSADA POR CONDUCTO "
				+ "NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE CINCO (5) DÍAS. LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y SERÁN VÁLIDAS LAS COMUNICACIONES "
				+ "CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("PARA LA VALIDEZ DE LAS COMUNICACIONES Y NOTIFICACIONES A LAS PARTES, CON MOTIVO DE LA EJECUCIÓN DE ESTE CONTRATO, EN EL CUAL SE HAYA INDICADO EL USO DE CARTA "
				+ "NOTARIAL, AMBAS PARTES SEÑALAN COMO SUS RESPECTIVOS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DE ESTE CONTRATO. SIN PERJUICIO DE LO ANTERIOR, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA PROPORCIONA A LA PARTE VENDEDORA LA SIGUIENTE DIRECCIÓN DE CORREO ELECTRÓNICO Y NÚMERO TELEFÓNICO, INDICANDO QUE LOS MISMOS ESTÁN VIGENTES, "
				+ "ACTIVOS Y SON PERSONALES, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("AUTORIZANDO EXPRESAMENTE A LA PARTE VENDEDORA PARA QUE UTILICE LOS MISMOS PARA EL ENVÍO DE COMUNICACIONES VARIAS RELATIVAS AL PRESENTE CONTRATO:LA PARTE COMPRADORA "
				+ "DECLARA CONOCER Y ACEPTA QUE LA PARTE VENDEDORA UTILIZARÁ EL CORREO ELECTRÓNICO, LA VÍA TELEFÓNICA O WHATSAPP COMO MEDIOS VÁLIDOS PARA NOTIFICAR A LA PARTE COMPRADORA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TODO CAMBIO DE CORREO ELECTRÓNICO O NÚMERO TELEFÓNICO DEBERÁ SER COMUNICADO POR ESCRITO POR LA PARTE COMPRADORA A LA PARTE VENDEDORA PARA QUE SURTA EFECTOS ENTRE LAS PARTES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA "
				+ "PREPAGO DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y "
				+ "SE GENERA UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE LA PARTE COMPRADORA DE TRES (03) CUOTAS "
				+ "SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA CUARTA CLÁUSULA DE ESTE CONTRATO, LA PARTE VENDEDORA PUEDE "
				+ "UNILATERALMENTE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL SALDO DEUDOR A  LA PARTE COMPRADORA, PARA LO CUAL REMITIRÁ LA "
				+ "NOTIFICACIÓN RESPECTIVA AL DOMICILIO REAL QUE LA PARTE COMPRADORA HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, Y DE IGUAL MANERA "
				+ "PUEDE LA PARTE VENDEDORA NOTIFICAR EN SU DOMICILIO ELECTRÓNICO CONFORME LO HA SEÑALADO EN LA CLÁUSULA DÉCIMO TERCERO QUE AUTORIZA LA PARTE COMPRADORA "
				+ "PARA EL ENVIO DE COMUNICACIONES Y OTROS, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN LA PARTE COMPRADORA SERÁ DE TRES (03) DÍAS CALENDARIO, A PARTIR DE "
				+ "HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR LA PARTE COMPRADORA, ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INDICADO O EN SU DEFECTO "
				+ "SE HAYA COLOCADO BAJO PUERTA (PARA LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERÍSTICAS DEL DOMICILIO, "
				+ "ASÍ COMO UNA IMAGEN FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN EFECTUADO "
				+ "PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE LA PARTE VENDEDORA.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTextFirma = new ArrayList<>();
		String textF1 = "___________________________________/ALDASA BIENES RAICES S.A.C./RUC: 20612330507/ALAN CRUZADO BALCAZAR/DNI:44922055";lstTextFirma.add(textF1);
		String textF2="";
		String textF3="";
		String textF4="";
		String textF5="";
		String textF6="";
		
		int contF = 1;
		for(Person p: lstPersonas) {
			if(contF==1) {
				textF2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==2) {
				textF3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==3) {
				textF4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==4) {
				textF5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==5) {
				textF6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			contF++;
		}
		
		lstTextFirma.add(textF2);
		lstTextFirma.add(textF3);
		lstTextFirma.add(textF4);
		lstTextFirma.add(textF5);
		lstTextFirma.add(textF6);
		
		
		XWPFTable tableF = document.createTable(3, 2);   
        setTableWidth(tableF, "9000");  
        
        CTTblPr tblPr = tableF.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumnF++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumnF++;
        }
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA BIENES RAICES S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  
        
     
        paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("ANEXO 1");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);
		run.setUnderline(UnderlinePatterns.SINGLE);
	
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("DECLARACIÓN JURADA DE LA PARTE COMPRADORA");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("Declaración Jurada de prevención de lavado de activos y Financiamiento de terrorismo (ley 27693)");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);
		
	
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("El abajo firmante (en cumplimiento de la ley 27693):");estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Apellidos y Nombres: "+lstPersonas.get(0).getSurnames()+" "+lstPersonas.get(0).getNames());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("DNI: "+lstPersonas.get(0).getDni());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Direccion: "+lstPersonas.get(0).getAddress());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Telefono y/o celular: "+ lstPersonas.get(0).getCellphone());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Correo Electrónico: " + lstPersonas.get(0).getEmail());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Actividad Económica(laboral): "+lstPersonas.get(0).getOccupation());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		
		run.addBreak();
		run = paragrapha.createRun();run.setText("Declara bajo juramento, lo siguiente:");estiloNormalTexto(run);run.setFontSize(11);
		run.addBreak();
		
		run = paragrapha.createRun();run.setText("Por la presente y conforme a la Ley 27693 de Prevención de Lavado de Activos y Financiamiento de Terrorismo y sus modificatorias; y a la Resolución SBS N° 2660:2015: “Reglamento de Gestión de Riesgos de Lavado de Activos y del Financiamiento del Terrorismo” en calidad de responsable del pago EL (LOS) LOTE(S):");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.LEFT);
		run = paragrapha.createRun();
		run.setText("CERTIFICA CON CARÁCTER DE DECLARACIÓN JURADA QUE:");run.addBreak();
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(13);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		run = paragrapha.createRun();run.setText("El dinero involucrado en las operaciones de pago del EL (LOS) LOTE(S) y otros pagos afines prestados por "+navegacionBean.getSucursalLogin().getRazonSocial()+" con RUC "+navegacionBean.getSucursalLogin().getRuc()+", es de origen lícito y su procedencia se deriva de la actividad económica que declaro en la presente.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
		run = paragrapha.createRun();run.setText("La Inmobiliaria podrá comprobar la veracidad de esta declaración por los medios que considere conveniente, incluyendo consultas a las centrales de riesgo del sistema financiero. La información aquí detallada tiene carácter reservado y será tratada como tal por la "+navegacionBean.getSucursalLogin().getRazonSocial()+" Solo podrá ser entregada a las autoridades en cumplimiento de dispositivos legales expresos o bajo orden judicial.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
		run = paragrapha.createRun();run.setText("Autorizo a la inmobiliaria el tratamiento de mis datos personales, de acuerdo con la Política de Privacidad de "+navegacionBean.getSucursalLogin().getRazonSocial()+" (de conformidad con la Ley N° 29733 - Ley de Protección de Datos Personales).");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
		run = paragrapha.createRun();
		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);

		// ************************** TABLAS **************************
		
		lstTextFirma = new ArrayList<>();
		textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
		
		lstTextFirma.add(textF1);
	
		
		
		tableF = document.createTable(1, 1);   
        setTableWidth(tableF, "9000");  
        
        tblPr = tableF.getCTTbl().getTblPr();
        borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            
            
            priColumnF++;

            
        }
        
        if(contratoSelected.getPersonVenta2() != null) {
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.CENTER);
    		run = paragrapha.createRun();
    		run.setText("ANEXO 1");
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);
    		run.setUnderline(UnderlinePatterns.SINGLE);
    	
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.CENTER);
    		run = paragrapha.createRun();
    		run.setText("DECLARACIÓN JURADA DE LA PARTE COMPRADORA");
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);
    		run.setUnderline(UnderlinePatterns.SINGLE);
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.CENTER);
    		run = paragrapha.createRun();
    		run.setText("Declaración Jurada de prevención de lavado de activos y Financiamiento de terrorismo (ley 27693)");
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);
    		
    	
    		paragrapha = document.createParagraph();
    		run = paragrapha.createRun();run.setText("El abajo firmante (en cumplimiento de la ley 27693):");estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Apellidos y Nombres: "+contratoSelected.getPersonVenta2().getSurnames()+" "+contratoSelected.getPersonVenta2().getNames());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("DNI: "+contratoSelected.getPersonVenta2().getDni());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Direccion: "+contratoSelected.getPersonVenta2().getAddress());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Telefono y/o celular: "+ contratoSelected.getPersonVenta2().getCellphone());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Correo Electrónico: " + contratoSelected.getPersonVenta2().getEmail());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Actividad Económica(laboral): "+contratoSelected.getPersonVenta2().getOccupation());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		
    		run.addBreak();
    		run = paragrapha.createRun();run.setText("Declara bajo juramento, lo siguiente:");estiloNormalTexto(run);run.setFontSize(11);
    		run.addBreak();
    		
    		run = paragrapha.createRun();run.setText("Por la presente y conforme a la Ley 27693 de Prevención de Lavado de Activos y Financiamiento de Terrorismo y sus modificatorias; y a la Resolución SBS N° 2660:2015: “Reglamento de Gestión de Riesgos de Lavado de Activos y del Financiamiento del Terrorismo” en calidad de responsable del pago EL (LOS) LOTE(S):");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.LEFT);
    		run = paragrapha.createRun();
    		run.setText("CERTIFICA CON CARÁCTER DE DECLARACIÓN JURADA QUE:");run.addBreak();
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(13);
    		run.setUnderline(UnderlinePatterns.SINGLE);
    		
    		run = paragrapha.createRun();run.setText("El dinero involucrado en las operaciones de pago del EL (LOS) LOTE(S) y otros pagos afines prestados por "+navegacionBean.getSucursalLogin().getRazonSocial()+" con RUC "+navegacionBean.getSucursalLogin().getRuc()+", es de origen lícito y su procedencia se deriva de la actividad económica que declaro en la presente.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
    		run = paragrapha.createRun();run.setText("La Inmobiliaria podrá comprobar la veracidad de esta declaración por los medios que considere conveniente, incluyendo consultas a las centrales de riesgo del sistema financiero. La información aquí detallada tiene carácter reservado y será tratada como tal por la "+navegacionBean.getSucursalLogin().getRazonSocial()+" Solo podrá ser entregada a las autoridades en cumplimiento de dispositivos legales expresos o bajo orden judicial.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
    		run = paragrapha.createRun();run.setText("Autorizo a la inmobiliaria el tratamiento de mis datos personales, de acuerdo con la Política de Privacidad de "+navegacionBean.getSucursalLogin().getRazonSocial()+" (de conformidad con la Ley N° 29733 - Ley de Protección de Datos Personales).");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
    		
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
    		run = paragrapha.createRun();
    		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);

    		// ************************** TABLAS **************************
    		
    		lstTextFirma = new ArrayList<>();
    		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
    		
    		lstTextFirma.add(textF1);
    	
    		
    		
    		tableF = document.createTable(1, 1);   
            setTableWidth(tableF, "9000");  
            
            tblPr = tableF.getCTTbl().getTblPr();
            borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
            borders.addNewBottom().setVal(STBorder.NONE);
            borders.addNewTop().setVal(STBorder.NONE);
            borders.addNewLeft().setVal(STBorder.NONE);
            borders.addNewRight().setVal(STBorder.NONE);
            borders.addNewInsideH().setVal(STBorder.NONE);
            borders.addNewInsideV().setVal(STBorder.NONE);
            
            priColumnF=0;
            
            for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                XWPFTableRow row2 = tableF.getRow(rowIndex);
                
                // Agregar primer celda
                XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                paragraph1.setAlignment(ParagraphAlignment.CENTER);
                
                XWPFRun run1 = paragraph1.createRun();
                String[] parts = lstTextFirma.get(priColumnF).split("/");
                for(String texto: parts) {
                	run1.setText(texto);estiloNormalTexto(run1);
                	run1.addBreak();
                	
                }
                
                
                priColumnF++;

                
            }
        }
        		
		
        paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("DECLARACIÓN JURADA DE HABER SIDO INFORMADO SOBRE LAS POLÍTICAS DE COBRANZA, PAGOS Y OTROS");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(11);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("Yo, " + lstPersonas.get(0).getSurnames()+" "+lstPersonas.get(0).getNames()+", identificado (a) con DNI N° " +lstPersonas.get(0).getDni()+", y con domicilio en "+ lstPersonas.get(0).getAddress());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.LEFT);
		run = paragrapha.createRun();
		run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(11);run.addBreak();
		
		List<Cuota> lstCuotasFuertes = cuotaService.findByContratoAndEstadoAndCuotaFuerteOrderById(contratoSelected, true, true);
		
		run = paragrapha.createRun();run.setText("A) Haber sido informado sobre la política de -Beneficio Cronograma Agricultor- y estar dentro de los alcances de este beneficio.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("B) Haber sido informado sobre las políticas de venta y cobranza.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("C) Haber sido informado sobre la política de pagos.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("D) Haber sido informado de los montos del -Beneficio Cronograma Agricultor-  que incluye el pago de "+lstCuotasFuertes.size()+" cuotas, del 30% del monto de deuda en las siguientes fechas:");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
		
		lstTextFirma = new ArrayList<>();
		lstTextFirma.add("MONTO DE CUOTA");
		lstTextFirma.add("FECHA");
		
		
		
		for(Cuota c : lstCuotasFuertes) {
			lstTextFirma.add("S/. "+ String.format("%,.2f",c.getCuotaTotal()) +" ("+ numeroAletra.Convertir(c.getCuotaTotal()+"", true, "") +" y 00/100 soles)");
			lstTextFirma.add(sdf.format(c.getFechaPago()));
		}
		
		table1 = document.createTable(lstCuotasFuertes.size()+1, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
           
        	XWPFTableRow row2 = table1.getRow(rowIndex);
        	row2.getCell(0).setText(lstTextFirma.get(priColumn));
        	estiloCentrarCeldaTabla(row2.getCell(0));
        	priColumn++;
        	
        	row2.getCell(1).setText(lstTextFirma.get(priColumn));
        	estiloCentrarCeldaTabla(row2.getCell(1));
        	priColumn++;
        	
        }  
		
	
		
	
	
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("En caso me encuentre faltando a la verdad de lo manifestado con el Bono Agricultor, sere sometido a las penalidades y cobros correspondientes. Asimismo, haber tomado conocimiento de cada detalle con respecto a la política de pagos y cobranza. ");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();
		run = paragrapha.createRun();run.setText("Firmo la presente declaración y en caso de comprobar fraude o falsedad en la declaración, información o en la documentación que presente, me sujeto a que la entidad proceda conforme a lo señalado en el numeral 34.3 del artículo 34º del Texto Único Ordenado de la Ley Nº 27444, Ley del Procedimiento Administrativo General, aprobado mediante Decreto Supremo Nº 004-2019-JUS.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
		run = paragrapha.createRun();
		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);

		// ************************** TABLAS **************************
		
		lstTextFirma = new ArrayList<>();
		textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
		
		lstTextFirma.add(textF1);
	
		
		
		tableF = document.createTable(1, 1);   
        setTableWidth(tableF, "9000");  
        
        tblPr = tableF.getCTTbl().getTblPr();
        borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumnF++;

            
        }
        
        
        if(contratoSelected.getPersonVenta2() != null) {
        	paragrapha = document.createParagraph();
    		paragrapha.setPageBreak(true);
        	
        	paragrapha = document.createParagraph();
     		paragrapha.setAlignment(ParagraphAlignment.CENTER);
     		run = paragrapha.createRun();
     		run.setText("DECLARACIÓN JURADA DE HABER SIDO INFORMADO SOBRE LAS POLÍTICAS DE COBRANZA, PAGOS Y OTROS");
     		run.setBold(true);
     		run.setFontFamily("Century Gothic");
     		run.setFontSize(11);
     		run.setUnderline(UnderlinePatterns.SINGLE);
     		
     		
     		paragrapha = document.createParagraph();
     		run = paragrapha.createRun();run.setText("Yo, " + contratoSelected.getPersonVenta2().getSurnames()+" "+contratoSelected.getPersonVenta2().getNames()+", identificado (a) con DNI N° " +contratoSelected.getPersonVenta2().getDni()+", y con domicilio en "+ contratoSelected.getPersonVenta2().getAddress());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();

     		paragrapha = document.createParagraph();
     		paragrapha.setAlignment(ParagraphAlignment.LEFT);
     		run = paragrapha.createRun();
     		run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");
     		run.setBold(true);
     		run.setFontFamily("Century Gothic");
     		run.setFontSize(11);run.addBreak();
     		
     		
     		run = paragrapha.createRun();run.setText("A) Haber sido informado sobre la política de -Beneficio Cronograma Agricultor- y estar dentro de los alcances de este beneficio.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
     		run = paragrapha.createRun();run.setText("B) Haber sido informado sobre las políticas de venta y cobranza.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
     		run = paragrapha.createRun();run.setText("C) Haber sido informado sobre la política de pagos.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
     		run = paragrapha.createRun();run.setText("D) Haber sido informado de los montos del -Beneficio Cronograma Agricultor-  que incluye el pago de "+lstCuotasFuertes.size()+" cuotas, del 30% del monto de deuda en las siguientes fechas:");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
     		
     		lstTextFirma = new ArrayList<>();
     		lstTextFirma.add("MONTO DE CUOTA");
     		lstTextFirma.add("FECHA");
     		
     		
     		
     		for(Cuota c : lstCuotasFuertes) {
     			lstTextFirma.add("S/. "+ String.format("%,.2f",c.getCuotaTotal()) +" ("+ numeroAletra.Convertir(c.getCuotaTotal()+"", true, "") +" y 00/100 soles)");
     			lstTextFirma.add(sdf.format(c.getFechaPago()));
     		}
     		
     		table1 = document.createTable(lstCuotasFuertes.size()+1, 2);   
     		
             setTableWidth(table1, "9000");  
//             fillTable(table1, lstTexto);  
             priColumn=0;
             
             for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
                
             	XWPFTableRow row2 = table1.getRow(rowIndex);
             	row2.getCell(0).setText(lstTextFirma.get(priColumn));
             	estiloCentrarCeldaTabla(row2.getCell(0));
             	priColumn++;
             	
             	row2.getCell(1).setText(lstTextFirma.get(priColumn));
             	estiloCentrarCeldaTabla(row2.getCell(1));
             	priColumn++;
             	
             }  
     		
     	
     		
     	
     	
             paragrapha = document.createParagraph();
     		run = paragrapha.createRun();run.setText("En caso me encuentre faltando a la verdad de lo manifestado con el Bono Agricultor, sere sometido a las penalidades y cobros correspondientes. Asimismo, haber tomado conocimiento de cada detalle con respecto a la política de pagos y cobranza. ");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();
     		run = paragrapha.createRun();run.setText("Firmo la presente declaración y en caso de comprobar fraude o falsedad en la declaración, información o en la documentación que presente, me sujeto a que la entidad proceda conforme a lo señalado en el numeral 34.3 del artículo 34º del Texto Único Ordenado de la Ley Nº 27444, Ley del Procedimiento Administrativo General, aprobado mediante Decreto Supremo Nº 004-2019-JUS.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

     		paragrapha = document.createParagraph();
     		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
     		run = paragrapha.createRun();
     		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
     		run.setFontFamily("Century Gothic");
     		run.setFontSize(12);

     		// ************************** TABLAS **************************
     		
     		lstTextFirma = new ArrayList<>();
     		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
     		
     		lstTextFirma.add(textF1);
     	
     		
     		
     		tableF = document.createTable(1, 1);   
             setTableWidth(tableF, "9000");  
             
             tblPr = tableF.getCTTbl().getTblPr();
             borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
             borders.addNewBottom().setVal(STBorder.NONE);
             borders.addNewTop().setVal(STBorder.NONE);
             borders.addNewLeft().setVal(STBorder.NONE);
             borders.addNewRight().setVal(STBorder.NONE);
             borders.addNewInsideH().setVal(STBorder.NONE);
             borders.addNewInsideV().setVal(STBorder.NONE);
             
             priColumnF=0;
             
             for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                 XWPFTableRow row2 = tableF.getRow(rowIndex);
                 
                 // Agregar primer celda
                 XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                 paragraph1.setAlignment(ParagraphAlignment.CENTER);
                 
                 XWPFRun run1 = paragraph1.createRun();
                 String[] parts = lstTextFirma.get(priColumnF).split("/");
                 for(String texto: parts) {
                 	run1.setText(texto);estiloNormalTexto(run1);
                 	run1.addBreak();
                 	
                 }
                 run1.addBreak();run1.addBreak();
                 
                 priColumnF++;

                 
             }
        }
        
        
        //******************************************************************************************
        
        paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
    	
    	paragrapha = document.createParagraph();
 		paragrapha.setAlignment(ParagraphAlignment.CENTER);
 		run = paragrapha.createRun();
 		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE CONOCIMIENTO Y ACEPTACIÓN DEL ESTADO DEL INMUEBLE");
 		run.setBold(true);
 		run.setFontFamily("Century Gothic");
 		run.setFontSize(11);
 		run.setUnderline(UnderlinePatterns.SINGLE);
 		
 		
 		paragrapha = document.createParagraph();
 		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getSurnames() + " " +lstPersonas.get(0).getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DNI N° "+ lstPersonas.get(0).getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
 	
 		
 		
 		paragrapha = document.createParagraph();
 		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
 		
 		run = paragrapha.createRun();run.setText("1) Los COMPRADORES declaran expresamente que adquieren lote(s) de terreno(s) por independizar del bien de mayor extensión especificado en la cláusula segunda del contrato principal, "
 				+ "sobre el inmueble materia de la presente compraventa, y que conocen y aceptan tanto el estado físico como el estado legal del predio matriz, así como, del área que constituye el lote materia de venta. Reconocen "
 				+ "que el predio matriz no se encuentra subdividido ni independizado en unidades inmobiliarias registrales, asumiendo plena conciencia de dicha situación y de las consecuencias jurídicas que ello pudiera generar en "
 				+ "el ejercicio de sus derechos.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
 		
		run = paragrapha.createRun();run.setText("2) Asimismo, los COMPRADORES manifiestan que el VENDEDOR les ha informado de manera suficiente, clara y veraz sobre esta condición, cumpliendo con el deber de idoneidad y el deber "
				+ "de información establecidos en el artículo 18° y concordantes del Código de Protección y Defensa del Consumidor (Ley N.º 29571). En tal sentido, los COMPRADORES aceptan voluntariamente adquirir lote(s) de terreno(s) "
				+ "por independizar del bien de mayor extensión en el estado en que se encuentran, renunciando a formular posteriormente reclamaciones por este concepto.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
 		
 	
 		
 	
        paragrapha = document.createParagraph();
 		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

 		paragrapha = document.createParagraph();
 		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
 		run = paragrapha.createRun();
 		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
 		run.setFontFamily("Century Gothic");
 		run.setFontSize(12);

 		// ************************** TABLAS **************************
 		
 		lstTextFirma = new ArrayList<>();
 		textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
 		
 		lstTextFirma.add(textF1);
 	
 		
 		
 		tableF = document.createTable(1, 1);   
         setTableWidth(tableF, "9000");  
         
         tblPr = tableF.getCTTbl().getTblPr();
         borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
         borders.addNewBottom().setVal(STBorder.NONE);
         borders.addNewTop().setVal(STBorder.NONE);
         borders.addNewLeft().setVal(STBorder.NONE);
         borders.addNewRight().setVal(STBorder.NONE);
         borders.addNewInsideH().setVal(STBorder.NONE);
         borders.addNewInsideV().setVal(STBorder.NONE);
         
         priColumnF=0;
         
         for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
             XWPFTableRow row2 = tableF.getRow(rowIndex);
             
             // Agregar primer celda
             XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
             paragraph1.setAlignment(ParagraphAlignment.CENTER);
             
             XWPFRun run1 = paragraph1.createRun();
             String[] parts = lstTextFirma.get(priColumnF).split("/");
             for(String texto: parts) {
             	run1.setText(texto);estiloNormalTexto(run1);
             	run1.addBreak();
             	
             }
             run1.addBreak();run1.addBreak();
             
             priColumnF++;

             
         }
         
         if(contratoSelected.getPersonVenta2() != null) {
        	 paragrapha = document.createParagraph();
     		paragrapha.setPageBreak(true);
         	
         	paragrapha = document.createParagraph();
      		paragrapha.setAlignment(ParagraphAlignment.CENTER);
      		run = paragrapha.createRun();
      		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE CONOCIMIENTO Y ACEPTACIÓN DEL ESTADO DEL INMUEBLE");
      		run.setBold(true);
      		run.setFontFamily("Century Gothic");
      		run.setFontSize(11);
      		run.setUnderline(UnderlinePatterns.SINGLE);
      		
      		
      		paragrapha = document.createParagraph();
      		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getSurnames() + " " +contratoSelected.getPersonVenta2().getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DNI N° "+ contratoSelected.getPersonVenta2().getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
      	
      		
      		
      		paragrapha = document.createParagraph();
      		paragrapha.setAlignment(ParagraphAlignment.BOTH);
     		paragrapha.setIndentationLeft(500);
      		
      		run = paragrapha.createRun();run.setText("1) Los COMPRADORES declaran expresamente que adquieren lote(s) de terreno(s) por independizar del bien de mayor extensión especificado en la cláusula segunda del contrato principal, "
      				+ "sobre el inmueble materia de la presente compraventa, y que conocen y aceptan tanto el estado físico como el estado legal del predio matriz, así como, del área que constituye el lote materia de venta. Reconocen "
      				+ "que el predio matriz no se encuentra subdividido ni independizado en unidades inmobiliarias registrales, asumiendo plena conciencia de dicha situación y de las consecuencias jurídicas que ello pudiera generar en "
      				+ "el ejercicio de sus derechos.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
      		
     		run = paragrapha.createRun();run.setText("2) Asimismo, los COMPRADORES manifiestan que el VENDEDOR les ha informado de manera suficiente, clara y veraz sobre esta condición, cumpliendo con el deber de idoneidad y el deber "
     				+ "de información establecidos en el artículo 18° y concordantes del Código de Protección y Defensa del Consumidor (Ley N.º 29571). En tal sentido, los COMPRADORES aceptan voluntariamente adquirir lote(s) de terreno(s) "
     				+ "por independizar del bien de mayor extensión en el estado en que se encuentran, renunciando a formular posteriormente reclamaciones por este concepto.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
      		
      	
      		
      	
             paragrapha = document.createParagraph();
      		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

      		paragrapha = document.createParagraph();
      		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
      		run = paragrapha.createRun();
      		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
      		run.setFontFamily("Century Gothic");
      		run.setFontSize(12);

      		// ************************** TABLAS **************************
      		
      		lstTextFirma = new ArrayList<>();
      		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
      		
      		lstTextFirma.add(textF1);
      	
      		
      		
      		tableF = document.createTable(1, 1);   
              setTableWidth(tableF, "9000");  
              
              tblPr = tableF.getCTTbl().getTblPr();
              borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
              borders.addNewBottom().setVal(STBorder.NONE);
              borders.addNewTop().setVal(STBorder.NONE);
              borders.addNewLeft().setVal(STBorder.NONE);
              borders.addNewRight().setVal(STBorder.NONE);
              borders.addNewInsideH().setVal(STBorder.NONE);
              borders.addNewInsideV().setVal(STBorder.NONE);
              
              priColumnF=0;
              
              for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                  XWPFTableRow row2 = tableF.getRow(rowIndex);
                  
                  // Agregar primer celda
                  XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                  paragraph1.setAlignment(ParagraphAlignment.CENTER);
                  
                  XWPFRun run1 = paragraph1.createRun();
                  String[] parts = lstTextFirma.get(priColumnF).split("/");
                  for(String texto: parts) {
                  	run1.setText(texto);estiloNormalTexto(run1);
                  	run1.addBreak();
                  	
                  }
                  run1.addBreak();run1.addBreak();
                  
                  priColumnF++;

                  
              }
         }
         
         
         
         //DECLARACION 4
         
        paragrapha = document.createParagraph();
 		paragrapha.setPageBreak(true);
     	
     	paragrapha = document.createParagraph();
  		paragrapha.setAlignment(ParagraphAlignment.CENTER);
  		run = paragrapha.createRun();
  		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE RECONOCIMIENTO, INFORMACIÓN Y ACEPTACIÓN VOLUNTARIA");
  		run.setBold(true);
  		run.setFontFamily("Century Gothic");
  		run.setFontSize(11);
  		run.setUnderline(UnderlinePatterns.SINGLE);
  		
  		
  		paragrapha = document.createParagraph();
  		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getSurnames() + " " +lstPersonas.get(0).getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DNI N° "+ lstPersonas.get(0).getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
  	
  		
  		
  		paragrapha = document.createParagraph();
  		paragrapha.setAlignment(ParagraphAlignment.BOTH);
 		paragrapha.setIndentationLeft(500);
  		
  		run = paragrapha.createRun();run.setText("1) Haber sido informado sobre la Cláusula de Reconocimiento, Información y Aceptación Voluntaria, asimismo, La COMPRADORA declara expresamente que ha recibido, "
  				+ "comprendido y aceptado de manera previa a la celebración del presente contrato, toda la información clara, veraz, suficiente, oportuna y fácilmente accesible respecto de las condiciones, características, "
  				+ "términos, limitaciones y alcances de los bienes y/o servicios objeto del mismo, en cumplimiento de lo dispuesto en los artículos 1, 2, 18, 19, 20 y 24 de la Ley N.° 29571 – Código de Protección y Defensa del Consumidor.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
  		
 		run = paragrapha.createRun();run.setText("2) Asimismo, La COMPRADORA reconoce que LA PARTE VENDEDORA ha cumplido con el deber de idoneidad, entendido como la correspondencia entre lo ofrecido y lo "
 				+ "efectivamente entregado o prestado, conforme al artículo 18 de la citada Ley, así como con el deber de información, previsto en los artículos 2 y 19 del mismo cuerpo normativo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

 		run = paragrapha.createRun();run.setText("3) En tal sentido, La COMPRADORA manifiesta que no tiene observación alguna respecto al cumplimiento de dichas obligaciones y que ha recibido la información necesaria "
 				+ "para adoptar una decisión libre, consciente e informada, aceptando de manera expresa, voluntaria y sin vicios de consentimiento todas las estipulaciones y condiciones del presente contrato, quedando "
 				+ "constancia de su conformidad con el contenido y alcances del mismo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

  	
  		
  	
         paragrapha = document.createParagraph();
  		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

  		paragrapha = document.createParagraph();
  		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
  		run = paragrapha.createRun();
  		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
  		run.setFontFamily("Century Gothic");
  		run.setFontSize(12);

  		// ************************** TABLAS **************************
  		
  		lstTextFirma = new ArrayList<>();
  		textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
  		
  		lstTextFirma.add(textF1);
  	
  		
  		
  		tableF = document.createTable(1, 1);   
          setTableWidth(tableF, "9000");  
          
          tblPr = tableF.getCTTbl().getTblPr();
          borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
          borders.addNewBottom().setVal(STBorder.NONE);
          borders.addNewTop().setVal(STBorder.NONE);
          borders.addNewLeft().setVal(STBorder.NONE);
          borders.addNewRight().setVal(STBorder.NONE);
          borders.addNewInsideH().setVal(STBorder.NONE);
          borders.addNewInsideV().setVal(STBorder.NONE);
          
          priColumnF=0;
          
          for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
              XWPFTableRow row2 = tableF.getRow(rowIndex);
              
              // Agregar primer celda
              XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
              paragraph1.setAlignment(ParagraphAlignment.CENTER);
              
              XWPFRun run1 = paragraph1.createRun();
              String[] parts = lstTextFirma.get(priColumnF).split("/");
              for(String texto: parts) {
              	run1.setText(texto);estiloNormalTexto(run1);
              	run1.addBreak();
              	
              }
              run1.addBreak();run1.addBreak();
              
              priColumnF++;

              
          }
          
          if(contratoSelected.getPersonVenta2() != null) {
        	  paragrapha = document.createParagraph();
       			paragrapha.setPageBreak(true);
           	
       			paragrapha = document.createParagraph();
        		paragrapha.setAlignment(ParagraphAlignment.CENTER);
        		run = paragrapha.createRun();
        		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE RECONOCIMIENTO, INFORMACIÓN Y ACEPTACIÓN VOLUNTARIA");
        		run.setBold(true);
        		run.setFontFamily("Century Gothic");
        		run.setFontSize(11);
        		run.setUnderline(UnderlinePatterns.SINGLE);
        		
        		
        		paragrapha = document.createParagraph();
        		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getSurnames() + " " +contratoSelected.getPersonVenta2().getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DNI N° "+ contratoSelected.getPersonVenta2().getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
        	
        		
        		
        		paragrapha = document.createParagraph();
        		paragrapha.setAlignment(ParagraphAlignment.BOTH);
       		paragrapha.setIndentationLeft(500);
        		
        		run = paragrapha.createRun();run.setText("1) Haber sido informado sobre la Cláusula de Reconocimiento, Información y Aceptación Voluntaria, asimismo, La COMPRADORA declara expresamente que ha recibido, "
        				+ "comprendido y aceptado de manera previa a la celebración del presente contrato, toda la información clara, veraz, suficiente, oportuna y fácilmente accesible respecto de las condiciones, características, "
        				+ "términos, limitaciones y alcances de los bienes y/o servicios objeto del mismo, en cumplimiento de lo dispuesto en los artículos 1, 2, 18, 19, 20 y 24 de la Ley N.° 29571 – Código de Protección y Defensa del Consumidor.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
        		
       		run = paragrapha.createRun();run.setText("2) Asimismo, La COMPRADORA reconoce que LA PARTE VENDEDORA ha cumplido con el deber de idoneidad, entendido como la correspondencia entre lo ofrecido y lo "
       				+ "efectivamente entregado o prestado, conforme al artículo 18 de la citada Ley, así como con el deber de información, previsto en los artículos 2 y 19 del mismo cuerpo normativo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

       		run = paragrapha.createRun();run.setText("3) En tal sentido, La COMPRADORA manifiesta que no tiene observación alguna respecto al cumplimiento de dichas obligaciones y que ha recibido la información necesaria "
       				+ "para adoptar una decisión libre, consciente e informada, aceptando de manera expresa, voluntaria y sin vicios de consentimiento todas las estipulaciones y condiciones del presente contrato, quedando "
       				+ "constancia de su conformidad con el contenido y alcances del mismo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

        	
        		
        	
               paragrapha = document.createParagraph();
        		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

        		paragrapha = document.createParagraph();
        		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
        		run = paragrapha.createRun();
        		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
        		run.setFontFamily("Century Gothic");
        		run.setFontSize(12);

        		// ************************** TABLAS **************************
        		
        		lstTextFirma = new ArrayList<>();
        		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
        		
        		lstTextFirma.add(textF1);
        	
        		
        		
        		tableF = document.createTable(1, 1);   
                setTableWidth(tableF, "9000");  
                
                tblPr = tableF.getCTTbl().getTblPr();
                borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
                borders.addNewBottom().setVal(STBorder.NONE);
                borders.addNewTop().setVal(STBorder.NONE);
                borders.addNewLeft().setVal(STBorder.NONE);
                borders.addNewRight().setVal(STBorder.NONE);
                borders.addNewInsideH().setVal(STBorder.NONE);
                borders.addNewInsideV().setVal(STBorder.NONE);
                
                priColumnF=0;
                
                for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                    XWPFTableRow row2 = tableF.getRow(rowIndex);
                    
                    // Agregar primer celda
                    XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                    paragraph1.setAlignment(ParagraphAlignment.CENTER);
                    
                    XWPFRun run1 = paragraph1.createRun();
                    String[] parts = lstTextFirma.get(priColumnF).split("/");
                    for(String texto: parts) {
                    	run1.setText(texto);estiloNormalTexto(run1);
                    	run1.addBreak();
                    	
                    }
                    run1.addBreak();run1.addBreak();
                    
                    priColumnF++;

                    
                }
          }
         
        
//        List<PlantillaVenta> plantilla = plantillaVentaService.findByEstadoAndLote("Aprobado", contratoSelected.getLote());
//        if(!plantilla.isEmpty()) {
//        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(plantilla.get(0), true);
//        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
//        		XWPFParagraph  paragraphh = document.createParagraph();
//                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
//                FileInputStream imageStream = new FileInputStream(imagePath);
//
//                // Agregar datos de la imagen al documento
//                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
//                String imageName = "nombre_de_la_imagen";
//                document.addPictureData(imageStream, pictureType);
//
//                // Crear un objeto XWPFPicture para insertar la imagen en el documento
//                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
//                
//        	}
//        }
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";
                document.addPictureData(imageStream, pictureType);

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
	
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}  
	//******************************************************************************************************************
		
	public void formatoContado_higal3_etapa1(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException  {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC Nº 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");estiloNormalTexto(run);
		run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
			
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
		
			
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN HIGAL III ETAPA I, "
				+ "EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA "
				+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica.toUpperCase()+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+ (contratoSelected.getLote().getLimiteFrontal()== null?"":contratoSelected.getLote().getLimiteFrontal().toUpperCase()));
		run.addBreak();
		run.setText("Fondo         : "+(contratoSelected.getLote().getLimiteFondo() == null ? "" : contratoSelected.getLote().getLimiteFondo().toUpperCase()));
		run.addBreak();
		run.setText("Derecha     : "+(contratoSelected.getLote().getLimiteDerecha() == null ? "" : contratoSelected.getLote().getLimiteDerecha().toUpperCase()));
		run.addBreak();
		run.setText("Izquierda    : "+(contratoSelected.getLote().getLimiteIzquierda() == null ? "" : contratoSelected.getLote().getLimiteIzquierda().toUpperCase()));
		run.addBreak();run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) PORPORCIONADAS "
				+ "MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL. ");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CUENTA(S) DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("8983003839960, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("00389800300383996043 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO BBVA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("0011 0285 01 00180945, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("011 285 000100180945 46 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("CAJA TRUJILLO ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("122321409341, CCI 80201200232140934153 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-4775107, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001477510763, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-02-3090720, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521002309072062, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
			
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA DECLARA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, MOTIVO POR EL CUAL NO SE "
				+ "ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES DE VALOR, EN RAZÓN DE TRANSFERIRSE EL "
				+ "INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);
		
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES "
				+ "Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
				
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ DESPUÉS DE LA CANCELACIÓN DEL PAGO TOTAL DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("POR PARTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DEL DEPÓSITO REALIZADO EN LA CUENTA DE LA PARTE VENDEDORA, PARA LUEGO "
				+ "REALIZAR LA SUSCRIPCIÓN DE LA MINUTA CORRESPONDIENTE Y POSTERIOR ESCRITURA PÚBLICA.");estiloNormalTexto(run);

			
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
				+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO "
				+ "MAXIMO DEL PROYECTO.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
				+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
				+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
			
				
					
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
				+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
				+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
				+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
					
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI "
				+ "COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE.");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE "
				+ "ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU "
				+ "INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE "
				+ "CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO "
				+ "INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
			
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
				+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
				+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENERE LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO "
				+ "N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE "
				+ "ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) "
				+ "RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES "
				+ "Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 "
				+ "DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL "
				+ "DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE "
				+ "A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, "
				+ "LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
			
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
				
			
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "___________________________________/ALDASA INMOBILIARIA S.A.C./RUC: 20607274526";lstTexto.add(text1);
		String text2="";
		String text3="";
		String text4="";
		String text5="";
		String text6="";
		
		int cont = 1;
		for(Person p: lstPersonas) {
			if(cont==1) {
				text2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==2) {
				text3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==3) {
				text4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==4) {
				text5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==5) {
				text6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			cont++;
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "9000");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = table1.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTexto.get(priColumn).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumn++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTexto.get(priColumn).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumn++;
        }
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
       
				
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void formatoContado_higal3_etapa3(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException  {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC Nº 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");estiloNormalTexto(run);
		run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
			
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
		
			
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN HIGAL III ETAPA III, "
				+ "EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA "
				+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica.toUpperCase()+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+ (contratoSelected.getLote().getLimiteFrontal()== null?"":contratoSelected.getLote().getLimiteFrontal().toUpperCase()));
		run.addBreak();
		run.setText("Fondo         : "+(contratoSelected.getLote().getLimiteFondo() == null ? "" : contratoSelected.getLote().getLimiteFondo().toUpperCase()));
		run.addBreak();
		run.setText("Derecha     : "+(contratoSelected.getLote().getLimiteDerecha() == null ? "" : contratoSelected.getLote().getLimiteDerecha().toUpperCase()));
		run.addBreak();
		run.setText("Izquierda    : "+(contratoSelected.getLote().getLimiteIzquierda() == null ? "" : contratoSelected.getLote().getLimiteIzquierda().toUpperCase()));
		run.addBreak();run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) PORPORCIONADAS "
				+ "MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL. ");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CUENTA(S) DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("8983003839960, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("00389800300383996043 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO BBVA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("0011 0285 01 00180945, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("011 285 000100180945 46 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("CAJA TRUJILLO ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("122321409341, CCI 80201200232140934153 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-4775107, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001477510763, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-02-3090720, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521002309072062, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
			
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA DECLARA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, MOTIVO POR EL CUAL NO SE "
				+ "ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES DE VALOR, EN RAZÓN DE TRANSFERIRSE EL "
				+ "INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);
		
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES "
				+ "Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
				
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ DESPUÉS DE LA CANCELACIÓN DEL PAGO TOTAL DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("POR PARTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DEL DEPÓSITO REALIZADO EN LA CUENTA DE LA PARTE VENDEDORA, PARA LUEGO "
				+ "REALIZAR LA SUSCRIPCIÓN DE LA MINUTA CORRESPONDIENTE Y POSTERIOR ESCRITURA PÚBLICA.");estiloNormalTexto(run);

			
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
				+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO "
				+ "MAXIMO DEL PROYECTO.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
				+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
				+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
			
				
					
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
				+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
				+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
				+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
					
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI "
				+ "COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE.");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE "
				+ "ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU "
				+ "INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE "
				+ "CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO "
				+ "INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
			
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
				+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
				+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENERE LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO "
				+ "N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE "
				+ "ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) "
				+ "RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES "
				+ "Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 "
				+ "DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL "
				+ "DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE "
				+ "A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, "
				+ "LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
			
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
				
			
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "___________________________________/ALDASA INMOBILIARIA S.A.C./RUC: 20607274526";lstTexto.add(text1);
		String text2="";
		String text3="";
		String text4="";
		String text5="";
		String text6="";
		
		int cont = 1;
		for(Person p: lstPersonas) {
			if(cont==1) {
				text2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==2) {
				text3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==3) {
				text4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==4) {
				text5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==5) {
				text6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			cont++;
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "9000");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = table1.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTexto.get(priColumn).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumn++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTexto.get(priColumn).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumn++;
        }
        
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
       
				
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}

	public void formatoContado_higal3_etapa4(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException  {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC Nº 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");estiloNormalTexto(run);
		run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
			
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
		
			
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN HIGAL III ETAPA III, "
				+ "EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA "
				+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica.toUpperCase()+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+ (contratoSelected.getLote().getLimiteFrontal()== null?"":contratoSelected.getLote().getLimiteFrontal().toUpperCase()));
		run.addBreak();
		run.setText("Fondo         : "+(contratoSelected.getLote().getLimiteFondo() == null ? "" : contratoSelected.getLote().getLimiteFondo().toUpperCase()));
		run.addBreak();
		run.setText("Derecha     : "+(contratoSelected.getLote().getLimiteDerecha() == null ? "" : contratoSelected.getLote().getLimiteDerecha().toUpperCase()));
		run.addBreak();
		run.setText("Izquierda    : "+(contratoSelected.getLote().getLimiteIzquierda() == null ? "" : contratoSelected.getLote().getLimiteIzquierda().toUpperCase()));
		run.addBreak();run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) PORPORCIONADAS "
				+ "MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL. ");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CUENTA(S) DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("8983003839960, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("00389800300383996043 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO BBVA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("0011 0285 01 00180945, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("011 285 000100180945 46 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("CAJA TRUJILLO ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("122321409341, CCI 80201200232140934153 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-4775107, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001477510763, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-02-3090720, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521002309072062, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
			
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA DECLARA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, MOTIVO POR EL CUAL NO SE "
				+ "ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES DE VALOR, EN RAZÓN DE TRANSFERIRSE EL "
				+ "INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);
		
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES "
				+ "Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
				
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ DESPUÉS DE LA CANCELACIÓN DEL PAGO TOTAL DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("POR PARTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DEL DEPÓSITO REALIZADO EN LA CUENTA DE LA PARTE VENDEDORA, PARA LUEGO "
				+ "REALIZAR LA SUSCRIPCIÓN DE LA MINUTA CORRESPONDIENTE Y POSTERIOR ESCRITURA PÚBLICA.");estiloNormalTexto(run);

			
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
				+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO "
				+ "MAXIMO DEL PROYECTO.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
				+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
				+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
			
				
					
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
				+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
				+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
				+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
					
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI "
				+ "COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE.");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE "
				+ "ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU "
				+ "INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE "
				+ "CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO "
				+ "INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
			
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
				+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
				+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENERE LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO "
				+ "N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE "
				+ "ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) "
				+ "RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES "
				+ "Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 "
				+ "DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL "
				+ "DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE "
				+ "A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, "
				+ "LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
			
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
				
			
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "___________________________________/ALDASA INMOBILIARIA S.A.C./RUC: 20607274526";lstTexto.add(text1);
		String text2="";
		String text3="";
		String text4="";
		String text5="";
		String text6="";
		
		int cont = 1;
		for(Person p: lstPersonas) {
			if(cont==1) {
				text2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==2) {
				text3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==3) {
				text4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==4) {
				text5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==5) {
				text6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			cont++;
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "9000");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = table1.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTexto.get(priColumn).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumn++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTexto.get(priColumn).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumn++;
        }
        
    
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
       
				
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void formatoContado_VDA(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		
		run = paragraph2.createRun();run.setText("ABARCA BIENES RAÍCES E.I.R.L., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC Nº 20609173093, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("TITULAR GERENTE ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11389528 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");estiloNormalTexto(run);
		run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
			
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON INTERVENCIÓN DE EL SR. ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DE NACIONALIDAD PERUANA, IDENTIFICADO CON DNI. N°44922055, DE OCUPACION EMPRESARIO, DE ESTADO CIVIL CASADO, BAJO RÉGIMEN "
				+ "DE SEPARACIÓN DE PATRIMONIOS INSCRITO EN LA P.E. Nº 11385293 DEL REGISTRO PERSONAL DE LA OR DE CHICLAYO, CON DOMICILIO EN CALLE INDUSTRIAL 681 URB. SAN "
				+ "LORENZO, DISTRITO DE JOSÉ LEONARDO ORTIZ, PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; CON EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC Nº 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 "
				+ "URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
			
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN VALLE DEL "
				+ "ÁGUILA I Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA "
				+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica.toUpperCase()+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+ (contratoSelected.getLote().getLimiteFrontal()== null?"":contratoSelected.getLote().getLimiteFrontal().toUpperCase()));
		run.addBreak();
		run.setText("Fondo         : "+(contratoSelected.getLote().getLimiteFondo() == null ? "" : contratoSelected.getLote().getLimiteFondo().toUpperCase()));
		run.addBreak();
		run.setText("Derecha     : "+(contratoSelected.getLote().getLimiteDerecha() == null ? "" : contratoSelected.getLote().getLimiteDerecha().toUpperCase()));
		run.addBreak();
		run.setText("Izquierda    : "+(contratoSelected.getLote().getLimiteIzquierda() == null ? "" : contratoSelected.getLote().getLimiteIzquierda().toUpperCase()));
		run.addBreak();run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) PORPORCIONADAS "
				+ "MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL. ");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CUENTA(S) DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
			
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA DECLARA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, MOTIVO POR EL CUAL NO SE "
				+ "ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES DE VALOR, EN RAZÓN DE TRANSFERIRSE EL "
				+ "INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);
		
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES "
				+ "Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
				
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ DESPUÉS DE LA CANCELACIÓN DEL PAGO TOTAL DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("POR PARTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DEL DEPÓSITO REALIZADO EN LA CUENTA DE LA PARTE VENDEDORA, PARA LUEGO "
				+ "REALIZAR LA SUSCRIPCIÓN DE LA MINUTA CORRESPONDIENTE Y POSTERIOR ESCRITURA PÚBLICA.");estiloNormalTexto(run);

			
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
				+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO "
				+ "MAXIMO DEL PROYECTO.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
				+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
				+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
			
				
					
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
				+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
				+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
				+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
					
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI "
				+ "COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE.");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE "
				+ "ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU "
				+ "INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE "
				+ "CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO "
				+ "INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
			
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
				+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
				+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENERE LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO "
				+ "N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE "
				+ "ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) "
				+ "RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES "
				+ "Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 "
				+ "DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL "
				+ "DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE "
				+ "A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, "
				+ "LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
			
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
				
			
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "___________________________________/ABARCA BIENES RAICES E.I.R.L/RUC: 20609173093";lstTexto.add(text1);
		String text2="";
		String text3="";
		String text4="";
		String text5="";
		String text6="";
		
		int cont = 1;
		for(Person p: lstPersonas) {
			if(cont==1) {
				text2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==2) {
				text3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==3) {
				text4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==4) {
				text5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==5) {
				text6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			cont++;
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "9000");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = table1.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTexto.get(priColumn).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumn++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTexto.get(priColumn).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumn++;
        }
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
       
				
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
		
	}
		
	public void formatoContado_ASR_IV(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException {
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		
		run = paragraph2.createRun();run.setText("ABARCA BIENES RAÍCES E.I.R.L.");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText(", CON RUC N° 20609173093, REPRESENTADA POR SU ");estiloNormalTexto(run);
				
		run = paragraph2.createRun();run.setText("TITULAR GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11389528 "); estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO FICAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
			
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO, ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON INTERVENCIÓN DE EL SR. ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DE NACIONALIDAD PERUANA, IDENTIFICADO CON DNI. N°44922055, DE OCUPACION EMPRESARIO, DE ESTADO CIVIL CASADO, BAJO RÉGIMEN DE SEPARACIÓN DE PATRIMONIOS INSCRITO EN LA P.E. N° 11385293 DEL REGISTRO PERSONAL DE LA OR DE CHICLAYO, CON DOMICILIO EN CALLE INDUSTRIAL 681 URB. SAN LORENZO, DISTRITO DE JOSÉ LEONARDO ORTIZ, PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; CON EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC N° 20607274526, REPRESENTADA POR SU");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
//			run = paragraph2.createRun();run.setText("");estiloNormalTexto(run);
//			run = paragraph2.createRun();run.setText("");estiloNegritaTexto(run);
			
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. VALLE DE CHANCAY / SECTOR YENCALA BOGGIANO / PREDIO YENCALA BOGGIANO– COD. PREDIO. 7_6159260_67034, ÁREA "
				+ "4.1730 U.C. 67034, DISTRITO DE LAMBAYEQUE, PROVINCIA DE LAMBAYEQUE, DEPARTAMENTO DE LAMBAYEQUE, EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N°11072174, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N°II- SEDE CHICLAYO.");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("QUE CON FECHA 18 DE MARZO DE 2023 SE SUSCRIBIÓ UN CONTRATO DE COMPRA VENTA CON ARRAS CONFIRMATORIAS ENTRE ALAN CRUZADO "
				+ "BALCAZAR Y ABARCA BIENES RAÍCES EIRL, MEDIANTE EL CUAL SE ADQUIRIO LA PROPIEDAD DESCRTITA EN LA CLAUSULA 1.1 PARA EL DESARROLLO "
				+ "DEL PROYECTO DE LOTIZACION MATERIA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE "
				+ "DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN LOS ALTOS DE SAN ROQUE IV Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA "
				+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° 11072174");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		run.addBreak();run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CUENTA(S) DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
			
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA, PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS "
				+ "ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, "
				+ "PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA. ");estiloNormalTexto(run);
	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, "
				+ "LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
			
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
			
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
				+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO "
				+ "DEL PROYECTO.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
				+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
				+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
			
				
					
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
				+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
				+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
				+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
					
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI "
				+ "COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE.");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE "
				+ "ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU "
				+ "INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE "
				+ "CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO "
				+ "INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
			
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
				+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
				+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENERE LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL "
				+ "ARTÍCULO N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE "
				+ "ALGÚN TERCERO. DE ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS "
				+ "PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA "
				+ "EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN "
				+ "QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO "
				+ "ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE "
				+ "A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, "
				+ "LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();
		run.setText("___________________________________");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("      ALAN CRUZADO BALCÁZAR");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("                  DNI: 44922055");estiloNormalTexto(run);
	     
		
		XWPFTable table1 = document.createTable(7, 2);   
			
		
		if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
			
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

	}
	
	public void formatoContado_ASR_V(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException {
		// initialize a blank document
			XWPFDocument document = new XWPFDocument();
			// create a new file
			// create a new paragraph paragraph
			XWPFParagraph paragraph = document.createParagraph();
			paragraph.setAlignment(ParagraphAlignment.CENTER);
			
			XWPFRun runTitle = paragraph.createRun();
			runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
			runTitle.setBold(true);
			runTitle.setFontFamily("Century Gothic");
			runTitle.setFontSize(12);

			
			XWPFParagraph paragraph2 = document.createParagraph();
			paragraph2.setAlignment(ParagraphAlignment.BOTH);
			
			XWPFRun run = paragraph2.createRun();
			run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
			
			run = paragraph2.createRun();run.setText("ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("DE NACIONALIDAD PERUANA, IDENTIFICADO CON DNI. N°44922055, DE OCUPACION EMPRESARIO, DE ESTADO "
					+ "CIVIL CASADO, BAJO RÉGIMEN DE SEPARACIÓN DE PATRIMONIOS INSCRITO EN LA P.E. N° 11385293 DEL REGISTRO PERSONAL DE LA OR DE "
					+ "CHICLAYO, CON DOMICILIO EN CALLE INDUSTRIAL 681 URB. SAN LORENZO, DISTRITO DE JOSÉ LEONARDO ORTIZ, PROVINCIA DE CHICLAYO, "
					+ "DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");run.setFontFamily("Century Gothic");run.setFontSize(9);
			
			List<Person> lstPersonas = new ArrayList<>();
			if(contratoSelected.getPersonVenta()!=null) {
				lstPersonas.add(contratoSelected.getPersonVenta());
			}
			if(contratoSelected.getPersonVenta2()!=null) {
				lstPersonas.add(contratoSelected.getPersonVenta2());
			}
			if(contratoSelected.getPersonVenta3()!=null) {
				lstPersonas.add(contratoSelected.getPersonVenta3());
			}
			if(contratoSelected.getPersonVenta4()!=null) {
				lstPersonas.add(contratoSelected.getPersonVenta4());
			}
			if(contratoSelected.getPersonVenta5()!=null) {
				lstPersonas.add(contratoSelected.getPersonVenta5());
			}
				
			int contador = 1;
			for(Person p: lstPersonas) {
				run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getOccupation().toUpperCase());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getDni());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getCellphone());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getEmail().toUpperCase());estiloNegritaTexto(run); 
				run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getAddress().toUpperCase());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
				run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
				run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
				
				
				
				
				if(lstPersonas.size()==contador){
					run = paragraph2.createRun();run.setText(", PARA ESTE ACTO, ");estiloNormalTexto(run);
				}else {
					run = paragraph2.createRun();run.setText(", PARA ESTE ACTO Y ");estiloNormalTexto(run);
				}
				contador++;
			}
			run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("CON INTERVENCIÓN Y EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("ABARCA BIENES RAÍCES E.I.R.L., ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("CON ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("RUC N° 20607274526, ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", REPRESENTADA POR SU ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("TITULAR GERENTE ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
			
			
			run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11389528 ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO "
					+ "FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE Y ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("CON RUC N° 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO "
					+ "EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE "
					+ "CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run); 	
			
//			run = paragraph2.createRun();run.setText("");estiloNormalTexto(run);
//			run = paragraph2.createRun();run.setText("");estiloNegritaTexto(run);
				
			XWPFParagraph paragraphPrimero = document.createParagraph();
			paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
			
			XWPFRun runPrimero = paragraphPrimero.createRun();
			runPrimero.addBreak();runPrimero.addBreak();
			runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
			runPrimero.setUnderline(UnderlinePatterns.SINGLE);
			
			String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
					+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
					+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
					+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
					+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
					+ "</w:abstractNum>";

			String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
					+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
					+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
					+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
					+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
					+ "</w:abstractNum>";

					
			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
			CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
			XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
			XWPFNumbering numbering = document.createNumbering();
			BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
			BigInteger numID = numbering.addNum(abstractNumID);

			XWPFParagraph paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

			paragrapha = document.createParagraph();
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
			run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
			

			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("1. ");
			run.setBold(true);
			run = paragrapha.createRun();
			run.setText("UBIC, RUR. VALLE DE CHANCAY / SECTOR YENCALA BOGGIANO / PREDIO FUNDO SANTA ROSA – COD. PREDIO. 7_6159260_27110, ÁREA "
					+ "1.9600 U.C. 27110, DISTRITO DE LAMBAYEQUE, PROVINCIA DE LAMBAYEQUE, DEPARTAMENTO DE LAMBAYEQUE, EN LO SUCESIVO DENOMINADO "
					+ "EL BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N°02266512, ");estiloNegritaTexto(run); 
			run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N°II- SEDE CHICLAYO.");estiloNormalTexto(run);
			

			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("2. ");
			run.setBold(true);
			run = paragrapha.createRun();
			run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE "
					+ "DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN LOS ALTOS DE SAN ROQUE V Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
					
			
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("SEGUNDO.");estiloNegritaTexto(run); 
			run.setUnderline(UnderlinePatterns.SINGLE);
			
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("OBJETO");estiloNegritaTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA "
					+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 
			

			paragrapha = document.createParagraph();
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();
			run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
					+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
					+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° 02266512.");estiloNegritaTexto(run);
			
			
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.setUnderline(UnderlinePatterns.SINGLE); 
			run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
			

			paragrapha = document.createParagraph();
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
			run.addBreak();
			run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
			run.addBreak();
			run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
			run.addBreak();
			run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
			run.addBreak();
			run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
			run.addBreak();
			run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
			run.addBreak();run.addBreak();

			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
					+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("TERCERO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CUENTA(S) DEL ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
			
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("CUARTO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA, PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS "
					+ "ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, "
					+ "PARA LO CUAL ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA. ");estiloNormalTexto(run);
		
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, "
					+ "LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
				
				
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
				
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
					+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
					+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
					
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
					+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO "
					+ "DEL PROYECTO.");estiloNormalTexto(run);	
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
			run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
					+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
					+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
				
					
						
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();	
			run.setText("QUINTO.");estiloNegritaTexto(run); 
			run.setUnderline(UnderlinePatterns.SINGLE);
			
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
					+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
					+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
					+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
					+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
			
				
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
					+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
					+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
				
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
					+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
					+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
					+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
						
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("SEXTO");estiloNegritaTexto(run); 
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
				
			run.addBreak();
			run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("A) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
			run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI "
					+ "COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE.");estiloNormalTexto(run); 

			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("B) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
					+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("C) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("D) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("E) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE "
					+ "ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU "
					+ "INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
					
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("F) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE "
					+ "CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO "
					+ "INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);

				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
			run.setBold(true);
			run.setFontFamily("Century Gothic");
			run.setFontSize(9);
				
			run.addBreak();
			run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("A) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
				run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("B) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
					+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("C) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			paragrapha.setIndentationLeft(500);
			run = paragrapha.createRun();
			run.setText("D) ");
			run.setBold(true);
			run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
			run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("OCTAVO.");estiloNegritaTexto(run); 
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun(); 
			run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
					+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
					+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
					+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("NOVENO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("DÉCIMO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENERE LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();
			run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL "
					+ "ARTÍCULO N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE "
					+ "ALGÚN TERCERO. DE ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS "
					+ "PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA "
					+ "EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN "
					+ "QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO "
					+ "ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
			
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();
			run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE "
					+ "A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, "
					+ "LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("DOMICILIO");estiloNegritaTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
					+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR.");estiloNormalTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
					+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
					+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
					+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
				
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();
			run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
			run.setUnderline(UnderlinePatterns.SINGLE);
				
			paragrapha = document.createParagraph();
			paragrapha.setNumID(numID);
			run = paragrapha.createRun();
			run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
			
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
					+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			paragrapha.setAlignment(ParagraphAlignment.BOTH);
			run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
					+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
				
			paragrapha = document.createParagraph();
			run = paragrapha.createRun();
			run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();
			run.setText("___________________________________");estiloNormalTexto(run);
			run.addBreak();
			run = paragrapha.createRun();run.setText("      ALAN CRUZADO BALCÁZAR");estiloNormalTexto(run);
			run.addBreak();
			run = paragrapha.createRun();run.setText("                  DNI: 44922055");estiloNormalTexto(run);
		     
				
				
			if(contratoSelected.getPlantillaVenta() != null) {
	        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
	        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
	        		XWPFParagraph  paragraphh = document.createParagraph();
	                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
	                FileInputStream imageStream = new FileInputStream(imagePath);

	                // Agregar datos de la imagen al documento
	                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
	                String imageName = "nombre_de_la_imagen";

	                // Crear un objeto XWPFPicture para insertar la imagen en el documento
	                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
	                
	        	}
	        }
			
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
		
	}
	
	public void formatoContado(Contrato contratoSelected) throws IOException, XmlException, InvalidFormatException {

		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN, DE UNA PARTE, " );estiloNormalTexto(run);
		
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C.");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText(", CON RUC N° 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
				
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 "); estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO, ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);

		
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+contratoSelected.getLote().getProject().getCodigoPredio().toUpperCase()+", "
						+ "ÁREA "+contratoSelected.getLote().getProject().getAreaHectarea().toUpperCase()+" U.C. "+contratoSelected.getLote().getProject().getUnidadCatastral().toUpperCase()+", DISTRITO "
						+ "DE "+contratoSelected.getLote().getProject().getDistrict().getName()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName()+", DEPARTAMENTO "
						+ "DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName()+", "
						+ "EN LO SUCESIVO DENOMINADO EL BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN "
						+ "INSCRITOS EN LA PARTIDA ELECTRÓNICA N° ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getLote().getProject().getNumPartidaElectronica());estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText(", DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getLote().getProject().getZonaRegistral()+".");estiloNegritaTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText(
				"LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, "
						+ "EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN "+contratoSelected.getLote().getProject().getName().toUpperCase()+" Y EL CUAL ES MATERIA DE VENTA A "
						+ "TRAVÉS DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO, EL (LOS) CUAL(ES) "
				+ "TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		
		
		
	

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA:"+contratoSelected.getLote().getProject().getNumPartidaElectronica());estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		

		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DESPÓSITOS ");estiloNormalTexto(run);
	
 		if(lstCuentaBancaria!=null) {
 			int count = 1;
 			for(CuentaBancaria cta:lstCuentaBancaria) {
 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
 				
 				if(count==lstCuentaBancaria.size()) {
 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
 				}else {
 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
 				}
 				count++;
 			}
 		}
 		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
 		
		
	
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL "
				+ "INMUEBLE, MOTIVO POR EL CUAL NO SE ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA "
				+ "O ASPECTO, NI AJUSTES DE VALOR, EN RAZÓN DE TRANSFERIRSE EL INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, "
				+ "LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL PAGO TOTAL DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("POR PARTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LUEGO REALIZAR LA SUSCRIPCIÓN DE LA MINUTA CORRESPONDIENTE Y POSTERIOR ESCRITURA PÚBLICA.");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA "
				+ "EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, "
				+ "EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
			
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, "
				+ "LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO JUDICIAL DE PRESCRIPCIÓN "
				+ "ADQUISITIVA DE DOMINIO, REIVINDICACIN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, MEDIDA "
				+ "INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE "
				+ "DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA "
				+ "ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, IMPULSADO POR ALGÚN PRECARIO "
				+ "Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, PERSONAL "
				+ "Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
				
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE.");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA, AFIRMAMENTO DE CALLES PRINCIPALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTAS Y ESCRITURAS PÚBLICAS, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE "
				+ "SERVICIO DE AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN "
				+ "DE MEJORAS, QUE PUDIERA AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA EL DIA "
				+ "DE PRODUCIDA LA TRANSFERENCIA, FECHA A PARTIR DE LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA Y ESCRITURA PÚBLICA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA "
				+ "JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS "
				+ "CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, LUGARES A LOS QUE SERÁN "
				+ "DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, "
				+ "DEBERÁ SER COMUNICADO A LA OTRA PARTE MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE 5 "
				+ "(CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS "
				+ "Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();
		run.setText("___________________________________");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("      ALAN CRUZADO BALCÁZAR");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("                  DNI: 44922055");estiloNormalTexto(run);
     
		
		if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
		
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}  
	
	public void formatoContado_ASRII_NUEVO(Contrato contratoSelected) throws XmlException, InvalidFormatException, IOException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CONTADO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA BIENES RAÍCES S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("RUC Nº 20612330507, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("44922055, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11465333 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA "
				+ "DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA)(LOS)SR. (A.) (ES.) ");estiloNormalTexto(run);
		run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
			
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("RUC Nº 20607274526, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y "
				+ "PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
			
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.addBreak();runPrimero.addBreak();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//			CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);
		
		
		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("GENERALIDADES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LOS TÉRMINOS Y CONDICIONES QUE SE DETALLAN A CONTINUACIÓN PREVALECEN RESPECTO DE CUALQUIER COMUNICACIÓN VERBAL O ESCRITA ANTERIOR QUE PUDIERA HABERSE DADO ENTRE LAS "
				+ "PARTES DURANTE LA NEGOCIACIÓN PREVIA A LA FIRMA DEL PRESENTE DOCUMENTO");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
				
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTECEDENTES.");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR.PARCELACION FISCAL MUY FINCA C.P./PARC. 11011, ÁREA HA. 18.84, DISTRITO, PROVINCIA Y DEPARTAMENTO DE LAMBAYEQUE, EN LO SUCESIVO DENOMINADO EL BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, "
				+ "DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N°02293684, "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° II- SEDE CHICLAYO.");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN "
				+contratoSelected.getLote().getProject().getName()+" Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA SEGUNDA "
				+ "DE ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA SEGUNDA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° 02293684.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+ (contratoSelected.getLote().getLimiteFrontal()== null?"":contratoSelected.getLote().getLimiteFrontal().toUpperCase()));
		run.addBreak();
		run.setText("Fondo         : "+(contratoSelected.getLote().getLimiteFondo() == null ? "" : contratoSelected.getLote().getLimiteFondo().toUpperCase()));
		run.addBreak();
		run.setText("Derecha     : "+(contratoSelected.getLote().getLimiteDerecha() == null ? "" : contratoSelected.getLote().getLimiteDerecha().toUpperCase()));
		run.addBreak();
		run.setText("Izquierda    : "+(contratoSelected.getLote().getLimiteIzquierda() == null ? "" : contratoSelected.getLote().getLimiteIzquierda().toUpperCase()));
		run.addBreak();run.addBreak();

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) PORPORCIONADAS "
				+ "MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL. ");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA - VENTA.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGÓ AL CONTADO CON DEPÓSITO(S) EN CÓDIGO CUENTA RECAUDO DE CAJA PIURA Nª ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("14277, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
			
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA, PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA.");estiloNormalTexto(run);
		
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES "
				+ "Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
				
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS)LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN TOTAL DEL LOTE MATERIA DE VENTA POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
				
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE "
				+ "EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL (LOS) LOTE(S) SI EXISTE(N) A "
				+ "LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA "
				+ "DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA "
				+ "A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
			
				
					
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();	
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODO DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO "
				+ "JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE ENCUENTRA "
				+ "AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER "
				+ "CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
					
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEPTIMO");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("ASUMIR TODOS LOS COSTOS POR CONCEPTO DE TRAMITES DE NOTARIALES Y REGISTRALES QUE CORREPSONDAN RESPECTO AL (LOS) LOTE (S) DE TERRENO OBJETO DEL PRESENTE COMPROMISO");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI COMO LA OFICINA DEL REGISTRO PUBLICO CORRESPONDIENTE ASI COMO A "
				+ "REALIZAR EL MISMO PROCEDIMIENTO ANTE LA OFICINA RE REGISTROS PUBLICOS.");estiloNormalTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA "
				+ "EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS.");estiloNormalTexto(run);
	
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES.");estiloNormalTexto(run);

						
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
			
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
			run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y AREAS VERDES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.  ");estiloNormalTexto(run);

			
//		paragrapha = document.createParagraph();
//		run = paragrapha.createRun();
//		run.addBreak();run.addBreak();
//		run.setText("NOVENO.");estiloNegritaTexto(run); 
//		run.setUnderline(UnderlinePatterns.SINGLE);
//			
//		paragrapha = document.createParagraph();
//		paragrapha.setNumID(numID);
//		run = paragrapha.createRun(); 
//		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
//			
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
//		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
//				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA "
//				+ "AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA A PARTIR DE LA "
//				+ "CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
//		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER "
				+ "SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE "
				+ "EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE "
				+ "HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO "
				+ "Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL "
				+ "FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
			
			
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO, CORREO ELECTRONICO Y WHATSAPP COMO MEDIO DE NOTIFICACIONES. ");estiloNegritaTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O "
				+ "NOTIFICACIONES A QUE HUBIERA LUGAR. CONFORME AL ARTÍCULO 40° DEL CÓDIGO CIVIL PERUANO, CUALQUIER CAMBIO DE DOMICILIO DEBERÁ SER COMUNICADO A LA OTRA PARTE MEDIANTE CARTA CURSADA POR CONDUCTO "
				+ "NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE CINCO (5) DÍAS. LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y SERÁN VÁLIDAS LAS COMUNICACIONES CURSADAS "
				+ "AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("PARA LA VALIDEZ DE LAS COMUNICACIONES Y NOTIFICACIONES A LAS PARTES, CON MOTIVO DE LA EJECUCIÓN DE ESTE CONTRATO, EN EL CUAL SE HAYA INDICADO EL USO DE CARTA "
				+ "NOTARIAL, AMBAS PARTES SEÑALAN COMO SUS RESPECTIVOS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DE ESTE CONTRATO. SIN PERJUICIO DE LO ANTERIOR, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA PROPORCIONA A LA PARTE VENDEDORA LA SIGUIENTE DIRECCIÓN DE CORREO ELECTRÓNICO Y NÚMERO TELEFÓNICO, INDICANDO QUE LOS MISMOS ESTÁN VIGENTES, ACTIVOS Y SON PERSONALES, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("AUTORIZANDO EXPRESAMENTE A LA PARTE VENDEDORA PARA QUE UTILICE LOS MISMOS PARA EL ENVÍO DE COMUNICACIONES VARIAS RELATIVAS AL PRESENTE CONTRATO:LA PARTE COMPRADORA DECLARA CONOCER Y ACEPTA "
				+ "QUE LA PARTE VENDEDORA UTILIZARÁ EL CORREO ELECTRÓNICO, LA VÍA TELEFÓNICA O WHATSAPP COMO MEDIOS VÁLIDOS PARA NOTIFICAR A LA PARTE COMPRADORA.");estiloNormalTexto(run);	
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TODO CAMBIO DE CORREO ELECTRÓNICO O NÚMERO TELEFÓNICO DEBERÁ SER COMUNICADO POR ESCRITO POR LA PARTE COMPRADORA A LA PARTE VENDEDORA PARA QUE SURTA EFECTOS ENTRE LAS PARTES.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
			
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACION SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO "
				+ "POR LAS NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
			
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
			
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
				
			
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "___________________________________/ALDASA BIENES RAICES S.A.C./RUC: 20612330507/ALAN CRUZADO BALCAZAR/DNI: 44922055";lstTexto.add(text1);
		String text2="";
		String text3="";
		String text4="";
		String text5="";
		String text6="";
		
		int cont = 1;
		for(Person p: lstPersonas) {
			if(cont==1) {
				text2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==2) {
				text3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==3) {
				text4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==4) {
				text5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(cont==5) {
				text6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			cont++;
		}
		
		lstTexto.add(text2);
		lstTexto.add(text3);
		lstTexto.add(text4);
		lstTexto.add(text5);
		lstTexto.add(text6);
		
		
		XWPFTable table1 = document.createTable(3, 2);   
        setTableWidth(table1, "9000");  
        
        CTTblPr tblPr = table1.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = table1.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTexto.get(priColumn).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumn++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTexto.get(priColumn).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumn++;
        }
        
        
        //******************************************************************************************
        paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("ANEXO 1");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);
		run.setUnderline(UnderlinePatterns.SINGLE);
	
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("DECLARACIÓN JURADA DE LA PARTE COMPRADORA");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.CENTER);
		run = paragrapha.createRun();
		run.setText("Declaración Jurada de prevención de lavado de activos y Financiamiento de terrorismo (ley 27693)");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);
		
	
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("El abajo firmante (en cumplimiento de la ley 27693):");estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Apellidos y Nombres: "+lstPersonas.get(0).getSurnames()+" "+lstPersonas.get(0).getNames());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("DNI: "+lstPersonas.get(0).getDni());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Direccion: "+lstPersonas.get(0).getAddress());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Telefono y/o celular: "+ lstPersonas.get(0).getCellphone());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Correo Electrónico: " + lstPersonas.get(0).getEmail());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		run = paragrapha.createRun();run.setText("Actividad Económica(laboral): "+lstPersonas.get(0).getOccupation());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
		
		run.addBreak();
		run = paragrapha.createRun();run.setText("Declara bajo juramento, lo siguiente:");estiloNormalTexto(run);run.setFontSize(11);
		run.addBreak();
		
		run = paragrapha.createRun();run.setText("Por la presente y conforme a la Ley 27693 de Prevención de Lavado de Activos y Financiamiento de Terrorismo y sus modificatorias; y a la Resolución SBS N° 2660:2015: “Reglamento de Gestión de Riesgos de Lavado de Activos y del Financiamiento del Terrorismo” en calidad de responsable del pago EL (LOS) LOTE(S):");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.LEFT);
		run = paragrapha.createRun();
		run.setText("CERTIFICA CON CARÁCTER DE DECLARACIÓN JURADA QUE:");run.addBreak();
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(13);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		run = paragrapha.createRun();run.setText("El dinero involucrado en las operaciones de pago del EL (LOS) LOTE(S) y otros pagos afines prestados por "+navegacionBean.getSucursalLogin().getRazonSocial()+" con RUC "+navegacionBean.getSucursalLogin().getRuc()+", es de origen lícito y su procedencia se deriva de la actividad económica que declaro en la presente.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
		run = paragrapha.createRun();run.setText("La Inmobiliaria podrá comprobar la veracidad de esta declaración por los medios que considere conveniente, incluyendo consultas a las centrales de riesgo del sistema financiero. La información aquí detallada tiene carácter reservado y será tratada como tal por la "+navegacionBean.getSucursalLogin().getRazonSocial()+" Solo podrá ser entregada a las autoridades en cumplimiento de dispositivos legales expresos o bajo orden judicial.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
		run = paragrapha.createRun();run.setText("Autorizo a la inmobiliaria el tratamiento de mis datos personales, de acuerdo con la Política de Privacidad de "+navegacionBean.getSucursalLogin().getRazonSocial()+" (de conformidad con la Ley N° 29733 - Ley de Protección de Datos Personales).");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
		run = paragrapha.createRun();
		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
		run.setFontFamily("Century Gothic");
		run.setFontSize(12);

		// ************************** TABLAS **************************
		
		List<String> lstTextFirma = new ArrayList<>();
		String textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
		
		lstTextFirma.add(textF1);
	
		
		
		XWPFTable tableF = document.createTable(1, 1);   
        setTableWidth(tableF, "9000");  
        
        tblPr = tableF.getCTTbl().getTblPr();
        borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            
            
            priColumnF++;

            
        }
        
        if(contratoSelected.getPersonVenta2() != null) {
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.CENTER);
    		run = paragrapha.createRun();
    		run.setText("ANEXO 1");
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);
    		run.setUnderline(UnderlinePatterns.SINGLE);
    	
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.CENTER);
    		run = paragrapha.createRun();
    		run.setText("DECLARACIÓN JURADA DE LA PARTE COMPRADORA");
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);
    		run.setUnderline(UnderlinePatterns.SINGLE);
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.CENTER);
    		run = paragrapha.createRun();
    		run.setText("Declaración Jurada de prevención de lavado de activos y Financiamiento de terrorismo (ley 27693)");
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);
    		
    	
    		paragrapha = document.createParagraph();
    		run = paragrapha.createRun();run.setText("El abajo firmante (en cumplimiento de la ley 27693):");estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Apellidos y Nombres: "+contratoSelected.getPersonVenta2().getSurnames()+" "+contratoSelected.getPersonVenta2().getNames());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("DNI: "+contratoSelected.getPersonVenta2().getDni());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Direccion: "+contratoSelected.getPersonVenta2().getAddress());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Telefono y/o celular: "+ contratoSelected.getPersonVenta2().getCellphone());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Correo Electrónico: " + contratoSelected.getPersonVenta2().getEmail());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		run = paragrapha.createRun();run.setText("Actividad Económica(laboral): "+contratoSelected.getPersonVenta2().getOccupation());estiloNormalTexto(run);run.setFontSize(11);run.addBreak();
    		
    		run.addBreak();
    		run = paragrapha.createRun();run.setText("Declara bajo juramento, lo siguiente:");estiloNormalTexto(run);run.setFontSize(11);
    		run.addBreak();
    		
    		run = paragrapha.createRun();run.setText("Por la presente y conforme a la Ley 27693 de Prevención de Lavado de Activos y Financiamiento de Terrorismo y sus modificatorias; y a la Resolución SBS N° 2660:2015: “Reglamento de Gestión de Riesgos de Lavado de Activos y del Financiamiento del Terrorismo” en calidad de responsable del pago EL (LOS) LOTE(S):");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.LEFT);
    		run = paragrapha.createRun();
    		run.setText("CERTIFICA CON CARÁCTER DE DECLARACIÓN JURADA QUE:");run.addBreak();
    		run.setBold(true);
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(13);
    		run.setUnderline(UnderlinePatterns.SINGLE);
    		
    		run = paragrapha.createRun();run.setText("El dinero involucrado en las operaciones de pago del EL (LOS) LOTE(S) y otros pagos afines prestados por "+navegacionBean.getSucursalLogin().getRazonSocial()+" con RUC "+navegacionBean.getSucursalLogin().getRuc()+", es de origen lícito y su procedencia se deriva de la actividad económica que declaro en la presente.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
    		run = paragrapha.createRun();run.setText("La Inmobiliaria podrá comprobar la veracidad de esta declaración por los medios que considere conveniente, incluyendo consultas a las centrales de riesgo del sistema financiero. La información aquí detallada tiene carácter reservado y será tratada como tal por la "+navegacionBean.getSucursalLogin().getRazonSocial()+" Solo podrá ser entregada a las autoridades en cumplimiento de dispositivos legales expresos o bajo orden judicial.");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
    		run = paragrapha.createRun();run.setText("Autorizo a la inmobiliaria el tratamiento de mis datos personales, de acuerdo con la Política de Privacidad de "+navegacionBean.getSucursalLogin().getRazonSocial()+" (de conformidad con la Ley N° 29733 - Ley de Protección de Datos Personales).");estiloNormalTexto(run);run.setFontSize(11); run.addBreak();run.addBreak();
    		
    		
    		paragrapha = document.createParagraph();
    		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
    		run = paragrapha.createRun();
    		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
    		run.setFontFamily("Century Gothic");
    		run.setFontSize(12);

    		// ************************** TABLAS **************************
    		
    		lstTextFirma = new ArrayList<>();
    		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
    		
    		lstTextFirma.add(textF1);
    	
    		
    		
    		tableF = document.createTable(1, 1);   
            setTableWidth(tableF, "9000");  
            
            tblPr = tableF.getCTTbl().getTblPr();
            borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
            borders.addNewBottom().setVal(STBorder.NONE);
            borders.addNewTop().setVal(STBorder.NONE);
            borders.addNewLeft().setVal(STBorder.NONE);
            borders.addNewRight().setVal(STBorder.NONE);
            borders.addNewInsideH().setVal(STBorder.NONE);
            borders.addNewInsideV().setVal(STBorder.NONE);
            
            priColumnF=0;
            
            for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                XWPFTableRow row2 = tableF.getRow(rowIndex);
                
                // Agregar primer celda
                XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                paragraph1.setAlignment(ParagraphAlignment.CENTER);
                
                XWPFRun run1 = paragraph1.createRun();
                String[] parts = lstTextFirma.get(priColumnF).split("/");
                for(String texto: parts) {
                	run1.setText(texto);estiloNormalTexto(run1);
                	run1.addBreak();
                	
                }
                
                
                priColumnF++;

                
            }
        }
        
        
        
        paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
    	
    	paragrapha = document.createParagraph();
 		paragrapha.setAlignment(ParagraphAlignment.CENTER);
 		run = paragrapha.createRun();
 		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE CONOCIMIENTO Y ACEPTACIÓN DEL ESTADO DEL INMUEBLE");
 		run.setBold(true);
 		run.setFontFamily("Century Gothic");
 		run.setFontSize(11);
 		run.setUnderline(UnderlinePatterns.SINGLE);
 		
 		
 		paragrapha = document.createParagraph();
 		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getSurnames() + " " +lstPersonas.get(0).getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DNI N° "+ lstPersonas.get(0).getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
 		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
 	
 		
 		
 		paragrapha = document.createParagraph();
 		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
 		
 		run = paragrapha.createRun();run.setText("1) Los COMPRADORES declaran expresamente que adquieren lote(s) de terreno(s) por independizar del bien de mayor extensión especificado en la cláusula segunda del contrato principal, "
 				+ "sobre el inmueble materia de la presente compraventa, y que conocen y aceptan tanto el estado físico como el estado legal del predio matriz, así como, del área que constituye el lote materia de venta. Reconocen "
 				+ "que el predio matriz no se encuentra subdividido ni independizado en unidades inmobiliarias registrales, asumiendo plena conciencia de dicha situación y de las consecuencias jurídicas que ello pudiera generar en "
 				+ "el ejercicio de sus derechos.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
 		
		run = paragrapha.createRun();run.setText("2) Asimismo, los COMPRADORES manifiestan que el VENDEDOR les ha informado de manera suficiente, clara y veraz sobre esta condición, cumpliendo con el deber de idoneidad y el deber "
				+ "de información establecidos en el artículo 18° y concordantes del Código de Protección y Defensa del Consumidor (Ley N.º 29571). En tal sentido, los COMPRADORES aceptan voluntariamente adquirir lote(s) de terreno(s) "
				+ "por independizar del bien de mayor extensión en el estado en que se encuentran, renunciando a formular posteriormente reclamaciones por este concepto.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
 		
 	
 		
 	
        paragrapha = document.createParagraph();
 		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

 		paragrapha = document.createParagraph();
 		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
 		run = paragrapha.createRun();
 		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
 		run.setFontFamily("Century Gothic");
 		run.setFontSize(12);

 		// ************************** TABLAS **************************
 		
 		lstTextFirma = new ArrayList<>();
 		textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
 		
 		lstTextFirma.add(textF1);
 	
 		
 		
 		tableF = document.createTable(1, 1);
         setTableWidth(tableF, "9000");  
         
         tblPr = tableF.getCTTbl().getTblPr();
         borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
         borders.addNewBottom().setVal(STBorder.NONE);
         borders.addNewTop().setVal(STBorder.NONE);
         borders.addNewLeft().setVal(STBorder.NONE);
         borders.addNewRight().setVal(STBorder.NONE);
         borders.addNewInsideH().setVal(STBorder.NONE);
         borders.addNewInsideV().setVal(STBorder.NONE);
         
         priColumnF=0;
         
         for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
             XWPFTableRow row2 = tableF.getRow(rowIndex);
             
             // Agregar primer celda
             XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
             paragraph1.setAlignment(ParagraphAlignment.CENTER);
             
             XWPFRun run1 = paragraph1.createRun();
             String[] parts = lstTextFirma.get(priColumnF).split("/");
             for(String texto: parts) {
             	run1.setText(texto);estiloNormalTexto(run1);
             	run1.addBreak();
             	
             }
             run1.addBreak();run1.addBreak();
             
             priColumnF++;

             
         }
         
         if(contratoSelected.getPersonVenta2() != null) {
        	 paragrapha = document.createParagraph();
     		paragrapha.setPageBreak(true);
         	
         	paragrapha = document.createParagraph();
      		paragrapha.setAlignment(ParagraphAlignment.CENTER);
      		run = paragrapha.createRun();
      		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE CONOCIMIENTO Y ACEPTACIÓN DEL ESTADO DEL INMUEBLE");
      		run.setBold(true);
      		run.setFontFamily("Century Gothic");
      		run.setFontSize(11);
      		run.setUnderline(UnderlinePatterns.SINGLE);
      		
      		
      		paragrapha = document.createParagraph();
      		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getSurnames() + " " +contratoSelected.getPersonVenta2().getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DNI N° "+ contratoSelected.getPersonVenta2().getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
      		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
      	
      		
      		
      		paragrapha = document.createParagraph();
      		paragrapha.setAlignment(ParagraphAlignment.BOTH);
     		paragrapha.setIndentationLeft(500);
      		
      		run = paragrapha.createRun();run.setText("1) Los COMPRADORES declaran expresamente que adquieren lote(s) de terreno(s) por independizar del bien de mayor extensión especificado en la cláusula segunda del contrato principal, "
      				+ "sobre el inmueble materia de la presente compraventa, y que conocen y aceptan tanto el estado físico como el estado legal del predio matriz, así como, del área que constituye el lote materia de venta. Reconocen "
      				+ "que el predio matriz no se encuentra subdividido ni independizado en unidades inmobiliarias registrales, asumiendo plena conciencia de dicha situación y de las consecuencias jurídicas que ello pudiera generar en "
      				+ "el ejercicio de sus derechos.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
      		
     		run = paragrapha.createRun();run.setText("2) Asimismo, los COMPRADORES manifiestan que el VENDEDOR les ha informado de manera suficiente, clara y veraz sobre esta condición, cumpliendo con el deber de idoneidad y el deber "
     				+ "de información establecidos en el artículo 18° y concordantes del Código de Protección y Defensa del Consumidor (Ley N.º 29571). En tal sentido, los COMPRADORES aceptan voluntariamente adquirir lote(s) de terreno(s) "
     				+ "por independizar del bien de mayor extensión en el estado en que se encuentran, renunciando a formular posteriormente reclamaciones por este concepto.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();
      		
      	
      		
      	
             paragrapha = document.createParagraph();
      		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

      		paragrapha = document.createParagraph();
      		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
      		run = paragrapha.createRun();
      		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
      		run.setFontFamily("Century Gothic");
      		run.setFontSize(12);

      		// ************************** TABLAS **************************
      		
      		lstTextFirma = new ArrayList<>();
      		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
      		
      		lstTextFirma.add(textF1);
      	
      		
      		
      		tableF = document.createTable(1, 1);   
              setTableWidth(tableF, "9000");  
              
              tblPr = tableF.getCTTbl().getTblPr();
              borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
              borders.addNewBottom().setVal(STBorder.NONE);
              borders.addNewTop().setVal(STBorder.NONE);
              borders.addNewLeft().setVal(STBorder.NONE);
              borders.addNewRight().setVal(STBorder.NONE);
              borders.addNewInsideH().setVal(STBorder.NONE);
              borders.addNewInsideV().setVal(STBorder.NONE);
              
              priColumnF=0;
              
              for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                  XWPFTableRow row2 = tableF.getRow(rowIndex);
                  
                  // Agregar primer celda
                  XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                  paragraph1.setAlignment(ParagraphAlignment.CENTER);
                  
                  XWPFRun run1 = paragraph1.createRun();
                  String[] parts = lstTextFirma.get(priColumnF).split("/");
                  for(String texto: parts) {
                  	run1.setText(texto);estiloNormalTexto(run1);
                  	run1.addBreak();
                  	
                  }
                  run1.addBreak();run1.addBreak();
                  
                  priColumnF++;

                  
              }
         }
         
         
         
         //DECLARACION 4
         
        paragrapha = document.createParagraph();
 		paragrapha.setPageBreak(true);
     	
     	paragrapha = document.createParagraph();
  		paragrapha.setAlignment(ParagraphAlignment.CENTER);
  		run = paragrapha.createRun();
  		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE RECONOCIMIENTO, INFORMACIÓN Y ACEPTACIÓN VOLUNTARIA");
  		run.setBold(true);
  		run.setFontFamily("Century Gothic");
  		run.setFontSize(11);
  		run.setUnderline(UnderlinePatterns.SINGLE);
  		
  		
  		paragrapha = document.createParagraph();
  		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getSurnames() + " " +lstPersonas.get(0).getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DNI N° "+ lstPersonas.get(0).getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText(lstPersonas.get(0).getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
  		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
  	
  		
  		
  		paragrapha = document.createParagraph();
  		paragrapha.setAlignment(ParagraphAlignment.BOTH);
 		paragrapha.setIndentationLeft(500);
  		
  		run = paragrapha.createRun();run.setText("1) Haber sido informado sobre la Cláusula de Reconocimiento, Información y Aceptación Voluntaria, asimismo, La COMPRADORA declara expresamente que ha recibido, "
  				+ "comprendido y aceptado de manera previa a la celebración del presente contrato, toda la información clara, veraz, suficiente, oportuna y fácilmente accesible respecto de las condiciones, características, "
  				+ "términos, limitaciones y alcances de los bienes y/o servicios objeto del mismo, en cumplimiento de lo dispuesto en los artículos 1, 2, 18, 19, 20 y 24 de la Ley N.° 29571 – Código de Protección y Defensa del Consumidor.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
  		
 		run = paragrapha.createRun();run.setText("2) Asimismo, La COMPRADORA reconoce que LA PARTE VENDEDORA ha cumplido con el deber de idoneidad, entendido como la correspondencia entre lo ofrecido y lo "
 				+ "efectivamente entregado o prestado, conforme al artículo 18 de la citada Ley, así como con el deber de información, previsto en los artículos 2 y 19 del mismo cuerpo normativo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

 		run = paragrapha.createRun();run.setText("3) En tal sentido, La COMPRADORA manifiesta que no tiene observación alguna respecto al cumplimiento de dichas obligaciones y que ha recibido la información necesaria "
 				+ "para adoptar una decisión libre, consciente e informada, aceptando de manera expresa, voluntaria y sin vicios de consentimiento todas las estipulaciones y condiciones del presente contrato, quedando "
 				+ "constancia de su conformidad con el contenido y alcances del mismo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

  	
  		
  	
         paragrapha = document.createParagraph();
  		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

  		paragrapha = document.createParagraph();
  		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
  		run = paragrapha.createRun();
  		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
  		run.setFontFamily("Century Gothic");
  		run.setFontSize(12);

  		// ************************** TABLAS **************************
  		
  		lstTextFirma = new ArrayList<>();
  		textF1="___________________________________/"+lstPersonas.get(0).getNames().toUpperCase()+" "+lstPersonas.get(0).getSurnames().toUpperCase()+"/DNI: "+lstPersonas.get(0).getDni().toUpperCase();
  		
  		lstTextFirma.add(textF1);
  	
  		
  		
  		tableF = document.createTable(1, 1);   
          setTableWidth(tableF, "9000");  
          
          tblPr = tableF.getCTTbl().getTblPr();
          borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
          borders.addNewBottom().setVal(STBorder.NONE);
          borders.addNewTop().setVal(STBorder.NONE);
          borders.addNewLeft().setVal(STBorder.NONE);
          borders.addNewRight().setVal(STBorder.NONE);
          borders.addNewInsideH().setVal(STBorder.NONE);
          borders.addNewInsideV().setVal(STBorder.NONE);
          
          priColumnF=0;
          
          for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
              XWPFTableRow row2 = tableF.getRow(rowIndex);
              
              // Agregar primer celda
              XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
              paragraph1.setAlignment(ParagraphAlignment.CENTER);
              
              XWPFRun run1 = paragraph1.createRun();
              String[] parts = lstTextFirma.get(priColumnF).split("/");
              for(String texto: parts) {
              	run1.setText(texto);estiloNormalTexto(run1);
              	run1.addBreak();
              	
              }
              run1.addBreak();run1.addBreak();
              
              priColumnF++;

              
          }
          
          if(contratoSelected.getPersonVenta2() != null) {
        	  paragrapha = document.createParagraph();
       			paragrapha.setPageBreak(true);
           	
       			paragrapha = document.createParagraph();
        		paragrapha.setAlignment(ParagraphAlignment.CENTER);
        		run = paragrapha.createRun();
        		run.setText("DECLARACIÓN JURADA DE CLÁUSULA DE RECONOCIMIENTO, INFORMACIÓN Y ACEPTACIÓN VOLUNTARIA");
        		run.setBold(true);
        		run.setFontFamily("Century Gothic");
        		run.setFontSize(11);
        		run.setUnderline(UnderlinePatterns.SINGLE);
        		
        		
        		paragrapha = document.createParagraph();
        		run = paragrapha.createRun();run.setText("Yo, ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getSurnames() + " " +contratoSelected.getPersonVenta2().getNames()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DE OCUPACIÓN ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getOccupation()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("IDENTIFICADO(A) CON ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DNI N° "+ contratoSelected.getPersonVenta2().getDni()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("CON DOMICILIO EN ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getAddress()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DISTRITO DE ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("PROVINCIA DE ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getName()+", ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DEPARTAMENTO DE ");estiloNormalTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText(contratoSelected.getPersonVenta2().getDistrict().getProvince().getDepartment().getName()+"; ");estiloNegritaTexto(run);run.setFontSize(11);
        		run = paragrapha.createRun();run.setText("DECLARO BAJO JURAMENTO LO SIGUIENTE:");estiloNegritaTexto(run);run.setFontSize(11);
        	
        		
        		
        		paragrapha = document.createParagraph();
        		paragrapha.setAlignment(ParagraphAlignment.BOTH);
       		paragrapha.setIndentationLeft(500);
        		
        		run = paragrapha.createRun();run.setText("1) Haber sido informado sobre la Cláusula de Reconocimiento, Información y Aceptación Voluntaria, asimismo, La COMPRADORA declara expresamente que ha recibido, "
        				+ "comprendido y aceptado de manera previa a la celebración del presente contrato, toda la información clara, veraz, suficiente, oportuna y fácilmente accesible respecto de las condiciones, características, "
        				+ "términos, limitaciones y alcances de los bienes y/o servicios objeto del mismo, en cumplimiento de lo dispuesto en los artículos 1, 2, 18, 19, 20 y 24 de la Ley N.° 29571 – Código de Protección y Defensa del Consumidor.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak(); run.addBreak();
        		
       		run = paragrapha.createRun();run.setText("2) Asimismo, La COMPRADORA reconoce que LA PARTE VENDEDORA ha cumplido con el deber de idoneidad, entendido como la correspondencia entre lo ofrecido y lo "
       				+ "efectivamente entregado o prestado, conforme al artículo 18 de la citada Ley, así como con el deber de información, previsto en los artículos 2 y 19 del mismo cuerpo normativo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

       		run = paragrapha.createRun();run.setText("3) En tal sentido, La COMPRADORA manifiesta que no tiene observación alguna respecto al cumplimiento de dichas obligaciones y que ha recibido la información necesaria "
       				+ "para adoptar una decisión libre, consciente e informada, aceptando de manera expresa, voluntaria y sin vicios de consentimiento todas las estipulaciones y condiciones del presente contrato, quedando "
       				+ "constancia de su conformidad con el contenido y alcances del mismo.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();

        	
        		
        	
               paragrapha = document.createParagraph();
        		run = paragrapha.createRun();run.setText("En ese contexto, firmo la presente declaración en señal de conformidad.");run.setFontFamily("Century Gothic"); run.setFontSize(11);run.addBreak();run.addBreak();

        		paragrapha = document.createParagraph();
        		paragrapha.setAlignment(ParagraphAlignment.RIGHT);
        		run = paragrapha.createRun();
        		run.setText("Chiclayo, " + sdfCompleto.format(contratoSelected.getFechaVenta()));
        		run.setFontFamily("Century Gothic");
        		run.setFontSize(12);

        		// ************************** TABLAS **************************
        		
        		lstTextFirma = new ArrayList<>();
        		textF1="___________________________________/"+contratoSelected.getPersonVenta2().getNames().toUpperCase()+" "+contratoSelected.getPersonVenta2().getSurnames().toUpperCase()+"/DNI: "+contratoSelected.getPersonVenta2().getDni().toUpperCase();
        		
        		lstTextFirma.add(textF1);
        	
        		
        		
        		tableF = document.createTable(1, 1);   
                setTableWidth(tableF, "9000");  
                
                tblPr = tableF.getCTTbl().getTblPr();
                borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
                borders.addNewBottom().setVal(STBorder.NONE);
                borders.addNewTop().setVal(STBorder.NONE);
                borders.addNewLeft().setVal(STBorder.NONE);
                borders.addNewRight().setVal(STBorder.NONE);
                borders.addNewInsideH().setVal(STBorder.NONE);
                borders.addNewInsideV().setVal(STBorder.NONE);
                
                priColumnF=0;
                
                for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
                    XWPFTableRow row2 = tableF.getRow(rowIndex);
                    
                    // Agregar primer celda
                    XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
                    paragraph1.setAlignment(ParagraphAlignment.CENTER);
                    
                    XWPFRun run1 = paragraph1.createRun();
                    String[] parts = lstTextFirma.get(priColumnF).split("/");
                    for(String texto: parts) {
                    	run1.setText(texto);estiloNormalTexto(run1);
                    	run1.addBreak();
                    	
                    }
                    run1.addBreak();run1.addBreak();
                    
                    priColumnF++;

                    
                }
          }
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
       
				
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
		
	}
	
	public void formatoCredito_ASR_V(Contrato contratoSelected) throws IOException, XmlException, InvalidFormatException {
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("DE NACIONALIDAD PERUANA, IDENTIFICADO CON DNI. N°44922055, DE OCUPACION EMPRESARIO, DE ESTADO CIVIL "
				+ "CASADO, BAJO RÉGIMEN DE SEPARACIÓN DE PATRIMONIOS INSCRITO EN LA P.E. N° 11385293 DEL REGISTRO PERSONAL DE LA OR DE CHICLAYO, CON "
				+ "DOMICILIO EN CALLE INDUSTRIAL 681 URB. SAN LORENZO, DISTRITO DE JOSÉ LEONARDO ORTIZ, PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, "
				+ "A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
	
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation() == null ? "" :p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null ? "":p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress() == null ? "" : p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail().toUpperCase());estiloNegritaTexto(run);
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO, ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON INTERVENCIÓN Y EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ABARCA BIENES RAÍCES E.I.R.L., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("RUC N° 20609173093, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("TITULAR GERENTE ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11389528 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO FISCAL "
				+ "EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE Y");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC N° 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA "
				+ "CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. VALLE DE CHANCAY / SECTOR YENCALA BOGGIANO / PREDIO FUNDO SANTA ROSA – COD. PREDIO. 7_6159260_27110, ÁREA 1.9600 U.C. "
				+ "27110, DISTRITO DE LAMBAYEQUE, PROVINCIA DE LAMBAYEQUE, DEPARTAMENTO DE LAMBAYEQUE, EN LO SUCESIVO DENOMINADO EL BIEN. LOS LINDEROS, "
				+ "MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N°02266512, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N°II- SEDE CHICLAYO.");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ "
				+ "EL PROYECTO DE LOTIZACIÓN LOS ALTOS DE SAN ROQUE V Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE "
				+ "ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° 02266512.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+(contratoSelected.getLote().getLimiteFrontal() == null ? "" : contratoSelected.getLote().getLimiteFrontal()));
		run.addBreak();
		run.setText("Fondo         : "+(contratoSelected.getLote().getLimiteFondo() == null ? "" : contratoSelected.getLote().getLimiteFondo()));
		run.addBreak();
		run.setText("Derecha     : "+(contratoSelected.getLote().getLimiteDerecha() == null ? "" : contratoSelected.getLote().getLimiteDerecha()));
		run.addBreak();
		run.setText("Izquierda    : "+(contratoSelected.getLote().getLimiteIzquierda() == null ? "" : contratoSelected.getLote().getLimiteIzquierda()));
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, EL MONTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES) ");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("CON DEPÓSITO(S) EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
 		
// 		if(lstCuentaBancaria!=null) {
// 			int count = 1;
// 			for(CuentaBancaria cta:lstCuentaBancaria) {
// 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
// 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
// 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
// 				
// 				if(count==lstCuentaBancaria.size()) {
// 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
// 				}else {
// 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
// 				}
// 				count++;
// 			}
// 		}
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
	
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA; SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, "
				+ "MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y "
				+ "DOCUMENTOS EMITIDOS POR ÉL,  SI EXISTIERA UN RECIBO DE PAGO EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER CANCELADO "
				+ "LAS ANTERIORES.");estiloNormalTexto(run);

		
//		if(lstCuentaBancaria!=null) {
// 			int count = 1;
// 			for(CuentaBancaria cta:lstCuentaBancaria) {
// 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
// 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
// 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
// 				
// 				if(count==lstCuentaBancaria.size()) {
// 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
// 				}else {
// 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
// 				}
// 				count++;
// 			}
// 		}
		
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE "
//				+ "ESTA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE EL (LOS) LOTE(S), "
				+ "SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA, PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, "
				+ "MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE(LOS) LOTE(S), COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A EL (LOS) LOTE(S), "
				+ "SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, "
				+ "SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A EL (LOS) LOTE(S).");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA "
				+ "EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, "
				+ "EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, "
				+ "LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO JUDICIAL DE PRESCRIPCIÓN "
				+ "ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, MEDIDA "
				+ "INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE "
				+ "DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA "
				+ "ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, IMPULSADO POR ALGÚN PRECARIO "
				+ "Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, PERSONAL "
				+ "Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI COMO LA OFICINA DEL REGISTRO "
				+ "PUBLICO CORRESPONDIENTE ASI COMO A REALIZAR EL MISMO PROCEDIMIENTO ANTE LA OFICINA DE REGISTROS PUBLICOS.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN "
				+ "ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) "
				+ "LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE "
				+ "SERVICIO DE AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, "
				+ "QUE PUDIERA AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA "
				+ "A PARTIR DE LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO "
				+ "N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE "
				+ "ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) "
				+ "RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS "
				+ "OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN "
				+ "DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA "
				+ "SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, "
				+ "SOMETERSE A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y "
				+ "SEÑALANDO COMO TALES, LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA PREPAGO "
				+ "DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y SE GENERA "
				+ "UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS "
				+ "EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL  DEUDOR A  ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA "
				+ "LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA IMAGEN "
				+ "FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN EFECTUADO "
				+ "PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();
		run.setText("___________________________________");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("      ALAN CRUZADO BALCÁZAR");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("                  DNI: 44922055");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA INMOBILIARIA S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  

	        
//	        XWPFTable table = document.createTable();
	        
        //Creating first Row
//        XWPFTableRow row1 = table.getRow(0);
//        XWPFTableCell cell = table.getRow(0).getCell(0);
//        cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
//        row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
//
//        //Creating second Row
//        XWPFTableRow row2 = table.createRow();
//        row2.getCell(0).setText("Second Row, First Column");
//        row2.getCell(1).setText("Second Row, Second Column");
//
//        //create third row
//        XWPFTableRow row3 = table.createRow();
//        row3.getCell(0).setText("Third Row, First Column");
//        row3.getCell(1).setText("Third Row, Second Column");
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
     
		
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	} 
	
	public void formatoCredito_higal3_etapa4(Contrato contratoSelected) throws XmlException, InvalidFormatException, FileNotFoundException, IOException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, ALDASA INMOBILIARIA S.A.C., CON RUC Nº 20607274526, REPRESENTADA POR SU " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. "
				+ "SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA)(LOS)SR. (A.) (ES.) ");estiloNormalTexto(run);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:. ");estiloNormalTexto(run);
		
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE "
				+ "LOTIZACIÓN EL HIGAL III ETAPA IV, EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE "
				+ "ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES)");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("EL MONTO DE  CON DEPÓSITO(S) ");estiloNormalTexto(run);
 		
 		
 		if(lstCuentaBancaria!=null) {
 			int count = 1;
 			for(CuentaBancaria cta:lstCuentaBancaria) {
 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
 				
 				if(count==lstCuentaBancaria.size()) {
 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
 				}else {
 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
 				}
 				count++;
 			}
 		}
 		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
 		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("8983003839960, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("00389800300383996043 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO BBVA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("0011 0285 01 00180945, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("011 285 000100180945 46 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("CAJA TRUJILLO ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("122321409341, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80201200232140934153 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTAS DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-4775107, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001477510763, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-02-3090720, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521002309072062; ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y DOCUMENTOS EMITIDOS POR ÉL,  SI EXISTIERA UN RECIBO DE PAGO "
				+ "EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER CANCELADO LAS ANTERIORES.");estiloNormalTexto(run);
	
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE "
//				+ "ESTA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA Y POSTERIOR ESCRITURA PÚBLICA DE COMPRA VENTA, PARA QUE PUEDA(N) REALIZAR "
				+ "LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, "
				+ "PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, "
				+ "MOTIVO POR EL CUAL NO SE ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES "
				+ "DE VALOR, EN RAZÓN DE TRANSFERIRSE EL INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);

		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y "
				+ "DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS "
				+ "O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR "
				+ "EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O "
				+ "PROCESO JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, PROCESAL Y/O "
				+ "ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE "
				+ "Y ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA, UNA VEZ QUE HAYA REALIZADO EL PAGO TOTAL DEL SALDO DE LA COMPRA VENTA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN "
				+ "ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) "
				+ "LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA AFECTAR "
				+ "EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA EL DIA DE PRODUCIDA LA TRANSFERENCIA, FECHA A PARTIR DE "
				+ "LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA Y ESCRITURA PÚBLICA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO N°1345 "
				+ "Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, "
				+ "EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE "
				+ "EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS "
				+ "COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR "
				+ "A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD "
				+ "DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA "
				+ "JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS CONSIGNADOS "
				+ "EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME AL "
				+ "ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE "
				+ "5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y "
				+ "SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA "
				+ "PREPAGO DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y "
				+ "SE GENERA UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL SALDO DEUDOR A  ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA "
				+ "LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA "
				+ "IMAGEN FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN "
				+ "EFECTUADO PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTextFirma = new ArrayList<>();
		String textF1 = "___________________________________/ALDASA INMOBILIARIA S.A.C./RUC: 20607274526";lstTextFirma.add(textF1);
		String textF2="";
		String textF3="";
		String textF4="";
		String textF5="";
		String textF6="";
		
		int contF = 1;
		for(Person p: lstPersonas) {
			if(contF==1) {
				textF2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==2) {
				textF3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==3) {
				textF4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==4) {
				textF5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==5) {
				textF6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			contF++;
		}
		
		lstTextFirma.add(textF2);
		lstTextFirma.add(textF3);
		lstTextFirma.add(textF4);
		lstTextFirma.add(textF5);
		lstTextFirma.add(textF6);
		
		
		XWPFTable tableF = document.createTable(3, 2);   
        setTableWidth(tableF, "9000");  
        
        CTTblPr tblPr = tableF.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumnF++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumnF++;
        }
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA INMOBILIARIA S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
        
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void formatoCredito_ASR_IV(Contrato contratoSelected) throws IOException, XmlException, InvalidFormatException {
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, ABARCA BIENES RAÍCES E.I.R.L., CON RUC N° 20609173093, "
				+ "REPRESENTADA POR SU" );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("TITULAR GERENTE ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11389528 "); estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO FISCAL "
				+ "EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE "
				+ "DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail().toUpperCase());estiloNegritaTexto(run);
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO, ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON INTERVENCIÓN DE EL SR. ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DE NACIONALIDAD PERUANA, IDENTIFICADO CON DNI. N°44922055, DE OCUPACION EMPRESARIO, DE ESTADO CIVIL "
				+ "CASADO, BAJO RÉGIMEN DE SEPARACIÓN DE PATRIMONIOS INSCRITO EN LA P.E. N° 11385293 DEL REGISTRO PERSONAL DE LA OR DE CHICLAYO, CON "
				+ "DOMICILIO EN CALLE INDUSTRIAL 681 URB. SAN LORENZO, DISTRITO DE JOSÉ LEONARDO ORTIZ, PROVINCIA DE CHICLAYO, DEPARTAMENTO DE "
				+ "LAMBAYEQUE; CON EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC N° 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA CON "
				+ "ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);


		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. VALLE DE CHANCAY / SECTOR YENCALA BOGGIANO / PREDIO YENCALA BOGGIANO– COD. PREDIO. 7_6159260_67034, ÁREA 4.1730 U.C. "
				+ "67034, DISTRITO DE LAMBAYEQUE, PROVINCIA DE LAMBAYEQUE, DEPARTAMENTO DE LAMBAYEQUE, EN LO SUCESIVO DENOMINADO EL BIEN. LOS LINDEROS, "
				+ "MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N°11072174, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N°II- SEDE CHICLAYO.");estiloNormalTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("QUE CON FECHA 18 DE MARZO DE 2023 SE SUSCRIBIÓ UN CONTRATO DE COMPRA VENTA CON ARRAS CONFIRMATORIAS ENTRE ALAN CRUZADO BALCAZAR Y "
				+ "ABARCA BIENES RAÍCES EIRL, MEDIANTE EL CUAL SE ADQUIRIO LA PROPIEDAD DESCRTITA EN LA CLAUSULA 1.1 PARA EL DESARROLLO DEL PROYECTO DE "
				+ "LOTIZACION MATERIA DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
				
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ "
				+ "EL PROYECTO DE LOTIZACIÓN LOS ALTOS DE SAN ROQUE IV Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE "
				+ "CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° 11072174.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, EL MONTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES) ");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("CON DEPÓSITO(S) EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
 		
// 		if(lstCuentaBancaria!=null) {
// 			int count = 1;
// 			for(CuentaBancaria cta:lstCuentaBancaria) {
// 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
// 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
// 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
// 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
// 				
// 				if(count==lstCuentaBancaria.size()) {
// 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
// 				}else {
// 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
// 				}
// 				count++;
// 			}
// 		}
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA; SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, "
				+ "MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y "
				+ "DOCUMENTOS EMITIDOS POR ÉL,  SI EXISTIERA UN RECIBO DE PAGO EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER CANCELADO "
				+ "LAS ANTERIORES.");estiloNormalTexto(run);
		
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE "
//				+ "ESTA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE EL (LOS) LOTE(S), "
				+ "SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA, PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, "
				+ "MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE(LOS) LOTE(S), COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A EL (LOS) LOTE(S), "
				+ "SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, "
				+ "SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A EL (LOS) LOTE(S).");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA "
				+ "EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, "
				+ "EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, "
				+ "LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO JUDICIAL DE PRESCRIPCIÓN "
				+ "ADQUISITIVA DE DOMINIO, REIVINDICACIN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, MEDIDA "
				+ "INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE "
				+ "DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN CONOCER LA SITUACIÓN ACTUAL, FÍSICA, LEGAL Y ADMINISTRATIVA DEL INMUEBLE. "
				+ "SIN EMBARGO, EL VENDEDOR SE OBLIGA AL SANEAMIENTO DE LEY SOBRE LAS CARGAS Y GRAVÁMENES QUE PESARAN EN EL INMUEBLE MATERIA DE TRANSFERENCIA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA "
				+ "ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, IMPULSADO POR ALGÚN PRECARIO "
				+ "Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, PERSONAL "
				+ "Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run); 
	
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UNA VEZ ENTREGADA LA MINUTA FIRMADA POR LA PARTE VENDEDORA A ");estiloNormalTexto(run); 
		run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run.setText("ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL ASI COMO LA OFICINA DEL REGISTRO "
				+ "PUBLICO CORRESPONDIENTE ASI COMO A REALIZAR EL MISMO PROCEDIMIENTO ANTE LA OFICINA DE REGISTROS PUBLICOS.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN "
				+ "ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) "
				+ "LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE "
				+ "SERVICIO DE AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, "
				+ "QUE PUDIERA AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA LA FIRMA DE LA MINUTA, FECHA "
				+ "A PARTIR DE LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO "
				+ "N°1435 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE "
				+ "ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) "
				+ "RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS "
				+ "OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN "
				+ "DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA "
				+ "SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, "
				+ "SOMETERSE A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y "
				+ "SEÑALANDO COMO TALES, LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME "
				+ "AL ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO "
				+ "MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR "
				+ "NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA PREPAGO "
				+ "DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y SE GENERA "
				+ "UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO AL AMPARO DEL ARTÍCULO 1430 DEL CÓDIGO CIVIL; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL SALDO DEUDOR A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA "
				+ "LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA IMAGEN "
				+ "FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN EFECTUADO "
				+ "PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();
		run.setText("___________________________________");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("      ALAN CRUZADO BALCÁZAR");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("                  DNI: 44922055");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA INMOBILIARIA S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  

	        
//	        XWPFTable table = document.createTable();
	        
        //Creating first Row
//        XWPFTableRow row1 = table.getRow(0);
//        XWPFTableCell cell = table.getRow(0).getCell(0);
//        cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
//        row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
//
//        //Creating second Row
//        XWPFTableRow row2 = table.createRow();
//        row2.getCell(0).setText("Second Row, First Column");
//        row2.getCell(1).setText("Second Row, Second Column");
//
//        //create third row
//        XWPFTableRow row3 = table.createRow();
//        row3.getCell(0).setText("Third Row, First Column");
//        row3.getCell(1).setText("Third Row, Second Column");
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
		
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}  
	
	public void formatoCredito_VDA(Contrato contratoSelected) throws IOException, XmlException, InvalidFormatException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, ABARCA BIENES RAÍCES E.I.R.L., CON RUC Nº 20609173093, REPRESENTADA POR SU " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("TITULAR GERENTE ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11389528 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. "
				+ "SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA)(LOS)SR. (A.) (ES.) ");estiloNormalTexto(run);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
				
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON INTERVENCIÓN DE EL SR. ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DE NACIONALIDAD PERUANA, IDENTIFICADO CON DNI. N°44922055, DE OCUPACION EMPRESARIO, DE ESTADO CIVIL CASADO, BAJO RÉGIMEN DE SEPARACIÓN DE "
				+ "PATRIMONIOS INSCRITO EN LA P.E. Nº 11385293 DEL REGISTRO PERSONAL DE LA OR DE CHICLAYO, CON DOMICILIO EN CALLE INDUSTRIAL 681 URB. SAN LORENZO, DISTRITO DE JOSÉ LEONARDO "
				+ "ORTIZ, PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; CON EL RESPALDO COMERCIAL DE ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C., ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("CON RUC Nº 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, "
				+ "DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);
	
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE "
				+ "LOTIZACIÓN VALLE DEL ÁGUILA I Y EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE "
				+ "ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, EL MONTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES) ");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("CON DEPÓSITO(S) EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);

 		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825505, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482550520, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("7003004825512, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("003-700-00300482551226, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA(S) DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-6851216, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001685121664; ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y DOCUMENTOS EMITIDOS POR ÉL, "
				+ "SI EXISTIERA UN RECIBO DE PAGO EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER CANCELADO LAS ANTERIORES.");estiloNormalTexto(run);		
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE "
//				+ "ESTA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA Y POSTERIOR ESCRITURA PÚBLICA DE COMPRA VENTA, PARA QUE PUEDA(N) REALIZAR "
				+ "LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, "
				+ "PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, "
				+ "MOTIVO POR EL CUAL NO SE ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES "
				+ "DE VALOR, EN RAZÓN DE TRANSFERIRSE EL INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);

		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y "
				+ "DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS "
				+ "O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR "
				+ "EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O "
				+ "PROCESO JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, PROCESAL Y/O "
				+ "ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UNA VEZ CANCELADO EL SALDO TOTAL POR LA COMPRA VENTA DEL INMUEBLE, ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) "
				+ "ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE "
				+ "Y ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA, UNA VEZ QUE HAYA REALIZADO EL PAGO TOTAL DEL SALDO DE LA COMPRA VENTA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN "
				+ "ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) "
				+ "LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA AFECTAR "
				+ "EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA EL DIA DE PRODUCIDA LA TRANSFERENCIA, FECHA A PARTIR DE "
				+ "LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA Y ESCRITURA PÚBLICA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO N°1345 "
				+ "Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, "
				+ "EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE "
				+ "EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS "
				+ "COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR "
				+ "A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD "
				+ "DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA "
				+ "JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS CONSIGNADOS "
				+ "EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME AL "
				+ "ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE "
				+ "5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y "
				+ "SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA "
				+ "PREPAGO DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y "
				+ "SE GENERA UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL SALDO DEUDOR A  ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA "
				+ "LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA "
				+ "IMAGEN FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN "
				+ "EFECTUADO PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTextFirma = new ArrayList<>();
		String textF1 = "___________________________________/ABARCA BIENES RAICES E.I.R.L/RUC: 20609173093";lstTextFirma.add(textF1);
		String textF2="";
		String textF3="";
		String textF4="";
		String textF5="";
		String textF6="";
		
		int contF = 1;
		for(Person p: lstPersonas) {
			if(contF==1) {
				textF2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==2) {
				textF3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==3) {
				textF4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==4) {
				textF5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==5) {
				textF6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			contF++;
		}
		
		lstTextFirma.add(textF2);
		lstTextFirma.add(textF3);
		lstTextFirma.add(textF4);
		lstTextFirma.add(textF5);
		lstTextFirma.add(textF6);
		
		
		XWPFTable tableF = document.createTable(3, 2);   
        setTableWidth(tableF, "9000");  
        
        CTTblPr tblPr = tableF.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumnF++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumnF++;
        }
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ABARCA BIENES RAICES E.I.R.L.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
        
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void formatoCredito_higal3_etapa3(Contrato contratoSelected) throws XmlException, InvalidFormatException, FileNotFoundException, IOException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, ALDASA INMOBILIARIA S.A.C., CON RUC Nº 20607274526, REPRESENTADA POR SU " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. "
				+ "SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA)(LOS)SR. (A.) (ES.) ");estiloNormalTexto(run);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:. ");estiloNormalTexto(run);
		
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE "
				+ "LOTIZACIÓN EL HIGAL III ETAPA III, EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE "
				+ "ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES)");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("EL MONTO DE  CON DEPÓSITO(S) ");estiloNormalTexto(run);
 		
 		
 		if(lstCuentaBancaria!=null) {
 			int count = 1;
 			for(CuentaBancaria cta:lstCuentaBancaria) {
 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
 				
 				if(count==lstCuentaBancaria.size()) {
 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
 				}else {
 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
 				}
 				count++;
 			}
 		}
 		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
 		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("8983003839960, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("00389800300383996043 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO BBVA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("0011 0285 01 00180945, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("011 285 000100180945 46 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("CAJA TRUJILLO ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("122321409341, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80201200232140934153 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTAS DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-4775107, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001477510763, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-02-3090720, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521002309072062; ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y DOCUMENTOS EMITIDOS POR ÉL,  SI EXISTIERA UN RECIBO DE PAGO "
				+ "EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER CANCELADO LAS ANTERIORES.");estiloNormalTexto(run);
	
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE "
//				+ "ESTA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA Y POSTERIOR ESCRITURA PÚBLICA DE COMPRA VENTA, PARA QUE PUEDA(N) REALIZAR "
				+ "LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, "
				+ "PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, "
				+ "MOTIVO POR EL CUAL NO SE ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES "
				+ "DE VALOR, EN RAZÓN DE TRANSFERIRSE EL INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);

		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y "
				+ "DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS "
				+ "O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR "
				+ "EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O "
				+ "PROCESO JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, PROCESAL Y/O "
				+ "ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UNA VEZ CANCELADO EL SALDO TOTAL POR LA COMPRA VENTA DEL INMUEBLE, ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) "
				+ "ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE "
				+ "Y ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA, UNA VEZ QUE HAYA REALIZADO EL PAGO TOTAL DEL SALDO DE LA COMPRA VENTA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN "
				+ "ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) "
				+ "LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA AFECTAR "
				+ "EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA EL DIA DE PRODUCIDA LA TRANSFERENCIA, FECHA A PARTIR DE "
				+ "LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA Y ESCRITURA PÚBLICA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO N°1345 "
				+ "Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, "
				+ "EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE "
				+ "EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS "
				+ "COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR "
				+ "A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD "
				+ "DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA "
				+ "JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS CONSIGNADOS "
				+ "EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME AL "
				+ "ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE "
				+ "5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y "
				+ "SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA "
				+ "PREPAGO DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y "
				+ "SE GENERA UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL SALDO DEUDOR A  ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA "
				+ "LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA "
				+ "IMAGEN FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN "
				+ "EFECTUADO PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTextFirma = new ArrayList<>();
		String textF1 = "___________________________________/ALDASA INMOBILIARIA S.A.C./RUC: 20607274526";lstTextFirma.add(textF1);
		String textF2="";
		String textF3="";
		String textF4="";
		String textF5="";
		String textF6="";
		
		int contF = 1;
		for(Person p: lstPersonas) {
			if(contF==1) {
				textF2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==2) {
				textF3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==3) {
				textF4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==4) {
				textF5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==5) {
				textF6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			contF++;
		}
		
		lstTextFirma.add(textF2);
		lstTextFirma.add(textF3);
		lstTextFirma.add(textF4);
		lstTextFirma.add(textF5);
		lstTextFirma.add(textF6);
		
		
		XWPFTable tableF = document.createTable(3, 2);   
        setTableWidth(tableF, "9000");  
        
        CTTblPr tblPr = tableF.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumnF++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumnF++;
        }
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA INMOBILIARIA S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  
        
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	public void formatoCredito_higal3_etapa1(Contrato contratoSelected) throws XmlException, InvalidFormatException, FileNotFoundException, IOException {
		String areaHectarea = contratoSelected.getLote().getProject().getAreaHectarea();
		String unidadCatastral = contratoSelected.getLote().getProject().getUnidadCatastral();
		String numPartidaElectronica = contratoSelected.getLote().getProject().getNumPartidaElectronica();
		String codigoPredio = contratoSelected.getLote().getProject().getCodigoPredio();
		
		ProyectoPartida busqueda = proyectoPartidaService.findByEstadoAndProyectoAndManzana(true, contratoSelected.getLote().getProject(),contratoSelected.getLote().getManzana()); 
		if(busqueda!=null) {
			areaHectarea = busqueda.getAreaHectarea();
			unidadCatastral = busqueda.getUnidadCatastral();
			numPartidaElectronica = busqueda.getNumPartidaElectronica();
			codigoPredio = busqueda.getCodigoPredio();
		}
		
		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN DE UNA PARTE, ALDASA INMOBILIARIA S.A.C., CON RUC Nº 20607274526, REPRESENTADA POR SU " );estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);				
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N°44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA Nº 11352661 ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL Nº II - SEDE - CHICLAYO, CON DOMICILIO FISCAL EN CALLE ANCÓN 136 URB. "
				+ "SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE, A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA)(LOS)SR. (A.) (ES.) ");estiloNormalTexto(run);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation()==null?"XXXXXXXXXXX": p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus()==null?"XXXXXXXXXXX": p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni()==null?"XXXXXXXXXXX":p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone()==null?"XXXXXXXXXXX":p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail()==null?"XXXXXXXXXXX":p.getEmail().toUpperCase());estiloNegritaTexto(run); 
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress()==null?"XXXXXXXXXXX":p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			
			
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(" Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:. ");estiloNormalTexto(run);
		
		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+codigoPredio.toUpperCase()+", ÁREA "
				+ areaHectarea.toUpperCase()+" U.C. "+unidadCatastral.toUpperCase()+", DISTRITO DE "+contratoSelected.getLote().getProject().getDistrict().getName().toUpperCase()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName().toUpperCase()+", DEPARTAMENTO DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName().toUpperCase()+", EN LO SUCESIVO DENOMINADO EL "
				+ "BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN INSCRITOS EN LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA N° "+numPartidaElectronica.toUpperCase()+", ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° "+contratoSelected.getLote().getProject().getZonaRegistral().toUpperCase()+".");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE "
				+ "LOTIZACIÓN EL HIGAL III ETAPA I, EL CUAL ES MATERIA DE VENTA A TRAVÉS DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
				
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE "
				+ "ESTE CONTRATO, EL (LOS) CUAL(ES) TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS:");estiloNormalTexto(run); 

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA: N° "+numPartidaElectronica+".");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SIENDO ASI, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA Y LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACUERDAN DE FORMA EXPRESA E IRREVOCABLE QUE LAS MEDIDAS Y/O AREA DE EL (LOS) LOTE(S) "
				+ "PORPORCIONADAS MEDIANTE EL PRESENTE CONTRATO PODRIAN TOLERAR VARIACIONES MÍNIMAS CONFORME AL ARTICULO 1577° DEL CODIGO CIVIL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES)");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("EL MONTO DE  CON DEPÓSITO(S) ");estiloNormalTexto(run);
 		
 		
 		if(lstCuentaBancaria!=null) {
 			int count = 1;
 			for(CuentaBancaria cta:lstCuentaBancaria) {
 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
 				
 				if(count==lstCuentaBancaria.size()) {
 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
 				}else {
 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
 				}
 				count++;
 			}
 		}
 		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
 		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO INTERBANK, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("8983003839960, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("00389800300383996043 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DEL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("BANCO BBVA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("0011 0285 01 00180945, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("011 285 000100180945 46 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("CAJA TRUJILLO ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("122321409341, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80201200232140934153 ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y/O EN CUENTAS DE CAJA PIURA EN SOLES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-01-4775107, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521001477510763, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EN DÓLARES ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("210-02-3090720, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("80104521002309072062; ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y DOCUMENTOS EMITIDOS POR ÉL,  SI EXISTIERA UN RECIBO DE PAGO "
				+ "EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER CANCELADO LAS ANTERIORES.");estiloNormalTexto(run);
	
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE "
//				+ "ESTA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA Y POSTERIOR ESCRITURA PÚBLICA DE COMPRA VENTA, PARA QUE PUEDA(N) REALIZAR "
				+ "LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, "
				+ "PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL INMUEBLE, "
				+ "MOTIVO POR EL CUAL NO SE ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA O ASPECTO, NI AJUSTES "
				+ "DE VALOR, EN RAZÓN DE TRANSFERIRSE EL INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);

		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y "
				+ "DERECHOS SOBRE ÉL, LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA. ");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA ENTREGA FÍSICA DE LOS LOTES SE REALIZARÁ UNA VEZ QUE SE COMPLETE EL PROYECTO INMOBILIARIO "
				+ "QUE PUEDE ESTAR SUJETO A MODIFICACIONES PREVIA COMUNICACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PERO QUE SE HARÁ EFECTIVA LA TRANSFERENCIA DE DERECHOS Y POSESIÓN EN EL MOMENTO QUE SE CULMINE EL "
				+ "PROYECTO INMOBILIARIO.");estiloNormalTexto(run);

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN TAL SENTIDO, LA PARTE COMPRADORA, DE MANERA INCONDICIONAL E IRREVOCABLE, RECONOCE QUE EL "
				+ "(LOS) LOTE(S) SI EXISTE(N) A LA FECHA DE SUSCRIPCION DEL PRESENTE CONTRATO, SINO QUE SERA ENTREGADO DENTRO DEL PLAZO MAXIMO DEL PROYECTO.");estiloNormalTexto(run);

		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS "
				+ "O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR "
				+ "EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O "
				+ "PROCESO JUDICIAL DE PRESCRIPCIÓN ADQUISITIVA DE DOMINIO, REIVINDICACIÓN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, "
				+ "MEDIDA INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, PROCESAL Y/O "
				+ "ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, "
				+ "IMPULSADO POR ALGÚN PRECARIO Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, "
				+ "PERSONAL Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UNA VEZ CANCELADO EL SALDO TOTAL POR LA COMPRA VENTA DEL INMUEBLE, ES DE SU CARGO REALIZAR LA INDEPENDIZACIÓN DE SU(S) LOTE(S) "
				+ "ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE "
				+ "Y ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA, UNA VEZ QUE HAYA REALIZADO EL PAGO TOTAL DEL SALDO DE LA COMPRA VENTA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("F) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODA DOCUMENTACIÓN LEGAL (MINUTAS ACLARATORIAS, ESCRITURAS PÚBLICAS QUE ESTAS GENEREN, "
				+ "ENTRE OTRAS) Y ADMINISTRATIVA NECESARIA PARA LOGRAR LA PUESTA EN PRÁCTICA DEL PRESENTE CONTRATO Y SU INSCRIPCIÓN EN LOS REGISTROS PÚBLICOS. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("G) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL COMPRADOR REALIZA TODAS LAS GESTIONES NECESARIAS Y SUSCRIBIR TODOS LOS DOCUMENTOS QUE CORRESPONDAN "
				+ "ANTE LAS ENTIDADES PRESTADORAS DE SERVICIOS PÚBLICOS PARA OBTENER EL SUMINISTRO ELÉCTRICO Y/O SANITARIO INDEPENDIENTE DE EL (LOS) "
				+ "LOTE(S), ASI COMO PAGAR LOS DERECHOS CORRESPONDIENTES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA Y PARQUES HABILITADOS, AFIRMAMENTO DE CALLES "
				+ "PRINCIPALES, AVENIDAS Y ÁREAS VERDES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTA, PARA LOS RESPECTIVOS TRÁMITES QUE TENGAN QUE REALIZAR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("SUSCRIBIR TODOS LOS DOCUMENTOS QUE SEAN NECESARIOS, A FIN DE QUE SE FORMALICE LA TRANSFERENCIA "
				+ "DE PROPIEDAD DE EL INMUEBLE A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESPUÉS DE CULMINADO EL PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE SERVICIO DE "
				+ "AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN DE MEJORAS, QUE PUDIERA AFECTAR "
				+ "EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA EL DIA DE PRODUCIDA LA TRANSFERENCIA, FECHA A PARTIR DE "
				+ "LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA Y ESCRITURA PÚBLICA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD CON EL ARTÍCULO N°1345 "
				+ "Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, "
				+ "EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA Y AMBAS PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE "
				+ "EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS "
				+ "COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR "
				+ "A TRAVÉS DE CARTA SIMPLE, NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD "
				+ "DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, SOMETERSE A LA "
				+ "JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y SEÑALANDO COMO TALES, LOS CONSIGNADOS "
				+ "EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, "
				+ "LUGARES A LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE CONFORME AL "
				+ "ARTICULO 40° DEL CODIGO CIVIL, QUE SERA NOTIFICADA MEDIANTE CARTA CURSADA POR CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE "
				+ "5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y "
				+ "SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA "
				+ "PREPAGO DE CAPITAL; EN CASO, QUE EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y "
				+ "SE GENERA UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL SALDO DEUDOR A  ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA "
				+ "LO CUAL EL NOTIFICADOR SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA "
				+ "IMAGEN FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN "
				+ "EFECTUADO PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS "
				+ "NORMAS DEL CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();     
		
		
		// ************************** TABLAS **************************
		
		List<String> lstTextFirma = new ArrayList<>();
		String textF1 = "___________________________________/ALDASA INMOBILIARIA S.A.C./RUC: 20607274526";lstTextFirma.add(textF1);
		String textF2="";
		String textF3="";
		String textF4="";
		String textF5="";
		String textF6="";
		
		int contF = 1;
		for(Person p: lstPersonas) {
			if(contF==1) {
				textF2="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==2) {
				textF3="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==3) {
				textF4="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==4) {
				textF5="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			if(contF==5) {
				textF6="___________________________________/"+p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase()+"/DNI: "+p.getDni().toUpperCase();
			}
			
			contF++;
		}
		
		lstTextFirma.add(textF2);
		lstTextFirma.add(textF3);
		lstTextFirma.add(textF4);
		lstTextFirma.add(textF5);
		lstTextFirma.add(textF6);
		
		
		XWPFTable tableF = document.createTable(3, 2);   
        setTableWidth(tableF, "9000");  
        
        CTTblPr tblPr = tableF.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);
        
        int priColumnF=0;
        
        for (int rowIndex = 0; rowIndex < tableF.getNumberOfRows(); rowIndex++) {
            XWPFTableRow row2 = tableF.getRow(rowIndex);
            
            // Agregar primer celda
            XWPFParagraph paragraph1 = row2.getCell(0).addParagraph();
            paragraph1.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFRun run1 = paragraph1.createRun();
            String[] parts = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts) {
            	run1.setText(texto);estiloNormalTexto(run1);
            	run1.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            
            priColumnF++;

            // Agregar segunda celda
            XWPFParagraph paragraph22 = row2.getCell(1).addParagraph();
            paragraph22.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run2 = paragraph22.createRun();
            String[] parts2 = lstTextFirma.get(priColumnF).split("/");
            for(String texto: parts2) {
            	run2.setText(texto);estiloNormalTexto(run2);
            	run2.addBreak();
            	
            }
            run1.addBreak();run1.addBreak();
            priColumnF++;
        }
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA INMOBILIARIA S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  
        
        
        List<PlantillaVenta> plantilla = plantillaVentaService.findByEstadoAndLote("Aprobado", contratoSelected.getLote());
        if(!plantilla.isEmpty()) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(plantilla.get(0), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";
                document.addPictureData(imageStream, pictureType);

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}	
        }
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}

	public void formatoCredito(Contrato contratoSelected) throws IOException, XmlException, InvalidFormatException {

		// initialize a blank document
		XWPFDocument document = new XWPFDocument();
		// create a new file
		// create a new paragraph paragraph
		XWPFParagraph paragraph = document.createParagraph();
		paragraph.setAlignment(ParagraphAlignment.CENTER);
		
		XWPFRun runTitle = paragraph.createRun();
		runTitle.setText("CONTRATO DE COMPRA VENTA DE BIEN INMUEBLE AL CRÉDITO");
		runTitle.setBold(true);
		runTitle.setFontFamily("Century Gothic");
		runTitle.setFontSize(12);

		
		XWPFParagraph paragraph2 = document.createParagraph();
		paragraph2.setAlignment(ParagraphAlignment.BOTH);
		
		XWPFRun run = paragraph2.createRun();
		run.setText("POR INTERMEDIO DEL PRESENTE DOCUMENTO QUE CELEBRAN, DE UNA PARTE, " );estiloNormalTexto(run);
		
		run = paragraph2.createRun();run.setText("ALDASA INMOBILIARIA S.A.C.");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText(", CON RUC N° 20607274526, REPRESENTADA POR SU ");estiloNormalTexto(run);
				
		run = paragraph2.createRun();run.setText("GERENTE GENERAL ALAN CRUZADO BALCÁZAR, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("IDENTIFICADO CON DNI. N° 44922055, DEBIDAMENTE INSCRITO EN LA ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("PARTIDA ELECTRÓNICA N° 11352661 "); estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("DEL REGISTRO DE PERSONAS JURÍDICAS DE LA ZONA REGISTRAL N° II - SEDE - CHICLAYO, CON DOMICILIO EN CALLE ANCÓN 136 URB. SANTA VICTORIA, DISTRITO Y PROVINCIA DE CHICLAYO, DEPARTAMENTO DE LAMBAYEQUE; A QUIEN SE LE DENOMINARÁ EN LO SUCESIVO ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText("LA PARTE VENDEDORA; ");estiloNegritaTexto(run); 
		run = paragraph2.createRun();run.setText("A FAVOR DE EL (LA) (LOS) SR. (A.) (ES.) ");run.setFontFamily("Century Gothic");run.setFontSize(9);
		
		List<Person> lstPersonas = new ArrayList<>();
		if(contratoSelected.getPersonVenta()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta());
		}
		if(contratoSelected.getPersonVenta2()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta2());
		}
		if(contratoSelected.getPersonVenta3()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta3());
		}
		if(contratoSelected.getPersonVenta4()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta4());
		}
		if(contratoSelected.getPersonVenta5()!=null) {
			lstPersonas.add(contratoSelected.getPersonVenta5());
		}
		
		int contador = 1;
		for(Person p: lstPersonas) {
			run = paragraph2.createRun();run.setText(p.getNames().toUpperCase()+" "+p.getSurnames().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DE OCUPACION ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getOccupation().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", ESTADO CIVIL ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCivilStatus().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", IDENTIFICADO(A) CON DNI N° ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDni());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CON DOMICILIO EN ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getAddress().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DISTRITO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", PROVINCIA DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", DEPARTAMENTO DE ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getDistrict().getProvince().getDepartment().getName().toUpperCase());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CELULAR ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getCellphone());estiloNegritaTexto(run);
			run = paragraph2.createRun();run.setText(", CORREO ELECTRONICO ");estiloNormalTexto(run);
			run = paragraph2.createRun();run.setText(p.getEmail().toUpperCase());estiloNegritaTexto(run);
			
			
			if(lstPersonas.size()==contador){
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO, ");estiloNormalTexto(run);
			}else {
				run = paragraph2.createRun();run.setText(", PARA ESTE ACTO Y ");estiloNormalTexto(run);
			}
			contador++;
		}
		run = paragraph2.createRun();run.setText("A QUIEN(ES) EN LO SUCESIVO SE LE(S) DENOMINARÁ");estiloNormalTexto(run);
		run = paragraph2.createRun();run.setText(" LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragraph2.createRun();run.setText("EL CONTRATO SE CELEBRA CON ARREGLO A LAS SIGUIENTES CONSIDERACIONES:");estiloNormalTexto(run);

		
		XWPFParagraph paragraphPrimero = document.createParagraph();
		paragraphPrimero.setAlignment(ParagraphAlignment.LEFT);
		
		XWPFRun runPrimero = paragraphPrimero.createRun();
		runPrimero.setText("PRIMERO.");estiloNegritaTexto(runPrimero);
		runPrimero.setUnderline(UnderlinePatterns.SINGLE);
		
		
		

		String cTAbstractNumBulletXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Symbol\" w:hAnsi=\"Symbol\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"o\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Courier New\" w:hAnsi=\"Courier New\" w:cs=\"Courier New\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr><w:rPr><w:rFonts w:ascii=\"Wingdings\" w:hAnsi=\"Wingdings\" w:hint=\"default\"/></w:rPr></w:lvl>"
				+ "</w:abstractNum>";

		String cTAbstractNumDecimalXML = "<w:abstractNum xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:abstractNumId=\"0\">"
				+ "<w:multiLevelType w:val=\"hybridMultilevel\"/>"
				+ "<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"1\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"1440\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "<w:lvl w:ilvl=\"2\" w:tentative=\"1\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.%2.%3\"/><w:lvlJc w:val=\"left\"/><w:pPr><w:ind w:left=\"2160\" w:hanging=\"360\"/></w:pPr></w:lvl>"
				+ "</w:abstractNum>";

				
		CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumBulletXML);
//	CTNumbering cTNumbering = CTNumbering.Factory.parse(cTAbstractNumDecimalXML);
		CTAbstractNum cTAbstractNum = cTNumbering.getAbstractNumArray(0);
		XWPFAbstractNum abstractNum = new XWPFAbstractNum(cTAbstractNum);
		XWPFNumbering numbering = document.createNumbering();
		BigInteger abstractNumID = numbering.addAbstractNum(abstractNum);
		BigInteger numID = numbering.addNum(abstractNumID);

		XWPFParagraph paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ANTEDEDENTES");estiloNegritaTexto(run);

		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("ES PROPIETARIO DE LOS BIENES INMUEBLES IDENTIFICADOS COMO: ");estiloNormalTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UBIC, RUR. "+contratoSelected.getLote().getProject().getUbicacion().toUpperCase()+" / SECTOR "+contratoSelected.getLote().getProject().getSector().toUpperCase()+" / PREDIO "+contratoSelected.getLote().getProject().getPredio().toUpperCase()+" – COD. PREDIO. "+contratoSelected.getLote().getProject().getCodigoPredio().toUpperCase()+", "
						+ "ÁREA "+contratoSelected.getLote().getProject().getAreaHectarea().toUpperCase()+" U.C. "+contratoSelected.getLote().getProject().getUnidadCatastral().toUpperCase()+", DISTRITO "
						+ "DE "+contratoSelected.getLote().getProject().getDistrict().getName()+", PROVINCIA DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getName()+", DEPARTAMENTO "
						+ "DE "+contratoSelected.getLote().getProject().getDistrict().getProvince().getDepartment().getName()+", "
						+ "EN LO SUCESIVO DENOMINADO EL BIEN. LOS LINDEROS, MEDIDAS PERIMÉTRICAS, DESCRIPCIÓN Y DOMINIO DEL BIEN CORREN "
						+ "INSCRITOS EN LA PARTIDA ELECTRÓNICA N° ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getLote().getProject().getNumPartidaElectronica());estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText(", DEL REGISTRO DE PREDIOS DE LA ZONA REGISTRAL N° ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getLote().getProject().getZonaRegistral()+".");estiloNegritaTexto(run); 
		

		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText(
				"LOS PREDIOS SEÑALADOS EN LOS PÁRRAFOS QUE PRECEDEN, FORMAN UN SOLO PREDIO EN TERRENO Y UBICACIÓN FÍSICA, "
						+ "EN EL CUAL SE DESARROLLARÁ EL PROYECTO DE LOTIZACIÓN "+contratoSelected.getLote().getProject().getName().toUpperCase()+" Y EL CUAL ES MATERIA DE VENTA A "
						+ "TRAVÉS DEL PRESENTE CONTRATO. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEGUNDO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBJETO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("POR EL PRESENTE CONTRATO, ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("VENDE A LA ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TERRENO(S) POR INDEPENDIZAR DEL BIEN DE MAYOR EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO, EL (LOS) CUAL(ES) "
				+ "TIENE(N) LAS SIGUIENTES CARACTERÍSTICAS: ");estiloNormalTexto(run); 
		
		
		
	

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" (ÁREA TOTAL "+String.format("%,.2f",contratoSelected.getLote().getArea()) +" M2)");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("EL ÁREA DE EL LOTE, MATERIA DE ESTE CONTRATO, SE ENCUENTRA DENTRO DE LA MANZANA "+contratoSelected.getLote().getManzana().getName()+" LOTE "+contratoSelected.getLote().getNumberLote()+" "
				+ "EN LA CUAL CONSTA UN ÁREA DE "+String.format("%,.2f",contratoSelected.getLote().getArea())+" M2 Y QUE FORMA PARTE DEL PROYECTO DE LOTIZACIÓN DEL BIEN DE MAYOR "
				+ "EXTENSIÓN ESPECIFICADO EN LA CLÁUSULA PRIMERA DE ESTE CONTRATO ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("PARTIDA ELECTRÓNICA:"+contratoSelected.getLote().getProject().getNumPartidaElectronica());estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.setUnderline(UnderlinePatterns.SINGLE); 
		run.setText("LINDEROS Y MEDIDAS PERIMÉTRICAS:");estiloNegritaTexto(run);
		

		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("Área del lote: "+String.format("%,.2f",contratoSelected.getLote().getArea())+" m2");estiloNormalTexto(run);
		run.addBreak();
		run.setText("Perímetro del lote: "+String.format("%,.2f",contratoSelected.getLote().getPerimetro())+" ml ");estiloNormalTexto(run);
		run.addBreak();
		run.addBreak();
		run.setText("LINDEROS");
		run.addBreak();
		run.setText("Frente         : "+contratoSelected.getLote().getLimiteFrontal());
		run.addBreak();
		run.setText("Fondo         : "+contratoSelected.getLote().getLimiteFondo());
		run.addBreak();
		run.setText("Derecha     : "+contratoSelected.getLote().getLimiteDerecha());
		run.addBreak();
		run.setText("Izquierda    : "+contratoSelected.getLote().getLimiteIzquierda());
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE COMPROMETE A ENTREGAR LA UNIDAD INMOBILIARIA MATERIA DE LA PRESENTE COMPRA VENTA EN LAS "
				+ "CONDICIONES QUE SE ESTIPULAN EN EL PRESENTE CONTRATO Y QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ACEPTAN EXPRESAMENTE.");estiloNormalTexto(run); 
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("PRECIO DE COMPRA VENTA.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();run.setText("EL PRECIO PACTADO POR LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DESCRITO EN LA CLÁUSULA SEGUNDA ES DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoVenta())+" ("+numeroAletra.Convertir(contratoSelected.getMontoVenta()+"", true, "")+" SOLES), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL CUAL SE PAGARÁ DE LA SIGUIENTE MANERA: ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("1. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("COMO INICIAL, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("S./"+String.format("%,.2f",contratoSelected.getMontoInicial())+" ("+numeroAletra.Convertir(contratoSelected.getMontoInicial()+"", true, "")+" SOLES)");estiloNegritaTexto(run);
 		run = paragrapha.createRun();run.setText("EL MONTO DE  CON DEPÓSITO(S) ");estiloNormalTexto(run);
 		
 		
 		if(lstCuentaBancaria!=null) {
 			int count = 1;
 			for(CuentaBancaria cta:lstCuentaBancaria) {
 				run = paragrapha.createRun();run.setText("EN CUENTA DEL ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
 				
 				if(count==lstCuentaBancaria.size()) {
 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
 				}else {
 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
 				}
 				count++;
 			}
 		}
 		run = paragrapha.createRun();run.setText("A FAVOR DE LA PARTE VENDEDORA, EL MEDIO DE PAGO SE PRESENTA A LA FIRMA DEL PRESENTE CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("2. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("LA FORMA DE PAGO DEL SALDO POR LA COMPRAVENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("SE DA A RAZÓN DE LA POLÍTICA DE FINANCIAMIENTO DIRECTO QUE BRINDA ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("TIENE VARIAS OPCIONES, LAS CUALES ADOPTARÁN SEGÚN SU CRITERIO Y MEJOR PARECER; A CONTINUACIÓN, "
				+ "DENTRO DE LOS ESPACIOS SEÑALADOS ELEGIR LA OPCION DE PAGO: ");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setIndentationLeft(800);
		run = paragrapha.createRun();run.setText("- PAGO DEL SALDO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText(contratoSelected.getNumeroCuota()+" ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("CUOTAS MENSUALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("3. ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("EL PAGO DE TODAS LAS CUOTAS SERÁ EN LAS CUENTAS PROPORCIONADAS LÍNEAS ARRIBA DE LA PARTE VENDEDORA; Y, SERÁ OBLIGACIÓN DE LA PARTE COMPRADORA, COMUNICAR LA REALIZACIÓN DE TODO DEPÓSITO, CONSTANCIA O COMPROBANTE DE PAGO, ENVIANDO UNA FOTO NÍTIDA DE LA CONSTANCIA DEL PAGO, A LOS NÚMEROS (+51 980 989 497, +51 980 990 877) CON ACCESO AL APLICATIVO WHATSAPP.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LOS PAGOS MENSUALES A QUE ALUDE LA CLÁUSULA PRECEDENTE, EN LA OPCIÓN SEÑALADA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE EFECTUARÁN EL DÍA "+sdfDay.format(contratoSelected.getFechaPrimeraCuota())+" DE CADA MES CON DEPÓSITO EN LA CUENTA A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA CUAL PERTENECE AL ");estiloNormalTexto(run);
		
		if(lstCuentaBancaria!=null) {
 			int count = 1;
 			for(CuentaBancaria cta:lstCuentaBancaria) {
 				run = paragrapha.createRun();run.setText(cta.getBanco().getNombre().toUpperCase()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CON NÚMERO DE CUENTA ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getNumero()+", ");estiloNegritaTexto(run);
 				run = paragrapha.createRun();run.setText("CCI ");estiloNormalTexto(run);
 				run = paragrapha.createRun();run.setText(cta.getCci());estiloNegritaTexto(run);
 				
 				if(count==lstCuentaBancaria.size()) {
 					run = paragrapha.createRun();run.setText(", ");estiloNormalTexto(run);
 				}else {
 					run = paragrapha.createRun();run.setText(" Y/O ");estiloNormalTexto(run);
 				}
 				count++;
 			}
 		}
		
		run = paragrapha.createRun();run.setText("SIN NECESIDAD DE NOTIFICACIÓN, CARTA CURSADA, MEDIO NOTARIAL O REQUERIMIENTO ALGUNO, SI TRANSCURRIDO "
				+ "DICHO TÉRMINO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("INCURRE EN MORA, AUTOMÁTICAMENTE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("RECONOCERÁ COMO VÁLIDOS SOLAMENTE LOS PAGOS QUE SE EFECTÚEN DE ACUERDO A SUS SISTEMAS DE COBRANZAS Y "
				+ "DOCUMENTOS EMITIDOS POR ÉL, SI EXISTIERA UN RECIBO DE PAGO EFECTUADO RESPECTO A UNA CUOTA, NO CONSTITUYE PRESUNCIÓN DE HABER "
				+ "CANCELADO LAS ANTERIORES.");estiloNormalTexto(run);
		
		
		
//		paragrapha = document.createParagraph();
//		paragrapha.setAlignment(ParagraphAlignment.BOTH);
//		run = paragrapha.createRun();run.setText("SE ACUERDA ENTRE LAS PARTES QUE LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE ESTA CLÁUSULA "
//				+ "TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TÉRMINOS DEL CONTRATO");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("TENIENDO EN CUENTA QUE EL OBJETO DEL PRESENTE CONTRATO ES LA COMPRAVENTA A PLAZOS DE "+contratoSelected.getNumeroCuota()+" "
				+ "MESES, MZ "+contratoSelected.getLote().getManzana().getName().toUpperCase()+" LOTE (S) "+contratoSelected.getLote().getNumberLote()+" DE TERRENO(S) DE UN BIEN INMUEBLE DE MAYOR EXTENSIÓN, LAS PARTES PRECISAN QUE "
				+ "POR ACUERDO INTERNO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("UNA VEZ CANCELADO EL SALDO POR EL TOTAL DEL PRECIO DE EL (LOS) LOTE(S), "
				+ "SOLICITARÁ A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("LA FORMALIZACIÓN DE LA MINUTA Y POSTERIOR ESCRITURA PÚBLICA DE COMPRA VENTA, "
				+ "PARA QUE PUEDA(N) REALIZAR LOS DIFERENTES PROCEDIMIENTOS ADMINISTRATIVOS, MUNICIPALES, NOTARIALES Y REGISTRALES "
				+ "EN PRO DE SU INSCRIPCIÓN DE INDEPENDIZACIÓN, PARA LO CUAL ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CORRERÁ CON LOS GASTOS Y TRÁMITES QUE EL PROCESO ADMINISTRATIVO, MUNICIPAL, NOTARIAL Y REGISTRAL IMPLICA. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA CONOCER A CABALIDAD EL ESTADO DE CONSERVACIÓN FÍSICA Y SITUACIÓN TÉCNICO-LEGAL DEL "
				+ "INMUEBLE, MOTIVO POR EL CUAL NO SE ACEPTARÁN RECLAMOS POR LOS INDICADOS CONCEPTOS, NI POR CUALQUIER OTRA CIRCUNSTANCIA "
				+ "O ASPECTO, NI AJUSTES DE VALOR, EN RAZÓN DE TRANSFERIRSE EL INMUEBLE EN LA CONDICIÓN DE “CÓMO ESTÁ” Y “AD-CORPUS”.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ALCANCES DE LA COMPRAVENTA DEFINITIVA");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA VENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("(LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("COMPRENDERÁ TODO CUANTO DE HECHO Y POR DERECHO CORRESPONDE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SIN RESERVA NI LIMITACIÓN ALGUNA, INCLUYENDO EL SUELO, SUBSUELO, SOBRESUELO, LAS CONSTRUCCIONES Y DERECHOS SOBRE ÉL, "
				+ "LOS AIRES, ENTRADAS, SALIDAS Y CUALQUIER DERECHO QUE LE CORRESPONDA A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("ENTREGA DE “LOS LOTES”:");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES PRECISAN, QUE LA ENTREGA DE LA POSESIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE REALIZARÁ A LA CANCELACIÓN DEL SALDO POR PARTE DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("CON LA VERIFICACIÓN DE LOS DEPÓSITOS REALIZADOS EN LA CUENTA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LUEGO REALIZAR LA SUSCRIPCIÓN DE LA MINUTA CORRESPONDIENTE.");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CONMUTATIVIDAD DE PRESTACIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES DECLARAN QUE ENTRE EL PRECIO Y ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run); 
		run = paragrapha.createRun();run.setText("QUE SE ENAJENA(N), EXISTE LA MÁS JUSTA Y PERFECTA "
				+ "EQUIVALENCIA Y QUE SI HUBIERE ALGUNA DIFERENCIA DE MÁS O DE MENOS, SE HACEN MUTUAS Y RECÍPROCA DONACIÓN, RENUNCIANDO, "
				+ "EN CONSECUENCIA, A CUALQUIER ACCIÓN POSTERIOR QUE TIENDA A INVALIDAR EL PRESENTE CONTRATO Y A LOS PLAZOS PARA INTERPONERLA.");estiloNormalTexto(run);
		
				
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("QUINTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("LIBRE DISPONIBILIDAD DE DOMINIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DECLARA QUE TRANSFIERE A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("OBJETO DE ESTE CONTRATO, "
				+ "LIBRE DE TODA CARGA O GRAVAMEN, DERECHO REAL DE GARANTÍA, PROCEDIMIENTO Y/O PROCESO JUDICIAL DE PRESCRIPCIÓN "
				+ "ADQUISITIVA DE DOMINIO, REIVINDICACIN, TÍTULOS SUPLETORIO, LABORAL, PROCESO ADMINISTRATIVO, EMBARGO, MEDIDA "
				+ "INCOATIVA, Y/O CUALQUIER MEDIDA CAUTELAR, ACCIÓN JUDICIAL O EXTRAJUDICIAL Y, EN GENERAL, DE TODO ACTO JURÍDICO, "
				+ "PROCESAL Y/O ADMINISTRATIVO, HECHO O CIRCUNSTANCIA QUE CUESTIONE, IMPIDA, PRIVE O LIMITE LA PROPIEDAD Y LIBRE "
				+ "DISPOSICIÓN DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DEL PRESENTE CONTRATO, POSESIÓN O USO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, SIN PERJUICIO DE LO SEÑALADO EN EL PÁRRAFO ANTERIOR, CON RELACIÓN A ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S), ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO EXISTE NINGUNA "
				+ "ACCIÓN O LITIGIO JUDICIAL, ARBITRAL, ADMINISTRATIVO, NI DE CUALQUIER OTRA ÍNDOLE, IMPULSADO POR ALGÚN PRECARIO "
				+ "Y/O COPROPIETARIO NO REGISTRADO, Y/O CUALQUIER TERCERO QUE ALEGUE, RECLAME Y/O INVOQUE DERECHO REAL, PERSONAL "
				+ "Y/O DE CRÉDITO ALGUNO, Y EN GENERAL CUALQUIER DERECHO SUBJETIVO Y/O CONSTITUCIONAL.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN SUPERPOSICIÓN O DUPLICIDAD REGISTRAL, CON OTRO(S) BIEN(ES) INMUEBLE(S) "
				+ "INSCRITO(S), EXTENDIÉNDOSE ESTA AFIRMACIÓN A CUALQUIER OTRO(S) BIEN(ES) INMUEBLE(S) NO INSCRITO(S), Y QUE NO SE "
				+ "ENCUENTRA AFECTADO POR TRAZO DE VÍA(S) ALGUNA(S), NI UBICADO EN “ZONA DE RIESGO” QUE IMPIDA O DIFICULTE EL DESARROLLO "
				+ "DE CUALQUIER CONSTRUCCIÓN Y/O PROYECTO INMOBILIARIO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("QUE, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("NO SE ENCUENTRA(N) EN ZONA MONUMENTAL O ZONA ARQUEOLÓGICA QUE IMPIDA O DIFICULTE EL DESARROLLO DE "
				+ "CUALQUIER PROYECTO INMOBILIARIO. ");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SEXTO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE COMPRADORA.");estiloNegritaTexto(run); 
		
		run.addBreak();
		run.setText("LA PARTE COMPRADORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("LOS PAGOS SE REALIZARÁN EN LAS FECHAS ESTABLECIDAS EN LOS PÁRRAFOS DE LA CLÁUSULA TERCERA SIN PRÓRROGAS NI ALTERACIONES; MÁS QUE LAS CONVENIDAS EN ESTE CONTRATO.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();
		run.setText("UNA VEZ CANCELADO EL SALDO TOTAL POR LA COMPRA VENTA DEL INMUEBLE, ES DE SU CARGO REALIZAR "
				+ "LA INDEPENDIZACIÓN DE SU(S) LOTE(S) ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("DECLARAR LA COMPRA DE ");estiloNormalTexto(run); 
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIERE(N) EN VIRTUD DEL PRESENTE DOCUMENTO ANTE LA MUNICIPALIDAD DISTRITAL CORRESPONDIENTE Y "
				+ "ANTE LAS OFICINAS DEL SERVICIO DE ADMINISTRACIÓN TRIBUTARIA, UNA VEZ QUE HAYA REALIZADO EL PAGO TOTAL DEL SALDO DE LA COMPRA VENTA.");estiloNormalTexto(run); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("D) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO A LA ALCABALA EN CASO CORRESPONDA.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("E) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("PAGAR EL IMPUESTO PREDIAL Y ARBITRIOS, UNA VEZ ADQUIRIDO(S) ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("Y DECLARADO(S) ANTE LA MUNICIPALIDAD DISTRITAL RESPECTIVA.");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("SÉPTIMO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("OBLIGACIONES DE LA PARTE VENDEDORA.");
		run.setBold(true);
		run.setFontFamily("Century Gothic");
		run.setFontSize(9);
		
		run.addBreak();
		run.setText("LA PARTE VENDEDORA SE OBLIGA A:"); 
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("A) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("INSTALACIÓN DE LUZ Y AGUA EN EL PROYECTO INMOBILIARIO, CON REDES TRONCALES, MAS NO EN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("MATERIA DE VENTA DEL CONTRATO.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("B) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("CONSTRUCCIÓN E INSTALACIÓN DE PÓRTICO DE ENTRADA, AFIRMAMENTO DE CALLES PRINCIPALES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		paragrapha.setIndentationLeft(500);
		run = paragrapha.createRun();
		run.setText("C) ");
		run.setBold(true);
		run = paragrapha.createRun();run.setText("OTORGAMIENTO DE MINUTAS Y ESCRITURAS PÚBLICAS A LA CANCELACIÓN DE LOS SALDOS POR COMPRA DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S).");estiloNegritaTexto(run); 
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("OCTAVO.");estiloNegritaTexto(run); 
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun(); 
		run.setText("PAGO DE TRIBUTOS Y OTRAS IMPOSICIONES.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE SOLIDARIZA FRENTE AL FISCO RESPECTO DE CUALQUIER IMPUESTO, CONTRIBUCIÓN O DERECHOS DE "
				+ "SERVICIO DE AGUA POTABLE O ENERGÍA ELÉCTRICA, ASÍ COMO EL IMPUESTO PREDIAL, ARBITRIOS MUNICIPALES Y CONTRIBUCIÓN "
				+ "DE MEJORAS, QUE PUDIERA AFECTAR EL (LOS) LOTE(S) QUE SE VENDEN Y QUE SE ENCUENTREN PENDIENTES DE PAGO HASTA EL DIA "
				+ "DE PRODUCIDA LA TRANSFERENCIA, FECHA A PARTIR DE LA CUAL SERÁN DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("NOVENO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("TRIBUTOS QUE AFECTAN AL CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("ES DE CARGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("EL PAGO DEL IMPUESTO DE ALCABALA A QUE HUBIERE LUGAR.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE HARÁ CARGO DE LOS GASTOS NOTARIALES QUE GENEREN LA MINUTA Y ESCRITURA PÚBLICA DE COMPRAVENTA DEFINITIVA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO PRIMERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("CLAUSULA DE CESION DE POSICION CONTRACTUAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("POR LA PRESENTE CLÁUSULA, AMBAS PARTES DAN CONSENTIMIENTO PREVIO, EXPRESO E IRREVOCABLE DE CONFORMIDAD "
				+ "CON EL ARTÍCULO N°1345 Y SIGUIENTES DEL CÓDIGO CIVIL, A QUE EL VENDEDOR PUEDA CEDER SU POSICIÓN CONTRACTUAL, "
				+ "A FAVOR DE ALGÚN TERCERO. DE ESTE MODO, EL VENDEDOR PODRÁ APARTARSE TOTALMENTE DE LA RELACIÓN JURÍDICA PRIMIGENIA "
				+ "Y AMBAS PARTES (VENDEDOR Y COMPRADOR) RECONOCEN QUE EL TERCERO AL QUE SE LE PODRÍA CEDER LA POSICIÓN DE VENDEDOR, "
				+ "SERÍA EL ÚNICO RESPONSABLE DE TODAS LAS OBLIGACIONES Y DERECHOS COMPRENDIDO EN EL PRESENTE CONTRATO, SIN MÁS "
				+ "RESTRICCIÓN QUE HACER DE CONOCIMIENTO CON UNA ANTICIPACIÓN DE 05 DÍAS A EL COMPRADOR A TRAVÉS DE CARTA SIMPLE, "
				+ "NOTARIAL O CORREO ELECTRÓNICO;  LA SUSCRIPCIÓN DE LA PRESENTE ES PLENA SEÑAL DE CONSENTIMIENTO Y CONFORMIDAD DE AMBAS PARTES.");estiloNormalTexto(run);
		
		
				
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEGUNDO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("COMPETENCIA JURISDICCIONAL.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();
		run.setText("PARA TODO LO RELACIONADO CON EL FIEL CUMPLIMIENTO DE LAS CLÁUSULAS DE ESTE CONTRATO, LAS PARTES ACUERDAN, "
				+ "SOMETERSE A LA JURISDICCIÓN DE LOS JUECES Y TRIBUNALES DE CHICLAYO, RENUNCIANDO AL FUERO DE SUS DOMICILIOS Y "
				+ "SEÑALANDO COMO TALES, LOS CONSIGNADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO TERCERO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("DOMICILIO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES SEÑALAN COMO SUS DOMICILIOS LOS INDICADOS EN LA INTRODUCCIÓN DEL PRESENTE DOCUMENTO, LUGARES A "
				+ "LOS QUE SERÁN DIRIGIDAS TODAS LAS COMUNICACIONES O NOTIFICACIONES A QUE HUBIERA LUGAR. ");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("CUALQUIER CAMBIO DE DOMICILIO, PARA SER VÁLIDO, DEBERÁ SER COMUNICADO A LA OTRA PARTE MEDIANTE CARTA CURSADA POR "
				+ "CONDUCTO NOTARIAL CON UNA ANTICIPACIÓN NO MENOR DE 5 (CINCO) DÍAS, ESTABLECIÉNDOSE QUE LOS CAMBIOS NO COMUNICADOS "
				+ "EN LA FORMA PREVISTA EN ESTA CLÁUSULA SE TENDRÁN POR NO HECHOS Y SERÁN VALIDAS LAS COMUNICACIONES CURSADAS AL ÚLTIMO "
				+ "DOMICILIO CONSTITUIDO SEGÚN LA PRESENTE CLÁUSULA.");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO CUARTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("BENEFICIO POR CONDUCTA DE BUEN PAGADOR.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("SI EL PAGO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("EL (LOS) LOTE(S) ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("QUE ADQUIEREN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SE ADELANTA Y/O CANCELA EN SU TOTALIDAD, SE OMITIRÁ TODO PAGO DE INTERÉS FUTURO, SE CONSIDERA PREPAGO DE CAPITAL; EN CASO, QUE "
				+ "EXISTA PREPAGO PARCIAL, SE OMITIRÁ INTERESES FUTUROS POR EL MONTO QUE EL CLIENTE PRE-PAGUE Y SE GENERA UN NUEVO CRONOGRAMA DE PAGOS, EL CUAL PUEDE SER ACORDADO CON ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("“LA PARTE VENDEDORA”.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO QUINTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("RESOLUCIÓN DE CONTRATO.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("LAS PARTES ESTABLECEN MEDIANTE ESTA CLÁUSULA QUE; ANTE EL INCUMPLIMIENTO DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("DE TRES (03)CUOTAS SUCESIVAS O NO DE LOS PAGOS EN LOS PLAZOS ESTABLECIDOS DE LAS CUOTAS CONSIGNADAS EN LA TERCERA CLÁUSULA DE ESTE CONTRATO, ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PUEDE UNILATERALMETE RESOLVER EL CONTRATO; O EN SU DEFECTO; EXIGIR EL PAGO TOTAL DEL  DEUDOR A  ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("PARA LO CUAL REMITIRÁ LA NOTIFICACIÓN RESPECTIVA  AL DOMICILIO QUE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("HAYA SEÑALADO COMO SUYO EN LA PRIMERA CLÁUSULA DE ESTE CONTRATO, EL PLAZO MÁXIMO DE CONTESTACIÓN QUE TENDRÁN ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("SERÁ DE TRES (03) DIAS CALENDARIO, A PARTIR DE HABER RECIBIDO LA NOTIFICACIÓN; SEA QUE HAYA SIDO RECIBIDA POR ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE COMPRADORA, ");estiloNegritaTexto(run);
		run = paragrapha.createRun();run.setText("ALGUNA PERSONA QUE RESIDA EN EL DOMICILIO INIDICADO O EN SU DEFECTO SE HAYA COLOCADO BAJO PUERTA (PARA LO CUAL EL NOTIFICADOR "
				+ "SEÑALARA EN EL MISMO CARGO DE RECEPCIÓN DE LA NOTIFICACIÓN LAS CARACTERISTICAS DEL DOMICILIO, ASÍ COMO UNA IMAGEN FOTOGRÁFICA DEL MISMO), LUEGO DE LO CUAL "
				+ "EL CONTRATO QUEDARÁ RESUELTO DE PLENO DERECHO Y EL MONTO O LOS MONTOS QUE SE HAYAN EFECTUADO PASARÁN A CONSIGNARSE COMO UNA INDEMNIZACIÓN A FAVOR DE ");estiloNormalTexto(run);
		run = paragrapha.createRun();run.setText("LA PARTE VENDEDORA.");estiloNegritaTexto(run);
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();
		run.setText("DÉCIMO SEXTO.");estiloNegritaTexto(run);
		run.setUnderline(UnderlinePatterns.SINGLE);
		
		paragrapha = document.createParagraph();
		paragrapha.setNumID(numID);
		run = paragrapha.createRun();
		run.setText("APLICACIÓN SUPLETORIA DE LA LEY.");estiloNegritaTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN LO NO PREVISTO POR LAS PARTES EN EL PRESENTE CONTRATO, AMBAS SE SOMETEN A LO ESTABLECIDO POR LAS NORMAS DEL "
				+ "CÓDIGO CIVIL Y DEMÁS DEL SISTEMA JURÍDICO NACIONAL QUE RESULTEN APLICABLES.");estiloNormalTexto(run);
		
		paragrapha = document.createParagraph();
		paragrapha.setAlignment(ParagraphAlignment.BOTH);
		run = paragrapha.createRun();run.setText("EN SEÑAL DE CONFORMIDAD LAS PARTES SUSCRIBEN ESTE DOCUMENTO EN LA CIUDAD DE CHICLAYO A LOS "+numeroAletra.convertirSoloNumero(sdfDay.format(contratoSelected.getFechaVenta())).toUpperCase()+" ("+sdfDay.format(contratoSelected.getFechaVenta())+") "
				+ "DÍAS DEL MES DE "+meses[Integer.parseInt(sdfM.format(contratoSelected.getFechaVenta()))-1]+" DE "+sdfY.format(contratoSelected.getFechaVenta())+" ("+numeroAletra.convertirSoloNumero(sdfY.format(contratoSelected.getFechaVenta())).toUpperCase()+").");estiloNormalTexto(run);
		
		
		
		paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();run.addBreak();
		run.setText("___________________________________");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("      ALAN CRUZADO BALCÁZAR");estiloNormalTexto(run);
		run.addBreak();
		run = paragrapha.createRun();run.setText("                  DNI: 44922055");estiloNormalTexto(run);
		
		
		paragrapha = document.createParagraph();
		paragrapha.setPageBreak(true);
		
		// ************************** TABLAS **************************
		
		List<String> lstTexto = new ArrayList<>();
		String text1 = "Empresa:  ALDASA INMOBILIARIA S.A.C.";lstTexto.add(text1);
		String text2 = "Fecha: "+ sdf.format(contratoSelected.getFechaVenta());lstTexto.add(text2); 
		String text3 = "Comprador(es): ";
		String text4 = "D.N.I: ";
		int cont = 1;
		for(Person p: lstPersonas) {
			
			if(lstPersonas.size()==cont){
				text3= text3+p.getSurnames()+" "+p.getNames();
				text4= text4+p.getDni();
			}else {
				text3= text3+p.getSurnames()+" "+p.getNames()+" / ";
				text4= text4+p.getDni()+" / ";
			}
			cont++;
		}
		
		lstTexto.add(text3.toUpperCase());
		lstTexto.add(text4.toUpperCase());
		
		String text5 = "Monto Total: S/"+String.format("%,.2f",contratoSelected.getMontoVenta());lstTexto.add(text5);
		String text6 = "Monto Deuda: S/"+String.format("%,.2f",contratoSelected.getMontoVenta().subtract(contratoSelected.getMontoInicial()));lstTexto.add(text6);
		String text7 = "N° Cuotas: "+contratoSelected.getNumeroCuota();lstTexto.add(text7);
		String text8 = "Moneda: Soles";lstTexto.add(text8);
		String text9 = "Cuotas Pendientes: "+contratoSelected.getNumeroCuota();lstTexto.add(text9);
		String text10 = "Interés: "+contratoSelected.getInteres()+"%";lstTexto.add(text10);
		String text11 = "Mz: "+contratoSelected.getLote().getManzana().getName() ;lstTexto.add(text11);
		String text12 = "Lote: "+contratoSelected.getLote().getNumberLote();lstTexto.add(text12);
		
		
		XWPFTable table1 = document.createTable(7, 2);   
		
        setTableWidth(table1, "9000");  
//        fillTable(table1, lstTexto);  
        mergeCellsHorizontal(table1,0,0,1);  
        int priColumn=0;
        
        for (int rowIndex = 0; rowIndex < table1.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = table1.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
            	estiloCentrarCeldaTabla(row1.getCell(0));
            }else {
            	XWPFTableRow row2 = table1.getRow(rowIndex);
            	row2.getCell(0).setText(lstTexto.get(priColumn));
            	priColumn++;
            	row2.getCell(1).setText(lstTexto.get(priColumn));
            	priColumn++;
            }
        }  
        
        paragrapha = document.createParagraph();
		run = paragrapha.createRun();
		run.addBreak();
        
        int cantRowsPagos = contratoSelected.getNumeroCuota()+4;
        XWPFTable tablePagos = document.createTable(cantRowsPagos, 6);
        
        setTableWidth(tablePagos, "9000");  
//      fillTable(table1, lstTexto);  
        mergeCellsHorizontal(tablePagos,0,0,5);
        mergeCellsHorizontal(tablePagos,tablePagos.getNumberOfRows()-1,0,1);  
        int index = 0;
        simularCuotas(contratoSelected);
        for (int rowIndex = 0; rowIndex < tablePagos.getNumberOfRows(); rowIndex++) {  
            if(rowIndex==0) {
                //Creating first Row
            	XWPFTableRow row1 = tablePagos.getRow(rowIndex);
            	row1.getCell(0).setText("CRONOGRAMA DE LA DEUDA");
            	estiloCentrarCeldaTabla(row1.getCell(0));
             
            }else if(rowIndex==1) {
            	XWPFTableRow row2 = tablePagos.getRow(rowIndex);
            	row2.getCell(0).setText("N° Cuotas");
            	row2.getCell(1).setText("Periodo");
            	row2.getCell(2).setText("Cuota inicial");
            	row2.getCell(3).setText("Cuota SI");
            	row2.getCell(4).setText("Interés");
            	row2.getCell(5).setText("Cuota Total");
            	
            	estiloCentrarCeldaTabla(row2.getCell(0));
            	estiloCentrarCeldaTabla(row2.getCell(1));
            	estiloCentrarCeldaTabla(row2.getCell(2));
            	estiloCentrarCeldaTabla(row2.getCell(3));
            	estiloCentrarCeldaTabla(row2.getCell(4));
            	estiloCentrarCeldaTabla(row2.getCell(5));
            }else {
            	Simulador sim = lstSimulador.get(index);
            	
            	XWPFTableRow rowContenido = tablePagos.getRow(rowIndex);
            	rowContenido.getCell(0).setText(sim.getNroCuota());
            	rowContenido.getCell(1).setText(sim.getFechaPago() != null?sdf.format(sim.getFechaPago()):""); 
            	rowContenido.getCell(2).setText("S/"+String.format("%,.2f",sim.getInicial()));
            	rowContenido.getCell(3).setText("S/"+String.format("%,.2f",sim.getCuotaSI()));
            	rowContenido.getCell(4).setText("S/"+String.format("%,.2f",sim.getInteres()));
            	rowContenido.getCell(5).setText("S/"+String.format("%,.2f",sim.getCuotaTotal()));
            	
            	estiloCentrarCeldaTabla(rowContenido.getCell(0));
            	estiloCentrarCeldaTabla(rowContenido.getCell(1));
            	estiloCentrarCeldaTabla(rowContenido.getCell(2));
            	estiloCentrarCeldaTabla(rowContenido.getCell(3));
            	estiloCentrarCeldaTabla(rowContenido.getCell(4));
            	estiloCentrarCeldaTabla(rowContenido.getCell(5));
            	
            	index++;
            	
            }
        }  

	        
//	        XWPFTable table = document.createTable();
	        
        //Creating first Row
//        XWPFTableRow row1 = table.getRow(0);
//        XWPFTableCell cell = table.getRow(0).getCell(0);
//        cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
//        row1.getCell(0).setText("CRONOGRAMA DE PAGOS");
//
//        //Creating second Row
//        XWPFTableRow row2 = table.createRow();
//        row2.getCell(0).setText("Second Row, First Column");
//        row2.getCell(1).setText("Second Row, Second Column");
//
//        //create third row
//        XWPFTableRow row3 = table.createRow();
//        row3.getCell(0).setText("Third Row, First Column");
//        row3.getCell(1).setText("Third Row, Second Column");
        
        if(contratoSelected.getPlantillaVenta() != null) {
        	List<ImagenPlantillaVenta> lstImagenPlantillaVenta = imagenPlantillaVentaService.findByPlantillaVentaAndEstado(contratoSelected.getPlantillaVenta(), true);
        	for(ImagenPlantillaVenta imagen : lstImagenPlantillaVenta) {
        		XWPFParagraph  paragraphh = document.createParagraph();
                String imagePath = navegacionBean.getSucursalLogin().getEmpresa().getRutaPlantillaVenta()+imagen.getNombre();
                FileInputStream imageStream = new FileInputStream(imagePath);

                // Agregar datos de la imagen al documento
                int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
                String imageName = "nombre_de_la_imagen";

                // Crear un objeto XWPFPicture para insertar la imagen en el documento
                XWPFPicture picture = paragraphh.createRun().getParagraph().createRun().addPicture(new FileInputStream(imagePath), pictureType, imageName, Units.toEMU(400), Units.toEMU(400));
                
        	}
        }
     
		
		
		try {			
			 ServletContext scontext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
	            String filePath = scontext.getRealPath("/WEB-INF/fileAttachments/"+nombreArchivo);
	            File file = new File(filePath);
	            FileOutputStream out = new FileOutputStream(file);
	            document.write(out);
	            out.close();
	            fileDes=null;
	            fileDes = DefaultStreamedContent.builder()
	                    .name(nombreArchivo)
	                    .contentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
	                    .stream(() -> FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/WEB-INF/fileAttachments/"+nombreArchivo))
	                    .build();
            
    		 
      
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}  
	
	public void simularCuotas (Contrato contrato) {
		lstSimulador.clear();
		
//		Simulador filaInicio = new Simulador();
//		filaInicio.setNroCuota("0");
//		filaInicio.setFechaPago(contrato.getFechaVenta());
//		filaInicio.setInicial(contrato.getMontoInicial());
//		filaInicio.setCuotaSI(BigDecimal.ZERO);
//		filaInicio.setInteres(BigDecimal.ZERO);
//		filaInicio.setCuotaTotal(BigDecimal.ZERO);
//		lstSimulador.add(filaInicio);
//		
//		// una pista
		BigDecimal totalSI=BigDecimal.ZERO;
		BigDecimal totalInteres=BigDecimal.ZERO;
		BigDecimal totalCuotaTotal=BigDecimal.ZERO;
		
		List<Cuota> lstCuotaContrato = cuotaService.findByContratoAndEstadoOrderById(contrato, true);
		int contador = 0;
		for(Cuota c:lstCuotaContrato) {
			Simulador simulador = new Simulador();
			simulador.setNroCuota(c.getNroCuota()+"");
			simulador.setFechaPago(c.getFechaPago()); 
			if(contador==0) {
				simulador.setInicial(contrato.getMontoInicial());
				simulador.setCuotaSI(BigDecimal.ZERO);
			}else {
				simulador.setInicial(BigDecimal.ZERO);
				simulador.setCuotaSI(c.getCuotaSI());
			}
			
			simulador.setInteres(c.getInteres());
			simulador.setCuotaTotal(c.getCuotaTotal());
			lstSimulador.add(simulador);
			
			totalSI = totalSI.add(simulador.getCuotaSI()); //totalSI+simulador.getCuotaSI(); lo sbigdecimal se sunan de estam manera
			totalInteres = totalInteres.add(simulador.getInteres());
			totalCuotaTotal = totalCuotaTotal.add(simulador.getCuotaTotal());
			contador++;
		}
			
		Simulador filaTotal = new Simulador();
		filaTotal.setNroCuota("TOTAL");
		filaTotal.setInicial(contrato.getMontoInicial());
		filaTotal.setCuotaSI(totalSI);
		filaTotal.setInteres(totalInteres);
		filaTotal.setCuotaTotal(totalCuotaTotal); 
		lstSimulador.add(filaTotal);
			
		
	}

	public void estiloNegritaTexto(XWPFRun run) {
		run.setBold(true); run.setFontFamily("Century Gothic");run.setFontSize(9);
	}
	
	public void estiloNormalTexto(XWPFRun run) {
		run.setFontFamily("Century Gothic");run.setFontSize(9);
	}
	
	public void setTableWidth(XWPFTable table,String width){  
        CTTbl ttbl = table.getCTTbl();  
        CTTblPr tblPr = ttbl.getTblPr() == null ? ttbl.addNewTblPr() : ttbl.getTblPr();  
        CTTblWidth tblWidth = tblPr.isSetTblW() ? tblPr.getTblW() : tblPr.addNewTblW();  
        CTJc cTJc=tblPr.addNewJc();  
        cTJc.setVal(STJc.Enum.forString("center"));  
        tblWidth.setW(new BigInteger(width));  
        tblWidth.setType(STTblWidth.DXA);  
    } 
	
	public  void mergeCellsHorizontal(XWPFTable table, int row, int fromCell, int toCell) {  
        for (int cellIndex = fromCell; cellIndex <= toCell; cellIndex++) {  
            XWPFTableCell cell = table.getRow(row).getCell(cellIndex);  
            if ( cellIndex == fromCell ) {  
                // The first merged cell is set with RESTART merge value  
                cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);  
            } else {  
                // Cells which join (merge) the first one, are set with CONTINUE  
                cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);  
            }  
        }  
    }  
	
	public  void estiloCentrarCeldaTabla(XWPFTableCell cell) {  
        CTTc cttc = cell.getCTTc();  
        CTTcPr ctPr = cttc.addNewTcPr();  
        ctPr.addNewVAlign().setVal(STVerticalJc.CENTER);  
        cttc.getPList().get(0).addNewPPr().addNewJc().setVal(STJc.CENTER);  
    } 


	
	public CuotaService getCuotaService() {
		return cuotaService;
	}
	public void setCuotaService(CuotaService cuotaService) {
		this.cuotaService = cuotaService;
	}
	public CuentaBancariaService getCuentaBancariaService() {
		return cuentaBancariaService;
	}
	public void setCuentaBancariaService(CuentaBancariaService cuentaBancariaService) {
		this.cuentaBancariaService = cuentaBancariaService;
	}
	public LazyDataModel<Contrato> getLstContratoLazy() {
		return lstContratoLazy;
	}
	public void setLstContratoLazy(LazyDataModel<Contrato> lstContratoLazy) {
		this.lstContratoLazy = lstContratoLazy;
	}
	public List<CuentaBancaria> getLstCuentaBancaria() {
		return lstCuentaBancaria;
	}
	public void setLstCuentaBancaria(List<CuentaBancaria> lstCuentaBancaria) {
		this.lstCuentaBancaria = lstCuentaBancaria;
	}
	public NumeroALetra getNumeroAletra() {
		return numeroAletra;
	}
	public void setNumeroAletra(NumeroALetra numeroAletra) {
		this.numeroAletra = numeroAletra;
	}
	public String getNombreArchivo() {
		return nombreArchivo;
	}
	public void setNombreArchivo(String nombreArchivo) {
		this.nombreArchivo = nombreArchivo;
	}
	public Map<String, Object> getParametros() {
		return parametros;
	}
	public void setParametros(Map<String, Object> parametros) {
		this.parametros = parametros;
	}
	public DataSourceCronogramaPago getDt() {
		return dt;
	}
	public void setDt(DataSourceCronogramaPago dt) {
		this.dt = dt;
	}
	public DataSourceDocumentoVenta getDtd() {
		return dtd;
	}
	public void setDtd(DataSourceDocumentoVenta dtd) {
		this.dtd = dtd;
	}
	public UploadedFile getFile() {
		return file;
	}
	public void setFile(UploadedFile file) {
		this.file = file;
	}
	public StreamedContent getFileDes() {
		return fileDes;
	}
	public void setFileDes(StreamedContent fileDes) {
		this.fileDes = fileDes;
	}
	public SimpleDateFormat getSdf() {
		return sdf;
	}
	public void setSdf(SimpleDateFormat sdf) {
		this.sdf = sdf;
	}
	public SimpleDateFormat getSdfM() {
		return sdfM;
	}
	public void setSdfM(SimpleDateFormat sdfM) {
		this.sdfM = sdfM;
	}
	public SimpleDateFormat getSdfY() {
		return sdfY;
	}
	public void setSdfY(SimpleDateFormat sdfY) {
		this.sdfY = sdfY;
	}
	public SimpleDateFormat getSdfY2() {
		return sdfY2;
	}
	public void setSdfY2(SimpleDateFormat sdfY2) {
		this.sdfY2 = sdfY2;
	}
	public SimpleDateFormat getSdfDay() {
		return sdfDay;
	}
	public void setSdfDay(SimpleDateFormat sdfDay) {
		this.sdfDay = sdfDay;
	}
	public SimpleDateFormat getSdfFull() {
		return sdfFull;
	}
	public void setSdfFull(SimpleDateFormat sdfFull) {
		this.sdfFull = sdfFull;
	}
	public SimpleDateFormat getSdfQuery() {
		return sdfQuery;
	}
	public void setSdfQuery(SimpleDateFormat sdfQuery) {
		this.sdfQuery = sdfQuery;
	}
	public SimpleDateFormat getSdfCompleto() {
		return sdfCompleto;
	}
	public void setSdfCompleto(SimpleDateFormat sdfCompleto) {
		this.sdfCompleto = sdfCompleto;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public static int getDefaultBufferSize() {
		return DEFAULT_BUFFER_SIZE;
	}
	public List<Simulador> getLstSimulador() {
		return lstSimulador;
	}
	public void setLstSimulador(List<Simulador> lstSimulador) {
		this.lstSimulador = lstSimulador;
	}
	public String[] getMeses() {
		return meses;
	}
	public void setMeses(String[] meses) {
		this.meses = meses;
	}
	public ProyectoPartidaService getProyectoPartidaService() {
		return proyectoPartidaService;
	}
	public void setProyectoPartidaService(ProyectoPartidaService proyectoPartidaService) {
		this.proyectoPartidaService = proyectoPartidaService;
	}
	public ImagenPlantillaVentaService getImagenPlantillaVentaService() {
		return imagenPlantillaVentaService;
	}
	public void setImagenPlantillaVentaService(ImagenPlantillaVentaService imagenPlantillaVentaService) {
		this.imagenPlantillaVentaService = imagenPlantillaVentaService;
	}
	public PlantillaVentaService getPlantillaVentaService() {
		return plantillaVentaService;
	}
	public void setPlantillaVentaService(PlantillaVentaService plantillaVentaService) {
		this.plantillaVentaService = plantillaVentaService;
	}
	public NavegacionBean getNavegacionBean() {
		return navegacionBean;
	}
	public void setNavegacionBean(NavegacionBean navegacionBean) {
		this.navegacionBean = navegacionBean;
	}
	
	
}
