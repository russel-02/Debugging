package com.svi.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;

public class GeneralUtils {
	
	private static final Logger LOGGER = LogManager.getLogger(GeneralUtils.class);
	
	public static String convertDateFormat(String dateString, String fromDateFormat, String toDateFormat) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(fromDateFormat);
            
            Date date = inputFormat.parse(dateString);
            
            SimpleDateFormat outputFormat = new SimpleDateFormat(toDateFormat);
            
            return outputFormat.format(date);
        } catch (ParseException e) {
        	LOGGER.error("An error has occurred while parsing " + dateString + ". Attempted to parse expected " + fromDateFormat + " format to " + toDateFormat);
            return null;
        }
    }
    
    public static String stringDateToday(String format) {
	    LocalDate today = LocalDate.now();
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
	    return today.format(formatter);
	}
    
    public static String formatTwoDecimalPlaces(String input) {
    	DecimalFormat TWO_DP_FORMAT = new DecimalFormat("#0.00");
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input string is null or empty");
        }
        try {
            BigDecimal bd = new BigDecimal(input.trim());
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            return TWO_DP_FORMAT.format(bd);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric input: \"" + input + "\"", e);
        }
    }

	// This is for XML
	public String getFieldValue(Document doc, String fieldNo, String fileName) {
    	try {
	        XPath xpath = XPathFactory.newInstance().newXPath();
	        
	        String expr = String.format("//field[@no='%s']/value/text()", fieldNo);
	        
	        String result = (String) xpath.evaluate(expr, doc, XPathConstants.STRING);
	        return result.isEmpty() ? "" : result;
        
	    } catch (XPathExpressionException e) {
	    	LOGGER.error("Could not find field: " + fieldNo + " in the xml file: " + fileName);
		}
        return "";
    }
	
	// This is for XML
    public String getFieldLabelValue(Document doc, String fieldLabel, String fileName) {
    	try {
	        XPath xpath = XPathFactory.newInstance().newXPath();
	        
	        String expr = String.format("//field[@label='%s']/value/text()", fieldLabel);
	        
	        String result = (String) xpath.evaluate(expr, doc, XPathConstants.STRING);
	        return result.isEmpty() ? null : result;
        
	    } catch (XPathExpressionException e) {
	    	LOGGER.error("Could not find field: " + fieldLabel + " in the xml file: " + fileName);
		}
        return null;
    }
}
