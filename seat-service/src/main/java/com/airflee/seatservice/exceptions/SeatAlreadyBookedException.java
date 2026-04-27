package com.airflee.seatservice.exceptions;

public class SeatAlreadyBookedException extends RuntimeException {
    public SeatAlreadyBookedException(String msg) {
        super(msg);
    }
}
