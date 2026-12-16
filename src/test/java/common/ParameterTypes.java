package common;

import io.cucumber.java.ParameterType;

public class ParameterTypes {

    @ParameterType("login|products|product details|cart|checkout information|checkout overview|order confirmation"
            + "|lazy load catalogue|spinner catalogue|slider catalogue")
    public AppPage appPage(String label) {
        return AppPage.named(label);
    }
}
