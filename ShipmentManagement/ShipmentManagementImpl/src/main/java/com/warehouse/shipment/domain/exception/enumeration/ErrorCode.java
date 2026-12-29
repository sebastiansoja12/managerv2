package com.warehouse.shipment.domain.exception.enumeration;

public enum ErrorCode {

    SHIPMENT_201(401, "URL for payment has not been generated"),
    SHIPMENT_202(402, "Delivery department could not be determined"),
    SHIPMENT_203(403, "Reroute is not possible"),
    SHIPMENT_204(404, "Shipment not found"),

    ORIGIN_DEPARTMENT_NOT_AVAILABLE(400, "Origin department is not available"),
    DESTINATION_DEPARTMENT_NOT_AVAILABLE(400, "Destination department is not available"),
    SENDER_POSTAL_CODE_NOT_FOUND(400, "Country could not be determined from sender postal code"),
    RECIPIENT_POSTAL_CODE_NOT_FOUND(400, "Country could not be determined from recipient postal code"),
    ROUTE_TRACKER_SERVICE_NOT_AVAILABLE(500, "Route tracker service is not available"),
    ROUTE_TRACKER_SERVICE_ERROR(401, "Error occurred in route tracker"),
    SHIPMENT_EXTENDED_LIMITATIONS(400, "Shipment invalid limitations"),
    SHIPMENT_NOT_PRICEABLE(400, "Shipment cannot be priced"),
    BILLING_CUSTOMER_NOT_ACTIVE(403, "Business customer is not active"),
    SHIPMENT_TYPE_UNCHANGED(400, "Shipment type cannot be changed to the same type"),
    SHIPMENT_STATE_NOT_ALLOWED(400, "Shipment state does not allow this operation"),
    DOMESTIC_SHIPPING_NOT_ENABLED(400, "Tenant does not offer domestic shipping"),
    INTERNATIONAL_SHIPPING_NOT_ENABLED(400, "Tenant does not offer international shipping"),
    EXPRESS_SHIPPING_NOT_ENABLED(400, "Tenant does not offer express shipping"),
    PARCEL_LOCKERS_NOT_ENABLED(400, "Tenant does not offer parcel locker shipping"),
    PICKUP_POINTS_NOT_ENABLED(400, "Tenant does not offer pickup point shipping"),
    HOME_DELIVERY_NOT_ENABLED(400, "Tenant does not offer home delivery"),
    INSURANCE_NOT_ENABLED(400, "Tenant does not offer shipment insurance"),
    SENDER_REFERENCE_REQUIRED(400, "Sender reference is required by the tenant"),
    SENDER_CITY_POSTAL_CODE_MISMATCH(400, "Sender city does not match the postal code"),
    RECIPIENT_CITY_POSTAL_CODE_MISMATCH(400, "Recipient city does not match the postal code"),
    RECIPIENT_ADDRESS_NOT_FOUND(400, "Recipient address not found"),
    SERVICE_UNAVAILABLE(503, "Destination department lookup is temporarily unavailable");

    private final int code;

    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
