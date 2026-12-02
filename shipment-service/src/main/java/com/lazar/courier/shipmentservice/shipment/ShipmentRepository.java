package com.lazar.courier.shipmentservice.shipment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByIdAndSenderId(Long id, Long senderId);

    @Query(value = "SELECT nextval('tracking_number_seq')", nativeQuery = true)
    long nextTrackingNumberSequence();
}