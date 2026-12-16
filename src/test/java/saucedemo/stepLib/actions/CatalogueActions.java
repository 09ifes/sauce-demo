package saucedemo.stepLib.actions;

import saucedemo.pages.BrowserSession;
import saucedemo.pages.DynamicCataloguePage;
import saucedemo.pages.InventoryPage;
import saucedemo.pages.ProductDetailsPage;

public class CatalogueActions {

    BrowserSession browser;
    InventoryPage inventory;
    ProductDetailsPage details;
    DynamicCataloguePage dynamicCatalogue;

    public void sortBy(String option) {
        inventory.sortBy(option);
    }

    public void openByName(String product) {
        inventory.openByName(product);
    }

    public void openByImage(String product) {
        inventory.openByImage(product);
    }

    public void backToProducts() {
        details.backToProducts();
        inventory.waitUntilLoaded();
    }

    public void visitDetails(String query) {
        browser.visit("/inventory-item.html" + query);
    }

    public void selectSlide(String product) {
        dynamicCatalogue.selectSlide(product);
    }

    public void scrollToEnd() {
        dynamicCatalogue.scrollToEnd();
    }
}
