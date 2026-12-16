package saucedemo.stepLib.actions;

import common.AppPage;
import saucedemo.pages.BrowserSession;
import saucedemo.pages.CartPage;
import saucedemo.pages.CheckoutInformationPage;
import saucedemo.pages.CheckoutOverviewPage;
import saucedemo.pages.InventoryPage;
import utils.TestData.Customer;

public class CheckoutActions {

    BrowserSession browser;
    CartPage cart;
    CheckoutInformationPage information;
    CheckoutOverviewPage overview;
    InventoryPage inventory;

    public void checkout() {
        cart.checkout();
    }

    public void openInformation() {
        browser.visit(AppPage.CHECKOUT_INFORMATION);
    }

    public void enterInformation(Customer customer) {
        information.enter(customer);
    }

    public void clickContinue() {
        information.clickContinue();
    }

    public void cancelInformation() {
        information.cancel();
        cart.waitUntilLoaded();
    }

    public void cancelOverview() {
        overview.cancel();
        inventory.waitUntilLoaded();
    }

    public void finish() {
        overview.finish();
    }
}
