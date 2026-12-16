package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.WebElementFacade;

import java.util.List;

public class CartPage extends ProductListPage {

    @FindBy(css = "[data-test='inventory-item']")
    private WebElementFacade firstItem;

    @FindBy(css = "[data-test='inventory-item'] button")
    private List<WebElementFacade> removeButtons;

    @FindBy(css = "[data-test='item-quantity']")
    private List<WebElementFacade> itemQuantities;

    @FindBy(css = "[data-test='checkout']")
    private WebElementFacade checkoutButton;

    @FindBy(css = "[data-test='continue-shopping']")
    private WebElementFacade continueShoppingButton;

    @Override
    protected WebElementFacade uniqueElement() {
        return checkoutButton;
    }

    public boolean hasItems() {
        waitUntilLoaded();
        return firstItem.isCurrentlyVisible();
    }

    @Override
    public List<String> names() {
        // Checked first, because an empty list would wait for the whole implicit timeout.
        return hasItems() ? super.names() : List.of();
    }

    public void remove(String product) {
        removeButtons.get(positionOf(product)).waitUntilClickable().click();
    }

    public void openItem(String product) {
        productNames.get(positionOf(product)).waitUntilClickable().click();
    }

    public List<String> quantities() {
        waitUntilLoaded();
        return itemQuantities.stream().map(WebElementFacade::getText).toList();
    }

    public void checkout() {
        checkoutButton.waitUntilClickable().click();
    }

    public void continueShopping() {
        continueShoppingButton.waitUntilClickable().click();
    }
}
