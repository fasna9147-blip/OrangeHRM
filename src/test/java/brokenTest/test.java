package brokenTest;

import java.io.IOException;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import brokenPage.Page;
import broken_Link.BaseClass;
import utils.ConfigReader;

/**
 * TestNG test class covering all 6 Broken Link scenarios for testautomationpractice.blogspot.com.
 */
public class test extends BaseClass {

    // Scenario 1: Verify all links on the homepage
    @Test(priority = 1)
    public void verifyAllLinksOnHomepage() throws IOException {
        ConfigReader con = new ConfigReader();
        int timeoutMs = Integer.parseInt(con.getproperties("linkTimeoutMs"));
        int brokenCode = Integer.parseInt(con.getproperties("brokenStatusCode"));

        // Scan and print every HTTP/HTTPS link on the homepage
        Page bp = new Page(driver);
        int checkedLinks = bp.brokenLink(timeoutMs, brokenCode);

        // Verify that links exist and were checked on the homepage
        Assert.assertTrue(checkedLinks > 0, "Expected homepage to contain HTTP/HTTPS links");
    }

    // Scenario 2: Click each navigation menu link
    @Test(priority = 2)
    public void clickNavigationMenuLinks() throws IOException {
        ConfigReader con = new ConfigReader();
        String homeUrl = con.getproperties("blogspotUrl");
        String[] menuLinks = con.getproperties("navMenuLinks").split(",");

        // Click every navigation menu link and collect each visited URL
        Page bp = new Page(driver);
        List<String> visitedUrls = bp.clickNavigationMenuLinks(menuLinks, homeUrl);

        // Verify every configured navigation menu link was clicked
        Assert.assertEquals(visitedUrls.size(), menuLinks.length,
                "All navigation menu links should be clicked and visited");
    }

    // Scenario 3: Verify links that redirect to another website
    @Test(priority = 3)
    public void verifyExternalRedirectLinks() throws IOException {
        ConfigReader con = new ConfigReader();
        String appDomain = con.getproperties("appDomain");
        String externalLinkText = con.getproperties("externalLinkText");

        Page bp = new Page(driver);

        // Verify the homepage has external links pointing outside the app domain
        List<String> externalLinks = bp.getExternalLinks(appDomain);
        Assert.assertTrue(externalLinks.size() > 0, "Expected external redirect links on the homepage");

        // Click an external link and verify the browser navigates to another website
        String redirectedUrl = bp.clickLinkAndGetDestinationUrl(externalLinkText);
        Assert.assertFalse(redirectedUrl.contains(appDomain),
                "Expected link to redirect outside " + appDomain + ", but stayed on: " + redirectedUrl);
    }

    // Scenario 4: Click a link that points to a deleted page
    @Test(priority = 4)
    public void clickDeletedPageLink() throws IOException {
        ConfigReader con = new ConfigReader();
        String deletedLinkText = con.getproperties("deletedLinkText");
        int timeoutMs = Integer.parseInt(con.getproperties("linkTimeoutMs"));
        int brokenCode = Integer.parseInt(con.getproperties("brokenStatusCode"));

        // Click the deleted-page link and verify it returns an error status (>= 400)
        Page bp = new Page(driver);
        int statusCode = bp.clickDeletedPageLink(deletedLinkText, timeoutMs);

        Assert.assertTrue(statusCode >= brokenCode,
                "Expected deleted page link to return an error status >= 400, but got: " + statusCode);
    }

    // Scenario 5: Verify links with HTTP 404 errors
    @Test(priority = 5)
    public void verifyHttp404Links() throws IOException {
        ConfigReader con = new ConfigReader();
        String error404Text = con.getproperties("error404LinkText");
        int expected404 = Integer.parseInt(con.getproperties("expected404Code"));
        int timeoutMs = Integer.parseInt(con.getproperties("linkTimeoutMs"));

        Page bp = new Page(driver);

        // Verify the configured 404 link returns HTTP 404
        int actualStatus = bp.getLinkStatusByText(error404Text, timeoutMs);
        Assert.assertEquals(actualStatus, expected404, "Expected HTTP 404 status for link: " + error404Text);

        // Also scan all homepage links and confirm at least one 404 link is detected
        List<String> links404 = bp.getLinksByStatusCode(expected404, timeoutMs);
        Assert.assertTrue(links404.size() > 0, "Expected at least one link with HTTP 404 error");
    }

    // Scenario 6: Verify link in a new tab
    @Test(priority = 6)
    public void verifyLinkInNewTab() throws IOException {
        ConfigReader con = new ConfigReader();
        String newTabText = con.getproperties("newTabElementText");

        // Click the New Tab element, switch to the new tab, and capture its URL
        Page bp = new Page(driver);
        String newTabUrl = bp.openAndVerifyNewTab(newTabText);

        // Verify the new tab opened with a valid non-empty URL
        Assert.assertFalse(newTabUrl.isEmpty(), "Expected the new tab to load a non-empty URL");
    }
}
