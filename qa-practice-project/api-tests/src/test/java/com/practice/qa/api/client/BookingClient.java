package com.practice.qa.api.client;

import com.practice.qa.api.dto.BookingDto;
import com.practice.qa.api.dto.CreatedBookingDto;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class BookingClient {

    private static final String BOOKING_PATH = "/booking";

    /**
     * Creates a new booking.
     *
     * @param booking the booking payload
     * @return the created booking with its assigned ID
     */
    public CreatedBookingDto createBooking(BookingDto booking) {
        return RestAssured.given()
            .contentType(ContentType.JSON)
            .accept("application/json")
            .body(booking)
            .post(BOOKING_PATH)
            .then()
            .statusCode(200)
            .extract()
            .as(CreatedBookingDto.class);
    }

    /**
     * Retrieves a booking by ID.
     *
     * @param bookingId the booking ID
     * @return the booking details
     */
    public BookingDto getBooking(int bookingId) {
        return RestAssured.given()
            .accept("application/json")
            .get(BOOKING_PATH + "/" + bookingId)
            .then()
            .statusCode(200)
            .extract()
            .as(BookingDto.class);
    }

    /**
     * Deletes a booking by ID. Requires a valid auth token.
     * Returns 201 Created on success, 403 Forbidden if token is invalid,
     * 404 Not Found if the booking does not exist.
     *
     * @param bookingId the booking ID to delete
     * @param token     the auth token from {@link AuthClient#generateToken()}
     * @return the raw response
     */
    public Response deleteBooking(int bookingId, String token) {
        return RestAssured.given()
            .cookie("token", token)
            .delete(BOOKING_PATH + "/" + bookingId)
            .then()
            .extract()
            .response();
    }

    /**
     * Performs a raw GET on a booking ID without asserting status code.
     * Use this to verify a deleted booking returns 404.
     *
     * @param bookingId the booking ID
     * @return the raw response
     */
    public Response getBookingRaw(int bookingId) {
        return RestAssured.given()
            .accept("application/json")
            .get(BOOKING_PATH + "/" + bookingId)
            .then()
            .extract()
            .response();
    }
}
