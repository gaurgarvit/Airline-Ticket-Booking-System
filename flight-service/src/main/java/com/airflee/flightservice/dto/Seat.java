package com.airflee.flightservice.dto;

import lombok.Data;

@Data
public class Seat {

    private Long seatId;
    private Long flightId;
    private String seatNumber;
    private String seatClass;
    private String status;
}