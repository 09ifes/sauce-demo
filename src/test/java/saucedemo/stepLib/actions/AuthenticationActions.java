package saucedemo.stepLib.actions;

import common.AppPage;
import saucedemo.pages.BrowserSession;
import saucedemo.pages.LoginPage;
import saucedemo.pages.MenuComponent;

public class AuthenticationActions {

    BrowserSession browser;
    LoginPage loginPage;
    MenuComponent menu;

    public void openLoginPage() {
        browser.visit(AppPage.LOGIN);
    }

    public void enterCredentials(String username, String password) {
        loginPage.enterCredentials(username, password);
    }

    public void clickLogin() {
        loginPage.clickLogin();
    }

    public void logOut() {
        menu.logOut();
    }
}
