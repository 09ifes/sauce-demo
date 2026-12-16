package saucedemo.stepLib.checks;

import saucedemo.pages.ErrorBanner;
import utils.Eventually;

import static org.assertj.core.api.Assertions.assertThat;

public class ErrorChecks {

    ErrorBanner banner;

    public void shouldRead(String message) {
        Eventually.verify(() -> assertThat(banner.message()).as("Error message").isEqualTo(message));
    }

    public void shouldBeClear() {
        Eventually.verify(() -> {
            assertThat(banner.isPresentOnPage()).as("Error banner shown").isFalse();
            assertThat(banner.hasHighlightedField()).as("Field highlighted").isFalse();
        });
    }
}
