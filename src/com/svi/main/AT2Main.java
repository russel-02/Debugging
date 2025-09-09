package com.svi.main;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import com.svi.config.AppConfig;
import com.svi.objects.DataObjects;
import com.svi.utils.FileUtils;
import com.svi.utils.QBXmlUtils;

public class AT2Main {

	static {
		String log4jPath = "config/log4j2.xml";
		File logConfigFile = new File(log4jPath);
		if (!logConfigFile.exists()) {
			System.err.println("Missing Log4j2 configuration file at: " + log4jPath + ". Terminating program early with status code 1.");
			System.exit(1);
		}
		System.setProperty("log4j.configurationFile", "file:" + log4jPath);
	}

	private static final Logger LOGGER = LogManager.getLogger(AT2Main.class);
	private static final Marker COUNT = MarkerManager.getMarker("COUNTS");
	private static final Marker STATUS = MarkerManager.getMarker("STATUS");

	public static void main(String[] args) {
		AppConfig config = new AppConfig();
		String today = null;
		if (args.length != 1 || !isValidInputArgs(args[0]) ) {
			today = config.getToday();
		} else {
			today = args[0];
		}


		List<String> listOfXmls = FileUtils.getAllFilePaths(config.getInputDir().toString(), today);
				
		int xmlCounter = 0;
		int xmlException = 0;
		for (String xml : listOfXmls) {
			DataObjects xmlData = QBXmlUtils.readXmlData(config, xml);

			if (xmlData == null) {
				LOGGER.error(STATUS, "Unable to create QBxml from xml file: " + xml);
				FileUtils.moveFile(xml, true, config.getOutputDir().toString(), config.getExceptionDir().toString());
				xmlException++;
				continue;
			}

			if (QBXmlUtils.generateBillQBXML(config, xml, xmlData)) {
				LOGGER.info(STATUS, "Successfully created QBxml from xml file: " + xml);
				xmlCounter++;
			} else {
				LOGGER.error(STATUS, "Unable to create QBxml from xml file: " + xml);
				FileUtils.moveFile(xml, true, config.getOutputDir().toString(), config.getExceptionDir().toString());
				xmlException++;
			}
		}
		LOGGER.info(COUNT, "TOTAL XMLs: " + listOfXmls.size());
		LOGGER.info(COUNT, "SUCCESS XMLs: " + xmlCounter);
		LOGGER.info(COUNT, "EXCEPTION XMLs: " + xmlException);
		LOGGER.info("Program done");
	}

	private static boolean isValidInputArgs(String input) {
	    DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

	    if (input == null || input.contains(" ")  ) {
	        LOGGER.error("Input is null or contains spaces: >" + input + "<");
	        return false;
	    }

	    if (!input.matches("^\\d{8}_BN\\d{2}$")) {
	        LOGGER.error("Input does not match required pattern yyyyMMdd_BNxx: >" + input + "<");
	        return false;
	    }

	    String datePart = input.substring(0, 8);

	    try {
	        LocalDate validDate = LocalDate.parse(datePart, DATE_FMT);
	        LOGGER.info("Valid date part: " + validDate);
	        return true;
	    } catch (DateTimeParseException e) {
	        LOGGER.error("Date parsing failed for input: " + datePart + ", exception: " + e.getMessage());
	        return false;
	    }
	}

}
