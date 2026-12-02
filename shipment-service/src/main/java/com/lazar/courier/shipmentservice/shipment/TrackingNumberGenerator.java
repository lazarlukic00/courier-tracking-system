package com.lazar.courier.shipmentservice.shipment;

import org.springframework.stereotype.Component;

import java.time.Year;

@Component
public class TrackingNumberGenerator {

    private final ShipmentRepository shipmentRepository;

    public TrackingNumberGenerator(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public String next() {
        long sequence = shipmentRepository.nextTrackingNumberSequence();
        return String.format("CT-%d-%06d", Year.now().getValue(), sequence);
    }
}