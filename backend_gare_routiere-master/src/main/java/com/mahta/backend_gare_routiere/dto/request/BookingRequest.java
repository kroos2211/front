package com.mahta.backend_gare_routiere.dto.request;

import lombok.Data;

@Data
public class BookingRequest {

    private Long tripId;

    private String category;

    private String seatNumber;

    private boolean hasBagage;

    private boolean prioritySeat;

    private String promoCode;

    private String tariffCategory;
    private String seatType;


    private boolean baby;


}