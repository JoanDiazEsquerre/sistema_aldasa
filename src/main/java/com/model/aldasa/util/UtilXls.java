package com.model.aldasa.util;

import java.awt.Color;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class UtilXls {
	public static CellStyle styleCell(XSSFWorkbook libro, char tipo, int colorR, int colorG, int colorB) {
		CellStyle cellStyleDefault = libro.createCellStyle();
		Font cellFont = libro.createFont();
		
		XSSFFont fontRow = libro.createFont();
		fontRow.setFontHeightInPoints((short) 11);
		fontRow.setFontName("Calibri");
		
		//TEXTO TITULO
		if (tipo == 'A') {
			fontRow.setFontHeightInPoints((short) 11);
			cellStyleDefault.setAlignment(HorizontalAlignment.CENTER);
			cellStyleDefault.setVerticalAlignment(VerticalAlignment.CENTER);
			cellStyleDefault.setWrapText(true);
			
			fontRow.setBold(true);

			cellStyleDefault.setBorderBottom(BorderStyle.THIN);
			cellStyleDefault.setBorderTop(BorderStyle.THIN);
			cellStyleDefault.setBorderRight(BorderStyle.THIN);
			cellStyleDefault.setBorderLeft(BorderStyle.THIN);
			
			if(colorR >-1 && colorG >-1 && colorB >-1) {
				fontRow.setColor(IndexedColors.WHITE.getIndex());
				
				XSSFColor myColor = new XSSFColor(new java.awt.Color(colorR, colorG, colorB), new DefaultIndexedColorMap());
			    ((XSSFCellStyle) cellStyleDefault).setFillForegroundColor(myColor);
			    cellStyleDefault.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			}
			
		}
		
		//TEXTO NORMAL
		if (tipo == 'B') { 
			cellStyleDefault.setBorderBottom(BorderStyle.THIN);
			cellStyleDefault.setBorderTop(BorderStyle.THIN);
			cellStyleDefault.setBorderRight(BorderStyle.THIN);
			cellStyleDefault.setBorderLeft(BorderStyle.THIN);
			cellStyleDefault.setWrapText(true);
			cellStyleDefault.setVerticalAlignment(VerticalAlignment.TOP); 
			
			if(colorR >-1 && colorG >-1 && colorB >-1) {
				fontRow.setColor(IndexedColors.WHITE.getIndex());
				
				XSSFColor myColor = new XSSFColor(new java.awt.Color(colorR, colorG, colorB), new DefaultIndexedColorMap());
			    ((XSSFCellStyle) cellStyleDefault).setFillForegroundColor(myColor);
			    cellStyleDefault.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			}
		}

		cellStyleDefault.setFont(fontRow);

		return cellStyleDefault;
	}
}
