package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

import java.util.List;

public class LoginPage extends PageObject {

    @FindBy(css = "[data-test='username']")
    private WebElementFacade usernameField;

    @FindBy(css = "[data-test='password']")
    private WebElementFacade passwordField;

    @FindBy(css = "[data-test='login-button']")
    private WebElementFacade loginButton;

    public void enterCredentials(String username, String password) {
        usernameField.waitUntilVisible().type(username);
        passwordField.waitUntilVisible().type(password);
    }

    public List<String> enteredCredentials() {
        return List.of(usernameField.getValue(), passwordField.getValue());
    }

    public void clickLogin() {
        loginButton.waitUntilClickable().click();
    }

    public boolean isDisplayedToUser() {
        return loginButton.isCurrentlyVisible();
    }

    public String passwordFieldType() {
        return passwordField.waitUntilVisible().getAttribute("type");
    }
}
