package saucedemo.stepLib.checks;

import saucedemo.pages.DynamicCataloguePage;
import saucedemo.pages.InventoryPage;
import saucedemo.pages.ProductDetailsPage;
import saucedemo.pages.ProductRow;
import utils.Eventually;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CatalogueChecks {

    InventoryPage inventory;
    ProductDetailsPage details;
    DynamicCataloguePage dynamicCatalogue;

    public void shouldListCount(int count) {
        Eventually.verify(() -> assertThat(inventory.names()).as("Products listed").hasSize(count));
    }

    public void shouldBeSortedBy(String option) {
        Eventually.verify(() -> assertThat(inventory.activeSort()).as("Active sort").isEqualTo(option));
    }

    public void namesShouldBe(List<String> expected) {
        Eventually.verify(() -> assertThat(inventory.names()).as("Product order").isEqualTo(expected));
    }

    public void pricesShouldBe(List<String> expected) {
        Eventually.verify(() -> assertThat(inventory.prices()).as("Price order").isEqualTo(expected));
    }

    public void detailsShouldBeFor(String name) {
        Eventually.verify(() -> assertThat(details.name()).as("Product shown").isEqualTo(name));
    }

    public void shouldNotBePurchasable() {
        assertThat(details.offersAddToCart()).as("Add to cart offered").isFalse();
    }

    public void shouldMatch(List<ProductRow> expected) {
        Eventually.verify(() -> assertThat(inventory.rows()).containsExactlyInAnyOrderElementsOf(expected));
    }

    public void shouldShowImage(String product, String fileName) {
        Eventually.verify(() -> {
            assertThat(inventory.imageSource(product)).as("Image source for %s", product).contains(fileName);
            assertThat(inventory.imageHasLoaded(product)).as("Image loaded for %s", product).isTrue();
        });
    }

    public void detailsShouldMatch(ProductRow product) {
        Eventually.verify(() -> {
            assertThat(details.name()).as("Details name for %s", product.name()).isEqualTo(product.name());
            assertThat(details.price()).as("Details price for %s", product.name()).isEqualTo(product.price());
            assertThat(details.description()).as("Details description for %s", product.name()).isEqualTo(product.description());
        });
    }

    public void idShouldShow(String idCase, String product) {
        Eventually.verify(() -> assertThat(details.name()).as("ID that is %s", idCase).isEqualTo(product));
    }

    public void spinnerShouldLoad(int count) {
        Eventually.verify(() -> {
            assertThat(dynamicCatalogue.spinnerIsShown()).as("Spinner still shown").isFalse();
            assertThat(dynamicCatalogue.spinnerProducts()).as("Products loaded").hasSize(count);
        });
    }

    public void slideShouldBe(String product) {
        Eventually.verify(() -> assertThat(dynamicCatalogue.currentSlide()).as("Current slide").isEqualTo(product));
    }

    public void shouldLazyLoadMoreThan(int count) {
        Eventually.verify(() -> assertThat(dynamicCatalogue.lazyCardCount()).as("Cards loaded").isGreaterThan(count));
    }
}
