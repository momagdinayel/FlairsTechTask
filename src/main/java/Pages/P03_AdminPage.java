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
        userNameInput().sendKeys("MoMagdi");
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
        userNameInput().sendKeys("MoMagdi");
        getSearchBtn().click();
    }

    public void deleteNewUserName() {
        waitForTable();
        getDeleteBtn().click();
        confirmDeleteBtn().click();
        await().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-dialog-container-default")));
    }
}
