package demo.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BookingSteps {

    private final ApiContext ctx;

    public BookingSteps(ApiContext ctx) {
        this.ctx = ctx;
    }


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
        ctx.token = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json")
                .body(Map.of("username", "admin", "password", "password123"))
                .post("/auth").then().statusCode(200)
                .extract().path("token");
    }

    @When("I create a booking for {string} {string} with a total price of {int}")
    public void createBooking(String first, String last, int price) {
        ctx.lastResponse = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json").header("Accept", "application/json")
                .body(bookingBody(first, last, price))
                .post("/booking");
        if (ctx.lastResponse.statusCode() == 200) {
            ctx.bookingId = ctx.lastResponse.path("bookingid");
        }
    }

    @Given("a booking exists for {string} {string} with a total price of {int}")
    public void bookingExists(String first, String last, int price) {
        createBooking(first, last, price);
        assertThat(ctx.lastResponse.statusCode(), is(200));
    }

    @When("I change its last name to {string}")
    public void changeLastName(String last) {
        ctx.lastResponse = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json").header("Accept", "application/json")
                .header("Cookie", "token=" + ctx.token)
                .body(Map.of("lastname", last))
                .patch("/booking/" + ctx.bookingId);
    }

    @When("I delete the booking")
    public void deleteBooking() {
        ctx.lastResponse = RestAssured.given()
                .baseUri(BOOKER)
                .header("Cookie", "token=" + ctx.token)
                .delete("/booking/" + ctx.bookingId);
    }

    @Then("the response status is {int}")
    public void statusIs(int status) {
        assertThat(ctx.lastResponse.statusCode(), is(status));
    }

    @Then("I can fetch the booking and its first name is {string}")
    public void fetchFirstName(String expected) {
        RestAssured.given().baseUri(BOOKER).header("Accept", "application/json")
                .get("/booking/" + ctx.bookingId)
                .then().statusCode(200).body("firstname", equalTo(expected));
    }

    @Then("I can fetch the booking and its last name is {string}")
    public void fetchLastName(String expected) {
        RestAssured.given().baseUri(BOOKER).header("Accept", "application/json")
                .get("/booking/" + ctx.bookingId)
                .then().statusCode(200).body("lastname", equalTo(expected));
    }

    @Then("fetching the booking returns status {int}")
    public void fetchReturns(int status) {
        RestAssured.given().baseUri(BOOKER)
                .get("/booking/" + ctx.bookingId)
                .then().statusCode(status);
    }

    @When("I replace the booking with {string} {string} at a total price of {int}")
    public void replaceBooking(String first, String last, int price) {
        ctx.lastResponse = RestAssured.given()
                .baseUri(BOOKER).header("Content-Type", "application/json").header("Accept", "application/json")
                .header("Cookie", "token=" + ctx.token)
                .body(bookingBody(first, last, price))
                .put("/booking/" + ctx.bookingId);
        if (ctx.lastResponse.statusCode() == 200) {
            ctx.bookingId = ctx.lastResponse.path("bookingid") == null
                    ? ctx.bookingId
                    : ctx.lastResponse.path("bookingid");
        }
    }

    @When("I try to delete the booking without a token")
    public void deleteWithoutToken() {
        ctx.lastResponse = RestAssured.given()
                .baseUri(BOOKER)
                .delete("/booking/" + ctx.bookingId);
    }

    @When("I request booking {int}")
    public void requestBooking(int id) {
        ctx.lastResponse = RestAssured.given().baseUri(BOOKER).header("Accept", "application/json")
                .get("/booking/" + id);
    }

    @Then("the booking's total price is {int}")
    public void totalPriceIs(int price) {
        RestAssured.given().baseUri(BOOKER).header("Accept", "application/json")
                .get("/booking/" + ctx.bookingId)
                .then().statusCode(200).body("totalprice", equalTo(price));
    }

    @Then("the post has a non-empty body")
    public void postHasBody() {
        assertThat(ctx.lastResponse.path("body"), is(not(emptyOrNullString())));
    }

    @When("I request the comments of post {int}")
    public void requestComments(int postId) {
        ctx.lastResponse = RestAssured.given().baseUri(POSTS).queryParam("postId", postId).get("/comments");
    }

    @Then("there are {int} comments")
    public void commentCount(int expected) {
        assertThat(ctx.lastResponse.path("size()"), is(expected));
    }

    @When("I request all users")
    public void requestUsers() {
        ctx.lastResponse = RestAssured.given().baseUri(POSTS).get("/users");
    }

    @Then("there are {int} users")
    public void userCount(int expected) {
        assertThat(ctx.lastResponse.path("size()"), is(expected));
    }

    @When("I request post {int}")
    public void requestPost(int id) {
        ctx.lastResponse = RestAssured.given().baseUri(POSTS).get("/posts/" + id);
    }

    @Then("the post has a non-empty title")
    public void postHasTitle() {
        assertThat(ctx.lastResponse.path("title"), is(not(emptyOrNullString())));
    }
}
