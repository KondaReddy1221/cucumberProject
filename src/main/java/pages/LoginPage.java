// pages/LoginPage.java
package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import utils.WaitUtils;

public class LoginPage {
    public WebDriver driver;
    public WaitUtils wait;
    public Logger Log;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        Log = LogManager.getLogger(LoginPage.class);
        wait=new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    @SuppressWarnings("unused")
    @FindBy(xpath = "//span[normalize-space()='My Account']")
    private WebElement myAccountLink;

    @SuppressWarnings("unused")
    @FindBy(xpath = "//a[normalize-space()='Login']")
    private WebElement loginOption;

    @SuppressWarnings("unused")
    @FindBy(id = "input-email")
    private WebElement emailField;

    @SuppressWarnings("unused")
    @FindBy(id = "input-password")
    private WebElement passwordField;

    @SuppressWarnings("unused")
    @FindBy(xpath = "//input[@value='Login']")
    private WebElement loginButton;

    // Locator for error alert (for invalid credentials / blank fields)
    @SuppressWarnings("unused")
    @FindBy(xpath = "//div[contains(@class,'alert-danger')]")
    private WebElement loginErrorAlert;


    public void clickMyAccount() {
        wait.waitForClick(myAccountLink).click();
    }

    public void clickLoginOption() {
        wait.waitForClick(loginOption).click();
    }


    public void enterEmail(String email) {
        Log.info("Entering email: " + email);
        WebElement e = wait.waitForVisibility(emailField);
        e.clear();
        e.sendKeys(email);
        Log.debug("Email entered successfully");
    }


    public void enterPassword(String pwd) {
        WebElement e = wait.waitForVisibility(passwordField);
        e.clear();
        e.sendKeys(pwd);

    }

    public void clickLogin() {
        Log.info("Clicking Login button");
        wait.waitForClick(loginButton).click();
        Log.debug("Clicked Login button");
    }

    public boolean isErrorDisplayed() {
        try {
            return loginErrorAlert.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLoggedIn() {
        // Example: check if a logout link or dashboard header appears after login
        // Replace with actual locator from your application
        try {
            WebElement logoutLink = driver.findElement(By.linkText("Logout"));
            return logoutLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
