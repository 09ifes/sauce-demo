package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

import java.util.List;

/** The validation banner shared by the login and checkout forms. */
public class ErrorBanner extends PageObject {

    @FindBy(css = "[data-test='error']")
    private WebElementFacade errorMessage;

    @FindBy(css = "[data-test='error-button']")
    private WebElementFacade dismissButton;

    @FindBy(css = "input.form_input.error")
    private WebElementFacade highlightedField;

    @FindBy(css = "input.form_input.error")
    private List<WebElementFacade> highlightedFields;

    public String message() {
        return errorMessage.getText();
    }

    public boolean isPresentOnPage() {
        return errorMessage.isCurrentlyVisible();
    }

    public int highlightedFieldCount() {
        return highlightedFields.size();
    }

    public boolean hasHighlightedField() {
        return highlightedField.isCurrentlyVisible();
    }

    public void dismiss() {
        dismissButton.waitUntilClickable().click();
    }
}
