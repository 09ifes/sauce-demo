package saucedemo.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.stepLib.actions.ErrorActions;
import saucedemo.stepLib.checks.ErrorChecks;

public class ErrorStepDefinitions {

    @Steps
    ErrorActions errorActions;

    @Steps
    ErrorChecks errorChecks;

    @When("I dismiss the error")
    public void dismiss() {
        errorActions.dismiss();
    }

    @Then("I should see the error {string}")
    public void shouldRead(String message) {
        errorChecks.shouldRead(message);
    }

    @Then("no error should be displayed")
    public void shouldBeClear() {
        errorChecks.shouldBeClear();
    }
}
