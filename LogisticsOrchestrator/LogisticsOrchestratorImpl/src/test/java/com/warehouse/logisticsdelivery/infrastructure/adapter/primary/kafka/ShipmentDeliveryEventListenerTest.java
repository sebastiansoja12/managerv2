package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka;

import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import tools.jackson.databind.json.JsonMapper;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.application.port.primary.command.CompleteHandedOverDeliveryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.AcceptDeliveryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDeliveryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDerivedDeliveryCommand;
import com.warehouse.logisticsdelivery.application.service.status.ShipmentDeliveredDeliveryStrategy;
import com.warehouse.logisticsdelivery.application.service.status.ShipmentAcceptedDeliveryStrategy;
import com.warehouse.logisticsdelivery.application.service.status.ShipmentLostDeliveryStrategy;
import com.warehouse.logisticsdelivery.application.service.status.ShipmentReturnedDeliveryStrategy;
import com.warehouse.logisticsdelivery.application.service.status.ShipmentStatusDeliveryStrategyResolver;
import com.warehouse.logisticsdelivery.application.port.secondary.CourierServicePort;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDestinationChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentHandedOverIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentAcceptedAtDepartmentIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentStatusChangedIntegrationEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ShipmentDeliveryEventListenerTest {

    @Test
    void shouldRecordCourierWhoDeliveredShipmentWhenItWasAccepted() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final CourierServicePort courierServicePort = mock(CourierServicePort.class);
        when(courierServicePort.findSupplierId(new SupplierCode("COURIER-7")))
                .thenReturn(java.util.Optional.of(new SupplierId(7L)));
        final ShipmentDeliveryEventListener listener = new ShipmentDeliveryEventListener(deliveryPort,
                courierServicePort, new ShipmentStatusDeliveryStrategyResolver(List.of(
                new ShipmentAcceptedDeliveryStrategy(deliveryPort))));
        final ShipmentAcceptedAtDepartmentIntegrationEvent event = JsonMapper.builder().configureForJackson2().build()
                .readValue("""
                        {
                          "payload": {"shipmentId": {"value": 42}, "shipmentStatus": "ACCEPTED"},
                          "deliveringSupplierCode": {"value": "COURIER-7"},
                          "tenantId": {"value": 7},
                          "userId": {"value": 42},
                          "departmentId": {"value": 12}
                        }
                        """, ShipmentAcceptedAtDepartmentIntegrationEvent.class);

        listener.handle(event);

        verify(deliveryPort).acceptDelivery(new AcceptDeliveryCommand(new ShipmentId(42L), new UserId(42L),
                new DepartmentId(12L), new SupplierId(7L)));
    }

    @Test
    void shouldReadPayloadFromPublishedEvent() throws Exception {
        final String json = """
                {
                  "payload": {
                    "shipmentId": {"value": 42},
                    "createdAt": "2026-10-07T12:00:00"
                  },
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12},
                  "eventType": "shipment.created"
                }
                """;

        final ShipmentCreatedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build()
                .readValue(json, ShipmentCreatedIntegrationEvent.class);

        assertEquals(new ShipmentId(42L), event.payload().shipmentId());
        assertEquals(TenantId.of(7L), event.tenantId());
        assertEquals(new UserId(42L), event.userId());
        assertEquals(new DepartmentId(12L), event.departmentId());
        assertEquals(42L, event.userId().value());
        assertEquals("42", event.eventKey());
    }

    @Test
    void shouldCreateDeliveryFromShipmentCreatedEvent() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentCreatedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 42}},
                  "delivery": {
                    "originDepartmentId": {"value": 3},
                    "destinationDepartmentId": {"value": 5},
                    "pickupMethod": "PICKUP_POINT",
                    "deliveryMethod": "LOCKER",
                    "pickupPointId": {"value": "7d4bd2b0-5b55-4c0f-9a43-8a8f8a7e1d10"},
                    "deliveryPickupPointId": {"value": "0c7a5d0e-4b0f-4c64-9f53-1b2f62c6a8b1"}
                  },
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12}
                }
                """, ShipmentCreatedIntegrationEvent.class);

        listener.handle(event);

        final ArgumentCaptor<CreateDeliveryCommand> command = ArgumentCaptor.forClass(CreateDeliveryCommand.class);
        verify(deliveryPort).createDelivery(command.capture());
        assertEquals(new ShipmentId(42L), command.getValue().shipmentId());
        assertEquals(42L, command.getValue().userId().value());
        assertEquals(new DepartmentId(3L), command.getValue().originDepartmentId());
        assertEquals(new DepartmentId(5L), command.getValue().destinationDepartmentId());
        assertEquals(PickupMethod.PICKUP_POINT, command.getValue().pickupMethod());
        assertEquals(DeliveryMethod.LOCKER, command.getValue().method());
        assertEquals(new PickupPointId(UUID.fromString("7d4bd2b0-5b55-4c0f-9a43-8a8f8a7e1d10")),
                command.getValue().pickupPointId());
        assertEquals(new PickupPointId(UUID.fromString("0c7a5d0e-4b0f-4c64-9f53-1b2f62c6a8b1")),
                command.getValue().deliveryPickupPointId());
    }

    @Test
    void shouldCreateDerivedDeliveryWhenShipmentCreatedEventHasNoDeliveryData() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentCreatedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 43}, "signatureRequired": true},
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12},
                  "derivedDestinationDepartmentId": {"value": 4}
                }
                """, ShipmentCreatedIntegrationEvent.class);

        listener.handle(event);

        final ArgumentCaptor<CreateDerivedDeliveryCommand> command =
                ArgumentCaptor.forClass(CreateDerivedDeliveryCommand.class);
        verify(deliveryPort).createDerivedDelivery(command.capture());
        verify(deliveryPort, never()).createDelivery(any());
        assertEquals(new ShipmentId(43L), command.getValue().shipmentId());
        assertEquals(Boolean.TRUE, command.getValue().signatureRequired());
        assertEquals(new DepartmentId(4L), command.getValue().destinationDepartmentId());
    }

    @Test
    void shouldChangeDestinationDepartmentFromDestinationChangedEvent() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentDestinationChangedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 42}, "recipient": {"city": "Poznań", "street": "Długa 1",
                              "postalCode": "60-001", "countryCode": "PL"}},
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12},
                  "destinationDepartmentId": {"value": 8}
                }
                """, ShipmentDestinationChangedIntegrationEvent.class);

        listener.handle(event);

        verify(deliveryPort).changeDestinationDepartment(new ShipmentId(42L), new DepartmentId(8L));
        verify(deliveryPort, never()).completeDelivery(any());
    }

    @Test
    void shouldCancelShipmentDeliveriesFromShipmentCanceledEvent() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentCanceledIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 42}},
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12}
                }
                """, ShipmentCanceledIntegrationEvent.class);

        listener.handle(event);

        verify(deliveryPort).cancelShipmentDeliveries(new ShipmentId(42L));
    }

    @Test
    void shouldCancelShipmentDeliveriesWhenShipmentIsMarkedAsLost() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentStatusChangedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 42}, "shipmentStatus": "LOST"},
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12}
                }
                """, ShipmentStatusChangedIntegrationEvent.class);

        listener.handle(event);

        verify(deliveryPort).cancelShipmentDeliveries(new ShipmentId(42L));
        verify(deliveryPort, never()).completeDelivery(any());
    }

    @Test
    void shouldCreateDerivedDeliveryForReturnShipmentWhenShipmentIsMarkedAsReturned() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentStatusChangedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 42}, "shipmentStatus": "RETURN",
                              "shipmentRelatedId": {"value": 43}, "signatureRequired": true},
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12}
                }
                """, ShipmentStatusChangedIntegrationEvent.class);

        listener.handle(event);

        final ArgumentCaptor<CreateDerivedDeliveryCommand> command =
                ArgumentCaptor.forClass(CreateDerivedDeliveryCommand.class);
        verify(deliveryPort).createDerivedDelivery(command.capture());
        verify(deliveryPort, never()).completeDelivery(any());
        assertEquals(new ShipmentId(43L), command.getValue().shipmentId());
        assertEquals(Boolean.TRUE, command.getValue().signatureRequired());
    }

    @Test
    void shouldIgnoreStatusWithoutDeliveryStrategy() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);
        final ShipmentDeliveryEventListener listener = listener(deliveryPort);
        final ShipmentStatusChangedIntegrationEvent event = JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "payload": {"shipmentId": {"value": 42}, "shipmentStatus": "SENT"},
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12}
                }
                """, ShipmentStatusChangedIntegrationEvent.class);

        listener.handle(event);

        verifyNoInteractions(deliveryPort);
    }

    @Test
    void shouldCompleteDeliveryWhenShipmentWasHandedOverWithSignature() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);

        listener(deliveryPort).handle(handedOver("{\"value\": 55}",
                "{\"handoverPlace\": \"NEIGHBOUR\", \"receivedBy\": \"Ewa Sąsiadka\", \"note\": \"nr 5\"}"));

        verify(deliveryPort).completeHandedOverDelivery(
                new CompleteHandedOverDeliveryCommand(new ShipmentId(42L), new SignatureId(55L),
                        new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5")));
    }

    @Test
    void shouldCompleteDeliveryWhenShipmentWasHandedOverWithoutSignature() throws Exception {
        final DeliveryPort deliveryPort = mock(DeliveryPort.class);

        listener(deliveryPort).handle(handedOver("null", "null"));

        verify(deliveryPort).completeHandedOverDelivery(
                new CompleteHandedOverDeliveryCommand(new ShipmentId(42L), null, null));
    }

    private static ShipmentHandedOverIntegrationEvent handedOver(final String signatureId, final String handoverReceipt)
            throws Exception {
        return JsonMapper.builder().configureForJackson2().build().readValue("""
                {
                  "shipmentId": {"value": 42},
                  "signatureId": %s,
                  "handoverReceipt": %s,
                  "handedOverAt": "2026-12-14T10:00:00Z",
                  "tenantId": {"value": 7},
                  "userId": {"value": 42},
                  "departmentId": {"value": 12}
                }
                """.formatted(signatureId, handoverReceipt), ShipmentHandedOverIntegrationEvent.class);
    }

    private static ShipmentDeliveryEventListener listener(final DeliveryPort deliveryPort) {
        return new ShipmentDeliveryEventListener(deliveryPort, mock(CourierServicePort.class),
                new ShipmentStatusDeliveryStrategyResolver(List.of(
                new ShipmentLostDeliveryStrategy(deliveryPort),
                new ShipmentDeliveredDeliveryStrategy(deliveryPort),
                new ShipmentReturnedDeliveryStrategy(deliveryPort))));
    }
}
