package saucedemo.stepLib.checks;

import saucedemo.pages.CartPage;
import saucedemo.pages.HeaderComponent;
import saucedemo.pages.InventoryPage;
import saucedemo.pages.ProductDetailsPage;
import saucedemo.pages.ProductRow;
import utils.Eventually;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CartChecks {

    InventoryPage inventory;
    ProductDetailsPage details;
    CartPage cart;
    HeaderComponent header;

    public void badgeShouldShow(int count) {
        Eventually.verify(() -> {
            assertThat(header.isPresentOnPage()).as("Cart icon shown").isTrue();
            assertThat(header.cartCount()).as("Cart badge").isEqualTo(count);
        });
    }

    public void badgeShouldShow(int count, String product) {
        Eventually.verify(() -> assertThat(header.cartCount()).as("Cart badge while checking %s", product).isEqualTo(count));
    }

    public void buttonShouldBe(String product, String label) {
        Eventually.verify(() -> assertThat(inventory.buttonFor(product)).as("Button for %s", product).isEqualTo(label));
    }

    public void allButtonsShouldBe(String label) {
        Eventually.verify(() -> assertThat(inventory.allButtons()).as("Product buttons").isNotEmpty().containsOnly(label));
    }

    public void detailsShouldOfferRemove() {
        Eventually.verify(() -> assertThat(details.offersRemove()).as("Remove offered").isTrue());
    }

    public void detailsShouldOfferAdd() {
        Eventually.verify(() -> assertThat(details.offersAddToCart()).as("Add to cart offered").isTrue());
    }

    public void shouldNotContain(String product) {
        Eventually.verify(() -> assertThat(cart.names()).as("Cart contents").doesNotContain(product));
    }

    public void shouldContain(List<String> products) {
        Eventually.verify(() -> {
            assertThat(header.title()).as("Page title").isEqualTo("Your Cart");
            assertThat(cart.names()).as("Cart contents").isEqualTo(products);
        });
    }

    public void shouldBeEmpty() {
        Eventually.verify(() -> {
            assertThat(header.title()).as("Page title").isEqualTo("Your Cart");
            assertThat(cart.hasItems()).as("Cart has items").isFalse();
        });
    }

    public void shouldMatch(List<ProductRow> expected) {
        Eventually.verify(() -> assertThat(cart.rows()).containsExactlyElementsOf(expected));
    }

    public void quantitiesShouldBeOne(int lines) {
        Eventually.verify(() -> assertThat(cart.quantities()).as("Quantities").hasSize(lines).containsOnly("1"));
    }
}
