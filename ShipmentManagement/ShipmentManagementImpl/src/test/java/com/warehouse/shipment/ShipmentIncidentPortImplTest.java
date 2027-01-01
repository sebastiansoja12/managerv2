package com.warehouse.shipment;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.identificator.IncidentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.shipment.application.port.primary.ShipmentContentPort;
import com.warehouse.shipment.application.port.primary.ShipmentIncidentPortImpl;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.command.ShipmentIncidentNoteCommand;
import com.warehouse.shipment.application.port.primary.command.ShipmentIncidentResolutionCommand;
import com.warehouse.shipment.domain.enumeration.IncidentNoteType;
import com.warehouse.shipment.domain.enumeration.IncidentShipmentAction;
import com.warehouse.shipment.domain.vo.ShipmentNoteIncidentSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class ShipmentIncidentPortImplTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(42L);
    private static final Instant OCCURRED_AT = Instant.parse("2026-11-07T10:00:00Z");

    @Mock
    private ShipmentPort shipmentPort;

    @Mock
    private ShipmentContentPort shipmentContentPort;

    private ShipmentIncidentPortImpl shipmentIncidentPort;

    @BeforeEach
    void setUp() {
        shipmentIncidentPort = new ShipmentIncidentPortImpl(shipmentPort, shipmentContentPort);
    }

    @Test
    void shouldMarkIncidentAndAddReasonNoteWhenReported() {
        final ShipmentIncidentNoteCommand command = note(IncidentNoteType.REPORTED, "DAMAGED", null);

        shipmentIncidentPort.reportIncident(command);

        verify(shipmentPort).notifyIncidentOpened(SHIPMENT_ID);
        verifyNote(command);
    }

    @ParameterizedTest
    @CsvSource({"DAMAGED, DAMAGED", "INVALID_ADDRESS, INVALID_ADDRESS"})
    void shouldReportShipmentExceptionWhenIncidentConcernsSender(final String category,
                                                                 final ShipmentExceptionType exceptionType) {
        shipmentIncidentPort.reportIncident(note(IncidentNoteType.REPORTED, category, null));

        verify(shipmentPort).reportException(SHIPMENT_ID, exceptionType);
    }

    @ParameterizedTest
    @ValueSource(strings = {"MISSING", "LABEL_ISSUE", "WEIGHT_MISMATCH", "MISSING_DOCUMENTS", "OTHER"})
    void shouldNotReportShipmentExceptionForInternalIncident(final String category) {
        shipmentIncidentPort.reportIncident(note(IncidentNoteType.REPORTED, category, null));

        verify(shipmentPort, never()).reportException(any(), any());
    }

    @Test
    void shouldNotReportShipmentExceptionAgainWhenIncidentIsReopened() {
        shipmentIncidentPort.reopenIncident(note(IncidentNoteType.REOPENED, "DAMAGED", "Still damaged"));

        verify(shipmentPort, never()).reportException(any(), any());
    }

    @Test
    void shouldOpenIncidentOnShipmentWhenReopened() {
        final ShipmentIncidentNoteCommand command = note(IncidentNoteType.REOPENED, null, "Still missing");

        shipmentIncidentPort.reopenIncident(command);

        verify(shipmentPort).notifyIncidentOpened(SHIPMENT_ID);
        verifyNote(command);
    }

    @Test
    void shouldOnlyAddNoteWhenCommented() {
        final ShipmentIncidentNoteCommand command = note(IncidentNoteType.COMMENTED, null, "Called the recipient");

        shipmentIncidentPort.commentIncident(command);

        verifyNoInteractions(shipmentPort);
        verifyNote(command);
    }

    @Test
    void shouldCloseIncidentThenApplyResolutionActionThenAddNote() {
        final ShipmentIncidentNoteCommand note = note(IncidentNoteType.RESOLVED, "WRITTEN_OFF", "Not found");

        shipmentIncidentPort.resolveIncident(new ShipmentIncidentResolutionCommand(note,
                IncidentShipmentAction.MARK_LOST, null));

        final InOrder order = inOrder(shipmentPort, shipmentContentPort);
        order.verify(shipmentPort).notifyIncidentClosed(SHIPMENT_ID);
        order.verify(shipmentPort).markLost(SHIPMENT_ID);
        order.verify(shipmentContentPort).addIncidentNote(SHIPMENT_ID, note.incidentSource(), "Not found",
                note.authorUserId(), OCCURRED_AT);
    }

    @Test
    void shouldAcceptShipmentInDepartmentWhenResolvedAsFound() {
        final ShipmentIncidentNoteCommand note = note(IncidentNoteType.RESOLVED, "FOUND", "Department KT1");

        shipmentIncidentPort.resolveIncident(new ShipmentIncidentResolutionCommand(note,
                IncidentShipmentAction.RESTORE, null));

        verify(shipmentPort).notifyAcceptedAfterFound(SHIPMENT_ID);
    }

    @Test
    void shouldResolveWithoutShipmentChangeWhenNoActionIsRequired() {
        final ShipmentIncidentNoteCommand note = note(IncidentNoteType.RESOLVED, "FOUND", "Department KT1");

        shipmentIncidentPort.resolveIncident(new ShipmentIncidentResolutionCommand(note, null, null));

        verify(shipmentPort).notifyIncidentClosed(SHIPMENT_ID);
        verifyNoMoreInteractions(shipmentPort);
        verifyNote(note);
    }

    private void verifyNote(final ShipmentIncidentNoteCommand command) {
        verify(shipmentContentPort).addIncidentNote(SHIPMENT_ID, command.incidentSource(), command.text(),
                command.authorUserId(), OCCURRED_AT);
    }

    private ShipmentIncidentNoteCommand note(final IncidentNoteType type, final String reason, final String text) {
        return new ShipmentIncidentNoteCommand(SHIPMENT_ID,
                new ShipmentNoteIncidentSource(new IncidentId(7L), type, reason), text, new UserId(3L), OCCURRED_AT);
    }
}
