package com.warehouse.organisationstructure.department.configuration;

import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.DepartmentCapacityApiService;
import com.warehouse.organisationstructure.department.application.port.primary.DepartmentPort;
import com.warehouse.organisationstructure.department.application.port.primary.DepartmentPortImpl;
import com.warehouse.organisationstructure.department.application.port.secondary.CurrentUserServicePort;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentCoordinatesServicePort;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentReadRepository;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentLifecycleServicePort;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentRepository;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentStatusPolicyServicePort;
import com.warehouse.organisationstructure.department.application.port.secondary.TenantAdminProvisioningPort;
import com.warehouse.organisationstructure.department.domain.service.AuthenticationService;
import com.warehouse.organisationstructure.department.domain.service.AuthenticationServiceImpl;
import com.warehouse.organisationstructure.department.domain.service.DepartmentCapacityBalancer;
import com.warehouse.organisationstructure.department.domain.service.DepartmentService;
import com.warehouse.organisationstructure.department.domain.service.DepartmentServiceImpl;
import com.warehouse.organisationstructure.department.domain.service.WorkTransferTargetSelector;
import com.warehouse.organisationstructure.department.api.DepartmentLifecycleParticipant;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.InactiveDepartmentArchiveJob;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.commonassets.context.OperatorContext;
import org.springframework.beans.factory.ObjectProvider;
import com.warehouse.organisationstructure.department.domain.validator.Validator;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.DepartmentCapacityApiServiceAdapter;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.DepartmentServiceAdapter;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.validator.DepartmentCreateApiDepartmentRequestValidator;
import com.warehouse.organisationstructure.department.infrastructure.adapter.secondary.*;
import com.warehouse.organisationstructure.department.infrastructure.adapter.secondary.entity.DepartmentEntity;
import com.warehouse.organisationstructure.department.infrastructure.adapter.secondary.entity.readmodel.DepartmentReadEntity;
import com.warehouse.geocoding.api.GeocodingCoordinatesService;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.primary.OperatorConfigurationPort;

@Configuration
public class DepartmentConfiguration {
    
	@Bean
	public DepartmentCreateApiDepartmentRequestValidator departmentRequestValidator() {
		return new DepartmentCreateApiDepartmentRequestValidator() {
		};
    }

    @Bean(name = "department.departmentRepository")
    public DepartmentRepository departmentRepository(
            final OperatorFilteredRepository<DepartmentEntity> repository,
            final DepartmentReadRepository<DepartmentReadEntity> readRepository) {
        return new DepartmentRepositoryImpl(repository, readRepository);
    }

    @Bean
    public DepartmentPort departmentPort(final DepartmentRepository departmentRepository,
                                         final DepartmentService departmentService,
                                         final TenantAdminProvisioningPort tenantAdminProvisioningPort,
                                         final Validator validator,
                                         final DepartmentCoordinatesServicePort departmentCoordinatesServicePort,
                                         final DepartmentCapacityServicePort departmentCapacityServicePort) {
        return new DepartmentPortImpl(departmentRepository, departmentService, tenantAdminProvisioningPort, validator,
                departmentCoordinatesServicePort, departmentCapacityServicePort, new DepartmentCapacityBalancer());
    }

    @Bean(name = "department.authenticationService")
    public AuthenticationService authenticationService(final CurrentUserServicePort currentUserServicePort) {
        return new AuthenticationServiceImpl(currentUserServicePort);
    }

    @Bean(name = "department.currentUserServicePort")
    public CurrentUserServicePort currentUserServicePort(final CurrentUserApiService currentUserApiService) {
        return new CurrentUserServiceAdapter(currentUserApiService);
    }

    @Bean
    public Validator validator() {
        return new Validator() {
        };
    }

    @Bean
    public DepartmentApiService departmentApiService(final DepartmentPort departmentPort) {
        return new DepartmentServiceAdapter(departmentPort);
    }

    @Bean
    public DepartmentCapacityApiService departmentCapacityApiService(final DepartmentPort departmentPort) {
        return new DepartmentCapacityApiServiceAdapter(departmentPort);
    }

    @Bean(name = "department.departmentCapacityServicePort")
    public DepartmentCapacityServicePort departmentCapacityServicePort(final DepartmentRepository departmentRepository,
                                                                       final OperatorConfigurationPort operatorConfigurationPort) {
        return new DepartmentCapacityServiceAdapter(departmentRepository, operatorConfigurationPort);
    }

    @Bean
    public DepartmentService departmentService(final DepartmentRepository departmentRepository,
                                               final DepartmentStatusPolicyServicePort departmentStatusPolicyServicePort,
                                               final DepartmentLifecycleServicePort departmentLifecycleServicePort) {
        return new DepartmentServiceImpl(departmentRepository, departmentStatusPolicyServicePort,
                departmentLifecycleServicePort, new WorkTransferTargetSelector());
    }

    @Bean
    public DepartmentLifecycleServicePort departmentLifecycleServicePort(
            final ObjectProvider<DepartmentLifecycleParticipant> departmentLifecycleParticipants) {
        return new DepartmentLifecycleServiceAdapter(departmentLifecycleParticipants);
    }

    @Bean
    public InactiveDepartmentArchiveJob inactiveDepartmentArchiveJob(final DepartmentPort departmentPort,
                                                                     final OperatorApiService operatorApiService,
                                                                     final OperatorContext operatorContext,
                                                                     final ScheduledJobLock scheduledJobLock) {
        return new InactiveDepartmentArchiveJob(departmentPort, operatorApiService, operatorContext,
                scheduledJobLock);
    }

    @Bean
    public DepartmentStatusPolicyServicePort departmentStatusPolicyServicePort(
            final OperatorConfigurationPort operatorConfigurationPort) {
        return new DepartmentStatusPolicyServiceAdapter(operatorConfigurationPort);
    }

    @Bean
    public TenantAdminProvisioningPort tenantAdminProvisioningPort() {
        return new TenantAdminProvisioningAdapter();
    }

    @Bean
    public DepartmentCoordinatesServicePort departmentCoordinatesServicePort(
            final GeocodingCoordinatesService coordinatesService) {
        return new DepartmentCoordinatesServiceAdapter(coordinatesService);
    }
}
