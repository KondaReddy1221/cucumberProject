package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.logging.Level;

public class ConsoleLogCheck {

    private static final Logger log = LogManager.getLogger(ConsoleLogCheck.class);

    public static void main(String[] args) {

        // ✅ CORRECT system property
        System.setProperty("webdriver.chrome.driver", "C:\\Drivers\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();

        // ✅ CORRECT logging prefs
        LoggingPreferences prefs = new LoggingPreferences();
        prefs.enable(LogType.BROWSER, Level.ALL);

        // ✅ CORRECT capability key
        options.setCapability("goog:loggingPrefs", prefs);

        WebDriver driver = new ChromeDriver(options);

        driver.get("https://tutorialsninja.com/demo/");
        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}

        LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
        for (LogEntry entry : logs) {
            log.warn("BROWSER LOG: " + entry.getLevel() + " - " + entry.getMessage());
        }

        driver.quit();
    }
}
