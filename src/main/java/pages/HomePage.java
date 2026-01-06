package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class HomePage
{
    WebDriver driver;
    public HomePage(WebDriver driver)
    {
        this.driver=driver;
        PageFactory.initElements(driver,this);
    }

    @FindBy(xpath = "//span[normalize-space()='My Account']")
    private WebElement MyAccountDropMenu;

    @FindBy(xpath = "//a[normalize-space()='Login']")
    private WebElement loginOption;

    public void clickOnMyAccount()
    {
        try {
            MyAccountDropMenu.click();
        } catch (Exception e) {
            // fallback: try clicking via a more generic locator
            try {
                driver.findElement(By.xpath("//span[contains(.,'Account') or contains(.,'My Account')]")).click();
            } catch (Exception ex) {
                throw new RuntimeException("Unable to click My Account", ex);
            }
        }
    }
    public void clickOnLoginOption()
    {
      try {
          loginOption.click();
      } catch (Exception e) {
          // fallback: try a generic locate-and-click
          try {
              driver.findElement(By.xpath("//a[contains(.,'Login') or contains(.,'Log in') or contains(@href,'login')]")).click();
          } catch (Exception ex) {
              throw new RuntimeException("Unable to click Login option", ex);
          }
      }
    }

}
