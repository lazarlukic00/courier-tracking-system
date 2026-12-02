package com.lazar.courier.shipmentservice.shipment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackingNumberGeneratorTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @InjectMocks
    private TrackingNumberGenerator generator;

    @Test
    void next_formatsSequenceWithYearAndLeadingZeros() {
        when(shipmentRepository.nextTrackingNumberSequence()).thenReturn(123L);

        String trackingNumber = generator.next();

        assertThat(trackingNumber).isEqualTo("CT-" + Year.now().getValue() + "-000123");
    }
}