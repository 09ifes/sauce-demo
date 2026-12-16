package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

import java.util.List;
import java.util.stream.IntStream;

/** Elements shared by the pages that list products: products, cart and checkout overview. */
public abstract class ProductListPage extends PageObject {

    @FindBy(css = "[data-test='inventory-item-name']")
    protected List<WebElementFacade> productNames;

    @FindBy(css = "[data-test='inventory-item-desc']")
    private List<WebElementFacade> productDescriptions;

    @FindBy(css = "[data-test='inventory-item-price']")
    private List<WebElementFacade> productPrices;

    public List<String> names() {
        return productNames.stream().map(WebElementFacade::getText).toList();
    }

    public List<String> prices() {
        return productPrices.stream().map(WebElementFacade::getText).toList();
    }

    public List<ProductRow> rows() {
        return IntStream.range(0, productNames.size())
                .mapToObj(row -> new ProductRow(
                        productNames.get(row).getText(),
                        productDescriptions.get(row).getText(),
                        productPrices.get(row).getText()))
                .toList();
    }

    /** Each list holds one element per product, so a product has the same position in all of them. */
    protected int positionOf(String product) {
        waitForCondition().until(driver -> names().contains(product));
        return names().indexOf(product);
    }
}
