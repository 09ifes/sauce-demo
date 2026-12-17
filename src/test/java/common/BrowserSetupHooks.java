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
import utils.Config;

import java.util.Map;
import java.util.Set;

public class BrowserSetupHooks {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserSetupHooks.class);
    private static final String AVOID_BROWSER_DOWNLOAD = "SE_AVOID_BROWSER_DOWNLOAD";
    private static final String DRIVER_MIRROR = "SE_DRIVER_MIRROR_URL";
    private static final String EDGE_DRIVER_HOST = "https://msedgedriver.microsoft.com";

    /** Each supported webdriver.driver value, and the names that browser reports for itself. */
    private static final Map<String, Set<String>> BROWSERS = Map.of(
            "chrome", Set.of("chrome"),
            "edge", Set.of("MicrosoftEdge", "msedge"),
            "firefox", Set.of("firefox"));

    /**
     * Test against the installed browser. Selenium Manager 4.21 reads browser versions with wmic, which current
     * Windows 11 no longer ships; it can then download a separate browser, which Application Control may block.
     * The matching driver is still resolved automatically.
     */
    @BeforeAll
    public static void useInstalledBrowser() {
        setUnlessProvided(AVOID_BROWSER_DOWNLOAD, "true");
        // Selenium 4.21 looks for Edge's driver on msedgedriver.azureedge.net, which Microsoft has retired.
        if (Config.browser().equals("edge")) {
            setUnlessProvided(DRIVER_MIRROR, EDGE_DRIVER_HOST);
        }
    }

    private static void setUnlessProvided(String name, String value) {
        if (System.getenv(name) == null && System.getProperty(name) == null) {
            System.setProperty(name, value);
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
     * and fails the scenario straight away if there is no real browser, or it is not the one requested.
     * Keep that check: Serenity can launch Chrome when asked for another browser, and every test would pass.
     */
    @Before(order = 1)
    public void startBrowser(Scenario scenario) {
        String requested = Config.browser();
        if (!BROWSERS.containsKey(requested)) {
            throw new IllegalArgumentException(
                    "Unsupported webdriver.driver '" + requested + "'. Use chrome, edge or firefox.");
        }
        RemoteWebDriver driver = ThucydidesWebDriverSupport.getProxiedDriver();
        String actual = driver.getCapabilities().getBrowserName();
        if (!BROWSERS.get(requested).contains(actual)) {
            throw new IllegalStateException("Asked for " + requested + " but " + actual + " started.");
        }
        String userAgent = String.valueOf(driver.executeScript("return navigator.userAgent;"));
        // Firefox reports headless mode as a capability, Chromium in the user agent.
        boolean headless = userAgent.contains("Headless")
                || Boolean.TRUE.equals(driver.getCapabilities().getCapability("moz:headless"));
        LOG.info("[BROWSER] Started {} {} ({}), session {} for: {}",
                actual,
                driver.getCapabilities().getBrowserVersion(),
                headless ? "headless" : "headed",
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
