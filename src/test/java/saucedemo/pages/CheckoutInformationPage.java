package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;
import utils.TestData.Customer;

public class CheckoutInformationPage extends PageObject {

    @FindBy(css = "[data-test='firstName']")
    private WebElementFacade firstNameField;

    @FindBy(css = "[data-test='lastName']")
    private WebElementFacade lastNameField;

    @FindBy(css = "[data-test='postalCode']")
    private WebElementFacade postalCodeField;

    @FindBy(css = "[data-test='continue']")
    private WebElementFacade continueButton;

    @FindBy(css = "[data-test='cancel']")
    private WebElementFacade cancelButton;

    public void enter(Customer customer) {
        firstNameField.waitUntilVisible().type(customer.firstName());
        lastNameField.waitUntilVisible().type(customer.lastName());
        postalCodeField.waitUntilVisible().type(customer.postalCode());
    }

    public Customer enteredCustomer() {
        return new Customer(firstNameField.getValue(), lastNameField.getValue(), postalCodeField.getValue());
    }

    public void clickContinue() {
        continueButton.waitUntilClickable().click();
    }

    public void cancel() {
        firstNameField.waitUntilVisible(); // the overview has an identical Cancel button
        cancelButton.waitUntilClickable().click();
    }
}
