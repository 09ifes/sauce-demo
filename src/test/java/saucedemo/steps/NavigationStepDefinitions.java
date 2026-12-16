package saucedemo.steps;

import common.AppPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.stepLib.actions.NavigationActions;
import saucedemo.stepLib.checks.NavigationChecks;

public class NavigationStepDefinitions {

    @Steps
    NavigationActions navigationActions;

    @Steps
    NavigationChecks navigationChecks;

    @When("I go directly to the {appPage} page")
    public void visit(AppPage page) {
        navigationActions.visit(page);
    }

    @When("I refresh the page")
    public void refresh() {
        navigationActions.refresh();
    }

    @When("I press the browser Back button")
    public void back() {
        navigationActions.back();
    }

    @Given("my session has expired")
    public void expireSession() {
        navigationActions.expireSession();
    }

    @When("I open the cart")
    public void openCart() {
        navigationActions.openCart();
    }

    @When("I choose All Items from the menu")
    public void showAllItems() {
        navigationActions.showAllItems();
    }

    @When("I reset the app state")
    public void resetAppState() {
        navigationActions.resetAppState();
    }

    @When("I open the {string} dynamic catalogue")
    public void openDynamicCatalogue(String view) {
        navigationActions.openDynamicCatalogue(view);
    }

    @Then("I should be on the {appPage} page")
    public void shouldBeOn(AppPage page) {
        navigationChecks.shouldBeOn(page);
    }

    @Then("I should remain on the {appPage} page")
    public void shouldRemainOn(AppPage page) {
        navigationChecks.shouldRemainOn(page);
    }

    @Then("the page title should be {string}")
    public void pageTitle(String title) {
        navigationChecks.shouldSeeTitle(title);
    }
}
