package com.svi.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtils {
	private static final Logger LOGGER = LogManager.getLogger(ExcelUtils.class);
	private static final Marker STATUS = MarkerManager.getMarker("STATUS");
    
    public int findRowInColumn(String filePath, int sheetIndex, int columnIndex, String target) {
        try (FileInputStream fis = new FileInputStream(filePath);
        		Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(sheetIndex);
            for (Row row : sheet) {
                Cell cell = row.getCell(columnIndex);
                if (cell != null) {
                    String cellValue = null;
                    if (cell.getCellType() == CellType.STRING) {
                        cellValue = cell.getStringCellValue();
                    } else if (cell.getCellType() == CellType.NUMERIC) {
                        cellValue = String.valueOf(cell.getNumericCellValue());
                    }
                    if (target.equals(cellValue)) {
                        return row.getRowNum();
                    }
                }
            }
        } catch (IOException e) {
	    	LOGGER.error("findRowInColumn IO exception, xlsx look up table file might be invalid or inaccessible: " + filePath);
	    	LOGGER.error(STATUS,"xlsx look up table file might be invalid or inaccessible: " + filePath);
		}
    	LOGGER.error("Value " + target + " not found in column " + columnIndex + " of " + filePath);
    	return 0;
    }
    
    public List<Integer> findRowsInColumn(String filePath, int sheetIndex, int columnIndex, String target) {
        List<Integer> matches = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
        	
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            for (Row row : sheet) {
                Cell cell = row.getCell(columnIndex);
                if (cell == null) continue;

                String cellValue;
                switch (cell.getCellType()) {
                    case STRING:
                        cellValue = cell.getStringCellValue();
                        break;
                    case NUMERIC:
                        cellValue = String.valueOf(cell.getNumericCellValue());
                        break;
                    case BOOLEAN:
                        cellValue = String.valueOf(cell.getBooleanCellValue());
                        break;
                    case FORMULA:
//                    	CellValue evaluated = evaluator.evaluate(cell);
                        cellValue = cell.getCellFormula();
                        break;
                    default:
                        continue;
                }

                if (target.equals(cellValue)) {
                    matches.add(row.getRowNum());
                }
            }
        } catch (IOException e) {
	    	LOGGER.error("findRowsInColumn IO exception, xlsx look up table file might be invalid or inaccessible: " + filePath);
	    	LOGGER.error(STATUS,"xlsx look up table file might be invalid or inaccessible: " + filePath);
		}
        
        if (matches.isEmpty()) {
        	LOGGER.error("Value " + target + " not found in column " + columnIndex + " of " + filePath);
        }
        
        return matches;
    }
    
    public String readCell(String filePath, int sheetIndex, int rowIndex, int colIndex) {
        String value = "";

        try (FileInputStream fis = new FileInputStream(filePath);
        		Workbook wb = new XSSFWorkbook(fis)) {
        	
            Sheet sheet = wb.getSheetAt(sheetIndex);
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                return value;
            }
            Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            value = cellToString(cell);
        } catch (IOException e) {
	    	LOGGER.error("readCell IO exception, xlsx look up table file might be invalid or inaccessible: " + filePath);
	    	LOGGER.error(STATUS,"xlsx look up table file might be invalid or inaccessible: " + filePath);
		}

        return value;
    }
    
    public Map<String,String> readDocumentFieldsRow(String filePath, int sheetIndex, int rowIndex, int colStartIndex) {
        Map<String,String> values = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(filePath);
        		Workbook wb = new XSSFWorkbook(fis)) {
        	
            Sheet sheet = wb.getSheetAt(sheetIndex);
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                return values;
            }
            
            int lastCell = row.getLastCellNum();
            int fieldCounter = 1;
            for (int col = colStartIndex; col < lastCell; col++) {
                Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                values.put("FIELD " + fieldCounter,cellToString(cell));
                fieldCounter++;
            }
        } catch (IOException e) {
	    	LOGGER.error("readDocumentFieldsRow IO exception, xlsx look up table file might be invalid or inaccessible: " + filePath);
	    	LOGGER.error(STATUS,"xlsx look up table file might be invalid or inaccessible: " + filePath);
		}

        return values;
    }
    
    private String cellToString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();

            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return Double.toString(cell.getNumericCellValue());
                }

            case BOOLEAN:
                return Boolean.toString(cell.getBooleanCellValue());

            case FORMULA:
                return cell.getCellFormula();

            case BLANK:
                return "";

            default:
                return cell.toString();
        }
    }

    
    public String replacePlaceholders(String filePath, int sheetIndex, Map<String, String> fieldMap, int rowIndex, int colIndex) {
		try (FileInputStream fis = new FileInputStream(filePath);
				Workbook wb = new XSSFWorkbook(fis)) {
			
			Sheet sheet = wb.getSheetAt(sheetIndex);
			Row row = sheet.getRow(rowIndex);
			if (row == null) return "";
			
			Cell cell = row.getCell(colIndex);
			if (cell == null) return "";
			
			String text = cell.getStringCellValue();
			
			// Regex to find text enclosed inside <>
			Pattern p = Pattern.compile("<(.*?)>");
			Matcher m = p.matcher(text);
			StringBuffer sb = new StringBuffer();
			
			while (m.find()) {
				String key = m.group(1).trim();
				String replacement = fieldMap.get(key);
				
				if (replacement == null) {
					replacement = m.group(0);
				}
				m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
			}
			m.appendTail(sb);
			
			return sb.toString();
		} catch (IOException e) {
	    	LOGGER.error("replacePlaceholders IO exception, xlsx look up table file might be invalid or inaccessible: " + filePath);
	    	LOGGER.error(STATUS,"xlsx look up table file might be invalid or inaccessible: " + filePath);
		}
		return "";
	}
    
    public String replacePlaceholdersAmount(String filePath, int sheetIndex, Map<String, String> fieldMap, int rowIndex, int colIndex) {
    	try (FileInputStream fis = new FileInputStream(filePath);
    			Workbook wb = new XSSFWorkbook(fis)) {

	        Sheet sheet = wb.getSheetAt(sheetIndex);
	        Row row = sheet.getRow(rowIndex);
	        if (row == null) return "";

	        Cell cell = row.getCell(colIndex);
	        if (cell == null) return "";

	        String text = cell.getStringCellValue();

	        Pattern p = Pattern.compile("<(.*?)>");
	        Matcher m = p.matcher(text);
	        StringBuffer sb = new StringBuffer();
	        while (m.find()) {
	            String key = m.group(1).trim();
	            String replacement = fieldMap.get(key);
	            if (replacement == null) {
	                replacement = m.group(0);
	            }
	            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
	        }
	        m.appendTail(sb);

	        String replaced = sb.toString().trim();

	        if (replaced.matches("[0-9\\.\\+\\-\\*/\\(\\)\\s]+")) {
	            try {
	                ScriptEngine engine = new ScriptEngineManager()
	                                          .getEngineByName("JavaScript");
	                Object result = engine.eval(replaced);
	                return result.toString();
	            } catch (ScriptException se) {
	                return replaced;
	            }
	        }
	        return replaced;

	    } catch (IOException e) {
	    	LOGGER.error("replacePlaceholdersAmount IO exception, xlsx look up table file might be invalid or inaccessible: " + filePath);
	    	LOGGER.error(STATUS,"xlsx look up table file might be invalid or inaccessible: " + filePath);
	    }
	    return "";
	}
}
