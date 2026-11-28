package com.warehouse.returning.domain.vo;

import java.util.Objects;

public final class ReturnModel {
	private final Long shipmentId;
	private final String reason;
	private final String returnStatus;
	private final String returnToken;
	private final String supplierCode;
	private final String depotCode;
	private final String username;

	ReturnModel(final Long shipmentId,
	            final String reason,
	            final String returnStatus,
	            final String returnToken,
	            final String supplierCode,
	            final String depotCode,
	            final String username) {
		this.shipmentId = shipmentId;
		this.reason = reason;
		this.returnStatus = returnStatus;
		this.returnToken = returnToken;
		this.supplierCode = supplierCode;
		this.depotCode = depotCode;
		this.username = username;
	}

	public static ReturnModelBuilder builder() {
		return new ReturnModelBuilder();
	}

	public Long getShipmentId() {
		return shipmentId;
	}

	public String getReason() {
		return reason;
	}

	public String getReturnStatus() {
		return returnStatus;
	}

	public String getReturnToken() {
		return returnToken;
	}

	public String getSupplierCode() {
		return supplierCode;
	}

	public String getDepotCode() {
		return depotCode;
	}

	public String getUsername() {
		return username;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ReturnModel other)) {
			return false;
		}
		return Objects.equals(shipmentId, other.shipmentId)
				&& Objects.equals(reason, other.reason)
				&& Objects.equals(returnStatus, other.returnStatus)
				&& Objects.equals(returnToken, other.returnToken)
				&& Objects.equals(supplierCode, other.supplierCode)
				&& Objects.equals(depotCode, other.depotCode)
				&& Objects.equals(username, other.username);
	}

	@Override
	public int hashCode() {
		return Objects.hash(shipmentId, reason, returnStatus, returnToken, supplierCode, depotCode, username);
	}

	@Override
	public String toString() {
		return "ReturnModel(shipmentId=" + shipmentId
				+ ", reason=" + reason
				+ ", returnStatus=" + returnStatus
				+ ", returnToken=" + returnToken
				+ ", supplierCode=" + supplierCode
				+ ", depotCode=" + depotCode
				+ ", username=" + username + ")";
	}

	public static class ReturnModelBuilder {

		private Long shipmentId;
		private String reason;
		private String returnStatus;
		private String returnToken;
		private String supplierCode;
		private String depotCode;
		private String username;

		ReturnModelBuilder() {
		}

		public ReturnModelBuilder shipmentId(final Long shipmentId) {
			this.shipmentId = shipmentId;
			return this;
		}

		public ReturnModelBuilder reason(final String reason) {
			this.reason = reason;
			return this;
		}

		public ReturnModelBuilder returnStatus(final String returnStatus) {
			this.returnStatus = returnStatus;
			return this;
		}

		public ReturnModelBuilder returnToken(final String returnToken) {
			this.returnToken = returnToken;
			return this;
		}

		public ReturnModelBuilder supplierCode(final String supplierCode) {
			this.supplierCode = supplierCode;
			return this;
		}

		public ReturnModelBuilder depotCode(final String depotCode) {
			this.depotCode = depotCode;
			return this;
		}

		public ReturnModelBuilder username(final String username) {
			this.username = username;
			return this;
		}

		public ReturnModel build() {
			return new ReturnModel(shipmentId, reason, returnStatus, returnToken, supplierCode, depotCode, username);
		}
	}
}
