package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

public class ProductDetailsPage extends PageObject {

    @FindBy(css = "[data-test='inventory-item-name']")
    private WebElementFacade productName;

    @FindBy(css = "[data-test='inventory-item-desc']")
    private WebElementFacade productDescription;

    @FindBy(css = "[data-test='inventory-item-price']")
    private WebElementFacade productPrice;

    @FindBy(css = "[data-test='add-to-cart']")
    private WebElementFacade addToCartButton;

    @FindBy(css = "[data-test='remove']")
    private WebElementFacade removeButton;

    @FindBy(css = "[data-test='back-to-products']")
    private WebElementFacade backToProductsButton;

    private void waitUntilLoaded() {
        // Unique among the product pages, which otherwise share their name, price and description selectors.
        backToProductsButton.waitUntilVisible();
    }

    public String name() {
        waitUntilLoaded();
        return productName.getText();
    }

    public String description() {
        waitUntilLoaded();
        return productDescription.getText();
    }

    public String price() {
        waitUntilLoaded();
        return productPrice.getText();
    }

    public boolean offersAddToCart() {
        waitUntilLoaded();
        return addToCartButton.isCurrentlyVisible();
    }

    public boolean offersRemove() {
        waitUntilLoaded();
        return removeButton.isCurrentlyVisible();
    }

    public void add() {
        waitUntilLoaded();
        addToCartButton.waitUntilClickable().click();
    }

    public void remove() {
        waitUntilLoaded();
        removeButton.waitUntilClickable().click();
    }

    public void backToProducts() {
        backToProductsButton.waitUntilClickable().click();
    }
}
