package com.svi.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileUtils {
	
	private static final Logger logger = LogManager.getLogger(FileUtils.class);
	
	public static List<String> getAllFilePaths(String directoryPath) {
        List<String> filePaths = new ArrayList<>();
        File directory = new File(directoryPath);

        if (directory.exists() && directory.isDirectory()) {
            getAllFilePathsRecursive(directory, filePaths);
        } else {
        	logger.error("The provided path is not a valid directory. Path: " + directoryPath);
        }

        return filePaths;
    }
	
	public static List<String> getAllFilePaths(String directoryPath, String filterStr) {
        List<String> filePaths = new ArrayList<>();

        File directory = new File(directoryPath);
        if (directory.exists() && directory.isDirectory()) {
            getAllFilePathsRecursive(directory, filePaths, filterStr);
        } else {
        	logger.error("The provided path is not a valid directory. Path: " + directoryPath);
        }

        return filePaths;
    }
	
	private static void getAllFilePathsRecursive(File directory, List<String> filePaths) {
        File[] files = directory.listFiles();
        
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    filePaths.add(file.getAbsolutePath());
                } else if (file.isDirectory()) {
                    getAllFilePathsRecursive(file, filePaths);
                }
            }
        }
    }
	
	private static void getAllFilePathsRecursive(File directory, List<String> filePaths, String filterStr) {
        File[] files = directory.listFiles();
        
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.toString().contains(filterStr)) {
                    filePaths.add(file.getAbsolutePath());
                } else if (file.isDirectory()) {
                    getAllFilePathsRecursive(file, filePaths, filterStr);
                }
            }
        }
    }
	
	/**
	 * Moves the input XML File to the destination folder
	 * @param file
	 */
	public static void moveFile(String filepath, boolean isException, String outputDirectoryString, String outputDirectoryExceptionString) {
		Path sourcePath = Paths.get(filepath);  // Convert the string path to Path
	    Path destinationDir = Paths.get(outputDirectoryString);
	    
	    // Not used anymore, always true because of the changes on process flow
	    if(isException) {
	    	destinationDir = Paths.get(outputDirectoryExceptionString);
	    }
	    
		// Check if the source file exists
        if (!Files.exists(sourcePath) || !Files.isRegularFile(sourcePath)) {
            logger.error("The source file does not exist or is not a valid file.");
        }

        Path destinationPath = destinationDir.resolve(sourcePath.getFileName());

        try {
            // Move the file using Files.move
        	Files.createDirectories(destinationDir);
            Files.move(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File moved successfully: " + sourcePath.toAbsolutePath() + " to " + destinationPath.toAbsolutePath());
        } catch (IOException e) {
        	logger.error("Failed to move the file: " + e.getMessage());
        }
	}
}
