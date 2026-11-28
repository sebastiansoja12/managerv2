package com.warehouse.e2e.base;

public final class E2ERequests {

    public static final String PRICE_LIST = """
            {
              "currency": "PLN",
              "sizeClasses": [
                {"code": "S", "maxLengthCm": 60, "maxWidthCm": 40, "maxHeightCm": 40, "netPrice": 20.00},
                {"code": "L", "maxLengthCm": 120, "maxWidthCm": 80, "maxHeightCm": 80, "netPrice": 45.00}
              ],
              "weightBands": [
                {"fromKgInclusive": 0, "toKgExclusive": 10, "netSurcharge": 0},
                {"fromKgInclusive": 10, "toKgExclusive": 50, "netSurcharge": 15.00}
              ],
              "serviceLevelMultipliers": {"ECONOMY": 0.9, "STANDARD": 1.0, "EXPRESS": 1.5},
              "deliveryOptionSurcharges": {"COURIER": 0, "PICKUP_POINT": 2.00, "LOCKER": 3.00},
              "insurancePercent": 1.0,
              "vatPercent": 23
            }
            """;

    public static final String QUOTE = """
            {"lengthCm": 30, "widthCm": 20, "heightCm": 10, "weightKg": 2.5,
             "serviceLevel": "STANDARD", "deliveryOption": "COURIER"}
            """;

    private E2ERequests() {
    }

    public static String shipment(final String recipientLastName) {
        return """
                {
                  "sender": {"firstName": "Jan", "lastName": "Nadawca", "email": "nadawca@manager.local",
                             "telephoneNumber": "111222333", "city": "Katowice", "postalCode": "40-001",
                             "street": "Nadawcza 1", "countryCode": "PL"},
                  "recipient": {"firstName": "Anna", "lastName": "%s", "email": "odbiorca@manager.local",
                                "telephoneNumber": "444555666", "city": "Katowice", "postalCode": "40-002",
                                "street": "Odbiorcza 2", "countryCode": "PL"},
                  "dimensions": {"length": 30, "width": 20, "height": 10, "unit": "CM"},
                  "weight": {"value": 2.5, "unit": "KG"},
                  "contentDescription": "E2E",
                  "shipmentPriority": "MEDIUM",
                  "packagingType": "BOX",
                  "serviceLevel": "STANDARD",
                  "pickupMethod": "DEPARTMENT",
                  "deliveryMethod": "COURIER"
                }
                """.formatted(recipientLastName);
    }
}
