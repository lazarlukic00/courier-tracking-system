package com.lazar.courier.shipmentservice.shipment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByIdAndSenderId(Long id, Long senderId);

    @Query(value = "SELECT nextval('tracking_number_seq')", nativeQuery = true)
    long nextTrackingNumberSequence();

    @Query("""
        SELECT s FROM Shipment s
        WHERE s.senderId = :senderId
          AND s.createdAt >= :from
          AND s.createdAt < :to
        ORDER BY s.createdAt DESC
        """)
    List<Shipment> findSenderShipments(@Param("senderId") Long senderId,
                                       @Param("from") Instant from,
                                       @Param("to") Instant to);
}