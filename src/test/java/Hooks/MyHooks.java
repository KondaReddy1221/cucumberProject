package Hooks;

import DriverFactory.Factory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.remote.RemoteWebDriver;
import utils.BrowserUtils;
import utils.ConfigReader;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class MyHooks {

    // store screenshot path for use in @After
    private String screenshotPath;

    @Before
    public void setUp(Scenario scenario) {

        utils.Log.info("===== START SCENARIO: " + scenario.getName() + " =====");

        WebDriverManager.chromedriver().setup();

        Properties prop = ConfigReader.initializeProperties();
        WebDriver driver = Factory.initializeDriver(prop.getProperty("browser"));
        Factory.driver = driver;

        // read optional absolute screenshot path from properties; fall back to default absolute path
        screenshotPath = prop.getProperty("screenshot.path");
        if (screenshotPath == null || screenshotPath.trim().isEmpty()) {
            // default absolute path
            screenshotPath = "D:\\for_Automation\\cucumberProject\\screenshots";
        }

        // Normalize to absolute path and attempt to create directories up front.
        try {
            Path dir = Paths.get(screenshotPath).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            screenshotPath = dir.toString();
            utils.Log.info("Screenshots will be written to: " + screenshotPath);
        } catch (Exception ex) {
            // fallback to system temp dir if configured path is not writable
            String fallback = Paths.get(System.getProperty("java.io.tmpdir"), "cucumber_screenshots").toString();
            try {
                Files.createDirectories(Paths.get(fallback));
                screenshotPath = fallback;
                utils.Log.warn("Configured screenshot.path not writable; falling back to temp dir: " + screenshotPath);
            } catch (Exception ex2) {
                // last resort: set to null so writing is skipped and we log clearer error later
                screenshotPath = null;
                utils.Log.error("Unable to create screenshot directory (configured and temp). Screenshots will be skipped.", ex2);
            }
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(prop.getProperty("url"));
    }

    @After
    public void tearDown(Scenario scenario) {

        WebDriver driver = Factory.driver;

        if (driver != null) {
            new BrowserUtils(driver).logBrowserConsole();

            if (scenario.isFailed()) {
                utils.Log.error("Scenario FAILED: " + scenario.getName());

                // robust screenshot capture + save logic
                try {
                    // If the underlying driver session is already closed/invalid, skip screenshot logic
                    try {
                        if (driver instanceof RemoteWebDriver) {
                            Object sid = ((RemoteWebDriver) driver).getSessionId();
                            if (sid == null) {
                                utils.Log.warn("WebDriver session is null/closed; skipping screenshot/page-source capture.");
                                // skip remaining screenshot logic
                                throw new NoSuchSessionException("session closed");
                            }
                        }
                    } catch (NoSuchSessionException nss) {
                        utils.Log.warn("Skipping screenshot/page-source capture because session is invalid: " + nss.getMessage());
                        throw nss; // will be caught by outer catch and handled gracefully below
                    }

                    byte[] screenshotBytes;
                    // try bytes first (most direct)
                    try {
                        if (driver instanceof TakesScreenshot) {
                            screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                        } else {
                            throw new UnsupportedOperationException("Driver does not implement TakesScreenshot");
                        }
                    } catch (Exception primaryEx) {
                        // fallback to FILE capture and read bytes
                        try {
                            if (driver instanceof TakesScreenshot) {
                                File tmp = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                                screenshotBytes = Files.readAllBytes(tmp.toPath());
                                // attempt to delete temp file if possible
                                try { Files.deleteIfExists(tmp.toPath()); } catch (Exception ignore) { /* ignore */ }
                            } else {
                                throw primaryEx;
                            }
                        } catch (Exception fallbackEx) {
                            // both methods failed
                            screenshotBytes = null;
                            utils.Log.warn("Unable to capture screenshot (bytes or file): " + fallbackEx.getMessage());
                        }
                    }

                    // attach to cucumber report (safe-guard with try/catch)
                    try {
                        if (screenshotBytes != null && screenshotBytes.length > 0) {
                            try {
                                scenario.attach(screenshotBytes, "image/png", "FAILED");
                            } catch (Exception attachEx) {
                                utils.Log.warn("Failed to attach screenshot to scenario: " + attachEx.getMessage());
                            }
                        }
                    } catch (Exception e) {
                        utils.Log.warn("Unexpected error while attaching screenshot: " + e.getMessage());
                    }

                    // write screenshot and page source to disk (only if we have a writable path)
                    if (screenshotPath == null) {
                        utils.Log.warn("Skipping writing screenshot/page-source to disk because no writable screenshotPath was available.");
                    } else {
                        try {
                            String safeName = scenario.getName().replaceAll("[^A-Za-z0-9_.-]", "_");
                            if (safeName.length() > 100) safeName = safeName.substring(0, 100);
                            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS"));
                            Path dir = Paths.get(screenshotPath);
                            Files.createDirectories(dir);

                            if (screenshotBytes != null && screenshotBytes.length > 0) {
                                Path file = dir.resolve(safeName + "_" + ts + ".png");
                                Files.write(file, screenshotBytes, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
                                utils.Log.info("Saved screenshot to: " + file.toAbsolutePath());
                            } else {
                                utils.Log.warn("No screenshot bytes available to write for scenario: " + scenario.getName());
                            }

                            // attempt to save page source (HTML)
                            try {
                                String pageSource = driver.getPageSource();
                                Path htmlFile = dir.resolve(safeName + "_" + ts + ".html");
                                Files.write(htmlFile, pageSource.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
                                utils.Log.info("Saved page source to: " + htmlFile.toAbsolutePath());
                            } catch (Exception psEx) {
                                utils.Log.warn("Failed to save page source: " + psEx.getMessage());
                            }
                        } catch (Exception writeEx) {
                            utils.Log.error("Failed to save screenshot/page-source to path: " + screenshotPath + ". Exception: " + writeEx.getMessage(), writeEx);
                        }
                    }

                } catch (Exception ex) {
                    // final catch to ensure hook doesn't throw and break test lifecycle
                    utils.Log.error("Screenshot/page-source capture/write failed: " + ex.getMessage(), ex);
                }
            }

            driver.quit();
            // clear shared reference to avoid reuse of closed driver
            Factory.driver = null;
        } else {
            utils.Log.warn("No driver instance found in After hook.");
        }

        utils.Log.info("===== END SCENARIO =====");
    }
}
