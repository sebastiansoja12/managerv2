package com.warehouse.supplierconfiguration.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.SupplierSetting;
import com.warehouse.organisationstructure.api.dto.ProofOfDeliveryModeDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelFormatDto;
import com.warehouse.supplierconfiguration.domain.vo.OperatorBaseline;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class OperatorBaselineMapperTest {

    @Test
    void shouldReturnNoBaselineWhenOperatorHasNoConfiguration() {
        assertThat(OperatorBaselineMapper.map(null)).isEqualTo(OperatorBaseline.none());
    }

    @Test
    void shouldMapOperatorConfigurationToCourierBaseline() {
        final OperatorBaseline baseline = OperatorBaselineMapper.map(configuration(
                ProofOfDeliveryModeDto.SIGNATURE_AND_PHOTO, 2, true));

        assertThat(baseline.requiredSettings()).containsExactlyInAnyOrder(
                SupplierSetting.REQUIRE_PROOF_OF_DELIVERY,
                SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE,
                SupplierSetting.REQUIRE_DELIVERY_PHOTO);
        assertThat(baseline.maxDeliveryAttempts()).isEqualTo(2);
        assertThat(baseline.preferenceDefaults()).containsEntry(SupplierSetting.AUTO_GENERATE_LABELS, true);
    }

    @Test
    void shouldRequireNothingWhenOperatorDoesNotRequireProofOfDelivery() {
        final OperatorBaseline baseline = OperatorBaselineMapper.map(configuration(ProofOfDeliveryModeDto.NONE, 0,
                false));

        assertThat(baseline.requiredSettings()).isEmpty();
        assertThat(baseline.maxDeliveryAttempts()).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = ProofOfDeliveryModeDto.class, names = {"SIGNATURE", "PHOTO"})
    void shouldRequireProofOfDeliveryForEachConfirmationMode(final ProofOfDeliveryModeDto mode) {
        final OperatorBaseline baseline = OperatorBaselineMapper.map(configuration(mode, 3, false));

        assertThat(baseline.requires(SupplierSetting.REQUIRE_PROOF_OF_DELIVERY)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = ProofOfDeliveryModeDto.class, names = {"SIGNATURE", "SIGNATURE_AND_PHOTO"})
    void shouldRequireRecipientSignatureForSignatureModes(final ProofOfDeliveryModeDto mode) {
        final OperatorBaseline baseline = OperatorBaselineMapper.map(configuration(mode, 3, false));

        assertThat(baseline.requires(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = ProofOfDeliveryModeDto.class, names = {"NONE", "PHOTO"})
    void shouldNotRequireRecipientSignatureForOtherModes(final ProofOfDeliveryModeDto mode) {
        final OperatorBaseline baseline = OperatorBaselineMapper.map(configuration(mode, 3, false));

        assertThat(baseline.requires(SupplierSetting.REQUIRE_RECIPIENT_SIGNATURE)).isFalse();
    }

    private ShipmentConfigurationDto configuration(final ProofOfDeliveryModeDto proofOfDelivery,
                                                   final int maxDeliveryAttempts,
                                                   final boolean autoGenerateLabels) {
        return new ShipmentConfigurationDto(null,
                new ShipmentLabelConfigurationDto(autoGenerateLabels, false, false, ShipmentLabelFormatDto.values()[0]),
                null, null, null, null,
                new ShipmentDeliveryConfigurationDto(false, proofOfDelivery, maxDeliveryAttempts, false, false, true),
                null, null, null, null);
    }
}
