package saucedemo.stepLib.checks;

import saucedemo.pages.CheckoutCompletePage;
import utils.Eventually;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfirmationChecks {

    CheckoutCompletePage confirmation;

    public void headingShouldBe(String value) {
        Eventually.verify(() -> assertThat(confirmation.heading()).as("Confirmation heading").isEqualTo(value));
    }

    public void messageShouldBe(String value) {
        Eventually.verify(() -> assertThat(confirmation.message()).as("Confirmation message").isEqualTo(value));
    }

    public void shouldNotBeConfirmed() {
        Eventually.staysTrue(() -> assertThat(confirmation.isConfirmed()).as("Confirmation shown").isFalse());
    }

    public void receiptShouldBePdf() {
        Eventually.verify(() -> {
            assertThat(confirmation.receiptHeader()).as("File signature").isEqualTo("%PDF-");
            assertThat(confirmation.receiptFileName()).as("File name")
                    .matches("swag-labs-order-\\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}\\.pdf");
        });
    }
}
