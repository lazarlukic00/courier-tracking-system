package com.lazar.courier.shipmentservice.shipment;

import com.lazar.courier.shipmentservice.common.BadRequestException;
import com.lazar.courier.shipmentservice.common.ConflictException;
import com.lazar.courier.shipmentservice.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    private static final Long SENDER_ID = 1L;

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private TrackingNumberGenerator trackingNumberGenerator;

    @InjectMocks
    private ShipmentService shipmentService;

    // ---------- create ----------

    @Test
    void create_savesShipmentWithGeneratedNumber_andCleansInput() {
        when(trackingNumberGenerator.next()).thenReturn("CT-2026-000001");
        CreateShipmentRequest request = new CreateShipmentRequest(
                "  Ana Anic ", "+381 64 111 2233", " Bulevar oslobodjenja 10 ",
                45.2551, 19.8451, new BigDecimal("2.50"), "   ");

        ShipmentResponse response = shipmentService.create(SENDER_ID, request);

        ArgumentCaptor<Shipment> captor = ArgumentCaptor.forClass(Shipment.class);
        verify(shipmentRepository).save(captor.capture());
        Shipment saved = captor.getValue();

        assertThat(saved.getTrackingNumber()).isEqualTo("CT-2026-000001");
        assertThat(saved.getSenderId()).isEqualTo(SENDER_ID);
        assertThat(saved.getRecipientName()).isEqualTo("Ana Anic");
        assertThat(saved.getRecipientAddress()).isEqualTo("Bulevar oslobodjenja 10");
        assertThat(saved.getNote()).isNull();

        assertThat(response.status()).isEqualTo(ShipmentStatus.CREATED);
        assertThat(response.history()).hasSize(1);
    }

    // ---------- list ----------

    @Test
    void findSenderShipments_convertsDatesToBelgradeDayBoundaries() {
        when(shipmentRepository.findSenderShipments(any(), any(), any())).thenReturn(List.of());

        shipmentService.findSenderShipments(SENDER_ID,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        verify(shipmentRepository).findSenderShipments(
                SENDER_ID,
                Instant.parse("2026-11-30T23:00:00Z"),   // 1.12. 00:00 in Belgrade (UTC+1)
                Instant.parse("2026-12-31T23:00:00Z"));  // 1.1.  00:00 in Belgrade -> whole 31.12. included
    }

    @Test
    void findSenderShipments_usesOpenRange_whenNoDatesGiven() {
        when(shipmentRepository.findSenderShipments(any(), any(), any())).thenReturn(List.of());

        shipmentService.findSenderShipments(SENDER_ID, null, null);

        verify(shipmentRepository).findSenderShipments(
                SENDER_ID, Instant.EPOCH, Instant.parse("3000-01-01T00:00:00Z"));
    }

    @Test
    void findSenderShipments_throwsBadRequest_whenFromIsAfterTo() {
        assertThatThrownBy(() -> shipmentService.findSenderShipments(SENDER_ID,
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(shipmentRepository);
    }

    // ---------- details ----------

    @Test
    void getSenderShipment_throwsNotFound_whenShipmentBelongsToSomeoneElse() {
        when(shipmentRepository.findByIdAndSenderId(5L, SENDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shipmentService.getSenderShipment(SENDER_ID, 5L))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- cancel ----------

    @Test
    void cancelSenderShipment_cancelsShipment() {
        Shipment shipment = newShipment();
        when(shipmentRepository.findByIdAndSenderId(5L, SENDER_ID)).thenReturn(Optional.of(shipment));

        ShipmentResponse response = shipmentService.cancelSenderShipment(SENDER_ID, 5L);

        assertThat(response.status()).isEqualTo(ShipmentStatus.CANCELLED);
        assertThat(response.history()).hasSize(2);
    }

    @Test
    void cancelSenderShipment_throwsConflict_whenAlreadyPickedUp() {
        Shipment shipment = newShipment();
        shipment.assignCourier(7L, "Marko");
        shipment.markPickedUp();
        when(shipmentRepository.findByIdAndSenderId(5L, SENDER_ID)).thenReturn(Optional.of(shipment));

        assertThatThrownBy(() -> shipmentService.cancelSenderShipment(SENDER_ID, 5L))
                .isInstanceOf(ConflictException.class);
    }

    // ---------- public tracking ----------

    @Test
    void track_findsShipment_regardlessOfCaseAndSpaces() {
        when(shipmentRepository.findByTrackingNumber("CT-2026-000001")).thenReturn(Optional.of(newShipment()));

        TrackingResponse response = shipmentService.track("  ct-2026-000001 ");

        assertThat(response.trackingNumber()).isEqualTo("CT-2026-000001");
        assertThat(response.status()).isEqualTo(ShipmentStatus.CREATED);
    }

    @Test
    void track_throwsNotFound_forUnknownNumber() {
        when(shipmentRepository.findByTrackingNumber("CT-2026-999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shipmentService.track("CT-2026-999999"))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- helper ----------

    private Shipment newShipment() {
        return new Shipment("CT-2026-000001", SENDER_ID,
                "Ana Anic", "+381641112233", "Bulevar oslobodjenja 10",
                45.2551, 19.8451, new BigDecimal("2.50"), null);
    }
}