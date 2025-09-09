package com.svi.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.svi.utils.PropertiesUtils;

public class AppConfig {
	private static final Logger LOGGER = LogManager.getLogger(AppConfig.class);
	
	private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final ZoneId MANILA = ZoneId.of("Asia/Manila");
    
    private Path inputDir;
    private Path outputDir;
    private Path exceptionDir;
    private List<String> companies;
    private Map<String,String> companiesMap;
    private String dateFormatIn;
    private String dateFormatOut;
    private int DOCUMENT_FIELDS_SHEET;
    private int LOOKUP_DATA_SHEET;
    private int COA_SHEET;
    private int VENDOR_COL;
    private int MEMO_COL;
    private int TERMS_COL;
    private int CoA_COL;
    private int DESC_COL;
    private int AMT_COL;
    private int CJOB_COL;
    private int EXPCLASS_COL;
    
    String today = LocalDate.now(MANILA).format(DATE_FMT);
    
    public AppConfig() {
    	try {
        	Properties props = PropertiesUtils.getProperties("config/config.ini");

            this.inputDir = Paths.get(props.getProperty("INPUTDIR").trim());
            this.outputDir = Paths.get(props.getProperty("OUTPUTDIR").trim());
            this.exceptionDir = Paths.get(props.getProperty("EXCEPTIONDIR").trim());   
            this.dateFormatIn = props.getProperty("DATE_FORMAT_IN").trim();   
            this.dateFormatOut = props.getProperty("DATE_FORMAT_OUT").trim();
            this.companies = Arrays.stream(props.getProperty("COMPANIES").trim().split(","))
                                   .map(String::trim)
                                   .filter(s -> !s.isEmpty())
                                   .collect(Collectors.toList());

            String lookupSuffix = props.getProperty("LOOKUP_SUFFIX").trim();
            Map<String,String> tempComp = new HashMap<>();
            for (String company : companies) {
            	tempComp.put(props.getProperty(company).trim(), props.getProperty(company+lookupSuffix).trim());
            }
            this.companiesMap = tempComp;
            
            this.DOCUMENT_FIELDS_SHEET = Integer.parseInt(props.getProperty("DOCUMENT_FIELDS_SHEET").trim());
            this.LOOKUP_DATA_SHEET = Integer.parseInt(props.getProperty("LOOKUP_DATA_SHEET").trim());
            this.COA_SHEET = Integer.parseInt(props.getProperty("COA_SHEET").trim());
            this.VENDOR_COL = Integer.parseInt(props.getProperty("VENDOR_COL").trim());
            this.MEMO_COL = Integer.parseInt(props.getProperty("MEMO_COL").trim());
            this.TERMS_COL = Integer.parseInt(props.getProperty("TERMS_COL").trim());
            this.CoA_COL = Integer.parseInt(props.getProperty("CoA_COL").trim());
            this.DESC_COL = Integer.parseInt(props.getProperty("DESC_COL").trim());
            this.AMT_COL = Integer.parseInt(props.getProperty("AMT_COL").trim());
            this.CJOB_COL = Integer.parseInt(props.getProperty("CJOB_COL").trim());
            this.EXPCLASS_COL = Integer.parseInt(props.getProperty("EXPCLASS_COL").trim());
            
            
    	} catch (Exception e) {
    		LOGGER.error("Config error");
    	}
    }

	public String getToday() {
		return today;
	}
	
	public String getToday(String format) {
		return LocalDate.now(MANILA).format(DateTimeFormatter.ofPattern(format));
	}
	
	public String getDefaultDueDate(String format) {
		return LocalDate.now(MANILA).plusDays(15).format(DateTimeFormatter.ofPattern(format));
	}

	public void setToday(String today) {
		this.today = today;
	}

	public static Logger getLogger() {
		return LOGGER;
	}

	public static DateTimeFormatter getDateFmt() {
		return DATE_FMT;
	}

	public static ZoneId getManila() {
		return MANILA;
	}

	public Path getInputDir() {
		return inputDir;
	}

	public Path getOutputDir() {
		return outputDir;
	}

	public Path getExceptionDir() {
		return exceptionDir;
	}

	public List<String> getCompanies() {
		return companies;
	}

	public Map<String, String> getCompaniesMap() {
		return companiesMap;
	}

	public int getDOCUMENT_FIELDS_SHEET() {
		return DOCUMENT_FIELDS_SHEET;
	}

	public int getLOOKUP_DATA_SHEET() {
		return LOOKUP_DATA_SHEET;
	}

	public int getCOA_SHEET() {
		return COA_SHEET;
	}

	public int getVENDOR_COL() {
		return VENDOR_COL;
	}

	public int getMEMO_COL() {
		return MEMO_COL;
	}

	public int getTERMS_COL() {
		return TERMS_COL;
	}

	public int getCoA_COL() {
		return CoA_COL;
	}

	public int getDESC_COL() {
		return DESC_COL;
	}

	public int getAMT_COL() {
		return AMT_COL;
	}

	public int getCJOB_COL() {
		return CJOB_COL;
	}

	public int getEXPCLASS_COL() {
		return EXPCLASS_COL;
	}

	public String getDateFormatIn() {
		return dateFormatIn;
	}

	public String getDateFormatOut() {
		return dateFormatOut;
	}	
	
}
