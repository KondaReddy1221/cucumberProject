package stepdefinitions;

import DriverFactory.Factory;
import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import pages.LoginPage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.TestData;
import utils.StepLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.security.SecureRandom;

public class login {

    WebDriver driver;
    LoginPage loginPage;
    private WebDriverWait wait;

    private static final Logger Log = LogManager.getLogger(login.class);

    // helper to (re)initialize driver and page object at time of use
    private void ensureInitialized() {
        if (Factory.driver == null) {
            throw new IllegalStateException("Factory.driver is null. Ensure hooks initialized the driver.");
        }
        if (driver == null || driver != Factory.driver) {
            driver = Factory.driver;
            // initialize or reset wait when driver changes
            try {
                wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            } catch (Exception e) {
                wait = null;
                Log.warn("Unable to initialize WebDriverWait: " + e.getMessage());
            }
        }
        if (loginPage == null) {
            try {
                loginPage = new LoginPage(driver);
            } catch (Throwable t) {
                // if LoginPage creation fails for any reason, log and continue with direct locators
                Log.warn("pages.LoginPage not available or failed to init; falling back to direct locators: " + t.getMessage());
                loginPage = null;
            }
        }
    }

    @Given("user first click on MyAccount")
    public void userFirstClickOnMyAccount() {
        StepLogger.enterStep("userFirstClickOnMyAccount", Factory.driver);
        try {
            ensureInitialized();
            try {
                if (loginPage != null) {
                    loginPage.clickMyAccount();
                } else {
                    safeClick(By.xpath("//span[normalize-space()='My Account']"), By.xpath("//*[contains(text(),'My Account') or contains(text(),'Account')]"));
                }
            } catch (Exception e) {
                Log.warn("clickMyAccount failed: " + e.getMessage());
                throw e;
            }
            StepLogger.exitStep("userFirstClickOnMyAccount");
        } catch (Throwable t) {
            StepLogger.logException("userFirstClickOnMyAccount", t, Factory.driver);
            throw t;
        }
    }

    @And("user click on login option")
    public void user_Click_On_LoginOption() {
        StepLogger.enterStep("user_Click_On_LoginOption", Factory.driver);
        try {
            ensureInitialized();
            try {
                if (loginPage != null) {
                    loginPage.clickLoginOption();
                } else {
                    safeClick(By.xpath("//a[normalize-space()='Login']"), By.xpath("//a[contains(.,'Login') or contains(.,'Log in')]"));
                }
            } catch (Exception e) {
                Log.warn("clickLoginOption failed: " + e.getMessage());
                throw e;
            }
            StepLogger.exitStep("user_Click_On_LoginOption");
        } catch (Throwable t) {
            StepLogger.logException("user_Click_On_LoginOption", t, Factory.driver);
            throw t;
        }
    }

    @When("user enters email {string} and password {string}")
    public void user_enters_email_and_password(String email, String password) {
        StepLogger.enterStep("user_enters_email_and_password", Factory.driver);
        try {
            ensureInitialized();
            Log.info("Test Step: enterEmail + enterPassword");

            // Resolve email/password: prefer TestData last values (set by Register), else generate+store, support explicit blank
            String emailToUse = resolveEmail(email);
            String passwordToUse = resolvePassword(password);

            // Use loginPage if available, otherwise write directly with waits
            try {
                if (loginPage != null) {
                    loginPage.enterEmail(emailToUse);
                    loginPage.enterPassword(passwordToUse);
                } else {
                    safeSendKeys(By.xpath("//input[@id='input-email' or @name='email' or contains(@placeholder,'email')]"), emailToUse);
                    safeSendKeys(By.xpath("//input[@id='input-password' or @name='password' or contains(@placeholder,'password')]"), passwordToUse);
                }
            } catch (Exception e) {
                Log.warn("enterEmail/enterPassword failed: " + e.getMessage());
                throw e;
            }

            Log.info("Email & password entry done (email=" + emailToUse + ")");
            StepLogger.exitStep("user_enters_email_and_password");
        } catch (Throwable t) {
            StepLogger.logException("user_enters_email_and_password", t, Factory.driver);
            throw t;
        }
    }

    @And("user clicks Login button")
    public void user_clicks_login() {
        StepLogger.enterStep("user_clicks_login", Factory.driver);
        try {
            ensureInitialized();
            try {
                if (loginPage != null) {
                    loginPage.clickLogin();
                } else {
                    // try common submit/input/button locators
                    safeClick(By.xpath("//input[@value='Login' or @value='Log In' or @type='submit']"),
                              By.xpath("//button[contains(.,'Login') or contains(.,'Log in')]"));
                }
            } catch (Exception e) {
                Log.warn("clickLogin failed: " + e.getMessage());
                throw e;
            }
            StepLogger.exitStep("user_clicks_login");
        } catch (Throwable t) {
            StepLogger.logException("user_clicks_login", t, Factory.driver);
            throw t;
        }
    }

    @Then("user should be logged in successfully")
    public void user_should_be_logged_in() {
        StepLogger.enterStep("user_should_be_logged_in", Factory.driver);
        try {
            ensureInitialized();
            boolean loggedIn = false;
            try {
                // prefer page object if present
                if (loginPage != null) {
                    loggedIn = loginPage.isLoggedIn();
                } else {
                    // wait for Logout or Account links - corrected XPath (no invalid nested //a)
                    By accountOrLogout = By.xpath("//a[normalize-space()='Logout' or contains(.,'Logout') or contains(.,'Account')]");
                    if (wait != null) {
                        loggedIn = !wait.until(d -> d.findElements(accountOrLogout)).isEmpty();
                    } else {
                        loggedIn = !driver.findElements(accountOrLogout).isEmpty();
                    }
                }
            } catch (Exception e) {
                Log.warn("isLoggedIn check failed: " + e.getMessage());
            }
            Assert.assertTrue(loggedIn, "Login was not successful — expected user to be logged in");
            StepLogger.exitStep("user_should_be_logged_in");
        } catch (Throwable t) {
            StepLogger.logException("user_should_be_logged_in", t, Factory.driver);
            throw t;
        }
    }

    @Then("user should see an error message")
    @Then("the user should see an error message")
    public void user_should_see_error_message() {
        StepLogger.enterStep("user_should_see_error_message", Factory.driver);
        try {
            ensureInitialized();
            boolean errorPresent = false;
            try {
                // 1) prefer page-object check if available
                if (loginPage != null && loginPage.isErrorDisplayed()) {
                    errorPresent = true;
                }

                // 2) common global alert / danger boxes
                if (!errorPresent) {
                    String[] commonXpaths = new String[]{
                            "//div[contains(@class,'alert-danger')]",
                            "//div[contains(@class,'alert') and (contains(.,'Warning') or contains(.,'error') or contains(.,'No match'))]",
                            "//form//div[contains(@class,'text-danger') or contains(@class,'has-error') or contains(@class,'help-block') or contains(@class,'error')]",
                            "//*[contains(text(),'E-Mail Address does not appear to be valid') or contains(text(),'No match for E-Mail Address') or contains(text(),'Warning') or contains(text(),'error')]",
                    };
                    for (String xpath : commonXpaths) {
                        if (!driver.findElements(By.xpath(xpath)).isEmpty()) {
                            errorPresent = true;
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                Log.warn("isErrorDisplayed check failed: " + e.getMessage());
            }
            Assert.assertTrue(errorPresent, "Expected an error alert to be displayed");
             StepLogger.exitStep("user_should_see_error_message");
        } catch (Throwable t) {
            StepLogger.logException("user_should_see_error_message", t, Factory.driver);
            throw t;
        }
    }

    @Then("outcome should be {string}")
    public void outcomeShouldBe(String outcome) {
        StepLogger.enterStep("outcomeShouldBe", Factory.driver);
        try {
            ensureInitialized();
            if (outcome.equalsIgnoreCase("success")) {
                boolean loggedIn;
                if (loginPage != null) {
                    loggedIn = loginPage.isLoggedIn();
                } else {
                    By logoutLocator = By.xpath("//a[normalize-space()='Logout' or contains(.,'Logout')]");
                    loggedIn = !driver.findElements(logoutLocator).isEmpty();
                }
                Assert.assertTrue(loggedIn);
            } else {
                boolean errorPresent;
                if (loginPage != null) {
                    errorPresent = loginPage.isErrorDisplayed();
                } else {
                    By errorLocator = By.xpath("//div[contains(@class,'alert-danger') or contains(@class,'alert') and contains(.,'warning')] | //*[contains(text(),'No match for E-Mail Address and/or Password') or contains(text(),'Warning') or contains(text(),'error')]");
                    errorPresent = !driver.findElements(errorLocator).isEmpty();
                }
                Assert.assertTrue(errorPresent);
            }
            StepLogger.exitStep("outcomeShouldBe");
        } catch (Throwable t) {
            StepLogger.logException("outcomeShouldBe", t, Factory.driver);
            throw t;
        }
    }

    // Multiple annotations to match different wordings used in feature files
    @When("^(?:user clicks logout|user should be logout option click)$")
     public void user_clicks_logout() {
         StepLogger.enterStep("user_clicks_logout", Factory.driver);
         try {
             ensureInitialized();
             // try direct Logout link(s) using safeClick (retries internally)
             try {
                 // primary attempt: click logout link directly
                 safeClick(
                         By.xpath("//a[normalize-space()='Logout' or contains(.,'Logout')]"),
                         By.xpath("//a[contains(@href,'logout') or contains(@href,'signout')]")
                 );
             } catch (Exception primaryEx) {
                 // fallback: open account menu then click logout
                 try {
                     safeClick(
                             By.xpath("//span[normalize-space()='My Account']"),
                             By.xpath("//*[contains(text(),'My Account') or contains(text(),'Account')]")
                     );
                 } catch (Exception e) {
                     Log.warn("Opening account menu failed: " + e.getMessage());
                 }
                 // attempt logout again after opening menu
                 safeClick(
                         By.xpath("//a[normalize-space()='Logout' or contains(.,'Logout')]"),
                         By.xpath("//a[contains(@href,'logout') or contains(@href,'signout')]")
                 );
             }
             StepLogger.exitStep("user_clicks_logout");
         } catch (Throwable t) {
             StepLogger.logException("user_clicks_logout", t, Factory.driver);
             throw t;
         }
     }

    @Then("^(?:user should be logged out|user should see logout)$")
     public void user_should_be_logged_out() {
         StepLogger.enterStep("user_should_be_logged_out", Factory.driver);
         try {
             ensureInitialized();
             // Heuristic: user is logged out if Login link is visible or Logout link is not present
             boolean loginLinkPresent = !driver.findElements(By.xpath("//a[normalize-space()='Login' or contains(.,'Login')]")).isEmpty()
                     || !driver.findElements(By.xpath("//a[contains(@href,'login') or contains(@href,'signin')]")).isEmpty();
             boolean logoutLinkPresent = !driver.findElements(By.xpath("//a[normalize-space()='Logout' or contains(.,'Logout')]")).isEmpty()
                     || !driver.findElements(By.xpath("//a[contains(@href,'logout') or contains(@href,'signout')]")).isEmpty();

             // If login link is present or logout link is absent, consider user logged out
             Assert.assertTrue(loginLinkPresent || !logoutLinkPresent,
                     "Expected user to be logged out (Login link visible or Logout link absent).");

             StepLogger.exitStep("user_should_be_logged_out");
         } catch (Throwable t) {
             StepLogger.logException("user_should_be_logged_out", t, Factory.driver);
             throw t;
         }
     }

    // --- helper methods for robust interactions ---
    private WebElement findVisible(By... locators) {
        for (By locator : locators) {
            try {
                if (wait != null) {
                    try {
                        List<WebElement> els = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
                        for (WebElement el : els) {
                            if (el.isDisplayed()) return el;
                        }
                    } catch (Exception ex) {
                        // timed out or no visible elements for this locator
                    }
                } else {
                    List<WebElement> els = driver.findElements(locator);
                    for (WebElement el : els) {
                        if (el.isDisplayed()) return el;
                    }
                }
            } catch (StaleElementReferenceException | NoSuchElementException ignored) {
            } catch (Exception e) {
                Log.debug("findVisible("+locator+"): " + e.getMessage());
            }
        }
        return null;
    }

    private void safeClick(By... locators) {
        final int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            WebElement el = findVisible(locators);
            if (el == null) {
                // no element visible for any locator
                if (attempt == maxAttempts) {
                    throw new NoSuchElementException("safeClick: no clickable element found for given locators");
                }
                sleepMillis(200);
                continue; // retry the loop
            }
            try {
                el.click();
                return;
            } catch (StaleElementReferenceException | ElementClickInterceptedException | NoSuchElementException ex) {
                Log.warn("safeClick attempt " + attempt + " failed with: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
                // retry after short pause
                sleepMillis(200);
            } catch (Throwable ex) {
                Log.warn("safeClick unexpected failure: " + ex.getMessage());
                // try JS click as fallback on last attempt
                if (attempt == maxAttempts) {
                    try {
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                        return;
                    } catch (Throwable jsEx) {
                        throw new RuntimeException("safeClick: failed to click element, last error: " + jsEx.getMessage(), jsEx);
                    }
                } else {
                    sleepMillis(200);
                }
            }
        }
        throw new NoSuchElementException("safeClick: no clickable element found for given locators");
    }

    private void safeSendKeys(By locator, String text) {
        final int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            WebElement el = findVisible(locator);
            if (el == null) {
                if (attempt == maxAttempts) throw new NoSuchElementException("safeSendKeys: element not found for " + locator);
                sleepMillis(150);
                continue; // retry
            }
            try {
                try { el.clear(); } catch (Exception ignored) {}
                el.sendKeys(text);
                return;
            } catch (StaleElementReferenceException ex) {
                Log.warn("safeSendKeys attempt " + attempt + " got StaleElementReferenceException, retrying");
                sleepMillis(150);
            }
        }
        throw new NoSuchElementException("safeSendKeys: element not interactable for " + locator);
    }

    private void sleepMillis(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    // --- NEW helper methods: resolve email/password to prefer TestData last values ---
    // local generators to avoid depending on external generator method names
    private static final SecureRandom RAND = new SecureRandom();
    private String genRandomString(int len) {
        final String ALPHA = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(ALPHA.charAt(RAND.nextInt(ALPHA.length())));
        }
        return sb.toString();
    }

    private String genEmailLocal() {
        return "auto_" + genRandomString(8) + "@example.com";
    }

    private String genPasswordLocal() {
        return "P@" + genRandomString(10);
    }

    private String resolveEmail(String email) {
        if (email == null || email.equalsIgnoreCase("random")) {
            String last = null;
            try { last = TestData.getLastEmail(); } catch (Throwable ignore) {}
            if (last == null || last.trim().isEmpty()) {
                last = genEmailLocal();
                try { TestData.setLastEmail(last); } catch (Throwable ignore) {}
            }
            return last;
        }
        if (email.equals(" ") || email.equalsIgnoreCase("blank")) {
            return "";
        }
        return email;
    }

    private String resolvePassword(String password) {
        if (password == null || password.equalsIgnoreCase("random")) {
            String last = null;
            try { last = TestData.getLastPassword(); } catch (Throwable ignore) {}
            if (last == null || last.trim().isEmpty()) {
                last = genPasswordLocal();
                try { TestData.setLastPassword(last); } catch (Throwable ignore) {}
            }
            return last;
        }
        if (password.equals(" ") || password.equalsIgnoreCase("blank")) {
            return "";
        }
        return password;
    }
}
