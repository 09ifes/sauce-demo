package saucedemo.stepLib.checks;

import common.AppPage;
import saucedemo.pages.BrowserSession;
import saucedemo.pages.CheckoutInformationPage;
import saucedemo.pages.CheckoutOverviewPage;
import saucedemo.pages.ErrorBanner;
import saucedemo.pages.HeaderComponent;
import utils.Eventually;
import utils.TestData.Customer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutChecks {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    BrowserSession browser;
    HeaderComponent header;
    CheckoutInformationPage information;
    CheckoutOverviewPage overview;
    ErrorBanner banner;

    public void shouldReach(AppPage page) {
        Eventually.verify(() -> assertThat(browser.path()).as("Current path").isEqualTo(page.path()));
    }

    public void informationShouldBeEntered(Customer customer) {
        assertThat(information.enteredCustomer()).as("Values entered").isEqualTo(customer);
    }

    public void customerShouldBeRejected(String attempt, String error) {
        Eventually.verify(() -> {
            assertThat(banner.message()).as("Error when %s", attempt).isEqualTo(error);
            assertThat(banner.highlightedFieldCount()).as("Highlighted fields when %s", attempt).isEqualTo(3);
            assertThat(browser.path()).as("Path when %s", attempt).isEqualTo(AppPage.CHECKOUT_INFORMATION.path());
        });
    }

    public void customerShouldBeAccepted(String attempt) {
        Eventually.verify(() -> assertThat(browser.path()).as("Path with %s", attempt).isEqualTo(AppPage.CHECKOUT_OVERVIEW.path()));
    }

    public void productTotalsShouldBe(String product, String itemTotal, String tax, String total) {
        Eventually.verify(() -> {
            assertThat(overview.itemTotal()).as("Item total for %s", product).isEqualTo("Item total: " + itemTotal);
            assertThat(overview.tax()).as("Tax for %s", product).isEqualTo("Tax: " + tax);
            assertThat(overview.total()).as("Total for %s", product).isEqualTo("Total: " + total);
        });
    }

    public void shouldList(List<String> products) {
        Eventually.verify(() -> {
            assertThat(header.title()).as("Page title").isEqualTo("Checkout: Overview");
            assertThat(overview.names()).as("Overview items").isEqualTo(products);
        });
    }

    public void totalsShouldBe(String itemTotal, String tax, String total) {
        Eventually.verify(() -> {
            assertThat(overview.itemTotal()).as("Item total").isEqualTo("Item total: " + itemTotal);
            assertThat(overview.tax()).as("Tax").isEqualTo("Tax: " + tax);
            assertThat(overview.total()).as("Total").isEqualTo("Total: " + total);
        });
    }

    public void totalsShouldReconcile() {
        Eventually.verify(() -> {
            List<String> prices = overview.prices();
            assertThat(prices).as("Line prices").isNotEmpty();

            BigDecimal subtotal = prices.stream().map(CheckoutChecks::amountIn).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal tax = taxOn(subtotal);

            assertThat(amountIn(overview.itemTotal())).as("Sum of lines").isEqualByComparingTo(subtotal);
            assertThat(amountIn(overview.tax())).as("8% tax").isEqualByComparingTo(tax);
            assertThat(amountIn(overview.total())).as("Grand total").isEqualByComparingTo(subtotal.add(tax));
        });
    }

    public void itemTotalShouldDisplay(String amount) {
        Eventually.verify(() -> assertThat(overview.itemTotal()).as("Item total").isEqualTo("Item total: " + amount));
    }

    public void paymentShouldBe(String value) {
        Eventually.verify(() -> assertThat(overview.payment()).as("Payment").isEqualTo(value));
    }

    public void shippingShouldBe(String value) {
        Eventually.verify(() -> assertThat(overview.shipping()).as("Shipping").isEqualTo(value));
    }

    // BigDecimal, because floating point can't represent money exactly.
    private static BigDecimal amountIn(String displayed) {
        return new BigDecimal(displayed.substring(displayed.indexOf('$') + 1).trim());
    }

    private static BigDecimal taxOn(BigDecimal amount) {
        return amount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
