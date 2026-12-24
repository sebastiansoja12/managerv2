package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.CommunicationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.CurrencyCode;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.CustomerLanguage;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DeliveryAreaMode;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentCapacityPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentDeliveryAreaPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DuplicateScanPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.FleetConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.LengthUnit;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointCollectionPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.RecipientVerificationMethod;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.RegionalConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.RegionalDateFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.ScanErrorFeedback;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.SortingConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.UncoveredPostalCodePolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.UnresolvedDestinationPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.WeightUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisTenantConfigurationCacheTest {

    private static final String KEY = RedisTenantConfigurationCache.key(TenantTestFixtures.TENANT_ID);

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RedisTenantConfigurationCache cache;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cache = new RedisTenantConfigurationCache(redisTemplate);
    }

    @Test
    void shouldRoundTripConfigurationThroughRedis() {
        final TenantConfiguration configuration = TenantTestFixtures.configuration()
                .withDepartmentConfiguration(new DepartmentConfiguration(true, false, true, false,
                        new DepartmentDeliveryAreaPolicy(DeliveryAreaMode.RADIUS, 40, false, true,
                                UncoveredPostalCodePolicy.BLOCK),
                        null, null, new DepartmentCapacityPolicy(1500, 90, true, 25), null))
                .withFleetConfiguration(new FleetConfiguration(14, 21, 8, 30, false, 15, 33))
                .withCommunicationConfiguration(new CommunicationConfiguration("Manager", "kontakt@example.com",
                        "Stopka", "https://example.com/logo.png", "#123ABC", CustomerLanguage.DE, 90, false, 5))
                .withRegionalConfiguration(new RegionalConfiguration("Europe/Berlin", RegionalDateFormat.YYYY_MM_DD,
                        CurrencyCode.EUR, WeightUnit.LB, LengthUnit.IN, "07:30", "15:30", true, false))
                .withSortingConfiguration(new SortingConfiguration(true, false, true, DuplicateScanPolicy.BLOCK,
                        UnresolvedDestinationPolicy.BLOCK, "R-99", false, ScanErrorFeedback.VIBRATION, 12))
                .withPickupPointConfiguration(new PickupPointConfiguration(null,
                        new PickupPointCollectionPolicy(RecipientVerificationMethod.SMS_CODE, 8, 48, 3, false, 1,
                                false, 1),
                        null, null, null, null));
        final ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);

        cache.put(TenantTestFixtures.TENANT_ID, configuration);
        verify(valueOperations).set(eq(KEY), json.capture(), eq(RedisTenantConfigurationCache.CONFIGURATION_TTL));
        when(valueOperations.get(KEY)).thenReturn(json.getValue());

        final Optional<TenantConfiguration> cached = cache.find(TenantTestFixtures.TENANT_ID);

        assertThat(cached).isPresent();
        assertThat(RedisTenantConfigurationCache.JSON_MAPPER.writeValueAsString(cached.get()))
                .isEqualTo(json.getValue());
        assertThat(cached.get().getDepartmentConfiguration().isAutoAssignDeliveryAreas()).isTrue();
        assertThat(cached.get().getDepartmentConfiguration().isPreventDepartmentDeletion()).isTrue();
        assertThat(cached.get().getDepartmentConfiguration().getDeliveryAreaPolicy().getDeliveryAreaMode())
                .isEqualTo(DeliveryAreaMode.RADIUS);
        assertThat(cached.get().getDepartmentConfiguration().getCapacityPolicy().getDefaultDailyCapacity())
                .isEqualTo(1500);
        assertThat(cached.get().getDepartmentConfiguration().getConnectionPolicy().getSortingCenterConnectionCount())
                .isEqualTo(1);
        assertThat(cached.get().isEnabled(Feature.INTERNATIONAL_SHIPPING))
                .isEqualTo(configuration.isEnabled(Feature.INTERNATIONAL_SHIPPING));
        assertThat(cached.get().getShipmentConfiguration().getTrackingNumberRule().getPrefixMode())
                .isEqualTo(configuration.getShipmentConfiguration().getTrackingNumberRule().getPrefixMode());        assertThat(cached.get().getFleetConfiguration().getDefaultVehiclePalletCapacity()).isEqualTo(33);
        assertThat(cached.get().getCommunicationConfiguration().getDefaultCustomerLanguage())
                .isEqualTo(CustomerLanguage.DE);
        assertThat(cached.get().getRegionalConfiguration().getTimeZone()).isEqualTo("Europe/Berlin");
        assertThat(cached.get().getRegionalConfiguration().getCurrency()).isEqualTo(CurrencyCode.EUR);
        assertThat(cached.get().getSortingConfiguration().getDuplicateScanPolicy())
                .isEqualTo(DuplicateScanPolicy.BLOCK);
        assertThat(cached.get().getSortingConfiguration().getExceptionRampCode()).isEqualTo("R-99");
        assertThat(cached.get().getPickupPointConfiguration().getCollectionPolicy().getVerificationMethod())
                .isEqualTo(RecipientVerificationMethod.SMS_CODE);
        assertThat(cached.get().getPickupPointConfiguration().getDefaultsPolicy().getWeekdayOpeningTime())
                .isEqualTo("08:00");
    }

    @Test
    void shouldEvictEntryThatCannotBeRead() {
        when(valueOperations.get(KEY)).thenReturn("{not json");

        assertThat(cache.find(TenantTestFixtures.TENANT_ID)).isEmpty();
        verify(redisTemplate).delete(KEY);
    }

    @Test
    void shouldFallBackToMissWhenRedisIsUnavailable() {
        when(valueOperations.get(anyString())).thenThrow(new RedisConnectionFailureException("down"));

        assertThat(cache.find(TenantTestFixtures.TENANT_ID)).isEmpty();
    }

    @Test
    void shouldIgnoreEvictionFailure() {
        when(redisTemplate.delete(KEY)).thenThrow(new RedisConnectionFailureException("down"));

        cache.evict(TenantTestFixtures.TENANT_ID);
    }

    @Test
    void shouldUseDedicatedKeyWithTtl() {
        assertThat(KEY).isEqualTo("organisation:tenant:" + TenantTestFixtures.TENANT_ID.value()
                + ":configuration:v2");
        assertThat(RedisTenantConfigurationCache.CONFIGURATION_TTL).isEqualTo(Duration.ofMinutes(10));
    }

    @Test
    void shouldDefaultPaymentDeadlineWhenMissingInCachedConfiguration() {
        final ShipmentPaymentConfiguration configuration = RedisTenantConfigurationCache.JSON_MAPPER.readValue("""
                {"allowCashOnDelivery":true,"maxCashOnDeliveryAmount":5000.0,
                 "cashOnDeliveryPaymentMethod":"BOTH","requireInsuranceAboveValue":0.0}""",
                ShipmentPaymentConfiguration.class);

        assertThat(configuration.getPaymentDeadlineHours())
                .isEqualTo(ShipmentPaymentConfiguration.DEFAULT_PAYMENT_DEADLINE_HOURS);
    }
}
