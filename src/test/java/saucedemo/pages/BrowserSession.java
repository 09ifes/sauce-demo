package saucedemo.pages;

import common.AppPage;
import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;
import utils.Config;

import java.net.URI;

/** Browser-level actions that do not belong to a single page. */
public class BrowserSession extends PageObject {

    @FindBy(css = "#root > *")
    private WebElementFacade renderedApp;

    public void visit(AppPage page) {
        visit(page.path());
    }

    public void visit(String path) {
        openUrl(Config.baseUrl() + path);
        // Deep links bounce through a GitHub Pages 404 redirect before React renders.
        renderedApp.waitUntilVisible();
    }

    public void refreshPage() {
        getDriver().navigate().refresh();
        renderedApp.waitUntilVisible();
    }

    public void goBack() {
        getDriver().navigate().back();
        renderedApp.waitUntilVisible();
    }

    public String path() {
        String path = URI.create(getDriver().getCurrentUrl()).getPath();
        return path.isEmpty() ? "/" : path;
    }

    public void expireSession() {
        getDriver().manage().deleteCookieNamed("session-username");
    }
}
