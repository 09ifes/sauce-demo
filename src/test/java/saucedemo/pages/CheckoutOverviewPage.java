package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.WebElementFacade;

public class CheckoutOverviewPage extends ProductListPage {

    @FindBy(css = "[data-test='subtotal-label']")
    private WebElementFacade itemTotalLabel;

    @FindBy(css = "[data-test='tax-label']")
    private WebElementFacade taxLabel;

    @FindBy(css = "[data-test='total-label']")
    private WebElementFacade totalLabel;

    @FindBy(css = "[data-test='payment-info-value']")
    private WebElementFacade paymentInformation;

    @FindBy(css = "[data-test='shipping-info-value']")
    private WebElementFacade shippingInformation;

    @FindBy(css = "[data-test='finish']")
    private WebElementFacade finishButton;

    @FindBy(css = "[data-test='cancel']")
    private WebElementFacade cancelButton;

    @Override
    protected WebElementFacade uniqueElement() {
        return finishButton;
    }

    public String itemTotal() {
        return itemTotalLabel.getText();
    }

    public String tax() {
        return taxLabel.getText();
    }

    public String total() {
        return totalLabel.getText();
    }

    public String payment() {
        return paymentInformation.getText();
    }

    public String shipping() {
        return shippingInformation.getText();
    }

    public void finish() {
        finishButton.waitUntilClickable().click();
    }

    public void cancel() {
        waitUntilLoaded(); // customer information has an identical Cancel button
        cancelButton.waitUntilClickable().click();
    }
}
