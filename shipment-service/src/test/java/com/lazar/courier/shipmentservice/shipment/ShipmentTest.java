package com.lazar.courier.shipmentservice.shipment;

import com.lazar.courier.shipmentservice.common.ConflictException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.lazar.courier.shipmentservice.shipment.ShipmentStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShipmentTest {

    @Test
    void newShipment_isCreated_withOneHistoryEvent() {
        Shipment shipment = newShipment();

        assertThat(shipment.getStatus()).isEqualTo(CREATED);
        assertThat(shipment.getEvents()).hasSize(1);
        assertThat(shipment.getEvents().get(0).getStatus()).isEqualTo(CREATED);
    }

    @Test
    void happyPath_reachesDelivered_andRecordsEveryStep() {
        Shipment shipment = newShipment();

        shipment.assignCourier(7L, "Marko");
        shipment.markPickedUp();
        shipment.markOutForDelivery();
        shipment.markDelivered();

        assertThat(shipment.getStatus()).isEqualTo(DELIVERED);
        assertThat(shipment.getCourierId()).isEqualTo(7L);
        assertThat(shipment.getEvents())
                .extracting(ShipmentEvent::getStatus)
                .containsExactly(CREATED, ASSIGNED, PICKED_UP, OUT_FOR_DELIVERY, DELIVERED);
    }

    @Test
    void cancel_isAllowed_beforePickup() {
        Shipment shipment = newShipment();
        shipment.assignCourier(7L, "Marko");

        shipment.cancel();

        assertThat(shipment.getStatus()).isEqualTo(CANCELLED);
    }

    @Test
    void cancel_throwsConflict_afterPickup() {
        Shipment shipment = newShipment();
        shipment.assignCourier(7L, "Marko");
        shipment.markPickedUp();

        assertThatThrownBy(shipment::cancel)
                .isInstanceOf(ConflictException.class)
                .hasMessage("Cannot cancel shipment in status PICKED_UP");
        assertThat(shipment.getStatus()).isEqualTo(PICKED_UP);
    }

    @Test
    void markDelivered_throwsConflict_whenNotOutForDelivery() {
        Shipment shipment = newShipment();
        shipment.assignCourier(7L, "Marko");

        assertThatThrownBy(shipment::markDelivered)
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void courierCanBeReassigned_beforePickup() {
        Shipment shipment = newShipment();
        shipment.assignCourier(7L, "Marko");

        shipment.assignCourier(9L, "Jovan");

        assertThat(shipment.getStatus()).isEqualTo(ASSIGNED);
        assertThat(shipment.getCourierId()).isEqualTo(9L);
    }

    @Test
    void failedAttempt_returnsShipmentToPickedUp_andCountsAttempt() {
        Shipment shipment = outForDelivery();

        shipment.registerFailedAttempt("Recipient not at home");

        assertThat(shipment.getStatus()).isEqualTo(PICKED_UP);
        assertThat(shipment.getDeliveryAttempts()).isEqualTo(1);
    }

    @Test
    void thirdFailedAttempt_returnsShipmentToSender() {
        Shipment shipment = outForDelivery();

        shipment.registerFailedAttempt("Recipient not at home");
        shipment.markOutForDelivery();
        shipment.registerFailedAttempt("Recipient not at home");
        shipment.markOutForDelivery();
        shipment.registerFailedAttempt("Wrong address");

        assertThat(shipment.getStatus()).isEqualTo(RETURNED);
        assertThat(shipment.getDeliveryAttempts()).isEqualTo(3);
    }

    @Test
    void deliveredShipment_cannotChangeAnymore() {
        Shipment shipment = outForDelivery();
        shipment.markDelivered();

        assertThatThrownBy(shipment::markPickedUp).isInstanceOf(ConflictException.class);
        assertThatThrownBy(shipment::cancel).isInstanceOf(ConflictException.class);
    }

    // ---------- helpers ----------

    private Shipment newShipment() {
        return new Shipment("CT-2026-000001", 1L,
                "Ana Anic", "+381641112233", "Bulevar oslobodjenja 10, Novi Sad",
                45.2551, 19.8451, new BigDecimal("2.50"), null);
    }

    private Shipment outForDelivery() {
        Shipment shipment = newShipment();
        shipment.assignCourier(7L, "Marko");
        shipment.markPickedUp();
        shipment.markOutForDelivery();
        return shipment;
    }
}