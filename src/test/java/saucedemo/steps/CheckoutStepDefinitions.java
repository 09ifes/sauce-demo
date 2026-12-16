package saucedemo.steps;

import common.AppPage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.stepLib.actions.CartActions;
import saucedemo.stepLib.actions.CheckoutActions;
import saucedemo.stepLib.actions.NavigationActions;
import saucedemo.stepLib.checks.CartChecks;
import saucedemo.stepLib.checks.CheckoutChecks;
import utils.Customer;
import utils.ExampleValues;
import utils.Tables;
import utils.TestData;

import java.util.List;
import java.util.Map;

public class CheckoutStepDefinitions {

    @Steps
    CheckoutActions checkoutActions;

    @Steps
    CheckoutChecks checkoutChecks;

    @Steps
    CartActions cartActions;

    @Steps
    CartChecks cartChecks;

    @Steps
    NavigationActions navigationActions;

    @When("I click Checkout")
    public void clickCheckout() {
        checkoutActions.checkout();
    }

    @Given("I have started checkout")
    public void start() {
        startCheckout();
    }

    @Given("I have reached the order overview")
    public void reachOverview() {
        continueToOverview();
    }

    @When("I submit valid customer information")
    public void submitValid() {
        submitInformation(TestData.get().customer());
    }

    @When("I submit first name {string}, last name {string} and postal code {string}")
    public void submit(String first, String last, String postalCode) {
        submitInformation(new Customer(
                ExampleValues.decode(first), ExampleValues.decode(last), ExampleValues.decode(postalCode)));
    }

    @When("I cancel at customer information")
    public void cancelInformation() {
        checkoutActions.cancelInformation();
    }

    @When("I cancel at the order overview")
    public void cancelOverview() {
        checkoutActions.cancelOverview();
    }

    @When("I finish the order")
    public void finish() {
        checkoutActions.finish();
    }

    @Then("the overview should list exactly:")
    public void lists(List<String> products) {
        checkoutChecks.shouldList(products);
    }

    @Then("the item total should be {string}, tax {string} and total {string}")
    public void totals(String itemTotal, String tax, String total) {
        checkoutChecks.totalsShouldBe(itemTotal, tax, total);
    }

    @Then("the totals should equal the line prices plus 8% tax")
    public void reconciles() {
        checkoutChecks.totalsShouldReconcile();
    }

    @Then("the item total should display exactly {string}")
    public void itemTotal(String amount) {
        checkoutChecks.itemTotalShouldDisplay(amount);
    }

    @Then("the payment information should be {string}")
    public void payment(String value) {
        checkoutChecks.paymentShouldBe(value);
    }

    @Then("the shipping information should be {string}")
    public void shipping(String value) {
        checkoutChecks.shippingShouldBe(value);
    }

    @Then("each product bought on its own should have these totals:")
    public void eachProductShouldHaveTotals(DataTable table) {
        for (Map<String, String> row : Tables.rows(table)) {
            String product = row.get("product");
            cartActions.clickButtonFor(product);
            cartChecks.buttonShouldBe(product, "Remove");
            cartChecks.badgeShouldShow(1, product);
            continueToOverview();
            checkoutChecks.productTotalsShouldBe(product, row.get("item total"), row.get("tax"), row.get("total"));
            checkoutActions.cancelOverview();
            cartChecks.buttonShouldBe(product, "Remove");
            cartActions.clickButtonFor(product);
            cartChecks.badgeShouldShow(0, product);
        }
    }

    @Then("each of these customer details should be rejected:")
    public void eachCustomerShouldBeRejected(DataTable table) {
        for (Map<String, String> row : Tables.rows(table)) {
            checkoutActions.openInformation(); // a fresh, empty form for every case
            submitInformation(customerIn(row));
            checkoutChecks.customerShouldBeRejected(row.get("case"), row.get("error"));
        }
    }

    @Then("each of these customer details should be accepted:")
    public void eachCustomerShouldBeAccepted(DataTable table) {
        for (Map<String, String> row : Tables.rows(table)) {
            checkoutActions.openInformation(); // a fresh, empty form for every case
            submitInformation(customerIn(row));
            checkoutChecks.customerShouldBeAccepted(row.get("case"));
        }
    }

    private void startCheckout() {
        navigationActions.openCart();
        checkoutActions.checkout();
        checkoutChecks.shouldReach(AppPage.CHECKOUT_INFORMATION);
    }

    private void continueToOverview() {
        startCheckout();
        submitInformation(TestData.get().customer());
        checkoutChecks.shouldReach(AppPage.CHECKOUT_OVERVIEW);
    }

    private void submitInformation(Customer customer) {
        checkoutActions.enterInformation(customer);
        checkoutChecks.informationShouldBeEntered(customer);
        checkoutActions.clickContinue();
    }

    private static Customer customerIn(Map<String, String> row) {
        return new Customer(
                ExampleValues.decode(row.get("first")),
                ExampleValues.decode(row.get("last")),
                ExampleValues.decode(row.get("postcode")));
    }
}
