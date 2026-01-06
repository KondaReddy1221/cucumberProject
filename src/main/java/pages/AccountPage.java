package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class AccountPage
{
    WebDriver driver;
    public AccountPage( WebDriver driver)
    {
        this.driver=driver;
        PageFactory.initElements(driver,this);
    }
    @FindBy(xpath = "//a[normalize-space()='Account']")
    private WebElement AccountLink;

    public boolean isAccountLinkDisplayed()
    {
        try {
            return AccountLink != null && AccountLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
