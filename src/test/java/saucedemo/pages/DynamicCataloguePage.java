package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

import java.util.List;

public class DynamicCataloguePage extends PageObject {

    @FindBy(css = "[data-test='dynamic-catalog-spinner']")
    private WebElementFacade spinner;

    @FindBy(css = "[data-test^='spinner-item-'][data-test$='-name']")
    private List<WebElementFacade> spinnerProductNames;

    @FindBy(css = "[data-test='dynamic-catalog-slider-item-name']")
    private WebElementFacade currentSlideName;

    @FindBy(css = "button.dynamic_catalog_slider_dot")
    private List<WebElementFacade> slideButtons;

    @FindBy(css = ".dynamic_catalog_lazy_load_container")
    private WebElementFacade lazyLoadContainer;

    @FindBy(css = ".dynamic_catalog_lazy_load_container > .dynamic_catalog_card")
    private List<WebElementFacade> lazyLoadedCards;

    public boolean spinnerIsShown() {
        return spinner.isCurrentlyVisible();
    }

    public List<String> spinnerProducts() {
        return spinnerProductNames.stream().map(WebElementFacade::getText).toList();
    }

    public void selectSlide(String product) {
        currentSlideName.waitUntilVisible();
        slideButtons.stream()
                .filter(button -> ("Show " + product).equals(button.getAttribute("aria-label")))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No slide for: " + product))
                .waitUntilClickable()
                .click();
    }

    public String currentSlide() {
        return currentSlideName.getText();
    }

    public int lazyCardCount() {
        return lazyLoadedCards.size();
    }

    public void scrollToEnd() {
        lazyLoadContainer.waitUntilVisible();
        evaluateJavascript("window.scrollTo(0, document.body.scrollHeight);");
    }
}
