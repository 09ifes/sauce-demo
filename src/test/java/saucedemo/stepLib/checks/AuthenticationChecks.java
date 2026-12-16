package saucedemo.stepLib.checks;

import common.AppPage;
import saucedemo.pages.BrowserSession;
import saucedemo.pages.ErrorBanner;
import saucedemo.pages.HeaderComponent;
import saucedemo.pages.LoginPage;
import utils.Eventually;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthenticationChecks {

    BrowserSession browser;
    HeaderComponent header;
    LoginPage loginPage;
    ErrorBanner banner;

    public void shouldBeLoggedIn() {
        Eventually.verify(() -> assertThat(header.title()).as("Page title after login").isEqualTo("Products"));
    }

    public void shouldShowLoginForm() {
        Eventually.verify(() -> assertThat(loginPage.isDisplayedToUser()).as("Login form shown").isTrue());
    }

    public void shouldNotSeeProtectedContent() {
        Eventually.verify(() -> assertThat(loginPage.isDisplayedToUser()).as("Login form shown").isTrue());
        Eventually.staysTrue(() -> assertThat(header.isPresentOnPage()).as("Store header shown").isFalse());
    }

    public void passwordShouldBeMasked() {
        assertThat(loginPage.passwordFieldType()).isEqualTo("password");
    }

    public void credentialsShouldBeEntered(String username, String password) {
        assertThat(loginPage.enteredCredentials()).as("Values entered").containsExactly(username, password);
    }

    public void accountShouldBeLoggedIn(String username) {
        Eventually.verify(() -> {
            assertThat(browser.path()).as("Path for %s", username).isEqualTo(AppPage.PRODUCTS.path());
            assertThat(header.title()).as("Title for %s", username).isEqualTo("Products");
        });
    }

    public void accountShouldBeLoggedOut(String username) {
        Eventually.verify(() -> assertThat(loginPage.isDisplayedToUser()).as("%s logged out", username).isTrue());
    }

    public void pageShouldBeBlocked(String name, String path) {
        Eventually.verify(() -> {
            assertThat(banner.message()).as("Error for %s", name).isEqualTo(
                    "Epic sadface: You can only access '" + path + "' when you are logged in.");
            assertThat(loginPage.isDisplayedToUser()).as("Login form shown for %s", name).isTrue();
            assertThat(header.isPresentOnPage()).as("Store header shown for %s", name).isFalse();
        });
    }

    public void attemptShouldBeRejected(String attempt, String error) {
        Eventually.verify(() -> {
            assertThat(banner.message()).as("Error when %s", attempt).isEqualTo(error);
            assertThat(banner.highlightedFieldCount()).as("Highlighted fields when %s", attempt).isEqualTo(2);
            assertThat(browser.path()).as("Path when %s", attempt).isEqualTo(AppPage.LOGIN.path());
        });
    }
}
