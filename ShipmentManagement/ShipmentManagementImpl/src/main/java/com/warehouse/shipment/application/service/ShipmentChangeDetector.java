package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.vo.CustomerReference;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentFieldChange;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import com.warehouse.shipment.domain.vo.Weight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ShipmentChangeDetector {

    private static final String SHIPMENT_STATUS = "shipmentStatus";

    private static final List<ShipmentField> FIELDS = fields();

    public List<ShipmentFieldChange> detect(final ShipmentSnapshot previousSnapshot,
                                            final ShipmentSnapshot currentSnapshot) {
        return FIELDS.stream()
                .map(field -> new ShipmentFieldChange(field.name(), field.valueOf(previousSnapshot),
                        field.valueOf(currentSnapshot)))
                .filter(ShipmentFieldChange::changed)
                .toList();
    }

    public List<ShipmentFieldChange> currentStatus(final ShipmentSnapshot currentSnapshot) {
        return List.of(new ShipmentFieldChange(SHIPMENT_STATUS, null, format(currentSnapshot.shipmentStatus())));
    }

    private static List<ShipmentField> fields() {
        final List<ShipmentField> fields = new ArrayList<>();
        fields.addAll(partyFields("sender", ShipmentSnapshot::sender));
        fields.addAll(partyFields("recipient", ShipmentSnapshot::recipient));
        fields.addAll(List.of(
                new ShipmentField(SHIPMENT_STATUS, ShipmentSnapshot::shipmentStatus),
                new ShipmentField("shipmentType", ShipmentSnapshot::shipmentType),
                new ShipmentField("shipmentRelatedId", ShipmentSnapshot::shipmentRelatedId),
                new ShipmentField("price", ShipmentSnapshot::price),
                new ShipmentField("locked", ShipmentSnapshot::locked),
                new ShipmentField("signatureRequired", ShipmentSnapshot::signatureRequired),
                new ShipmentField("shipmentPriority", ShipmentSnapshot::shipmentPriority),
                new ShipmentField("cancellationReason", ShipmentSnapshot::cancellationReason),
                new ShipmentField("dimensions", ShipmentSnapshot::dimensions),
                new ShipmentField("weight", ShipmentSnapshot::weight),
                new ShipmentField("customerReference", ShipmentSnapshot::customerReference),
                new ShipmentField("contentDescription", ShipmentSnapshot::contentDescription),
                new ShipmentField("declaredValue", ShipmentSnapshot::declaredValue),
                new ShipmentField("serviceLevel", ShipmentSnapshot::serviceLevel),
                new ShipmentField("packagingType", ShipmentSnapshot::packagingType)));
        return List.copyOf(fields);
    }

    private static List<ShipmentField> partyFields(final String prefix,
                                                   final Function<ShipmentSnapshot, Party> party) {
        return List.of(
                new ShipmentField(prefix + ".firstName", party.andThen(Party::getFirstName)),
                new ShipmentField(prefix + ".lastName", party.andThen(Party::getLastName)),
                new ShipmentField(prefix + ".email", party.andThen(Party::getEmail)),
                new ShipmentField(prefix + ".telephoneNumber", party.andThen(Party::getTelephoneNumber)),
                new ShipmentField(prefix + ".street", party.andThen(Party::getStreet)),
                new ShipmentField(prefix + ".postalCode", party.andThen(Party::getPostalCode)),
                new ShipmentField(prefix + ".city", party.andThen(Party::getCity)),
                new ShipmentField(prefix + ".countryCode", party.andThen(Party::getCountryCode)));
    }

    private static String format(final Object value) {
        return switch (value) {
            case null -> null;
            case final Money money -> money.getAmount() + " " + money.getCurrency();
            case final Dimensions dimensions -> dimensions.length() + "x" + dimensions.width() + "x"
                    + dimensions.height() + " " + dimensions.unit();
            case final Weight weight -> weight.value() + " " + weight.unit();
            case final CustomerReference customerReference -> customerReference.value();
            case final ShipmentId shipmentId -> String.valueOf(shipmentId.getValue());
            default -> String.valueOf(value);
        };
    }

    private record ShipmentField(String name, Function<ShipmentSnapshot, ?> extractor) {

        private String valueOf(final ShipmentSnapshot snapshot) {
            return format(this.extractor.apply(snapshot));
        }
    }
}
