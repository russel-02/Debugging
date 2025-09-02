package com.svi.utils;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PropertiesUtils {
	
	private static final Logger LOGGER = LogManager.getLogger(PropertiesUtils.class);
	
	public static Properties getProperties(String filePath) {
		String configFilePath = filePath;
        Properties properties = new Properties();
        try (FileReader reader = new FileReader(configFilePath)) {
            properties.load(reader);
            return properties;
        } catch (IOException e) {
            LOGGER.error("config.properties in config folder not found.", e);
            LOGGER.error("Path: " + filePath);
            System.exit(1);
        }
        LOGGER.error("config.properties error, check config folder if config.properties file is valid");
		return null;
	}
}
