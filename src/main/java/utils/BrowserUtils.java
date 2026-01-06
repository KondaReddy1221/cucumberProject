package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BrowserUtils {

    private final WebDriver driver;

    private static final Logger Log = LogManager.getLogger(BrowserUtils.class);

    public BrowserUtils(WebDriver driver) {
        this.driver = driver;
    }

    public void logBrowserConsole() {
        try {
            LogEntries entries = driver.manage().logs().get(LogType.BROWSER);
            for (LogEntry entry : entries) {
                Log.warn("BROWSER LOG: " + entry.getLevel() + " - " + entry.getMessage());
            }
        } catch (Exception e) {
            Log.warn("Console log not supported: " + e.getMessage());
        }
    }
}
