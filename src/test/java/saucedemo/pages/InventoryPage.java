package saucedemo.pages;

import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.WebElementFacade;

import java.util.List;

public class InventoryPage extends ProductListPage {

    @FindBy(css = "[data-test='product-sort-container']")
    private WebElementFacade sortDropdown;

    @FindBy(css = "[data-test='active-option']")
    private WebElementFacade activeSortOption;

    @FindBy(css = "[data-test='inventory-item'] button")
    private List<WebElementFacade> cartButtons;

    @FindBy(css = "img.inventory_item_img")
    private List<WebElementFacade> productImages;

    @Override
    protected WebElementFacade uniqueElement() {
        return sortDropdown;
    }

    public void sortBy(String option) {
        sortDropdown.waitUntilClickable().selectByVisibleText(option);
    }

    public String activeSort() {
        return activeSortOption.getText();
    }

    public void clickCartButton(String product) {
        cartButtons.get(positionOf(product)).waitUntilClickable().click();
    }

    public String buttonFor(String product) {
        return cartButtons.get(positionOf(product)).getText();
    }

    public List<String> allButtons() {
        waitUntilLoaded();
        return cartButtons.stream().map(WebElementFacade::getText).toList();
    }

    public void openByName(String product) {
        productNames.get(positionOf(product)).waitUntilClickable().click();
    }

    public void openByImage(String product) {
        productImages.get(positionOf(product)).waitUntilClickable().click();
    }

    public String imageSource(String product) {
        return productImages.get(positionOf(product)).waitUntilVisible().getAttribute("src");
    }

    public boolean imageHasLoaded(String product) {
        // naturalWidth stays at 0 until an image has downloaded successfully.
        return Integer.parseInt(productImages.get(positionOf(product)).getAttribute("naturalWidth")) > 0;
    }
}
