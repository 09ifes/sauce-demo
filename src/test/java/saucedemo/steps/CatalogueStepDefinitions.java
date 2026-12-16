package saucedemo.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.annotations.Steps;
import saucedemo.pages.ProductRow;
import saucedemo.stepLib.actions.CatalogueActions;
import saucedemo.stepLib.checks.CatalogueChecks;
import utils.FeatureData;

import java.util.List;
import java.util.Map;

public class CatalogueStepDefinitions {

    @Steps
    CatalogueActions catalogueActions;

    @Steps
    CatalogueChecks catalogueChecks;

    static List<ProductRow> toRows(DataTable table) {
        return table.asMaps().stream()
                .map(CatalogueStepDefinitions::toRow)
                .toList();
    }

    private static ProductRow toRow(Map<String, String> row) {
        return new ProductRow(row.get("name"), row.get("description"), row.get("price"));
    }

    @When("I sort products by {string}")
    public void sortBy(String option) {
        catalogueActions.sortBy(option);
    }

    @When("I open {string} by its name")
    public void openByName(String product) {
        catalogueActions.openByName(product);
    }

    @When("I open {string} by its image")
    public void openByImage(String product) {
        catalogueActions.openByImage(product);
    }

    @When("I go back to the products")
    public void backToProducts() {
        catalogueActions.backToProducts();
    }

    @When("I request product details with the query {string}")
    public void visitDetails(String query) {
        catalogueActions.visitDetails(query);
    }

    @Then("{int} products should be listed")
    public void listCount(int count) {
        catalogueChecks.shouldListCount(count);
    }

    @Then("the active sort should be {string}")
    public void activeSort(String option) {
        catalogueChecks.shouldBeSortedBy(option);
    }

    @Then("the products should be in this order:")
    public void productOrder(List<String> names) {
        catalogueChecks.namesShouldBe(names);
    }

    @Then("the prices should be in this order:")
    public void priceOrder(List<String> prices) {
        catalogueChecks.pricesShouldBe(prices);
    }

    @Then("I should see the details for {string}")
    public void detailsFor(String name) {
        catalogueChecks.detailsShouldBeFor(name);
    }

    @Then("I should not be able to add the product to the cart")
    public void notPurchasable() {
        catalogueChecks.shouldNotBePurchasable();
    }

    @Then("the spinner should finish and show {int} products")
    public void spinnerLoads(int count) {
        catalogueChecks.spinnerShouldLoad(count);
    }

    @When("I select the {string} slide")
    public void selectSlide(String product) {
        catalogueActions.selectSlide(product);
    }

    @Then("the {string} slide should be displayed")
    public void slideShown(String product) {
        catalogueChecks.slideShouldBe(product);
    }

    @When("I scroll to the end of the catalogue")
    public void scrollToEnd() {
        catalogueActions.scrollToEnd();
    }

    @Then("more than {int} products should be loaded")
    public void lazyLoaded(int count) {
        catalogueChecks.shouldLazyLoadMoreThan(count);
    }

    @Then("each product should match on the products and details pages:")
    public void eachProductShouldMatch(DataTable table) {
        catalogueChecks.shouldMatch(toRows(table));
        for (Map<String, String> row : FeatureData.rows(table)) {
            ProductRow product = toRow(row);
            catalogueChecks.shouldShowImage(product.name(), row.get("image"));
            catalogueActions.openByName(product.name());
            catalogueChecks.detailsShouldMatch(product);
            catalogueActions.backToProducts();
        }
    }

    @Then("each product ID should show:")
    public void eachQueryShouldShow(DataTable table) {
        for (Map<String, String> row : FeatureData.rows(table)) {
            catalogueActions.visitDetails(row.get("query"));
            catalogueChecks.idShouldShow(row.get("case"), row.get("product"));
        }
    }
}
