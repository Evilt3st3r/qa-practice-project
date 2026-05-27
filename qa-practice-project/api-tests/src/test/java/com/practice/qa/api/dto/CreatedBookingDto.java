package com.practice.qa.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreatedBookingDto {

    @JsonProperty("bookingid")
    private int bookingid;

    @JsonProperty("booking")
    private BookingDto booking;
}
