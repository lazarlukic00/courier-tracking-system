package com.lazar.courier.shipmentservice.common;

public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}