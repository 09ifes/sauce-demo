package utils;

import net.serenitybdd.model.environment.ConfiguredEnvironment;
import net.thucydides.model.util.EnvironmentVariables;

import java.time.Duration;
import java.util.Locale;

/** Typed access to serenity.conf and -D overrides. */
public final class Config {

    private Config() {
    }

    private static EnvironmentVariables environment() {
        return ConfiguredEnvironment.getEnvironmentVariables();
    }

    public static String baseUrl() {
        return environment().getProperty("webdriver.base.url").replaceAll("/+$", "");
    }

    /** The browser to test: chrome, edge or firefox; override with -Dwebdriver.driver. */
    public static String browser() {
        return environment().getProperty("webdriver.driver", "chrome").toLowerCase(Locale.ROOT);
    }

    /** Account used by "I am logged in"; override with -Dsauce.user to test another persona. */
    public static String defaultUser() {
        return environment().getProperty("sauce.user", "standard_user");
    }

    /** Before and after screenshots for each step; turn off with -Dstep.screenshots=false for a faster run. */
    public static boolean stepScreenshots() {
        return environment().getPropertyAsBoolean("step.screenshots", true);
    }

    public static Duration timeout() {
        return Duration.ofMillis(environment().getPropertyAsInteger("webdriver.wait.for.timeout", 15000));
    }
}
