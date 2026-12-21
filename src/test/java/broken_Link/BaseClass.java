package broken_Link;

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
 * Base class for the brokenLink module.
 * Opens a fresh Chrome browser before each test, logs results, and closes it after each test.
 */
public class BaseClass {

    // WebDriver instance shared with child test classes
    public WebDriver driver;

    // Initializes PDF reporting once before the suite runs
    @BeforeSuite
    public void startReport() {
        ReportManager.startReport();
    }

    // Runs before every @Test method to launch Chrome and open the target URL
    @BeforeMethod
    public void setup() throws IOException {
        // Read the application URL from config.properties
        ConfigReader con = new ConfigReader();

        // Launch a new Chrome browser session
        driver = new ChromeDriver();

        // Wait up to 15 seconds when locating elements
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));

        // Maximize the browser window
        driver.manage().window().maximize();

        // Navigate to the practice site URL
        driver.get(con.getproperties("blogspotUrl"));
    }

    // Runs after every @Test method to record the result and quit the browser cleanly
    @AfterMethod
    public void CloseBrowser(ITestResult result) {
        ReportManager.logResult(result);

        if (driver != null) {
            driver.quit();
        }
    }

    // Creates the PDF report after all tests finish
    @AfterSuite
    public void finishReport() {
        ReportManager.endReport();
    }
}
