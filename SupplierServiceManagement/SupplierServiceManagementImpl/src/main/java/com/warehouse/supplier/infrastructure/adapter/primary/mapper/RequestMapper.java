package com.warehouse.supplier.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.enumeration.PackageType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.supplier.application.port.primary.command.*;
import com.warehouse.supplier.domain.vo.DangerousGoodCertification;
import com.warehouse.supplier.domain.vo.DeliveryArea;
import com.warehouse.supplier.domain.vo.DriverLicense;
import com.warehouse.supplier.infrastructure.adapter.primary.dto.*;

import java.util.Set;
import java.util.stream.Collectors;

public abstract class RequestMapper {

    public static SupplierCreateCommand map(final SupplierCreateApiRequest request) {
        return new SupplierCreateCommand(request.supplierCode(), request.firstName(),
                request.lastName(), request.telephoneNumber(), request.email(), request.departmentCode());
    }

    public static DriverLicenseCommand map(final DriverLicenseApiRequest request) {
        return new DriverLicenseCommand(required(request.supplierCode(), "supplierCode"),
                map(required(request.driverLicense(), "driverLicense")));
    }

    public static DriverLicense map(final DriverLicenseApi driverLicense) {
        return new DriverLicense(driverLicense.number(), driverLicense.acquiredDate(), driverLicense.drivingLicenseExpiryDate());
    }

    public static ChangeSupportedPackageTypeCommand map(final ChangeSupportedPackageTypesApiRequest request) {
        return new ChangeSupportedPackageTypeCommand(map(request.supplierCode()),
                required(request.supportedPackageTypes(), "supportedPackageTypes").stream()
                        .map(packageTypeApi -> PackageType.valueOf(packageTypeApi.name()))
                        .collect(Collectors.toSet()));
    }

    public static ChangeSupplierDeviceCommand map(final ChangeSupplierDeviceApiRequest request) {
        return new ChangeSupplierDeviceCommand(map(request.supplierCode()),
                new DeviceId(required(request.deviceId(), "deviceId").value()));
    }

    public static ChangeSupplierVehicleCommand map(final ChangeSupplierVehicleApiRequest request) {
        return new ChangeSupplierVehicleCommand(map(request.supplierCode()),
                new VehicleId(required(request.vehicleId(), "vehicleId").value()));
    }

    public static ChangeSupplierDeliveryAreaCommand map(final ChangeSupplierDeliveryAreaApiRequest request) {
        return new ChangeSupplierDeliveryAreaCommand(map(request.supplierCode()),
                map(required(request.deliveryArea(), "deliveryArea")));
    }

    public static SupplierBasicDataUpdateCommand map(final SupplierBasicDataUpdateApiRequest request) {
        return new SupplierBasicDataUpdateCommand(map(request.supplierCode()),
                request.firstName(), request.lastName(), request.telephoneNumber());
    }

    public static SupplierUpdateCommand map(final SupplierUpdateApiRequest request) {
        final SupplierCode supplierCode = map(request.supplierCode());
        final String firstName = request.firstName();
        final String lastName = request.lastName();
        final String telephoneNumber = request.telephoneNumber();
        final DepartmentCode departmentCode = new DepartmentCode(required(request.departmentCode(), "departmentCode").value());
        final VehicleId vehicleId = new VehicleId(required(request.vehicleId(), "vehicleId").value());
        final DeviceId deviceId = new DeviceId(required(request.deviceId(), "deviceId").value());
        final DangerousGoodCertification dangerousGoodCertification = map(required(request.dangerousGoodCertification(), "dangerousGoodCertification"));
        final DriverLicense driverLicense = map(required(request.driverLicense(), "driverLicense"));
        final DeliveryArea deliveryArea = map(required(request.deliveryArea(), "deliveryArea"));
        final Set<PackageType> supportedPackageTypes = required(request.supportedPackageTypes(), "supportedPackageTypes").stream()
                .map(packageTypeApi -> PackageType.valueOf(packageTypeApi.name()))
                .collect(Collectors.toSet());

        return new SupplierUpdateCommand(supplierCode, firstName, lastName, telephoneNumber, departmentCode, vehicleId,
                deviceId, dangerousGoodCertification, driverLicense, deliveryArea, supportedPackageTypes);
    }

    private static DeliveryArea map(final DeliveryAreaApi deliveryAreaApi) {
        return new DeliveryArea(deliveryAreaApi.areaName(), deliveryAreaApi.city(),
                deliveryAreaApi.district(), deliveryAreaApi.municipality(), deliveryAreaApi.region(),
                deliveryAreaApi.country(), deliveryAreaApi.postalCodes());
    }

    private static DangerousGoodCertification map(final DangerousGoodCertificationApi dangerousGoodCertificationApi) {
        return new DangerousGoodCertification(dangerousGoodCertificationApi.certificateNumber(),
                dangerousGoodCertificationApi.issueDate(), dangerousGoodCertificationApi.expiryDate(),
                dangerousGoodCertificationApi.authority(), dangerousGoodCertificationApi.valid());
    }

    public static CertificationUpdateCommand map(final CertificationUpdateApiRequest certificationUpdateRequest) {
        return new CertificationUpdateCommand(map(certificationUpdateRequest.supplierCode()),
                map(required(certificationUpdateRequest.dangerousGoodCertification(),
                        "dangerousGoodCertification")));
    }

    private static SupplierCode map(final SupplierCodeApi supplierCode) {
        return new SupplierCode(required(supplierCode, "supplierCode").value());
    }

    private static <T> T required(final T value, final String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value;
    }

    public static ChangeSupplierDepartmentCodeCommand map(final ChangeSupplierDepartmentCodeApiRequest departmentCodeApiRequest) {
        return new ChangeSupplierDepartmentCodeCommand(map(departmentCodeApiRequest.supplierCode()),
                new DepartmentCode(required(departmentCodeApiRequest.departmentCode(), "departmentCode").value()));
    }
}
