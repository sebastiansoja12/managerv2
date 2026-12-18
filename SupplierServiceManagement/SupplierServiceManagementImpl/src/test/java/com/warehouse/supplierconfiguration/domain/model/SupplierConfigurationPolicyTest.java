package com.warehouse.supplierconfiguration.domain.model;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.supplierconfiguration.SupplierConfigurationFixture;
import com.warehouse.supplierconfiguration.domain.enumeration.SupplierConfigurationViolationCode;
import com.warehouse.supplierconfiguration.domain.exception.InvalidSupplierConfigurationException;
import com.warehouse.supplierconfiguration.domain.vo.OperatorBaseline;
import com.warehouse.supplierconfiguration.domain.vo.SupplierConfigurationValues;
import com.warehouse.supplierconfiguration.domain.vo.SupplierConfigurationViolation;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SupplierConfigurationPolicyTest {

    private static final SupplierId SUPPLIER_ID = new SupplierId(11L);
    private static final UserId CHANGED_BY = new UserId(101L);
    private static final Instant CHANGED_AT = Instant.parse("2026-12-17T09:00:00Z");
    private static final OperatorBaseline SIGNATURE_REQUIRED = new OperatorBaseline(
            Set.of(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY, SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE),
            Map.of(SupplierSetting.AUTO_GENERATE_LABELS, true),
            2);

    @Test
    void shouldTightenOperatorRequirementsAndLimitDeliveryAttemptsInEffectiveValues() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);

        final SupplierConfigurationValues effectiveValues = policy.applyTo(SupplierConfigurationValues.defaults());

        assertThat(effectiveValues.isEnabled(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE)).isTrue();
        assertThat(effectiveValues.maxDeliveryAttempts()).isEqualTo(2);
    }

    @Test
    void shouldKeepCourierDeliveryAttemptsBelowOperatorLimit() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);

        final SupplierConfigurationValues effectiveValues = policy.applyTo(
                SupplierConfigurationValues.defaults().withMaxDeliveryAttempts(1));

        assertThat(effectiveValues.maxDeliveryAttempts()).isEqualTo(1);
    }

    @Test
    void shouldRejectCourierValueRelaxingOperatorRequirement() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);
        final SupplierConfigurationValues requestedValues = configuration.effectiveValues(policy)
                .withSettings(Map.of(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, false));

        final InvalidSupplierConfigurationException exception = assertThrows(
                InvalidSupplierConfigurationException.class,
                () -> configuration.change(requestedValues, policy, CHANGED_BY, CHANGED_AT));

        assertThat(exception.getViolations()).containsExactly(new SupplierConfigurationViolation(
                "REQUIRE_RECIPIENT_SIGNATURE", SupplierConfigurationViolationCode.RELAXES_OPERATOR_REQUIREMENT));
    }

    @Test
    void shouldRejectCourierDeliveryAttemptsAboveOperatorLimit() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);
        final SupplierConfigurationValues requestedValues = configuration.effectiveValues(policy)
                .withMaxDeliveryAttempts(3);

        final InvalidSupplierConfigurationException exception = assertThrows(
                InvalidSupplierConfigurationException.class,
                () -> configuration.change(requestedValues, policy, CHANGED_BY, CHANGED_AT));

        assertThat(exception.getViolations()).containsExactly(new SupplierConfigurationViolation(
                "MAX_DELIVERY_ATTEMPTS", SupplierConfigurationViolationCode.EXCEEDS_OPERATOR_LIMIT));
    }

    @Test
    void shouldAcceptCourierTighteningOperatorBaseline() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);
        final SupplierConfigurationValues requestedValues = configuration.effectiveValues(policy)
                .withSettings(Map.of(SupplierSetting.REQUIRE_DELIVERY_PHOTO, true))
                .withMaxDeliveryAttempts(1);

        configuration.change(requestedValues, policy, CHANGED_BY, CHANGED_AT);

        assertThat(configuration.getValues().isEnabled(SupplierSetting.REQUIRE_DELIVERY_PHOTO)).isTrue();
        assertThat(configuration.getValues().maxDeliveryAttempts()).isEqualTo(1);
    }

    @Test
    void shouldUseOperatorPreferenceAsDefaultAndLetCourierOverrideIt() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);

        assertThat(configuration.effectiveValues(policy).isEnabled(SupplierSetting.AUTO_GENERATE_LABELS)).isTrue();

        configuration.change(configuration.effectiveValues(policy)
                .withSettings(Map.of(SupplierSetting.AUTO_GENERATE_LABELS, false)), policy, CHANGED_BY, CHANGED_AT);

        assertThat(configuration.effectiveValues(policy).isEnabled(SupplierSetting.AUTO_GENERATE_LABELS)).isFalse();
    }

    @Test
    void shouldFollowOperatorPreferenceChangedAfterConfigurationWasCreated() {
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty();

        configuration.change(configuration.effectiveValues(policy)
                .withSettings(Map.of(SupplierSetting.ALLOW_SHIPMENT_TRANSFER, true)), policy, CHANGED_BY, CHANGED_AT);

        assertThat(configuration.effectiveValues(policy.withOperatorBaseline(SIGNATURE_REQUIRED))
                .isEnabled(SupplierSetting.AUTO_GENERATE_LABELS)).isTrue();
    }

    @Test
    void shouldRestoreCourierValuesWhenOperatorRelaxesBaseline() {
        final SupplierConfigurationPolicy strictPolicy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);
        configuration.change(configuration.effectiveValues(strictPolicy)
                        .withSettings(Map.of(SupplierSetting.ALLOW_SHIPMENT_TRANSFER, true)), strictPolicy, CHANGED_BY,
                CHANGED_AT);

        final SupplierConfigurationValues effectiveValues = configuration
                .effectiveValues(SupplierConfigurationPolicy.empty());

        assertThat(effectiveValues.isEnabled(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE)).isFalse();
        assertThat(effectiveValues.maxDeliveryAttempts()).isEqualTo(3);
        assertThat(effectiveValues.isEnabled(SupplierSetting.ALLOW_SHIPMENT_TRANSFER)).isTrue();
    }

    @Test
    void shouldInheritOperatorPreferenceAgainAfterReset() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);
        configuration.change(configuration.effectiveValues(policy)
                .withSettings(Map.of(SupplierSetting.AUTO_GENERATE_LABELS, false)), policy, CHANGED_BY, CHANGED_AT);

        configuration.resetToDefaults(SupplierConfigurationPolicy.empty(), CHANGED_BY, CHANGED_AT);

        assertThat(configuration.isChanged()).isTrue();
        assertThat(configuration.effectiveValues(policy).isEnabled(SupplierSetting.AUTO_GENERATE_LABELS)).isTrue();
    }

    @Test
    void shouldAcceptPolicyChangeKeepingEntryStoredBeforeOperatorRequirement() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationFixture
                .policy(Map.of(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, false))
                .withOperatorBaseline(SIGNATURE_REQUIRED);

        policy.changeEnforcedSettings(Map.of(
                SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, false,
                SupplierSetting.NOTIFY_ABOUT_ROUTE_CHANGES, true), CHANGED_BY, CHANGED_AT);

        assertThat(policy.getEnforcedSettings()).containsEntry(SupplierSetting.NOTIFY_ABOUT_ROUTE_CHANGES, true);
        assertThat(policy.effectiveEnforcedSettings())
                .containsEntry(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, true);
    }

    @Test
    void shouldLetOperatorRequirementWinOverPolicyRelaxingIt() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationFixture
                .policy(Map.of(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, false))
                .withOperatorBaseline(SIGNATURE_REQUIRED);
        final SupplierConfiguration configuration = SupplierConfiguration.createDefault(SUPPLIER_ID, CHANGED_AT);

        configuration.change(configuration.effectiveValues(policy), policy, CHANGED_BY, CHANGED_AT);

        assertThat(policy.effectiveEnforcedSettings())
                .containsEntry(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, true);
        assertThat(configuration.effectiveValues(policy).isEnabled(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE))
                .isTrue();
    }

    @Test
    void shouldRejectPolicyRelaxingOperatorRequirement() {
        final SupplierConfigurationPolicy policy = SupplierConfigurationPolicy.empty()
                .withOperatorBaseline(SIGNATURE_REQUIRED);

        final InvalidSupplierConfigurationException exception = assertThrows(
                InvalidSupplierConfigurationException.class,
                () -> policy.changeEnforcedSettings(Map.of(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE, false),
                        CHANGED_BY, CHANGED_AT));

        assertThat(exception.getViolations()).containsExactly(new SupplierConfigurationViolation(
                "REQUIRE_RECIPIENT_SIGNATURE", SupplierConfigurationViolationCode.RELAXES_OPERATOR_REQUIREMENT));
    }
}
