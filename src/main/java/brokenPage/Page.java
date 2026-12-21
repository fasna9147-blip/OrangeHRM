package brokenPage;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object class for the brokenLink module using classic POM (findElement / findElements).
 */
public class Page {

    // WebDriver instance used to control the browser
    WebDriver driver;

    // Locator for all anchor (<a>) links on the page
    By allLinks = By.tagName("a");

    // Constructor receives the WebDriver from the test class
    public Page(WebDriver driver) {
        this.driver = driver;
    }

    // Helper method to build a dynamic link locator by visible text
    private By getLinkByText(String linkText) {
        return By.xpath("//a[normalize-space(text())='" + linkText + "']");
    }

    // Helper method to build a dynamic locator for any clickable element by exact text
    private By getElementByText(String text) {
        return By.xpath("//*[normalize-space(text())='" + text + "']");
    }

    // Returns all <a> elements on the current page
    public List<WebElement> getAllLinks() {
        return driver.findElements(allLinks);
    }

    // Sends an HTTP GET request to a URL and returns its HTTP status code (-1 if unreachable)
    public int getHttpStatusCode(String urlString, int timeoutMs) {
        HttpURLConnection con = null;
        try {
            URL linkUrl = URI.create(urlString).toURL();
            con = (HttpURLConnection) linkUrl.openConnection();
            con.setRequestMethod("GET");
            con.setInstanceFollowRedirects(true);
            con.setConnectTimeout(timeoutMs);
            con.setReadTimeout(timeoutMs);
            con.setRequestProperty("User-Agent", "Mozilla/5.0");
            con.connect();
            return con.getResponseCode();
        } catch (IOException | IllegalArgumentException e) {
            return -1;
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    // Scenario 1: Checks all HTTP/HTTPS links on the homepage and logs valid vs broken links
    public int brokenLink(int timeoutMs, int brokenThreshold) {
        List<WebElement> links = getAllLinks();
        System.out.println("Total number of links: " + links.size());

        int checkedCount = 0;

        for (WebElement i : links) {
            String url = i.getAttribute("href");

            // Skip empty links or non-HTTP schemes like javascript: or mailto:
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                checkedCount++;
                int statuscode = getHttpStatusCode(url, timeoutMs);

                if (statuscode == -1 || statuscode >= brokenThreshold) {
                    System.out.println("Broken Link: " + url + " | Status Code: " + statuscode);
                } else {
                    System.out.println("Valid Link: " + url + " | Status Code: " + statuscode);
                }
            }
        }
        return checkedCount;
    }

    // Scenario 2: Clicks each navigation menu link one by one and returns to the homepage
    public List<String> clickNavigationMenuLinks(String[] menuNames, String homeUrl) {
        List<String> visitedUrls = new ArrayList<>();

        for (String menuName : menuNames) {
            String trimmedName = menuName.trim();
            WebElement menuLink = driver.findElement(getLinkByText(trimmedName));

            // Click the navigation link
            menuLink.click();

            // If clicking opened a new tab, switch to it briefly, record URL, and close it
            if (driver.getWindowHandles().size() > 1) {
                String parent = driver.getWindowHandle();
                for (String handle : driver.getWindowHandles()) {
                    if (!handle.equals(parent)) {
                        driver.switchTo().window(handle);
                        visitedUrls.add(driver.getCurrentUrl());
                        driver.close();
                    }
                }
                driver.switchTo().window(parent);
            } else {
                visitedUrls.add(driver.getCurrentUrl());
                // Navigate back to the homepage so the next menu link is visible
                driver.navigate().to(homeUrl);
            }
        }
        return visitedUrls;
    }

    // Scenario 3: Finds external links on the page and clicks one to verify external redirect
    public List<String> getExternalLinks(String appDomain) {
        List<String> externalLinks = new ArrayList<>();
        for (WebElement link : getAllLinks()) {
            String href = link.getAttribute("href");
            if (href != null && (href.startsWith("http://") || href.startsWith("https://"))
                    && !href.contains(appDomain)) {
                externalLinks.add(href);
            }
        }
        return externalLinks;
    }

    // Clicks a given link and returns the resulting URL (handling same-tab or new-tab redirect)
    public String clickLinkAndGetDestinationUrl(String linkText) {
        String parentWindow = driver.getWindowHandle();
        driver.findElement(getLinkByText(linkText)).click();

        // Check if the link opened in a new tab
        if (driver.getWindowHandles().size() > 1) {
            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(parentWindow)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }
        }
        return driver.getCurrentUrl();
    }

    // Scenario 4: Clicks a deleted/404 link and returns its HTTP status code
    public int clickDeletedPageLink(String linkText, int timeoutMs) {
        WebElement link = driver.findElement(getLinkByText(linkText));
        String href = link.getAttribute("href");
        int statusCode = getHttpStatusCode(href, timeoutMs);
        link.click();
        return statusCode;
    }

    // Scenario 5: Finds all links on the homepage that return a specific HTTP error code (e.g., 404)
    public List<String> getLinksByStatusCode(int targetStatusCode, int timeoutMs) {
        List<String> matchingLinks = new ArrayList<>();
        for (WebElement link : getAllLinks()) {
            String href = link.getAttribute("href");
            if (href != null && (href.startsWith("http://") || href.startsWith("https://"))) {
                int code = getHttpStatusCode(href, timeoutMs);
                if (code == targetStatusCode) {
                    matchingLinks.add(href);
                }
            }
        }
        return matchingLinks;
    }

    // Returns the HTTP status code of a specific link located by its visible text
    public int getLinkStatusByText(String linkText, int timeoutMs) {
        String href = driver.findElement(getLinkByText(linkText)).getAttribute("href");
        return getHttpStatusCode(href, timeoutMs);
    }

    // Scenario 6: Clicks an element that opens a new tab, switches to it, and returns its URL
    public String openAndVerifyNewTab(String elementText) {
        String parentWindow = driver.getWindowHandle();

        // Click the button or link that opens a new tab
        driver.findElement(getElementByText(elementText)).click();

        // Wait until a second browser tab/window is open
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> allWindows = driver.getWindowHandles();
        String newTabUrl = "";

        // Switch to the newly opened tab and read its URL
        for (String handle : allWindows) {
            if (!handle.equals(parentWindow)) {
                driver.switchTo().window(handle);
                newTabUrl = driver.getCurrentUrl();
                driver.close();
            }
        }

        // Switch control back to the original homepage tab
        driver.switchTo().window(parentWindow);
        return newTabUrl;
    }
}
