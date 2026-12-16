package saucedemo.stepLib.actions;

import common.AppPage;
import saucedemo.pages.BrowserSession;
import saucedemo.pages.HeaderComponent;
import saucedemo.pages.MenuComponent;

public class NavigationActions {

    BrowserSession browser;
    HeaderComponent header;
    MenuComponent menu;

    public void visit(AppPage page) {
        browser.visit(page);
    }

    public void visit(String path) {
        browser.visit(path);
    }

    public void refresh() {
        browser.refreshPage();
    }

    public void back() {
        browser.goBack();
    }

    public void expireSession() {
        browser.expireSession();
    }

    public void openCart() {
        header.openCart();
    }

    public void showAllItems() {
        menu.showAllItems();
    }

    public void resetAppState() {
        menu.resetAppState();
    }

    public void openDynamicCatalogue(String view) {
        menu.openDynamicCatalogue(view);
    }
}
