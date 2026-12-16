package saucedemo.stepLib.actions;

import saucedemo.pages.CartPage;
import saucedemo.pages.InventoryPage;
import saucedemo.pages.ProductDetailsPage;

public class CartActions {

    InventoryPage inventory;
    ProductDetailsPage details;
    CartPage cart;

    public void clickButtonFor(String product) {
        inventory.clickCartButton(product);
    }

    public void addFromDetails() {
        details.add();
    }

    public void removeFromDetails() {
        details.remove();
    }

    public void removeFromCart(String product) {
        cart.remove(product);
    }

    public void openItem(String product) {
        cart.openItem(product);
    }

    public void continueShopping() {
        cart.continueShopping();
        inventory.waitUntilLoaded();
    }
}
