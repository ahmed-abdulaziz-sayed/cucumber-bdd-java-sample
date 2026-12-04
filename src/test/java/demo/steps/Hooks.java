package demo.steps;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    private final ApiContext api;
    private final UiContext ui;

    public Hooks(ApiContext api, UiContext ui) {
        this.api = api;
        this.ui = ui;
    }

    /** On failure: attach the last API response, or a browser screenshot, to the report. */
    @After(order = 20)
    public void captureEvidence(Scenario scenario) throws IOException {
        if (!scenario.isFailed()) {
            return;
        }
        if (api.lastResponse != null) {
            String dump = "HTTP " + api.lastResponse.statusCode() + "\n" + api.lastResponse.asPrettyString();
            scenario.attach(dump, "text/plain", "last API response");
        }
        if (ui.driver != null) {
            byte[] png = ((TakesScreenshot) ui.driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", "screenshot on failure");
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Files.write(dir.resolve(scenario.getName().replaceAll("[^A-Za-z0-9]+", "_") + ".png"), png);
        }
    }

    @After(value = "@api", order = 10)
    public void apiCleanup() {
        // Remove any booking a scenario left behind.
        if (api.bookingId != null && api.token != null) {
            RestAssured.given()
                    .baseUri(BookingSteps.BOOKER)
                    .header("Cookie", "token=" + api.token)
                    .delete("/booking/" + api.bookingId);
        }
    }

    @After(value = "@ui", order = 10)
    public void uiTeardown() {
        ui.quit();
    }
}
