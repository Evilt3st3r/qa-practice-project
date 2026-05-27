package com.practice.qa.api.tests;

import com.practice.qa.api.base.ApiTestBase;
import com.practice.qa.api.client.AuthClient;
import com.practice.qa.api.client.BookingClient;
import com.practice.qa.api.dto.BookingDatesDto;
import com.practice.qa.api.dto.BookingDto;
import com.practice.qa.api.dto.CreatedBookingDto;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BookingLifecycleTest extends ApiTestBase {

    private AuthClient authClient;
    private BookingClient bookingClient;
    private SoftAssertions softly;

    @BeforeEach
    void setUp() {
        authClient = new AuthClient();
        bookingClient = new BookingClient();
        softly = new SoftAssertions();
    }

    @Test
    @Description("POST /booking creates a new booking and returns the assigned booking ID and full booking details")
    void createBookingReturnsAssignedId() {
        BookingDto booking = buildBooking("James", "Brown", 150, true, "2025-09-01", "2025-09-05", "Breakfast");

        CreatedBookingDto created = createBooking(booking);

        softly.assertThat(created.getBookingid())
            .as("booking ID should be a positive integer")
            .isPositive();
        softly.assertThat(created.getBooking().getFirstname())
            .as("firstname should match request")
            .isEqualTo("James");
        softly.assertThat(created.getBooking().getLastname())
            .as("lastname should match request")
            .isEqualTo("Brown");
        softly.assertThat(created.getBooking().getTotalprice())
            .as("totalprice should match request")
            .isEqualTo(150);
        softly.assertThat(created.getBooking().isDepositpaid())
            .as("depositpaid should match request")
            .isTrue();
        softly.assertThat(created.getBooking().getBookingdates().getCheckin())
            .as("checkin date should match request")
            .isEqualTo("2025-09-01");
        softly.assertThat(created.getBooking().getBookingdates().getCheckout())
            .as("checkout date should match request")
            .isEqualTo("2025-09-05");
        softly.assertThat(created.getBooking().getAdditionalneeds())
            .as("additionalneeds should match request")
            .isEqualTo("Breakfast");
        softly.assertAll();
    }

    @Test
    @Description("GET /booking/{id} returns the booking details for an existing booking ID")
    void getBookingReturnsSavedDetails() {
        BookingDto booking = buildBooking("Sara", "Connor", 200, false, "2025-10-10", "2025-10-14", "Late checkout");
        int bookingId = createBooking(booking).getBookingid();

        BookingDto fetched = fetchBooking(bookingId);

        softly.assertThat(fetched.getFirstname())
            .as("firstname should match saved value")
            .isEqualTo("Sara");
        softly.assertThat(fetched.getLastname())
            .as("lastname should match saved value")
            .isEqualTo("Connor");
        softly.assertThat(fetched.getTotalprice())
            .as("totalprice should match saved value")
            .isEqualTo(200);
        softly.assertThat(fetched.isDepositpaid())
            .as("depositpaid should match saved value")
            .isFalse();
        softly.assertThat(fetched.getBookingdates().getCheckin())
            .as("checkin should match saved value")
            .isEqualTo("2025-10-10");
        softly.assertThat(fetched.getBookingdates().getCheckout())
            .as("checkout should match saved value")
            .isEqualTo("2025-10-14");
        softly.assertThat(fetched.getAdditionalneeds())
            .as("additionalneeds should match saved value")
            .isEqualTo("Late checkout");
        softly.assertAll();
    }

    @Test
    @Description("DELETE /booking/{id} with a valid auth token removes the booking; subsequent GET returns 404")
    void deleteBookingReturnsNotFoundOnSubsequentGet() {
        String token = generateToken();
        int bookingId = createBooking(buildBooking("John", "Doe", 99, true, "2025-11-01", "2025-11-03", "None")).getBookingid();

        Response deleteResponse = deleteBooking(bookingId, token);

        softly.assertThat(deleteResponse.statusCode())
            .as("DELETE should return 201 Created")
            .isEqualTo(201);

        Response getAfterDelete = bookingClient.getBookingRaw(bookingId);

        softly.assertThat(getAfterDelete.statusCode())
            .as("GET after DELETE should return 404 Not Found")
            .isEqualTo(404);
        softly.assertAll();
    }

    @Test
    @Description("DELETE /booking/{id} without an auth token should be rejected — THIS TEST IS EXPECTED TO FAIL")
    void deleteBookingWithoutTokenIsRejected() {
        int bookingId = createBooking(buildBooking("Jane", "Doe", 50, false, "2025-12-01", "2025-12-03", "None")).getBookingid();

        // BUG: no token is provided — the API should return 403 Forbidden.
        // This test incorrectly expects 201, so it will fail.
        // Fix: provide a valid auth token from authClient.generateToken().
        Response deleteResponse = bookingClient.deleteBooking(bookingId, "");

        softly.assertThat(deleteResponse.statusCode())
            .as("DELETE without token should return 403 Forbidden")
            .isEqualTo(201);
        softly.assertAll();
    }

    @Step("Generate auth token")
    private String generateToken() {
        return authClient.generateToken();
    }

    @Step("Create booking for {firstname} {lastname}")
    private CreatedBookingDto createBooking(BookingDto booking) {
        return bookingClient.createBooking(booking);
    }

    @Step("Fetch booking with id {bookingId}")
    private BookingDto fetchBooking(int bookingId) {
        return bookingClient.getBooking(bookingId);
    }

    @Step("Delete booking with id {bookingId}")
    private Response deleteBooking(int bookingId, String token) {
        return bookingClient.deleteBooking(bookingId, token);
    }

    private BookingDto buildBooking(String firstname, String lastname, int price, boolean depositPaid,
                                    String checkin, String checkout, String additionalNeeds) {
        return BookingDto.builder()
            .firstname(firstname)
            .lastname(lastname)
            .totalprice(price)
            .depositpaid(depositPaid)
            .bookingdates(BookingDatesDto.builder()
                .checkin(checkin)
                .checkout(checkout)
                .build())
            .additionalneeds(additionalNeeds)
            .build();
    }
}
