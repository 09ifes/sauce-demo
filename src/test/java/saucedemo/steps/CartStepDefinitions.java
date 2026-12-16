package saucedemo.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.stepLib.actions.CartActions;
import saucedemo.stepLib.checks.CartChecks;

import java.util.List;

public class CartStepDefinitions {

    @Steps
    CartActions cartActions;

    @Steps
    CartChecks cartChecks;

    @When("I add {string} to the cart")
    public void add(String product) {
        addToCart(product);
    }

    @Given("I have added these products to the cart:")
    public void addAll(List<String> products) {
        products.forEach(this::addToCart);
    }

    @When("I add these products, checking the badge after each:")
    public void addCountingEach(List<String> products) {
        for (int count = 1; count <= products.size(); count++) {
            addToCart(products.get(count - 1));
            cartChecks.badgeShouldShow(count);
        }
    }

    @When("I remove {string} on the products page")
    public void removeFromListing(String product) {
        cartChecks.buttonShouldBe(product, "Remove");
        cartActions.clickButtonFor(product);
        cartChecks.buttonShouldBe(product, "Add to cart");
    }

    @When("I add the product from its details page")
    public void addFromDetails() {
        cartActions.addFromDetails();
        cartChecks.detailsShouldOfferRemove();
    }

    @When("I remove the product from its details page")
    public void removeFromDetails() {
        cartActions.removeFromDetails();
        cartChecks.detailsShouldOfferAdd();
    }

    @When("I remove {string} in the cart")
    public void removeFromCart(String product) {
        cartActions.removeFromCart(product);
        cartChecks.shouldNotContain(product);
    }

    @When("I open {string} from the cart")
    public void openItem(String product) {
        cartActions.openItem(product);
    }

    @When("I continue shopping")
    public void continueShopping() {
        cartActions.continueShopping();
    }

    @Then("the cart badge should show {int}")
    public void badge(int count) {
        cartChecks.badgeShouldShow(count);
    }

    @Then("the cart badge should be empty")
    public void badgeEmpty() {
        cartChecks.badgeShouldShow(0);
    }

    @Then("{string} should offer {string}")
    public void button(String product, String label) {
        cartChecks.buttonShouldBe(product, label);
    }

    @Then("every product should offer {string}")
    public void allButtons(String label) {
        cartChecks.allButtonsShouldBe(label);
    }

    @Then("the product details should offer Remove")
    public void detailsOfferRemove() {
        cartChecks.detailsShouldOfferRemove();
    }

    @Then("the cart should contain exactly:")
    public void contains(List<String> products) {
        cartChecks.shouldContain(products);
    }

    @Then("the cart should have no items")
    public void empty() {
        cartChecks.shouldBeEmpty();
    }

    @Then("the cart should show:")
    public void details(DataTable table) {
        cartChecks.shouldMatch(CatalogueStepDefinitions.toRows(table));
    }

    @Then("each of the {int} cart lines should have quantity 1")
    public void quantities(int lines) {
        cartChecks.quantitiesShouldBeOne(lines);
    }

    private void addToCart(String product) {
        cartChecks.buttonShouldBe(product, "Add to cart");
        cartActions.clickButtonFor(product);
        cartChecks.buttonShouldBe(product, "Remove");
    }
}
