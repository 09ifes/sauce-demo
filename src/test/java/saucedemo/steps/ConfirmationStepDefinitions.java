package saucedemo.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.stepLib.actions.ConfirmationActions;
import saucedemo.stepLib.checks.ConfirmationChecks;

public class ConfirmationStepDefinitions {

    @Steps
    ConfirmationActions confirmationActions;

    @Steps
    ConfirmationChecks confirmationChecks;

    @When("I choose Back Home")
    public void backHome() {
        confirmationActions.backHome();
    }

    @When("I generate the PDF receipt")
    public void receipt() {
        confirmationActions.generateReceipt();
    }

    @Then("the order confirmation heading should be {string}")
    public void heading(String value) {
        confirmationChecks.headingShouldBe(value);
    }

    @Then("the order confirmation message should be {string}")
    public void message(String value) {
        confirmationChecks.messageShouldBe(value);
    }

    @Then("no order confirmation should be displayed")
    public void notConfirmed() {
        confirmationChecks.shouldNotBeConfirmed();
    }

    @Then("a valid PDF receipt should be produced")
    public void pdf() {
        confirmationChecks.receiptShouldBePdf();
    }
}
