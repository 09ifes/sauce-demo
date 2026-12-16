package saucedemo.stepLib.actions;

import saucedemo.pages.CheckoutCompletePage;

public class ConfirmationActions {

    CheckoutCompletePage confirmation;

    public void backHome() {
        confirmation.backHome();
    }

    public void generateReceipt() {
        confirmation.generateReceipt();
    }
}
