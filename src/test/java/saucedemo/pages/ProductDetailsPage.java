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

    public String name() {
        return productName.getText();
    }

    public String description() {
        return productDescription.getText();
    }

    public String price() {
        return productPrice.getText();
    }

    public boolean offersAddToCart() {
        return addToCartButton.isCurrentlyVisible();
    }

    public boolean offersRemove() {
        return removeButton.isCurrentlyVisible();
    }

    public void add() {
        addToCartButton.click();
    }

    public void remove() {
        removeButton.click();
    }

    public void backToProducts() {
        backToProductsButton.click();
    }
}
