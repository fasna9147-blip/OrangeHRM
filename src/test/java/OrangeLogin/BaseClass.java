package OrangeLogin;

import java.io.IOException;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.ConfigReader;
import utils.ReportManager;

/**
 * Base class that handles browser setup before each test and cleanup after each test.
 */
public class BaseClass {

    // Shared WebDriver instance accessible to child test classes
    public static WebDriver driver;

    // Starts PDF reporting once before the entire test suite runs
    @BeforeSuite
    public void startReport() {
        ReportManager.startReport();
    }

    // Runs before every @Test method to launch Chrome and open the application URL
    @BeforeMethod
    public void setup() throws IOException {
        // Create ConfigReader to read the application URL from config.properties
        ConfigReader con = new ConfigReader();

        // Launch a new Chrome browser window
        driver = new ChromeDriver();

        // Wait up to 20 seconds when finding elements before throwing an error
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

        // Maximize the browser window
        driver.manage().window().maximize();

        // Navigate to the OrangeHRM login URL
        driver.get(con.getproperties("url"));
    }

    // Runs after every @Test method to log the test result and close the browser cleanly
    @AfterMethod
    public void tearDown(ITestResult result) {
        // Log PASS, FAIL, or SKIP to the PDF report
        ReportManager.logResult(result);

        if (driver != null) {
            driver.quit();
        }
    }

    // Generates the final PDF report once all tests finish
    @AfterSuite
    public void finishReport() {
        ReportManager.endReport();
    }
}
