package io;

import java.io.*;

public class ConfigReader {
    
    public static String readDataFilePath(String iniPath) throws IOException {
        // open config file for reading
        BufferedReader reader = new BufferedReader(new FileReader(iniPath));
        
        String line;
        String dataFilePath = null;
        
        // read the file line by line
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            
            // skip blank lines
            if (line.isEmpty()) {
                continue;
            }
            
            // find dataFile line
            if (line.startsWith("dataFile=")) {
                // found -> get everything after the "="
                dataFilePath = line.substring("dataFile=".length());
                break;	// stop reading
            }
        }
        
        // close the file
        reader.close();
        
        // no dataFile found -> throw an exception
        if (dataFilePath == null) {
            throw new IOException("Could not find dataFile in config.ini : " + iniPath);
        }
        
        return dataFilePath;
    }
    
    //same logic as readDataFilePath()
    public static String readMetadataFilePath(String iniPath) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(iniPath));
        
        String line;
        String metadataFilePath = null;
        
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            
            if (line.isEmpty()) {
                continue;
            }
            
            if (line.startsWith("metadataFile=")) {
                metadataFilePath = line.substring("metadataFile=".length());
                break; 
            }
        }
        
        reader.close();
        
        if (metadataFilePath == null) {
            throw new IOException("Could not find metadataFile in config.ini: " + iniPath);
        }
        
        return metadataFilePath;
    }
}