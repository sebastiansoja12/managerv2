package com.warehouse.organisationstructure.department.api;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.api.dto.CreateDepartmentApiRequest;
import com.warehouse.organisationstructure.department.api.dto.DepartmentCodeDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDetailsDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDirectoryEntryDto;
import com.warehouse.organisationstructure.department.api.dto.DepartmentDto;

import java.util.List;
import java.util.Optional;
import com.warehouse.organisationstructure.department.api.dto.DepartmentAddressDto;

public interface DepartmentApiService {
    List<DepartmentDto> getAllDepartments();
    List<DepartmentDto> getActiveDepartments();

    int archiveInactiveDepartments();
    List<DepartmentDirectoryEntryDto> getDepartmentDirectory();
    DepartmentDto getDepartmentByCode(final DepartmentCode departmentCode);
    DepartmentDto getDepartmentById(final DepartmentId departmentId);
    Optional<DepartmentCode> findDepartmentCode(final DepartmentId departmentId);
    Boolean checkIfDepartmentExists(final DepartmentCode departmentCode);
    Boolean checkIfDepartmentExists(final DepartmentId departmentId);
    boolean checkIfAnyExistsWithCountryCode(final CountryCode countryCode);
    List<DepartmentDetailsDto> getDepartmentDetails();
    DepartmentCodeDto createDepartment(final CreateDepartmentApiRequest request);

    void changeAddress(final DepartmentCode departmentCode, final DepartmentAddressDto address);

    void changeDepartmentType(final DepartmentCode departmentCode, final String departmentType);

    void changeEmail(final DepartmentCode departmentCode, final String email);

    void changeStatus(final DepartmentCode departmentCode, final String status, final String reason);

    void changeActive(final DepartmentCode departmentCode, final boolean active, final String reason);
}
