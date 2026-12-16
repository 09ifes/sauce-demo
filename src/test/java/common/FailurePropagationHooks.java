package common;

import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;
import net.thucydides.core.steps.StepEventBus;

public class FailurePropagationHooks {

    /**
     * Do not remove. Serenity 4.1.20 can record a failure inside a step library without rethrowing it,
     * in which case Cucumber, JUnit and Maven would all report a pass.
     */
    @AfterStep
    public void failWhenSerenityRecordedAFailure(Scenario scenario) {
        StepEventBus bus = StepEventBus.getEventBus();
        if (!scenario.isFailed() && bus.aStepInTheCurrentTestHasFailed()) {
            throw new AssertionError("Serenity recorded a failure in '" + scenario.getName()
                    + "'. The log above and the Serenity report show the cause.");
        }
    }
}
