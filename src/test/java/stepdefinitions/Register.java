package stepdefinitions;

import io.cucumber.datatable.DataTable;
import DriverFactory.Factory;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import utils.Log;
import utils.TestData;
import utils.StepLogger;

public class Register {
    // WebDriver instance (initialized at runtime from Factory.driver)
    private WebDriver driver;

    private static final SecureRandom random = new SecureRandom();
    private static final String ALPHA = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    private String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHA.charAt(random.nextInt(ALPHA.length())));
        }
        return sb.toString();
    }

    private void ensureDriver() {
        if (Factory.driver == null) {
            // Fail fast with clear message if hooks didn't initialize the driver
            Assert.fail("WebDriver is null (Factory.driver). Ensure hooks initialized driver before running steps.");
        }
        // always use current driver from Factory (avoid stale reference)
        driver = Factory.driver;
    }

    @Given("the user navigates to the registration page of the application")
    public void the_User_Navigates_To_The_RegistrationPage_Of_The_Application() {
        StepLogger.enterStep("the_User_Navigates_To_The_RegistrationPage_Of_The_Application", Factory.driver);
        try {
            ensureDriver();
            driver.findElement(By.xpath("//span[normalize-space()='My Account']")).click();
            driver.findElement(By.xpath("//a[normalize-space()='Register']")).click();
            StepLogger.exitStep("the_User_Navigates_To_The_RegistrationPage_Of_The_Application");
        } catch (Throwable t) {
            StepLogger.logException("the_User_Navigates_To_The_RegistrationPage_Of_The_Application", t, Factory.driver);
            // don't rethrow raw Throwable (checked exceptions like InterruptedException would escape);
            if (t instanceof Error) throw (Error) t;
            throw new RuntimeException(t);
        }
    }

    @When("the user enters the following details:")
    public void the_User_Enters_The_Following_Details(DataTable userDetails) {
        StepLogger.enterStep("the_User_Enters_The_Following_Details", Factory.driver);
        try {
            ensureDriver();

            // Generate values by default (locals)
            String generatedFirstName = randomString(6);
            String generatedLastName = randomString(7);
            String generatedEmail = TestData.generateEmail();
            String generatedPassword = TestData.generatePassword();

            // If DataTable provides explicit values, use them unless the value equals "random"
            Map<String, String> datamap = userDetails.asMap(String.class, String.class);
            if (datamap.containsKey("FirstName") && datamap.get("FirstName") != null && !datamap.get("FirstName").trim().isEmpty() && !datamap.get("FirstName").equalsIgnoreCase("random")) {
                generatedFirstName = datamap.get("FirstName");
            }
            if (datamap.containsKey("LastName") && datamap.get("LastName") != null && !datamap.get("LastName").trim().isEmpty() && !datamap.get("LastName").equalsIgnoreCase("random")) {
                generatedLastName = datamap.get("LastName");
            }
            if (datamap.containsKey("Email") && datamap.get("Email") != null && !datamap.get("Email").trim().isEmpty() && !datamap.get("Email").equalsIgnoreCase("random")) {
                generatedEmail = datamap.get("Email");
            }
            if (datamap.containsKey("Password") && datamap.get("Password") != null && !datamap.get("Password").trim().isEmpty() && !datamap.get("Password").equalsIgnoreCase("random")) {
                generatedPassword = datamap.get("Password");
            }

            // persist credentials for later steps
            TestData.setLastEmail(generatedEmail);
            TestData.setLastPassword(generatedPassword);

            // Use WaitUtils to interact reliably
            utils.WaitUtils wait = new utils.WaitUtils(driver);
            // Use robust helpers to avoid intermittent interaction failures
            safeSendKeys(wait, By.xpath("//input[@id='input-firstname']"), generatedFirstName);
            safeSendKeys(wait, By.xpath("//input[@id='input-lastname']"), generatedLastName);
            safeSendKeys(wait, By.xpath("//input[@id='input-email']"), TestData.getLastEmail());
            safeSendKeys(wait, By.xpath("//input[@id='input-telephone']"), datamap.getOrDefault("Telephone", "0000000000"));
            safeSendKeys(wait, By.xpath("//input[@id='input-password']"), TestData.getLastPassword());
            safeSendKeys(wait, By.xpath("//input[@id='input-confirm']"), TestData.getLastPassword());

            // Optionally log the generated credentials to console for quick debugging (safe for tests)
            System.out.println("[TEST DATA] FirstName=" + generatedFirstName + ", LastName=" + generatedLastName + ", Email=" + TestData.getLastEmail() + ", Password=" + TestData.getLastPassword());
            StepLogger.exitStep("the_User_Enters_The_Following_Details");
        } catch (Throwable t) {
            StepLogger.logException("the_User_Enters_The_Following_Details", t, Factory.driver);
            if (t instanceof Error) throw (Error) t;
            throw new RuntimeException(t);
        }
    }

    @And("the user selects the newsletter option {string}")
    public void the_User_Selects_TheNews_letter_Option(String field) {
        StepLogger.enterStep("the_User_Selects_TheNews_letter_Option", Factory.driver);
        try {
            ensureDriver();
            utils.WaitUtils wait = new utils.WaitUtils(driver);
            if (field != null && field.equalsIgnoreCase("yes")) {
                safeClick(wait, By.xpath("//input[@name='newsletter' and @value='1']"));
            } else {
                safeClick(wait, By.xpath("//input[@name='newsletter' and @value='0']"));
            }
            StepLogger.exitStep("the_User_Selects_TheNews_letter_Option");
        } catch (Throwable t) {
            StepLogger.logException("the_User_Selects_TheNews_letter_Option", t, Factory.driver);
            if (t instanceof Error) throw (Error) t;
            throw new RuntimeException(t);
        }

    }

    @And("the user accepts the privacy policy")
    public void the_User_Accepts_The_PrivacyPolicy() {
        StepLogger.enterStep("the_User_Accepts_The_PrivacyPolicy", Factory.driver);
        try {
            ensureDriver();
            utils.WaitUtils wait = new utils.WaitUtils(driver);
            safeClick(wait, By.xpath("//input[@name='agree']"));
            StepLogger.exitStep("the_User_Accepts_The_PrivacyPolicy");
        } catch (Throwable t) {
            StepLogger.logException("the_User_Accepts_The_PrivacyPolicy", t, Factory.driver);
            if (t instanceof Error) throw (Error) t;
            throw new RuntimeException(t);
        }
    }

    @And("the user clicks on the continue button")
    public void the_User_Clicks_On_The_Continue_Button() {
        StepLogger.enterStep("the_User_Clicks_On_The_Continue_Button", Factory.driver);
        try {
            ensureDriver();
            utils.WaitUtils wait = new utils.WaitUtils(driver);
            boolean clicked = false;
            int attempts = 0;
            while (!clicked && attempts < 3) {
                attempts++;
                try {
                    safeClick(wait, By.xpath("//input[@value='Continue']"));
                    clicked = true;
                } catch (Exception e) {
                    // small retry if clickable failed due to transient overlay
                    try { Thread.sleep(250); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            }
            if (!clicked) {
                throw new RuntimeException("Failed to click Continue button after retries");
            }
            StepLogger.exitStep("the_User_Clicks_On_The_Continue_Button");
        } catch (Throwable t) {
            StepLogger.logException("the_User_Clicks_On_The_Continue_Button", t, Factory.driver);
            if (t instanceof Error) throw (Error) t;
            throw new RuntimeException(t);
        }
    }

    // --- robust helper methods for Register interactions ---
    private void safeSendKeys(utils.WaitUtils wait, By locator, String text) {
        final int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                WebElement el = wait.waitForVisibility(locator);
                try {
                    // scroll into view
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior:'instant',block:'center'});", el);
                } catch (Throwable ignore) {}
                try { el.click(); } catch (Throwable ignore) {}
                try { el.clear(); } catch (Throwable ignore) {}
                el.sendKeys(text);
                return;
            } catch (Exception e) {
                Log.warn("safeSendKeys attempt " + attempt + " for " + locator + " failed: " + e.getMessage());
                try { Thread.sleep(200); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        throw new RuntimeException("safeSendKeys: unable to send keys to " + locator);
    }

    private void safeClick(utils.WaitUtils wait, By locator) {
        final int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                WebElement el = wait.waitForClick(locator);
                try {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior:'instant',block:'center'});", el);
                } catch (Throwable ignore) {}
                try { el.click(); return; } catch (Throwable clickEx) {
                    try {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                        return;
                    } catch (Throwable jsEx) {
                        Log.warn("safeClick attempt " + attempt + " failed: " + jsEx.getMessage());
                    }
                }
            } catch (Exception e) {
                Log.warn("safeClick wait attempt " + attempt + " for " + locator + " failed: " + e.getMessage());
            }
            try { Thread.sleep(200); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        throw new RuntimeException("safeClick: unable to click element " + locator);
    }

    @Then("the user account should be created successfully")
    public void the_User_Account_Should_Be_Created_Successfully() {
        StepLogger.enterStep("the_User_Account_Should_Be_Created_Successfully", Factory.driver);
        try {
            ensureDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            try {
                Function<WebDriver, WebElement> findSuccessHeading = drv -> {
                    List<WebElement> headings = drv.findElements(By.tagName("h1"));
                    for (WebElement h : headings) {
                        String t = h.getText();
                        String lower = t.toLowerCase();
                        if (lower.contains("account has been created")) {
                            return h;
                        }
                        if (lower.contains("account") && lower.contains("created")) {
                            return h;
                        }
                    }
                    List<WebElement> alerts = drv.findElements(By.xpath("//div[contains(@class,'alert-success')]") );
                    if (!alerts.isEmpty()) {
                        return alerts.get(0);
                    }
                    return null;
                };

                WebElement successElement = wait.until(findSuccessHeading);
                String text = successElement.getText();
                Assert.assertTrue(text.toLowerCase().contains("account") || text.toLowerCase().contains("success"), "Expected a success message or heading after registration, got: " + text);
            } catch (Exception e) {
                Assert.fail("Success confirmation was not found after registration. Current page: " + driver.getCurrentUrl() + " Title: " + driver.getTitle() + " — exception: " + e.getMessage());
            }
            StepLogger.exitStep("the_User_Account_Should_Be_Created_Successfully");
        } catch (Throwable t) {
            StepLogger.logException("the_User_Account_Should_Be_Created_Successfully", t, Factory.driver);
            if (t instanceof Error) throw (Error) t;
            throw new RuntimeException(t);
        }
    }
}
