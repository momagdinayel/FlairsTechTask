package Pages;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

@Data
public class P03_AdminPage {
    public WebDriver driver;
    static String employeeName;
    // Unique per run: the OrangeHRM demo is shared, so a fixed username can collide with
    // another visitor's user (or a leftover from an earlier run) and the wrong row gets deleted.
    static final String NEW_USERNAME = "MoMagdi" + (System.currentTimeMillis() % 1_000_000);

    //Constructor
    public P03_AdminPage(WebDriver driver) {
        this.driver = driver;
    }

    private WebDriverWait await() {
        return new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** Waits until the users table has finished loading (the loader spinner is gone and rows are rendered). */
    private void waitForTable() {
        await().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-loading-spinner")));
        await().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-table-body .oxd-table-card")));
    }

    //Locators
    private WebElement userRoleDropdown() {
        return driver.findElement(By.xpath("(//label[@class='oxd-label oxd-input-field-required'] [contains(.,'User Role') or contains(.,'Rol de Usuario')]//following::div)[1]"));
    }

    private WebElement userRoleSelect() {
        return driver.findElement(By.xpath("//div[@role='option'] [contains(.,'Admin') or contains(.,'Administrador')]"));
    }

    private WebElement statusDropdown() {
        return driver.findElement(By.xpath("(//label[@class='oxd-label oxd-input-field-required'] [contains(.,'Status') or contains(.,'Estatus')]//following::div)[1]"));
    }

    private WebElement statusSelect() {
        return driver.findElement(By.xpath("//div[@role='option'] [contains(.,'Enabled') or contains(.,'Habilitado')]"));
    }

    private WebElement employeeNameInput() {
        return driver.findElement(By.xpath("(//label[text()='Employee Name' or text()='Nombre del Empleado']//following::input)[1]"));
    }

    private WebElement getEmployeeNameEle() {
        return driver.findElement(By.xpath("(//div[@class=\"oxd-table-cell oxd-padding-cell\"])[4]"));
    }

    /** Replaces whatever is in the Username field (a previous search may have left a filter there). */
    private void typeUserName(String value) {
        WebElement input = userNameInput();
        input.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
        input.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.COMMAND, "a"), org.openqa.selenium.Keys.BACK_SPACE);
        input.sendKeys(value);
    }

    private WebElement userNameInput() {
        return driver.findElement(By.xpath("(//label[text()='Username' or text()='Nombre de usuario']//following::input)[1]"));
    }

    private WebElement passwordInput() {
        return driver.findElement(By.xpath("(//label[text()='Password' or text()='Contraseña']//following::input)[1]"));
    }

    private WebElement confirmPasswordInput() {
        return driver.findElement(By.xpath("//label[text()='Confirm Password' or text()='Confirme contraseña']//following::input"));
    }

    private WebElement getSaveBtn() {
        return driver.findElement(By.xpath("//button[@type=\"submit\"] [contains(.,'Save') or contains(.,'Guardar')]"));
    }

    private WebElement getSearchBtn() {
        return driver.findElement(By.xpath("//button[@type=\"submit\"] [contains(.,'Search') or contains(.,'Buscar')]"));
    }

    private WebElement getDeleteBtn() {
        return driver.findElement(By.xpath("//i[@class=\"oxd-icon bi-trash\"]/parent::button"));
    }

    private WebElement confirmDeleteBtn() {
        return driver.findElement(By.xpath("//button[@type=\"button\"] [contains(.,' Yes, Delete ')]"));
    }

    private WebElement getAddBtn() {
        return driver.findElement(By.xpath("//i[@class=\"oxd-icon bi-plus oxd-button-icon\"]/parent::button"));
    }

    private WebElement getNumberOfRecordsEle() {
        return driver.findElement(By.xpath("//span[@class=\"oxd-text oxd-text--span\"]"));
    }

    public void clickOnAddBtn() {
        getAddBtn().click();
    }

    public void fillRequiredFields() {
        userRoleDropdown().click();
        userRoleSelect().click();
        statusDropdown().click();
        statusSelect().click();
        employeeNameInput().sendKeys(employeeName);
        // Wait for the autocomplete suggestion instead of sleeping a fixed 3 seconds
        await().until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='listbox']//div[@role='option'][not(contains(.,'Searching'))]"))).click();
        userNameInput().sendKeys(NEW_USERNAME);
        passwordInput().sendKeys("MoMagdiPass@1");
        confirmPasswordInput().sendKeys("MoMagdiPass@1");
    }

    public void clickOnSaveBtn() {
        getSaveBtn().click();
        // Saving redirects back to the users list
        await().until(ExpectedConditions.urlContains("viewSystemUsers"));
    }

    public int getNumberOfRecords() {
        waitForTable();
        String Txt = getNumberOfRecordsEle().getText();
        String numberString = Txt.replaceAll("[^0-9]", "");
        int currentRecordsNumber = Integer.parseInt(numberString);
        employeeName = getEmployeeName();
        return currentRecordsNumber;
    }

    public String getEmployeeName() {
        return getEmployeeNameEle().getText();
    }

    public void searchWithUserName() {
        waitForTable();
        typeUserName(NEW_USERNAME);
        getSearchBtn().click();
        // Wait until the table shows only the user created in this run before anything is deleted
        await().until(d -> {
            var rows = d.findElements(By.cssSelector(".oxd-table-body .oxd-table-card"));
            return rows.size() == 1 && rows.get(0).getText().contains(NEW_USERNAME);
        });
    }

    /**
     * Number of users whose username is this run's NEW_USERNAME (0 or 1).
     * The demo site is shared, so the global "(N) Records Found" changes whenever other visitors
     * add or delete users; counting only our own user keeps the add/delete checks deterministic.
     */
    public int countOwnUser() {
        driver.navigate().refresh();
        await().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-loading-spinner")));
        typeUserName(NEW_USERNAME);
        getSearchBtn().click();
        await().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-loading-spinner")));
        String digits = getNumberOfRecordsEle().getText().replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits); // "No Records Found" -> 0
    }

    public void deleteNewUserName() {
        waitForTable();
        getDeleteBtn().click();
        confirmDeleteBtn().click();
        // Wait for the "Successfully Deleted" toast, so the delete has really happened on the server
        await().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-toast--success")));
    }
}
