package com.warehouse.supplierconfiguration.domain.model;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.supplierconfiguration.domain.enumeration.SupplierConfigurationParameter;
import com.warehouse.supplierconfiguration.domain.enumeration.SupplierConfigurationViolationCode;
import com.warehouse.supplierconfiguration.domain.exception.InvalidSupplierConfigurationException;
import com.warehouse.supplierconfiguration.domain.vo.TenantBaseline;
import com.warehouse.supplierconfiguration.domain.vo.SupplierConfigurationPolicyId;
import com.warehouse.supplierconfiguration.domain.vo.SupplierConfigurationValues;
import com.warehouse.supplierconfiguration.domain.vo.SupplierConfigurationViolation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class SupplierConfigurationPolicy {

    private final SupplierConfigurationPolicyId policyId;
    private Map<SupplierSetting, Boolean> enforcedSettings;
    private final Long version;
    private Instant updatedAt;
    private UserId updatedBy;
    private final TenantBaseline tenantBaseline;

    public SupplierConfigurationPolicy(final SupplierConfigurationPolicyId policyId,
                                       final Map<SupplierSetting, Boolean> enforcedSettings,
                                       final Long version,
                                       final Instant updatedAt,
                                       final UserId updatedBy) {
        this(policyId, enforcedSettings, version, updatedAt, updatedBy, TenantBaseline.none());
    }

    private SupplierConfigurationPolicy(final SupplierConfigurationPolicyId policyId,
                                        final Map<SupplierSetting, Boolean> enforcedSettings,
                                        final Long version,
                                        final Instant updatedAt,
                                        final UserId updatedBy,
                                        final TenantBaseline tenantBaseline) {
        this.policyId = policyId;
        this.enforcedSettings = copy(enforcedSettings);
        this.version = version;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.tenantBaseline = tenantBaseline;
    }

    public static SupplierConfigurationPolicy empty() {
        return new SupplierConfigurationPolicy(SupplierConfigurationPolicyId.generate(), Map.of(), null, null, null);
    }

    public SupplierConfigurationPolicy withTenantBaseline(final TenantBaseline baseline) {
        return new SupplierConfigurationPolicy(policyId, enforcedSettings, version, updatedAt, updatedBy, baseline);
    }

    public void changeEnforcedSettings(final Map<SupplierSetting, Boolean> enforcedSettings,
                                       final UserId changedBy,
                                       final Instant timestamp) {
        validateConsistency(enforcedSettings);
        this.enforcedSettings = copy(enforcedSettings);
        this.updatedBy = changedBy;
        this.updatedAt = timestamp;
    }

    public Optional<Boolean> enforcedValue(final SupplierSetting setting) {
        return Optional.ofNullable(enforcedSettings.get(setting));
    }

    public SupplierConfigurationValues defaultValues() {
        return SupplierConfigurationValues.defaults().withSettings(tenantBaseline.preferenceDefaults());
    }

    public SupplierConfigurationValues resolve(final SupplierConfigurationValues values) {
        return values.withSettings(defaultValues().withSettings(values.settings()).settings());
    }

    public SupplierConfigurationValues applyTo(final SupplierConfigurationValues values) {
        final SupplierConfigurationValues enforcedValues = resolve(values)
                .withSettings(effectiveEnforcedSettings());
        return enforcedValues.withMaxDeliveryAttempts(
                tenantBaseline.limitDeliveryAttempts(enforcedValues.maxDeliveryAttempts()));
    }

    public List<SupplierConfigurationViolation> findViolations(final SupplierConfigurationValues values) {
        final List<SupplierConfigurationViolation> violations = new ArrayList<>();
        tenantBaseline.requiredSettings()
                .stream()
                .filter(setting -> !values.isEnabled(setting))
                .forEach(setting -> violations.add(new SupplierConfigurationViolation(setting.name(),
                        SupplierConfigurationViolationCode.RELAXES_TENANT_REQUIREMENT)));
        enforcedSettings.entrySet()
                .stream()
                .filter(entry -> !tenantBaseline.requires(entry.getKey()))
                .filter(entry -> values.isEnabled(entry.getKey()) != entry.getValue())
                .forEach(entry -> violations.add(new SupplierConfigurationViolation(entry.getKey().name(),
                        SupplierConfigurationViolationCode.ENFORCED_BY_POLICY)));
        if (tenantBaseline.isExceededBy(values.maxDeliveryAttempts())) {
            violations.add(new SupplierConfigurationViolation(
                    SupplierConfigurationParameter.MAX_DELIVERY_ATTEMPTS.name(),
                    SupplierConfigurationViolationCode.EXCEEDS_TENANT_LIMIT));
        }
        return violations;
    }

    public Map<SupplierSetting, Boolean> effectiveEnforcedSettings() {
        final EnumMap<SupplierSetting, Boolean> settings = new EnumMap<>(SupplierSetting.class);
        settings.putAll(enforcedSettings);
        tenantBaseline.requiredSettings().forEach(setting -> settings.put(setting, true));
        return Collections.unmodifiableMap(settings);
    }

    public Set<SupplierSetting> tenantRequiredSettings() {
        return tenantBaseline.requiredSettings();
    }

    private void validateConsistency(final Map<SupplierSetting, Boolean> requestedSettings) {
        final List<SupplierConfigurationViolation> violations = new ArrayList<>();
        requestedSettings.entrySet()
                .stream()
                .filter(entry -> Boolean.FALSE.equals(entry.getValue()))
                .filter(entry -> tenantBaseline.requires(entry.getKey()))
                .filter(entry -> !Boolean.FALSE.equals(enforcedSettings.get(entry.getKey())))
                .forEach(entry -> violations.add(new SupplierConfigurationViolation(entry.getKey().name(),
                        SupplierConfigurationViolationCode.RELAXES_TENANT_REQUIREMENT)));
        final boolean proofOfDeliveryDisabled = Boolean.FALSE.equals(
                requestedSettings.get(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY));
        final boolean confirmationRequired = Boolean.TRUE.equals(
                requestedSettings.get(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE))
                || Boolean.TRUE.equals(requestedSettings.get(SupplierSetting.REQUIRE_DELIVERY_PHOTO));
        if (proofOfDeliveryDisabled && confirmationRequired) {
            violations.add(new SupplierConfigurationViolation(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY.name(),
                    SupplierConfigurationViolationCode.ENFORCED_BY_POLICY));
        }
        if (!violations.isEmpty()) {
            throw new InvalidSupplierConfigurationException(violations);
        }
    }

    private static Map<SupplierSetting, Boolean> copy(final Map<SupplierSetting, Boolean> settings) {
        final EnumMap<SupplierSetting, Boolean> copiedSettings = new EnumMap<>(SupplierSetting.class);
        copiedSettings.putAll(settings);
        return Collections.unmodifiableMap(copiedSettings);
    }

    public SupplierConfigurationPolicyId getPolicyId() {
        return policyId;
    }

    public Map<SupplierSetting, Boolean> getEnforcedSettings() {
        return enforcedSettings;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UserId getUpdatedBy() {
        return updatedBy;
    }
}
