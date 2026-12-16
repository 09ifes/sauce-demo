package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

public class CheckoutCompletePage extends PageObject {

    // The receipt is built in the browser, so intercept it there instead of writing to the Downloads folder.
    private static final String CAPTURE_DOWNLOAD = """
            window.capturedReceipt = {};
            const createUrl = URL.createObjectURL.bind(URL);
            URL.createObjectURL = blob => {
                blob.slice(0, 5).text().then(header => window.capturedReceipt.header = header);
                return createUrl(blob);
            };
            const click = HTMLAnchorElement.prototype.click;
            HTMLAnchorElement.prototype.click = function () {
                if (this.download) { window.capturedReceipt.fileName = this.download; return; }
                return click.call(this);
            };
            """;

    @FindBy(css = "[data-test='complete-header']")
    private WebElementFacade confirmationHeading;

    @FindBy(css = "[data-test='complete-text']")
    private WebElementFacade confirmationMessage;

    @FindBy(css = "[data-test='back-to-products']")
    private WebElementFacade backHomeButton;

    @FindBy(css = "[data-test='generate-pdf-order']")
    private WebElementFacade receiptButton;

    public String heading() {
        return confirmationHeading.getText();
    }

    public boolean isConfirmed() {
        return confirmationHeading.isCurrentlyVisible();
    }

    public String message() {
        return confirmationMessage.getText();
    }

    public void backHome() {
        confirmationHeading.waitUntilVisible(); // product details has an identical button
        backHomeButton.waitUntilClickable().click();
    }

    public void generateReceipt() {
        receiptButton.waitUntilVisible();
        evaluateJavascript(CAPTURE_DOWNLOAD);
        receiptButton.waitUntilClickable().click();
    }

    public String receiptHeader() {
        return (String) evaluateJavascript("return window.capturedReceipt?.header ?? '';");
    }

    public String receiptFileName() {
        return (String) evaluateJavascript("return window.capturedReceipt?.fileName ?? '';");
    }
}
