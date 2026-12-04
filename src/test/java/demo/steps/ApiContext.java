package demo.steps;

import io.restassured.response.Response;

/** State shared between the steps of ONE scenario. Cucumber's PicoContainer creates a new instance per scenario, so parallel runs do not interfere. */
public class ApiContext {
    public String token;
    public Response lastResponse;
    public Integer bookingId;
}
