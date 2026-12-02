package com.lazar.courier.shipmentservice.shipment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final TrackingNumberGenerator trackingNumberGenerator;

    public ShipmentService(ShipmentRepository shipmentRepository,
                           TrackingNumberGenerator trackingNumberGenerator) {
        this.shipmentRepository = shipmentRepository;
        this.trackingNumberGenerator = trackingNumberGenerator;
    }

    @Transactional
    public ShipmentResponse create(Long senderId, CreateShipmentRequest request) {
        Shipment shipment = new Shipment(
                trackingNumberGenerator.next(),
                senderId,
                request.recipientName().trim(),
                request.recipientPhone().trim(),
                request.recipientAddress().trim(),
                request.recipientLat(),
                request.recipientLng(),
                request.weightKg(),
                blankToNull(request.note())
        );

        shipmentRepository.save(shipment);

        return ShipmentResponse.from(shipment);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}