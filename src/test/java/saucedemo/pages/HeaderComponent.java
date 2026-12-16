package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

public class HeaderComponent extends PageObject {

    @FindBy(css = "[data-test='title']")
    private WebElementFacade pageTitle;

    @FindBy(css = "[data-test='shopping-cart-link']")
    private WebElementFacade cartLink;

    @FindBy(css = "[data-test='shopping-cart-badge']")
    private WebElementFacade cartBadge;

    public String title() {
        return pageTitle.getText();
    }

    public boolean isPresentOnPage() {
        return cartLink.isCurrentlyVisible();
    }

    /** The badge is not rendered at all when the cart is empty. */
    public int cartCount() {
        return cartBadge.isCurrentlyVisible() ? Integer.parseInt(cartBadge.getText()) : 0;
    }

    public void openCart() {
        cartLink.waitUntilClickable().click();
    }
}
