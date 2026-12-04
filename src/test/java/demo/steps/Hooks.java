package demo.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.restassured.RestAssured;

public class Hooks {

    @Before("@api")
    public void apiSetup() {
        ApiContext.reset();
    }

    @After("@api")
    public void apiCleanup() {
        // Remove any booking a scenario left behind.
        if (ApiContext.bookingId != null && ApiContext.token != null) {
            RestAssured.given()
                    .baseUri(BookingSteps.BOOKER)
                    .header("Cookie", "token=" + ApiContext.token)
                    .delete("/booking/" + ApiContext.bookingId);
        }
    }

    @After("@ui")
    public void uiTeardown() {
        UiSteps.quit();
    }
}
