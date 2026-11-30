package com.warehouse.deliveryreturn.domain.vo;

import java.util.UUID;

public class DeliveryReturnInformation {
	private final UUID id;
	private final Long shipmentId;
	private final String departmentCode;
	private final String deliveryStatus;
	private final String token;
	private final Boolean locked;

	public DeliveryReturnInformation(final UUID id, final Long shipmentId, final String departmentCode,
			final String deliveryStatus, final String token, final Boolean locked) {
		this.id = id;
		this.shipmentId = shipmentId;
		this.departmentCode = departmentCode;
		this.deliveryStatus = deliveryStatus;
		this.token = token;
		this.locked = locked;
	}

	public UUID getId() {
		return id;
	}

	public Long getShipmentId() {
		return shipmentId;
	}

	public String getDepartmentCode() {
		return departmentCode;
	}

	public String getDeliveryStatus() {
		return deliveryStatus;
	}

	public String getToken() {
		return token;
	}

	public Boolean getLocked() {
		return locked;
	}

	public static DeliveryReturnInformationBuilder builder() {
		return new DeliveryReturnInformationBuilder();
	}

	public static class DeliveryReturnInformationBuilder {

		private UUID id;
		private Long shipmentId;
		private String departmentCode;
		private String deliveryStatus;
		private String token;
		private Boolean locked;

		DeliveryReturnInformationBuilder() {
		}

		public DeliveryReturnInformationBuilder id(final UUID id) {
			this.id = id;
			return this;
		}

		public DeliveryReturnInformationBuilder shipmentId(final Long shipmentId) {
			this.shipmentId = shipmentId;
			return this;
		}

		public DeliveryReturnInformationBuilder departmentCode(final String departmentCode) {
			this.departmentCode = departmentCode;
			return this;
		}

		public DeliveryReturnInformationBuilder deliveryStatus(final String deliveryStatus) {
			this.deliveryStatus = deliveryStatus;
			return this;
		}

		public DeliveryReturnInformationBuilder token(final String token) {
			this.token = token;
			return this;
		}

		public DeliveryReturnInformationBuilder locked(final Boolean locked) {
			this.locked = locked;
			return this;
		}

		public DeliveryReturnInformation build() {
			return new DeliveryReturnInformation(id, shipmentId, departmentCode, deliveryStatus, token, locked);
		}
	}
}
