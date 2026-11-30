package com.warehouse.shipment;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.service.TrackingNumberGenerationService;
import com.warehouse.shipment.application.service.TrackingNumberSequenceService;
import com.warehouse.shipment.domain.service.TrackingNumberService;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberDateFormat;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberPrefixMode;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberRule;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackingNumberGenerationServiceTest {

    @Mock
    private TrackingNumberService trackingNumberService;

    @Mock
    private TrackingNumberSequenceService trackingNumberSequenceService;

    @Mock
    private DepartmentServicePort departmentServicePort;

    private static final ShipmentWorkflowSettings GENERATING_SETTINGS = new ShipmentWorkflowSettings(
            ShipmentStatus.CREATED, ShipmentServiceLevel.STANDARD, false, true, true, 30, "16:00");

    @Test
    void shouldObtainSequenceBehindApplicationServiceBoundary() {
        final TrackingNumberRule rule = rule(TrackingNumberSource.SEQUENCE);
        final ShipmentId shipmentId = new ShipmentId(123L);
        final TrackingNumber expected = new TrackingNumber("SHP-0042");
        when(trackingNumberSequenceService.nextValue(rule)).thenReturn(42L);
        when(trackingNumberService.nextTrackingNumber(rule, shipmentId, 42L)).thenReturn(expected);

        final TrackingNumber actual = service().generate(rule, shipmentId);

        assertEquals(expected, actual);
        verify(trackingNumberSequenceService).nextValue(rule);
    }

    @Test
    void shouldNotObtainSequenceForShipmentIdRule() {
        final TrackingNumberRule rule = rule(TrackingNumberSource.SHIPMENT_ID);
        final ShipmentId shipmentId = new ShipmentId(123L);
        final TrackingNumber expected = new TrackingNumber("SHP-123");
        when(trackingNumberService.nextTrackingNumber(rule, shipmentId)).thenReturn(expected);

        final TrackingNumber actual = service().generate(rule, shipmentId);

        assertEquals(expected, actual);
        verify(trackingNumberSequenceService, never()).nextValue(rule);
    }

    @Test
    void shouldPrefixTrackingNumberWithDestinationDepartmentCode() {
        final TrackingNumberRule rule = destinationRule();
        final ShipmentId shipmentId = new ShipmentId(123L);
        final DepartmentId destinationDepartmentId = new DepartmentId(8L);
        final TrackingNumberRule expectedRule = rule.withDestinationDepartmentCode(new DepartmentCode("WR1"));
        final TrackingNumber expected = new TrackingNumber("WR1-123");
        when(departmentServicePort.getDepartmentCode(destinationDepartmentId)).thenReturn(new DepartmentCode("WR1"));
        when(trackingNumberService.nextTrackingNumber(expectedRule, shipmentId)).thenReturn(expected);

        final TrackingNumber actual = service().generate(GENERATING_SETTINGS, rule, shipmentId,
                destinationDepartmentId);

        assertEquals(expected, actual);
        assertEquals("WR1", expectedRule.prefix());
    }

    @Test
    void shouldUseTemporaryTrackingNumberWhenDestinationDepartmentIsUnknown() {
        final TrackingNumber actual = service().generate(GENERATING_SETTINGS, destinationRule(),
                new ShipmentId(123L), null);

        assertEquals(36, actual.value().length());
        verifyNoInteractions(trackingNumberService, departmentServicePort);
    }

    @Test
    void shouldIgnoreDestinationDepartmentForCustomPrefix() {
        final TrackingNumberRule rule = rule(TrackingNumberSource.SHIPMENT_ID);
        final ShipmentId shipmentId = new ShipmentId(123L);
        final TrackingNumber expected = new TrackingNumber("SHP-123");
        when(trackingNumberService.nextTrackingNumber(rule, shipmentId)).thenReturn(expected);

        final TrackingNumber actual = service().generate(GENERATING_SETTINGS, rule, shipmentId,
                new DepartmentId(8L));

        assertEquals(expected, actual);
        verifyNoInteractions(departmentServicePort);
    }

    private TrackingNumberRule destinationRule() {
        return new TrackingNumberRule(TrackingNumberPrefixMode.DESTINATION_DEPARTMENT_CODE, null, "-",
                TrackingNumberSource.SHIPMENT_ID, 4, false, TrackingNumberDateFormat.YYYYMMDD, true);
    }

    private TrackingNumberGenerationService service() {
        return new TrackingNumberGenerationService(trackingNumberService, trackingNumberSequenceService,
                departmentServicePort);
    }

    private TrackingNumberRule rule(final TrackingNumberSource source) {
        return new TrackingNumberRule(
                "SHP", "-", source, 4, false, TrackingNumberDateFormat.YYYYMMDD, true);
    }
}
