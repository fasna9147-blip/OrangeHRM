package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Utility class to read key-value pairs from the config.properties file.
 */
public class ConfigReader {

    // Properties object that stores all keys and values loaded from the file
    Properties prop;

    // Constructor runs automatically when we create a ConfigReader object
    public ConfigReader() throws IOException {
        // Initialize the Properties object
        prop = new Properties();

        // Open config.properties located in the project root folder
        FileInputStream fis = new FileInputStream("config.properties");

        // Load all key=value pairs from the file into the Properties object
        prop.load(fis);

        // Close the file stream to free system resources
        fis.close();
    }

    // Returns the value corresponding to the given key from config.properties
    public String getproperties(String key) {
        return prop.getProperty(key);
    }
}
