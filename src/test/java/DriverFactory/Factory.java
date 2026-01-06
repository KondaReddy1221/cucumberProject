// src/main/java/DriverFactory/Factory.java
package DriverFactory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.logging.LogType;

import java.util.logging.Level;

public class Factory {

    public static WebDriver driver;

    public static WebDriver initializeDriver(String browserName) {
        if (browserName == null) {
            throw new RuntimeException("Browser name is null. check config.properties");
        }

        switch (browserName.trim().toLowerCase()) {
            case "chrome": {
                // enable console logs
                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logPrefs = new LoggingPreferences();
                logPrefs.enable(LogType.BROWSER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logPrefs);

                driver = new ChromeDriver(options);
                break;
            }
            case "firefox":
                driver = new FirefoxDriver();
                break;
            case "edge":
                driver = new EdgeDriver();
                break;
            default:
                throw new RuntimeException("Invalid browser name: " + browserName);
        }
        return driver;
    }
}
