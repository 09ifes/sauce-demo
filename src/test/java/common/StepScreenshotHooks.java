package common;

import io.cucumber.java.AfterStep;
import io.cucumber.java.BeforeStep;
import net.thucydides.core.steps.BaseStepListener;
import net.thucydides.core.steps.StepEventBus;
import net.thucydides.core.webdriver.ThucydidesWebDriverSupport;
import net.thucydides.model.domain.TestStep;
import net.thucydides.model.screenshots.ScreenshotAndHtmlSource;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.Config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * Adds a before and an after screenshot to every Gherkin step in the Serenity report.
 * Serenity's own BEFORE_AND_AFTER_EACH_STEP can't be used: it discards a "before" that matches the previous
 * "after", and an "after" that matches its "before", which leaves most steps with one image.
 */
public class StepScreenshotHooks {

    private static final Logger LOG = LoggerFactory.getLogger(StepScreenshotHooks.class);

    private byte[] before;

    @BeforeStep
    public void captureBefore() {
        before = Config.stepScreenshots() ? capture() : null;
    }

    /** The high order runs this ahead of the other after-step hooks, so failed steps get their evidence too. */
    @AfterStep(order = 20000)
    public void attachBeforeAndAfter() {
        if (!Config.stepScreenshots()) {
            return;
        }
        byte[] after = capture();
        StepEventBus bus = StepEventBus.getEventBus();
        if (!bus.isBaseStepListenerRegistered()) {
            return;
        }
        BaseStepListener report = bus.getBaseStepListener();
        report.latestTestOutcome().ifPresent(outcome -> {
            List<TestStep> steps = outcome.getTestSteps();
            if (!steps.isEmpty()) {
                TestStep step = steps.get(steps.size() - 1);
                if (outcome.isDataDriven() && step.hasChildren()) {
                    // In a scenario outline the top level is the example row, with the Gherkin steps beneath it.
                    step = step.getChildren().get(step.getChildren().size() - 1);
                }
                attach(step, report.getOutputDirectory().toPath(), "before", before);
                attach(step, report.getOutputDirectory().toPath(), "after", after);
            }
        });
    }

    private void attach(TestStep step, Path reportDirectory, String moment, byte[] image) {
        if (image == null) {
            return;
        }
        try {
            Files.createDirectories(reportDirectory);
            // The content-based name stores identical screens once; the prefix keeps before and after distinct.
            Path file = reportDirectory.resolve(moment + "-" + UUID.nameUUIDFromBytes(image) + ".png");
            if (Files.notExists(file)) {
                Files.write(file, image);
            }
            step.addScreenshot(new ScreenshotAndHtmlSource(file.toFile()));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the step screenshot", e);
        }
    }

    private byte[] capture() {
        try {
            // The real driver: Serenity substitutes a stub once a step has failed.
            RemoteWebDriver driver = ThucydidesWebDriverSupport.getProxiedDriver();
            return driver.getScreenshotAs(OutputType.BYTES);
        } catch (WebDriverException e) {
            LOG.warn("No step screenshot, as the browser could not provide one: {}", e.getMessage());
            return null;
        }
    }
}
