package saucedemo.stepLib.checks;

import common.AppPage;
import saucedemo.pages.BrowserSession;
import saucedemo.pages.HeaderComponent;
import utils.Eventually;

import static org.assertj.core.api.Assertions.assertThat;

public class NavigationChecks {

    BrowserSession browser;
    HeaderComponent header;

    public void shouldBeOn(AppPage page) {
        Eventually.verify(() -> assertThat(browser.path()).as("Current path").isEqualTo(page.path()));
    }

    public void shouldRemainOn(AppPage page) {
        Eventually.staysTrue(() -> assertThat(browser.path()).as("Current path").isEqualTo(page.path()));
    }

    public void shouldSeeTitle(String title) {
        Eventually.verify(() -> assertThat(header.title()).as("Page title").isEqualTo(title));
    }
}
