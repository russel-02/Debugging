package com.svi.utils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.svi.config.AppConfig;
import com.svi.objects.DataObjects;

public class QBXmlUtils {
	
	private static final Logger LOGGER = LogManager.getLogger(QBXmlUtils.class);
	private static final Marker STATUS = MarkerManager.getMarker("STATUS");
	
    public static boolean generateBillQBXML(AppConfig config, String fileName, DataObjects dataObjects) {
        try {
        	Path xmlPath = Paths.get(fileName);
        	Path relativeSubdir = config.getInputDir().toAbsolutePath().relativize(xmlPath.getParent());
        	Path targetFolder = config.getOutputDir().toAbsolutePath().resolve(relativeSubdir);
        	
        	File filePath = new File(fileName);
            String fileNameQB = filePath.getName().replaceAll(".xml", "").replaceAll(".XML", "") + "_QB" + ".xml";
            
            // Create output folder if it doesn't exist
            File outputFolder = new File(targetFolder.toString());
            if (!outputFolder.exists()) {
                outputFolder.mkdirs();
            }
            

        	
            File outputFile = new File(outputFolder, fileNameQB);
            
            // Create a new XML Document
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.newDocument();

            document.appendChild(document.createProcessingInstruction("qbxml", "version=\"13.0\""));
            
            // Create QBXML root element
            Element qbxml = document.createElement("QBXML");
            document.appendChild(qbxml);

            // Create QBXMLMsgsRq element
            Element qbxmlMsgsRq = document.createElement("QBXMLMsgsRq");
            qbxmlMsgsRq.setAttribute("onError", "stopOnError");
            qbxml.appendChild(qbxmlMsgsRq);

            // Add CustomerAddRq element
            Element billAddRq = document.createElement("BillAddRq");
            billAddRq.setAttribute("requestID", dataObjects.getLookupDataMap().get("REFERENCE_NO"));
            qbxmlMsgsRq.appendChild(billAddRq);

            // Add CustomerAdd element
            Element billAdd = document.createElement("BillAdd");
            billAdd.setAttribute("defMacro", "MACROTYPE");
            billAddRq.appendChild(billAdd);
            
            Element aPAccountRef = document.createElement("VendorRef");
            billAdd.appendChild(aPAccountRef);
            
            Element aRAccountRefFullName = document.createElement("FullName");
            aRAccountRefFullName.appendChild(document.createTextNode(dataObjects.getLookupDataMap().get("VENDOR")));
            aPAccountRef.appendChild(aRAccountRefFullName);
            
            String txnDateStr = GeneralUtils.convertDateFormat(dataObjects.getLookupDataMap().get("DATE"),config.getDateFormatIn(),config.getDateFormatOut());
            Element txnDate = document.createElement("TxnDate");
            txnDate.appendChild(document.createTextNode(txnDateStr));
            billAdd.appendChild(txnDate);
            
            String dueDateStr = GeneralUtils.convertDateFormat(dataObjects.getLookupDataMap().get("DUEDATE"),config.getDateFormatIn(),config.getDateFormatOut());
            Element dueDate = document.createElement("DueDate");
            dueDate.appendChild(document.createTextNode(dueDateStr));
            billAdd.appendChild(dueDate);
            
            String refNumberStr = dataObjects.getLookupDataMap().get("REFERENCE_NO");
            Element refNumber = document.createElement("RefNumber");
            refNumber.appendChild(document.createTextNode(refNumberStr));
            billAdd.appendChild(refNumber);
            
            Element termsRef = document.createElement("TermsRef");
            billAdd.appendChild(termsRef);
            
            Element termsRefFullName = document.createElement("FullName");
            termsRefFullName.appendChild(document.createTextNode(dataObjects.getLookupDataMap().get("TERMS")));
            termsRef.appendChild(termsRefFullName);
            
            String memoStr = dataObjects.getLookupDataMap().get("MEMO");
            Element memo = document.createElement("Memo");
            memo.appendChild(document.createTextNode(memoStr));
            billAdd.appendChild(memo);
            
            for(int i = 0; i < dataObjects.getCoaMap().size(); i++) {         		
            	Element expenseLineAdd = document.createElement("ExpenseLineAdd");
            	billAdd.appendChild(expenseLineAdd);
                
                Element accountRef = document.createElement("AccountRef");
                expenseLineAdd.appendChild(accountRef);
                
                String accountRefFullNameStr = dataObjects.getCoaMap().get(i).get("AccountRef");
                Element accountRefFullName = document.createElement("FullName");
                accountRefFullName.appendChild(document.createTextNode(accountRefFullNameStr));
                accountRef.appendChild(accountRefFullName);
                
                String rateStr = GeneralUtils.formatTwoDecimalPlaces((dataObjects.getCoaMap().get(i).get("Amount")));
                Element rate = document.createElement("Amount");
                rate.appendChild(document.createTextNode(rateStr));
                expenseLineAdd.appendChild(rate);
                
                
            	String tempDesc = dataObjects.getCoaMap().get(i).get("Memo");
                if (tempDesc.length() > 0) {
                    Element desc = document.createElement("Memo");
                    desc.appendChild(document.createTextNode(String.valueOf(tempDesc)));
                    expenseLineAdd.appendChild(desc);
                }
                
                String customerRefFullNameStr = dataObjects.getCoaMap().get(i).get("CustomerRef");
                if (customerRefFullNameStr.length() > 0) {
                    Element customerRef = document.createElement("CustomerRef");
                    expenseLineAdd.appendChild(customerRef);
                    
                    
                    Element customerRefFullName = document.createElement("FullName");
                    customerRefFullName.appendChild(document.createTextNode(customerRefFullNameStr));
                    customerRef.appendChild(customerRefFullName);
                }
                
                String classRefFullNameStr = dataObjects.getCoaMap().get(i).get("ClassRef");
                if (classRefFullNameStr.length() > 0) {
                    Element classRef = document.createElement("ClassRef");
                    expenseLineAdd.appendChild(classRef);
                    
                    
                    Element classRefFullName = document.createElement("FullName");
                    classRefFullName.appendChild(document.createTextNode(classRefFullNameStr));
                    classRef.appendChild(classRefFullName);
                }
            }
            
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            
            DOMSource source = new DOMSource(document);
            
            FileWriter fileWriter = new FileWriter(outputFile);
            StreamResult result = new StreamResult(fileWriter);
            
            transformer.transform(source, result);

            // Close the file writer
            fileWriter.close();

            LOGGER.info(STATUS, "Successfully generated QBxml: " + outputFile.getAbsolutePath());
            LOGGER.info("BillAdd QBXML file saved to " + outputFile.getAbsolutePath());
            return true;
        } catch (Exception e) {
        	LOGGER.error("An error has occurred while creating QBXML file with the ff data: " + e + dataObjects.toString());
        	LOGGER.error(STATUS, "Output directory might be inaccessible");
        	return false;
        }
    }
    
    public static DataObjects readXmlData(AppConfig config, String path) {
    	ExcelUtils excelUtils = new ExcelUtils();
    	GeneralUtils generalUtils = new GeneralUtils();
    	DataObjects dObj = new DataObjects();
    	try {
    		File xmlFile = new File(path);
        	DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        	factory.setNamespaceAware(false);
        	DocumentBuilder builder = factory.newDocumentBuilder();
        	Document doc = builder.parse(xmlFile);
        	String fileName = xmlFile.getName().replace(".xml","");
        	// Get doctype
        	String doctype = generalUtils.getFieldValue(doc, "1", fileName);
        	// Get Customer as company
        	String company = generalUtils.getFieldLabelValue(doc, "CUSTOMER", fileName);
        	String lookupTableDir = config.getCompaniesMap().get(company);
        	
        	// Using doctype -> get document fields from xlsx
        	int documentFieldsSheetRow = excelUtils.findRowInColumn(lookupTableDir, 1, 1, doctype);
        	int lookupDataSheetRow = excelUtils.findRowInColumn(lookupTableDir, 2, 1, doctype);
        	
        	if(documentFieldsSheetRow == 0 || lookupDataSheetRow == 0) {
        		return null;
        	}
        	
        	// data from xlsx -> get xml data
        	Map<String, String> lookupTableFields = excelUtils.readDocumentFieldsRow(lookupTableDir, 1, documentFieldsSheetRow, 2);
        	
        	// xml data -> build qb xml description, memo, and amount
        	Map<String, String> fieldValueMap = new HashMap<>();
        	for(Entry<String, String> field : lookupTableFields.entrySet()) {
        		fieldValueMap.put(field.getKey(), generalUtils.getFieldLabelValue(doc,field.getValue(),fileName));
        	}
        	
        	// build qb xml data
        	
        	Map<String,String> tempLookupDataMap = new HashMap<>();
        	
        	// Vendor
        	tempLookupDataMap.put("VENDOR", excelUtils.readCell(lookupTableDir, config.getLOOKUP_DATA_SHEET(), lookupDataSheetRow, config.getVENDOR_COL()));
        	
        	// Reference No.
        	// get filename w/o extension
        	tempLookupDataMap.put("REFERENCE_NO", xmlFile.getName().replace(".xml", "").replace(".XML", ""));
        	
        	// Date
        	String txnDate = generalUtils.getFieldLabelValue(doc, "BILL_DATE", fileName);
        	String dueDate = generalUtils.getFieldLabelValue(doc, "DUE_DATE", fileName);
        	
        	if(txnDate == null || txnDate.isEmpty()) {
        		txnDate = config.getToday(config.getDateFormatIn());
        	}
        	
        	if(dueDate == null || dueDate.isEmpty()) {
        		dueDate = config.getDefaultDueDate(config.getDateFormatIn());

        	}
        	
        	tempLookupDataMap.put("DATE",txnDate);
        	tempLookupDataMap.put("DUEDATE",dueDate);
        	
        	// Terms
        	tempLookupDataMap.put("TERMS", excelUtils.readCell(lookupTableDir, config.getLOOKUP_DATA_SHEET(), lookupDataSheetRow, config.getTERMS_COL()));
        	
        	// Memo
        	tempLookupDataMap.put("MEMO", excelUtils.replacePlaceholders(lookupTableDir, config.getLOOKUP_DATA_SHEET(), fieldValueMap, lookupDataSheetRow, config.getMEMO_COL()));
        	
        	// AccountRef
        	List<Integer> lookupCoASheetRows = excelUtils.findRowsInColumn(lookupTableDir, config.getCOA_SHEET(), 1, doctype);
        	
        	if(lookupCoASheetRows == null || lookupCoASheetRows.isEmpty()) {
        		return null;
        	}
        	
        	List<Map<String,String>> tempCoAMapList = new ArrayList<>();
        	for (int coaRow : lookupCoASheetRows) {
        		Map<String,String> tempCoAMap = new HashMap<>();
        		
        		tempCoAMap.put("AccountRef", excelUtils.readCell(lookupTableDir, config.getCOA_SHEET(), coaRow, config.getCoA_COL()));
            	
            	// Amount
        		tempCoAMap.put("Amount", excelUtils.replacePlaceholdersAmount(lookupTableDir, config.getCOA_SHEET(), fieldValueMap, coaRow, config.getAMT_COL()));
            	
            	// Memo
        		tempCoAMap.put("Memo", excelUtils.replacePlaceholders(lookupTableDir, config.getCOA_SHEET(), fieldValueMap, coaRow, config.getDESC_COL()));
            	
            	// CustomerRef
        		tempCoAMap.put("CustomerRef", excelUtils.readCell(lookupTableDir, config.getCOA_SHEET(), coaRow, config.getCJOB_COL()));
            	
            	// ClassRef
        		tempCoAMap.put("ClassRef", excelUtils.readCell(lookupTableDir, config.getCOA_SHEET(), coaRow, config.getEXPCLASS_COL()));
        		
        		tempCoAMapList.add(tempCoAMap);
        	}
        	dObj.setLookupDataMap(tempLookupDataMap);
        	dObj.setCoaMap(tempCoAMapList);
            LOGGER.info(STATUS, "Successfully read data from xml: " + xmlFile);
        	
    	} catch (IOException e) {
	    	LOGGER.error("IOException on xml file: " + path);
        	LOGGER.error(STATUS, "xml file encountered an error");
    		
		} catch (Exception e) {
	    	LOGGER.error("Unexpected error has occurred on reading file: " + path);
    	}
    	
		return dObj;
    }
    
    
    
}