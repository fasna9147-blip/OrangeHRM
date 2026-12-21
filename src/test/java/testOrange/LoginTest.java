package testOrange;

import java.io.IOException;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import OrangeLogin.BaseClass;
import OrangePage.login;
import utils.ConfigReader;

/**
 * Test class containing all 5 OrangeHRM Login scenarios using TestNG.
 */
public class LoginTest extends BaseClass {

    // Scenario 1: Valid Username + Valid Password -> should land on Dashboard
    @Test(priority = 1)
    public void validLoginTest() throws IOException {
        // Read test data from config.properties
        ConfigReader con = new ConfigReader();

        // Create Login page object and pass the active WebDriver
        login lp = new login(driver);

        // Perform login with valid credentials
        lp.Loginapp(con.getproperties("ValidUsername"), con.getproperties("ValidPassword"));

        // Explicit wait is needed here because redirecting to Dashboard takes a moment
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.urlContains("dashboard"));

        // Verify the browser landed on the Dashboard URL
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"), "Expected to land on Dashboard page");
    }

    // Scenario 2: Valid Username + Invalid Password -> should stay on Login page
    @Test(priority = 2)
    public void validUsernameInvalidPasswordTest() throws IOException {
        // Read test data from config.properties
        ConfigReader con = new ConfigReader();

        // Create Login page object and pass the active WebDriver
        login lp = new login(driver);

        // Attempt login with valid username and invalid password
        lp.Loginapp(con.getproperties("ValidUsername"), con.getproperties("invalidPassword"));

        // Verify the user stays on the Login page and does not reach Dashboard
        Assert.assertTrue(driver.getCurrentUrl().contains("auth/login"), "Expected to stay on Login page");
        Assert.assertFalse(driver.getCurrentUrl().contains("dashboard"), "Should not land on Dashboard");
    }

    // Scenario 3: Invalid Username + Valid Password -> should stay on Login page
    @Test(priority = 3)
    public void invalidUsernameValidPasswordTest() throws IOException {
        // Read test data from config.properties
        ConfigReader con = new ConfigReader();

        // Create Login page object and pass the active WebDriver
        login lp = new login(driver);

        // Attempt login with invalid username and valid password
        lp.Loginapp(con.getproperties("invalidUsername"), con.getproperties("ValidPassword"));

        // Verify the user stays on the Login page and does not reach Dashboard
        Assert.assertTrue(driver.getCurrentUrl().contains("auth/login"), "Expected to stay on Login page");
        Assert.assertFalse(driver.getCurrentUrl().contains("dashboard"), "Should not land on Dashboard");
    }

    // Scenario 4: Invalid Username + Invalid Password -> should stay on Login page
    @Test(priority = 4)
    public void invalidUsernameInvalidPasswordTest() throws IOException {
        // Read test data from config.properties
        ConfigReader con = new ConfigReader();

        // Create Login page object and pass the active WebDriver
        login lp = new login(driver);

        // Attempt login with invalid username and invalid password
        lp.Loginapp(con.getproperties("invalidUsername"), con.getproperties("invalidPassword"));

        // Verify the user stays on the Login page and does not reach Dashboard
        Assert.assertTrue(driver.getCurrentUrl().contains("auth/login"), "Expected to stay on Login page");
        Assert.assertFalse(driver.getCurrentUrl().contains("dashboard"), "Should not land on Dashboard");
    }

    // Scenario 5: Empty Username + Empty Password -> should stay on Login page
    @Test(priority = 5)
    public void emptyCredentialsTest() throws IOException {
        // Read test data from config.properties
        ConfigReader con = new ConfigReader();

        // Create Login page object and pass the active WebDriver
        login lp = new login(driver);

        // Attempt login with empty username and empty password
        lp.Loginapp(con.getproperties("emptyUsername"), con.getproperties("emptyPassword"));

        // Verify the user stays on the Login page and does not reach Dashboard
        Assert.assertTrue(driver.getCurrentUrl().contains("auth/login"), "Expected to stay on Login page");
        Assert.assertFalse(driver.getCurrentUrl().contains("dashboard"), "Should not land on Dashboard");
    }
}
