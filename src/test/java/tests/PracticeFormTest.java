package tests;

import java.io.File;
import java.util.List;

import org.openqa.selenium.By;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import pages.PracticeFormPage;
import utils.ExcelUtils;
import utils.PageUtils;
import base.BaseTest;

public class PracticeFormTest extends BaseTest {
    private PracticeFormPage formPage;

    @BeforeMethod
    public void setup() {
        // BaseTest.setUp initializes the driver before this method runs
        driver.get("https://demoqa.com/browser-windows");
        PageUtils pu = new PageUtils(driver);

        boolean navigated = false;
        By leftForms = By.xpath("//span[normalize-space()='Forms']");
        By homeFormsCard = By.xpath("//h5[normalize-space()='Forms']");
        By practiceFormMenu = By.xpath("//span[normalize-space()='Practice Form']");

        // Try left-menu 'Forms' safely
        try {
            if (pu.isDisplayed(leftForms)) {
                pu.waitAndClick(leftForms);
                navigated = true;
            }
        } catch (Exception ignored) { }

        // Try the home page Forms card
        if (!navigated) {
            try {
                driver.get("https://demoqa.com/");
                if (pu.isDisplayed(homeFormsCard)) {
                    pu.waitAndClick(homeFormsCard);
                    if (pu.isDisplayed(practiceFormMenu)) {
                        pu.waitAndClick(practiceFormMenu);
                    } else {
                        // sometimes the left menu item appears after clicking the card
                        try { pu.waitAndClick(practiceFormMenu); } catch (Exception ignored) { }
                    }
                    navigated = true;
                }
            } catch (Exception ignored) { }
        }

        // Fallback: open the practice form URL directly
        if (!navigated) {
            driver.get("https://demoqa.com/automation-practice-form");
        }

        formPage = new PracticeFormPage(driver);
    }

    @DataProvider(name = "formData")
    public Object[][] formData() throws Exception {
        String path = new File("src/test/resources/testdata/practice_form.xlsx").getAbsolutePath();
        List<String[]> rows = ExcelUtils.readSheet(path, 0);
        Object[][] out = new Object[rows.size()][4];
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            out[i][0] = r.length > 0 ? r[0] : ""; // first name
            out[i][1] = r.length > 1 ? r[1] : ""; // last name
            out[i][2] = r.length > 2 ? r[2] : ""; // email
            out[i][3] = r.length > 3 ? r[3] : ""; // mobile
        }
        return out;
    }

    @Test(dataProvider = "formData")
    public void testPracticeForm(String first, String last, String email, String mobile) throws InterruptedException {
        formPage.enterFirstName(first);
        formPage.enterLastName(last);
        formPage.enterEmail(email);
        formPage.selectGender("Male");
        formPage.enterMobile(mobile);
        formPage.submitForm();
        Thread.sleep(1000);
        assert formPage.isSubmissionSuccess();
    }

    // BaseTest already performs driver quit in its @AfterMethod. No need to duplicate.
}