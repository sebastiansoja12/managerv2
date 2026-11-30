package com.warehouse.deliverytoken.domain.model;

import static com.google.common.collect.MoreCollectors.onlyElement;

import java.util.List;
import java.util.Objects;

import com.warehouse.deliverytoken.domain.vo.DeliveryPackageRequest;
import com.warehouse.deliverytoken.domain.vo.Parcel;
import com.warehouse.deliverytoken.domain.vo.ParcelId;
import com.warehouse.deliverytoken.domain.vo.Supplier;

public class DeliveryTokenRequest {

    private List<DeliveryPackageRequest> deliveryPackageRequests;

    private Supplier supplier;

    public DeliveryTokenRequest(final List<DeliveryPackageRequest> deliveryPackageRequests, final Supplier supplier) {
        this.deliveryPackageRequests = deliveryPackageRequests;
        this.supplier = supplier;
    }


    public String extractSupplierCode() {
        return supplier.getSupplierCode();
    }

    public List<ParcelId> extractParcelIds() {
        return deliveryPackageRequests.stream()
                .map(DeliveryPackageRequest::getParcel)
                .map(Parcel::getId)
                .map(ParcelId::new)
                .toList();
    }

    public boolean validateDeliveryPackage() {
        return deliveryPackageRequests.stream()
                .map(DeliveryPackageRequest::getParcel)
                .anyMatch(parcel -> Objects.isNull(parcel.getId()));
    }
    
	public void assignParcelValuesToDeliveryPackages(List<Parcel> parcels) {
		deliveryPackageRequests = deliveryPackageRequests.stream().map(deliveryPackageRequest -> {
			final Parcel matchingParcel = parcels.stream()
					.filter(parcel -> parcelExists(deliveryPackageRequest, parcel))
                    .collect(onlyElement());
			return new DeliveryPackageRequest(matchingParcel, deliveryPackageRequest.getDelivery());
		}).toList();
	}

    private boolean parcelExists(DeliveryPackageRequest deliveryPackageRequest, Parcel parcel) {
        return parcel.getId().equals(deliveryPackageRequest.getParcel().getId());
    }

    public List<DeliveryPackageRequest> getDeliveryPackageRequests() {
        return deliveryPackageRequests;
    }

    public Supplier getSupplier() {
        return supplier;
    }
}