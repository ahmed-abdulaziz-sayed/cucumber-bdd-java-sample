package demo.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

public class UiSteps {

    private final UiContext ui;

    public UiSteps(UiContext ui) {
        this.ui = ui;
    }

    @Given("I open the shop login page")
    public void openLogin() {
        ui.start();
        ui.driver.get("https://www.saucedemo.com");
        ui.wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
    }

    @When("I log in as {string} with password {string}")
    public void login(String user, String password) {
        ui.driver.findElement(By.id("user-name")).sendKeys(user);
        ui.driver.findElement(By.id("password")).sendKeys(password);
        ui.driver.findElement(By.id("login-button")).click();
    }

    @Then("I see the {string} page")
    public void seePage(String title) {
        String text = ui.wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='title']"))).getText();
        assertThat(text, is(title));
    }

    @Then("I see an error containing {string}")
    public void seeError(String fragment) {
        String text = ui.wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='error']"))).getText();
        assertThat(text.toLowerCase(), containsString(fragment.toLowerCase()));
    }
}
