package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;

public class MenuComponent extends PageObject {

    @FindBy(css = ".bm-menu-wrap")
    private WebElementFacade menuPanel;

    @FindBy(id = "react-burger-menu-btn")
    private WebElementFacade openMenuButton;

    @FindBy(id = "react-burger-cross-btn")
    private WebElementFacade closeMenuButton;

    @FindBy(css = "[data-test='inventory-sidebar-link']")
    private WebElementFacade allItemsLink;

    @FindBy(css = "[data-test='logout-sidebar-link']")
    private WebElementFacade logoutLink;

    @FindBy(css = "[data-test='reset-sidebar-link']")
    private WebElementFacade resetAppStateLink;

    @FindBy(css = "[data-test='dynamic-catalog-sidebar-link']")
    private WebElementFacade dynamicCatalogueLink;

    @FindBy(css = "[data-test='dynamic-catalog-lazy-load-link']")
    private WebElementFacade lazyLoadLink;

    @FindBy(css = "[data-test='dynamic-catalog-spinner-link']")
    private WebElementFacade spinnerLink;

    @FindBy(css = "[data-test='dynamic-catalog-slider-link']")
    private WebElementFacade sliderLink;

    private void openMenu() {
        openMenuButton.waitUntilClickable().click();
        menuPanel.waitUntilVisible();
        // No built-in wait covers motion: a click during the slide-in would land on a moving target.
        waitForCondition().until(driver -> menuPanel.getLocation().getX() == 0);
    }

    public void logOut() {
        openMenu();
        logoutLink.waitUntilClickable().click();
    }

    public void resetAppState() {
        openMenu();
        resetAppStateLink.waitUntilClickable().click();
        closeMenuButton.waitUntilClickable().click();
        menuPanel.waitUntilNotVisible();
    }

    public void showAllItems() {
        openMenu();
        allItemsLink.waitUntilClickable().click();
    }

    public void openDynamicCatalogue(String view) {
        openMenu();
        dynamicCatalogueLink.waitUntilClickable().click();
        switch (view) {
            case "Lazy Load" -> lazyLoadLink.waitUntilClickable().click();
            case "Spinner" -> spinnerLink.waitUntilClickable().click();
            case "Slider" -> sliderLink.waitUntilClickable().click();
            default -> throw new IllegalArgumentException("Unknown catalogue: " + view);
        }
    }
}
