package saucedemo.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.stepLib.actions.AuthenticationActions;
import saucedemo.stepLib.actions.NavigationActions;
import saucedemo.stepLib.checks.AuthenticationChecks;
import utils.Config;
import utils.ExampleValues;
import utils.Tables;
import utils.TestData;

import java.util.List;
import java.util.Map;

public class AuthenticationStepDefinitions {

    @Steps
    AuthenticationActions authenticationActions;

    @Steps
    AuthenticationChecks authenticationChecks;

    @Steps
    NavigationActions navigationActions;

    @Given("I am on the login page")
    public void onLoginPage() {
        authenticationActions.openLoginPage();
    }

    @Given("I am not logged in")
    public void notLoggedIn() {
        authenticationActions.openLoginPage();
        authenticationChecks.shouldNotSeeProtectedContent();
    }

    @Given("I am logged in")
    public void loggedIn() {
        logInAs(Config.defaultUser());
    }

    @When("I log in as {string} with the valid password")
    public void logInWithValidPassword(String username) {
        submit(username, TestData.get().password());
    }

    @When("I log in with username {string} and password {string}")
    public void logInWith(String username, String password) {
        submit(ExampleValues.decode(username), ExampleValues.decode(password));
    }

    @When("I log out")
    public void logOut() {
        authenticationActions.logOut();
        authenticationChecks.shouldShowLoginForm();
    }

    @When("I log back in")
    public void logBackIn() {
        logInAs(Config.defaultUser());
    }

    @When("I log back in as {string}")
    public void logBackInAs(String username) {
        logInAs(username);
    }

    @Then("I should not see any protected content")
    public void noProtectedContent() {
        authenticationChecks.shouldNotSeeProtectedContent();
    }

    @Then("the password field should mask its value")
    public void passwordMasked() {
        authenticationChecks.passwordShouldBeMasked();
    }

    @Then("each of these accounts should be able to log in and out:")
    public void eachAccountShouldLogInAndOut(List<String> usernames) {
        for (String username : usernames) {
            authenticationActions.openLoginPage();
            submit(username, TestData.get().password());
            authenticationChecks.accountShouldBeLoggedIn(username);
            authenticationActions.logOut();
            authenticationChecks.accountShouldBeLoggedOut(username);
        }
    }

    @Then("each of these pages should be blocked:")
    public void eachPageShouldBeBlocked(DataTable table) {
        for (Map<String, String> row : Tables.rows(table)) {
            navigationActions.visit(row.get("path"));
            authenticationChecks.pageShouldBeBlocked(row.get("page"), row.get("path"));
        }
    }

    @Then("each of these login attempts should be rejected:")
    public void eachAttemptShouldBeRejected(DataTable table) {
        for (Map<String, String> row : Tables.rows(table)) {
            authenticationActions.openLoginPage(); // a fresh, empty form for every case
            submit(ExampleValues.decode(row.get("username")), ExampleValues.decode(row.get("password")));
            authenticationChecks.attemptShouldBeRejected(row.get("case"), row.get("error"));
        }
    }

    private void logInAs(String username) {
        authenticationActions.openLoginPage();
        submit(username, TestData.get().password());
        authenticationChecks.shouldBeLoggedIn();
    }

    private void submit(String username, String password) {
        authenticationActions.enterCredentials(username, password);
        authenticationChecks.credentialsShouldBeEntered(username, password);
        authenticationActions.clickLogin();
    }
}
