package com.warehouse.shipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import com.github.springtestdbunit.TransactionDbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentPersistenceMapper;
import com.warehouse.mail.infrastructure.adapter.primary.event.NotificationEventPublisher;
import com.warehouse.shipment.application.listener.ShipmentDomainEventListener;
import com.warehouse.shipment.application.port.secondary.RouteLogServicePort;
import com.warehouse.shipment.infrastructure.adapter.primary.ShipmentInternalController;
import com.warehouse.returning.api.ReturningApiService;
import com.warehouse.shipment.infrastructure.adapter.secondary.ShipmentReadRepository;
import com.warehouse.shipment.infrastructure.adapter.secondary.entity.ShipmentEntity;
import com.warehouse.tools.returning.ReturnProperties;
import com.warehouse.voronoi.VoronoiService;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ContextConfiguration(classes = ShipmentReadRepositoryTest.ShipmentReadRepositoryTestConfiguration.class)
@TestExecutionListeners({DependencyInjectionTestExecutionListener.class, TransactionDbUnitTestExecutionListener.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DatabaseSetup("/dataset/shipment.xml")
public class ShipmentReadRepositoryTest {

    @EntityScan(basePackages = { "com.warehouse.shipment"})
    @EnableJpaRepositories(basePackages = { "com.warehouse.shipment.infrastructure.adapter.secondary"})
    public static class ShipmentReadRepositoryTestConfiguration {

        @Bean
        RouteLogServicePort routeLogServicePort() {
            return Mockito.mock(RouteLogServicePort.class);
        }

        @Bean
        VoronoiService voronoiService() {
            return Mockito.mock(VoronoiService.class);
        }

        @Bean
        public ShipmentDomainEventListener shipmentDomainEventListener() {
            return Mockito.mock(ShipmentDomainEventListener.class);
        }

        @Bean
        public ShipmentInternalController shipmentController() {
            return Mockito.mock(ShipmentInternalController.class);
        }

        @Bean
        public ReturningApiService externalMicroserviceFeignClient() {
            return Mockito.mock(ReturningApiService.class);
        }

        @Bean
        public NotificationEventPublisher notificationEventPublisher() {
            return Mockito.mock(NotificationEventPublisher.class);
        }

        @Bean
        public ReturnProperties returnProperties() {
            final ReturnProperties returnProperties = new ReturnProperties();
            returnProperties.setUrl("http://localhost:8070");
            returnProperties.setEndpoint("/v1/api/returns");
            return returnProperties;
        }
    }

    @Autowired
    private ShipmentReadRepository repository;

    private final ShipmentPersistenceMapper mapper = new ShipmentPersistenceMapper();

    @Test
    void shouldFindById() {
        final ShipmentId shipmentId = new ShipmentId(100001L);
        final Optional<ShipmentEntity> parcel = repository.findById(shipmentId);
        assertTrue(parcel.isPresent());
    }

    @Test
    void shouldNotFindById() {
        final ShipmentId shipmentId = new ShipmentId(1L);
        final Optional<ShipmentEntity> parcel = repository.findById(shipmentId);
        assertFalse(parcel.isPresent());
    }

    @Test
    void shouldIncrementVersionWhenShipmentIsUpdated() {
        final ShipmentId shipmentId = new ShipmentId(100001L);
        final Shipment shipment = mapper.toDomain(repository.findById(shipmentId).orElseThrow());
        shipment.changeSender(sender("Nowak"));

        final ShipmentEntity saved = repository.saveAndFlush(mapper.toEntity(shipment));

        assertEquals(1L, saved.getVersion());
    }

    @Test
    void shouldRejectUpdateOfStaleShipment() {
        final ShipmentId shipmentId = new ShipmentId(100001L);
        final Shipment stale = mapper.toDomain(repository.findById(shipmentId).orElseThrow());
        final Shipment current = mapper.toDomain(repository.findById(shipmentId).orElseThrow());
        current.changeSender(sender("Nowak"));
        repository.saveAndFlush(mapper.toEntity(current));
        stale.changeSender(sender("Kowalski"));

        assertThrows(OptimisticLockingFailureException.class,
                () -> repository.saveAndFlush(mapper.toEntity(stale)));
    }

    private Party sender(final String lastName) {
        return new Party("Jan", lastName, "jan@example.com", "500600700", "Kraków", "31-147", "Długa 1",
                CountryCode.PL);
    }
}
