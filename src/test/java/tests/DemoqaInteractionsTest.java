package tests;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import pages.InteractionsPage;
import base.BaseTest;

public class DemoqaInteractionsTest extends BaseTest {
    private InteractionsPage interactionsPage;

    @BeforeMethod
    public void setup() {
        // BaseTest.setUp (superclass @BeforeMethod) will initialize driver before this method runs.
        driver.get("https://demoqa.com/");
        interactionsPage = new InteractionsPage(driver);
    }

    @Test
    public void testInteractionsFlow() {
        // Navigate directly to each interactions page to avoid fragile sidebar clicks
        driver.get("https://demoqa.com/sortable");
        interactionsPage.sortValidate();

        driver.get("https://demoqa.com/selectable");
        interactionsPage.selectValidate();

        driver.get("https://demoqa.com/resizable");
        interactionsPage.resizeValidate();

        driver.get("https://demoqa.com/droppable");
        interactionsPage.dropValidate();

        driver.get("https://demoqa.com/draggable");
        interactionsPage.dragValidate();
    }
}