package saucedemo;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"saucedemo.steps", "common"},
        plugin = {"pretty"},
        tags = "not @known-defect"
)
public class RunAllTests {
}
