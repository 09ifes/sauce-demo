package common;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import net.thucydides.core.steps.StepEventBus;
import net.thucydides.core.webdriver.ThucydidesWebDriverSupport;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BrowserSetupHooks {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserSetupHooks.class);
    private static final String AVOID_BROWSER_DOWNLOAD = "SE_AVOID_BROWSER_DOWNLOAD";

    /**
     * Test against the installed Chrome. Selenium Manager 4.21 reads Chrome's version with wmic, which current
     * Windows 11 no longer ships; it then downloads a separate browser, which Application Control may block.
     * The matching chromedriver is still resolved automatically.
     */
    @BeforeAll
    public static void useInstalledBrowser() {
        if (System.getenv(AVOID_BROWSER_DOWNLOAD) == null && System.getProperty(AVOID_BROWSER_DOWNLOAD) == null) {
            System.setProperty(AVOID_BROWSER_DOWNLOAD, "true");
        }
    }

    /**
     * IntelliJ's Cucumber run configuration bypasses the Serenity runner, which would otherwise clear this flag.
     * While it is set, Serenity substitutes a stub driver with no browser, so later scenarios could falsely pass.
     */
    @Before(order = 0)
    public void clearPreviousFailure() {
        StepEventBus.getEventBus().clearStepFailures();
    }

    /**
     * Serenity starts the browser lazily. Starting it here makes it visible and logged before the first step,
     * and fails the scenario straight away if there is no real browser.
     */
    @Before(order = 1)
    public void startBrowser(Scenario scenario) {
        RemoteWebDriver driver = ThucydidesWebDriverSupport.getProxiedDriver();
        String userAgent = String.valueOf(driver.executeScript("return navigator.userAgent;"));
        LOG.info("[BROWSER] Started {} {} ({}), session {} for: {}",
                driver.getCapabilities().getBrowserName(),
                driver.getCapabilities().getBrowserVersion(),
                userAgent.contains("Headless") ? "headless" : "headed",
                driver.getSessionId(),
                scenario.getName());
    }

    /**
     * IntelliJ's Cucumber run configuration bypasses the Serenity runner, which would otherwise restart the
     * browser, so it is closed here to isolate every scenario and example row however they are launched.
     */
    @After
    public void closeBrowser(Scenario scenario) {
        ThucydidesWebDriverSupport.closeAllDrivers();
        LOG.info("[BROWSER] Closed after {}: {}", scenario.getStatus(), scenario.getName());
    }
}
