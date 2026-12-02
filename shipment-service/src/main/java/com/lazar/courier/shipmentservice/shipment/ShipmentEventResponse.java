package com.lazar.courier.shipmentservice.shipment;

import java.time.Instant;

public record ShipmentEventResponse(
        ShipmentStatus status,
        String description,
        Instant occurredAt
) {
    public static ShipmentEventResponse from(ShipmentEvent event) {
        return new ShipmentEventResponse(event.getStatus(), event.getDescription(), event.getOccurredAt());
    }
}