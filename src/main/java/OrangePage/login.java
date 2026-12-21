package OrangePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object class for the OrangeHRM Login page using classic POM (findElement).
 */
public class login {

    // WebDriver instance used to control the browser
    WebDriver driver;

    // Locators for elements on the Login page
    By username = By.name("username");
    By password = By.name("password");
    By loginBtn = By.xpath("//button[@type='submit']");

    // Constructor receives the WebDriver from the test/base class
    public login(WebDriver driver) {
        this.driver = driver;
    }

    // Method to enter username, enter password, and click the Login button
    public void Loginapp(String user, String pass) {
        // Type the username into the username input box
        driver.findElement(username).sendKeys(user);

        // Type the password into the password input box
        driver.findElement(password).sendKeys(pass);

        // Click the Login submit button
        driver.findElement(loginBtn).click();
    }
}
