package demo.steps;

import io.restassured.response.Response;

/** State shared between steps of one scenario (reset before each API scenario in Hooks). */
public class ApiContext {
    public static String token;
    public static Response lastResponse;
    public static Integer bookingId;

    public static void reset() {
        lastResponse = null;
        bookingId = null;
    }
}
