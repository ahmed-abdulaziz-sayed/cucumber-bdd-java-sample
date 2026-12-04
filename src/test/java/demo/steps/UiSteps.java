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

    @When("I log out")
    public void logout() {
        ui.driver.findElement(By.id("react-burger-menu-btn")).click();
        ui.wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();
    }

    @Then("I see the login page")
    public void seeLoginPage() {
        assertThat(ui.wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button"))).isDisplayed(),
                is(true));
    }

    @When("I open the product list directly")
    public void openProductListDirectly() {
        ui.start();
        ui.driver.get("https://www.saucedemo.com/inventory.html");
    }

    @When("I add {string} to the cart")
    public void addToCart(String product) {
        String slug = product.toLowerCase().replace(" ", "-");
        By add = By.cssSelector("[data-test='add-to-cart-" + slug + "']");
        ui.wait.until(ExpectedConditions.elementToBeClickable(add)).click();
    }

    @Then("the cart badge shows {int}")
    public void cartBadgeShows(int count) {
        String text = ui.wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='shopping-cart-badge']"))).getText();
        assertThat(text, is(String.valueOf(count)));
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
