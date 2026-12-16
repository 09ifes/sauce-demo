package common;

import java.util.Arrays;

/** Every routable page in the application, by the name used in feature files. */
public enum AppPage {
    LOGIN("login", "/"),
    PRODUCTS("products", "/inventory.html"),
    PRODUCT_DETAILS("product details", "/inventory-item.html"),
    CART("cart", "/cart.html"),
    CHECKOUT_INFORMATION("checkout information", "/checkout-step-one.html"),
    CHECKOUT_OVERVIEW("checkout overview", "/checkout-step-two.html"),
    ORDER_CONFIRMATION("order confirmation", "/checkout-complete.html"),
    LAZY_LOAD_CATALOGUE("lazy load catalogue", "/dynamic-catalog-lazy-load.html"),
    SPINNER_CATALOGUE("spinner catalogue", "/dynamic-catalog-spinner.html"),
    SLIDER_CATALOGUE("slider catalogue", "/dynamic-catalog-slider.html");

    private final String label;
    private final String path;

    AppPage(String label, String path) {
        this.label = label;
        this.path = path;
    }

    public String path() {
        return path;
    }

    public static AppPage named(String label) {
        return Arrays.stream(values())
                .filter(page -> page.label.equals(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown page: " + label));
    }

    @Override
    public String toString() {
        return label;
    }
}
