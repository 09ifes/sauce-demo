package saucedemo.stepLib.actions;

import saucedemo.pages.CheckoutCompletePage;
import saucedemo.pages.InventoryPage;

public class ConfirmationActions {

    CheckoutCompletePage confirmation;
    InventoryPage inventory;

    public void backHome() {
        confirmation.backHome();
        inventory.waitUntilLoaded();
    }

    public void generateReceipt() {
        confirmation.generateReceipt();
    }
}
