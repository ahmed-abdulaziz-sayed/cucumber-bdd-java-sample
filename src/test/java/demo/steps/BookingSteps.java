package demo.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BookingSteps {

    static final String BOOKER = "https://restful-booker.herokuapp.com";
    static final String POSTS = "https://jsonplaceholder.typicode.com";

    private Map<String, Object> bookingBody(String first, String last, int price) {
        return Map.of(
                "firstname", first,
                "lastname", last,
                "totalprice", price,
                "depositpaid", true,
                "additionalneeds", "Breakfast",
                "bookingdates", Map.of("checkin", "2027-01-10", "checkout", "2027-01-12"));
    }

    @Given("I am authenticated against the booking service")
    public void authenticate() {
        // Public demo credentials documented by restful-booker.
        ApiContext.token = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json")
                .body(Map.of("username", "admin", "password", "password123"))
                .post("/auth").then().statusCode(200)
                .extract().path("token");
    }

    @When("I create a booking for {string} {string} with a total price of {int}")
    public void createBooking(String first, String last, int price) {
        ApiContext.lastResponse = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json").header("Accept", "application/json")
                .body(bookingBody(first, last, price))
                .post("/booking");
        if (ApiContext.lastResponse.statusCode() == 200) {
            ApiContext.bookingId = ApiContext.lastResponse.path("bookingid");
        }
    }

    @Given("a booking exists for {string} {string} with a total price of {int}")
    public void bookingExists(String first, String last, int price) {
        createBooking(first, last, price);
        assertThat(ApiContext.lastResponse.statusCode(), is(200));
    }

    @When("I change its last name to {string}")
    public void changeLastName(String last) {
        ApiContext.lastResponse = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json").header("Accept", "application/json")
                .header("Cookie", "token=" + ApiContext.token)
                .body(Map.of("lastname", last))
                .patch("/booking/" + ApiContext.bookingId);
    }

    @When("I delete the booking")
    public void deleteBooking() {
        ApiContext.lastResponse = RestAssured.given()
                .baseUri(BOOKER)
                .header("Cookie", "token=" + ApiContext.token)
                .delete("/booking/" + ApiContext.bookingId);
    }

    @Then("the response status is {int}")
    public void statusIs(int status) {
        assertThat(ApiContext.lastResponse.statusCode(), is(status));
    }

    @Then("I can fetch the booking and its first name is {string}")
    public void fetchFirstName(String expected) {
        RestAssured.given().baseUri(BOOKER).header("Accept", "application/json")
                .get("/booking/" + ApiContext.bookingId)
                .then().statusCode(200).body("firstname", equalTo(expected));
    }

    @Then("I can fetch the booking and its last name is {string}")
    public void fetchLastName(String expected) {
        RestAssured.given().baseUri(BOOKER).header("Accept", "application/json")
                .get("/booking/" + ApiContext.bookingId)
                .then().statusCode(200).body("lastname", equalTo(expected));
    }

    @Then("fetching the booking returns status {int}")
    public void fetchReturns(int status) {
        RestAssured.given().baseUri(BOOKER)
                .get("/booking/" + ApiContext.bookingId)
                .then().statusCode(status);
    }

    @When("I request post {int}")
    public void requestPost(int id) {
        ApiContext.lastResponse = RestAssured.given().baseUri(POSTS).get("/posts/" + id);
    }

    @Then("the post has a non-empty title")
    public void postHasTitle() {
        assertThat(ApiContext.lastResponse.path("title"), is(not(emptyOrNullString())));
    }
}
