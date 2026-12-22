package org.example.StepDefinition;

import Pages.P01_LoginPage;
import Pages.P02_DashboardPage;
import Pages.P03_AdminPage;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import java.time.Duration;

public class D01_NumberOfRecords {
    public static WebDriver driver;
    public static int recordNumber, currentRecordsNumber;
    // Count of this run's own test user before it is added (always 0: the username is unique per run)
    public static int ownUserCountBefore;

    // Scenario 1: user login with valid data
    @Given("user navigate to {string}")
    public void userNavigateTo(String url) {
        driver.get(url);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
    }

    @Then("user login with {string} and {string}")
    public void enterValidData(String userName, String password) {
        new P01_LoginPage(driver).enterValidInputs(userName, password);
    }

    @And("user click on login button")
    public void userClickOnLoginButton() {
        new P01_LoginPage(driver).clickOnLoginBtn();
    }

    @Then("user logged in successfully")
    public void userLoggedInSuccessfully() {
        // Login redirects asynchronously; wait for the dashboard URL instead of checking immediately.
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.urlContains("dashboard"));
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(driver.getCurrentUrl().contains("dashboard"), "Verify URl After Logging in");
        soft.assertTrue(new P02_DashboardPage(driver).getUserDropDown().isDisplayed(), "Verify user DropDown Menu is presented");
        soft.assertAll();
    }

    // Scenario 2: Logged user gets number of records found
    @When("user click on Admin tab")
    public void userClickOnAdminTab() {
        new P02_DashboardPage(driver).clickOnAdminBtn();
    }

    @Then("get the number of records")
    public void getTheNumberIfRecords() {
        recordNumber = new P03_AdminPage(driver).getNumberOfRecords();
        System.out.println("Number of Records found: " + recordNumber);
        ownUserCountBefore = new P03_AdminPage(driver).countOwnUser();
    }

    // Scenario 3: Add new Record and Verify Number of Records
    @Given("user click on Add Button")
    public void userClickOnAddButton() {
        new P03_AdminPage(driver).clickOnAddBtn();
    }

    @When("user fill the required data")
    public void userFillTheRequiredData() {
        new P03_AdminPage(driver).fillRequiredFields();
    }

    @And("user click on Save Button")
    public void userClickOnSaveButton() {
        new P03_AdminPage(driver).clickOnSaveBtn();
    }

    @Then("Verify number of records increased by {int}")
    public void verifyNumberOfRecordsIncreasedBy(int num) {
        currentRecordsNumber = new P03_AdminPage(driver).getNumberOfRecords();
        System.out.println("Number of Records found: " + currentRecordsNumber + " (all users, shared demo)");
        int ownUserCountAfter = new P03_AdminPage(driver).countOwnUser();
        Assert.assertEquals(ownUserCountAfter - ownUserCountBefore, num, "records for the new user after adding it");
    }

    // Scenario 4: Remove Record and Verify Number of Records
    @Given("user search with the new username")
    public void userSearchWithTheNewUsername(){
        new P03_AdminPage(driver).searchWithUserName();
    }

    @When("user Delete the new user")
    public void userDeleteTheNewUser() {
        new P03_AdminPage(driver).deleteNewUserName();
    }

    @Then("Verify number of records Decreased")
    public void verifyNumberOfRecordsDecreasedBy() {
        new P02_DashboardPage(driver).clickOnAdminBtn();
        currentRecordsNumber = new P03_AdminPage(driver).getNumberOfRecords();
        System.out.println("Number of Records found: " + currentRecordsNumber + " (all users, shared demo)");
        Assert.assertEquals(new P03_AdminPage(driver).countOwnUser(), ownUserCountBefore, "records for the new user after deleting it");
    }

    @BeforeAll
    public static void setUp() {
        // Selenium Manager (built into Selenium 4.6+) downloads the matching driver automatically.
        // Run headless in CI with: mvn test -Dheadless=true
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        if (!headless) {
            // maximize() shrinks a headless window to 800x600, which switches OrangeHRM to its mobile layout
            driver.manage().window().maximize();
        }
    }

    @AfterAll
    public static void tearDown() {
        driver.quit();
    }

}



