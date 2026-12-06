package com.lazar.courier.shipmentservice.shipment;

import com.lazar.courier.shipmentservice.common.BadRequestException;
import com.lazar.courier.shipmentservice.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class ShipmentService {

    private static final ZoneId APP_ZONE = ZoneId.of("Europe/Belgrade");
    private static final Instant BEGINNING = Instant.EPOCH;
    private static final Instant FAR_FUTURE = Instant.parse("3000-01-01T00:00:00Z");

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

    @Transactional(readOnly = true)
    public List<ShipmentSummaryResponse> findSenderShipments(Long senderId, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("'from' must not be after 'to'");
        }

        Instant start = (from != null) ? from.atStartOfDay(APP_ZONE).toInstant() : BEGINNING;
        Instant end = (to != null) ? to.plusDays(1).atStartOfDay(APP_ZONE).toInstant() : FAR_FUTURE;

        return shipmentRepository.findSenderShipments(senderId, start, end).stream()
                .map(ShipmentSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getSenderShipment(Long senderId, Long shipmentId) {
        Shipment shipment = shipmentRepository.findByIdAndSenderId(shipmentId, senderId)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));
        return ShipmentResponse.from(shipment);
    }

    @Transactional
    public ShipmentResponse cancelSenderShipment(Long senderId, Long shipmentId) {
        Shipment shipment = shipmentRepository.findByIdAndSenderId(shipmentId, senderId)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));

        shipment.cancel();

        return ShipmentResponse.from(shipment);
    }


    @Transactional(readOnly = true)
    public TrackingResponse track(String trackingNumber) {
        String normalized = trackingNumber.trim().toUpperCase();
        Shipment shipment = shipmentRepository.findByTrackingNumber(normalized)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));
        return TrackingResponse.from(shipment);
    }





}