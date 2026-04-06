package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.PageUtils;

public class PracticeFormPage {
    private WebDriver driver;
    private PageUtils pageUtils;

    public PracticeFormPage(WebDriver driver) { 
        this.driver = driver; 
        this.pageUtils = new PageUtils(driver);
    }

    // mcp: first name input locator
    private By firstName = By.id("firstName");
    // mcp: last name input locator
    private By lastName = By.id("lastName");
    // mcp: email input locator
    private By email = By.id("userEmail");
    // mcp: mobile input locator
    private By mobile = By.id("userNumber");
    // mcp: submit button (the actual input is a button with id 'submit')
    private By submit = By.id("submit");

    public void enterFirstName(String name) { pageUtils.sendKeys(firstName, name); }
    public void enterLastName(String name) { pageUtils.sendKeys(lastName, name); }
    public void enterEmail(String em) { pageUtils.sendKeys(email, em); }
    public void selectGender(String g) {
        // mcp: select gender by exact visible label using normalize-space to avoid whitespace issues
        By genderLocator = By.xpath("//label[normalize-space()='" + g + "']");
        pageUtils.waitAndClick(genderLocator);
    }
    public void enterMobile(String m) { pageUtils.sendKeys(mobile, m); }
    public void submitForm() {
        // mcp: ensure submit is visible and clickable; demoqa sometimes has sticky footer overlapping the button
        WebElement btn = pageUtils.waitForVisibility(submit);
        // scroll slightly up to avoid footer overlap
        try { ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.scrollBy(0, -200);"); } catch (Exception ignored) {}
        try { btn.click(); } catch (Exception e) { pageUtils.waitAndClick(submit); }
    }

    public boolean isSubmissionSuccess() {
        try {
            return pageUtils.isDisplayed(By.className("modal-content"));
        } catch (Exception e) { return false; }
    }
}