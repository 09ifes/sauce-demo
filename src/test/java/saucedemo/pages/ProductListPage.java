package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;
import org.openqa.selenium.StaleElementReferenceException;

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

    /** An element found only on this page. The lists above use selectors that several pages share. */
    protected abstract WebElementFacade uniqueElement();

    /**
     * Actions that navigate here call this before returning. Every page re-renders the header, and Serenity's waits
     * hold on to the element they first found, so using the header mid-navigation would wait on a stale element.
     */
    public void waitUntilLoaded() {
        uniqueElement().waitUntilVisible();
    }

    public List<String> names() {
        waitUntilLoaded();
        return productNames.stream().map(WebElementFacade::getText).toList();
    }

    public List<String> prices() {
        waitUntilLoaded();
        return productPrices.stream().map(WebElementFacade::getText).toList();
    }

    public List<ProductRow> rows() {
        waitUntilLoaded();
        return IntStream.range(0, productNames.size())
                .mapToObj(row -> new ProductRow(
                        productNames.get(row).getText(),
                        productDescriptions.get(row).getText(),
                        productPrices.get(row).getText()))
                .toList();
    }

    /** Each list holds one element per product, so a product has the same position in all of them. */
    protected int positionOf(String product) {
        waitUntilLoaded();
        return waitForCondition()
                .ignoring(StaleElementReferenceException.class) // the list re-renders when sorted or edited
                .until(driver -> {
                    int position = names().indexOf(product);
                    return position < 0 ? null : position;
                });
    }
}
