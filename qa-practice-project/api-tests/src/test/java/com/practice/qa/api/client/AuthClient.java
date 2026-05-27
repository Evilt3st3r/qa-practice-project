package com.practice.qa.api.client;

import com.practice.qa.api.dto.TokenRequestDto;
import com.practice.qa.api.dto.TokenResponseDto;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;

public class AuthClient {

    private static final String AUTH_PATH = "/auth";

    /**
     * Generates an auth token using the default admin credentials.
     *
     * @return token string
     */
    public String generateToken() {
        TokenRequestDto request = TokenRequestDto.builder()
            .username("admin")
            .password("password123")
            .build();

        return RestAssured.given()
            .contentType(ContentType.JSON)
            .body(request)
            .post(AUTH_PATH)
            .then()
            .statusCode(200)
            .extract()
            .as(TokenResponseDto.class)
            .getToken();
    }
}
