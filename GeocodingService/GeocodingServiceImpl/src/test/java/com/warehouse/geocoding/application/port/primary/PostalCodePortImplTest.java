package com.warehouse.geocoding.application.port.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.geocoding.application.port.secondary.PostalCodeRepository;
import com.warehouse.geocoding.application.service.PostalCodeFinder;
import com.warehouse.geocoding.domain.vo.Coordinates;
import com.warehouse.geocoding.domain.vo.PostalCode;

class PostalCodePortImplTest {

    private PostalCodeRepository postalCodeRepository;

    private PostalCodePort postalCodePort;

    @BeforeEach
    void setUp() {
        this.postalCodeRepository = mock(PostalCodeRepository.class);
        this.postalCodePort = new PostalCodePortImpl(new PostalCodeFinder(this.postalCodeRepository));
        when(this.postalCodeRepository.findByPostalCode("40-001")).thenReturn(List.of(
                postalCode("40-001", "Katowice")));
        when(this.postalCodeRepository.findByPostalCode("83-441")).thenReturn(List.of(
                postalCode("83-441", "Abisynia (Wiele)"), postalCode("83-441", "Wiele")));
    }

    @ParameterizedTest
    @CsvSource(ignoreLeadingAndTrailingWhitespace = false, value = {
            "40-001,Katowice",
            "40-001,KATOWICE",
            "40-001, katowice ",
            " 40-001 ,Katowice",
            "40001,Katowice",
            "83-441,Wiele",
            "83-441,Abisynia",
            "83-441,Abisynia (Wiele)"
    })
    void shouldMatchCityOfPostalCode(final String postalCode, final String city) {
        assertThat(this.postalCodePort.cityMatches(postalCode, city)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "40-001,Gdańsk",
            "40-001,Kato",
            "40-001,",
            "83-441,Katowice",
            "99-999,Katowice",
            ",Katowice"
    })
    void shouldNotMatchCityOutsidePostalCode(final String postalCode, final String city) {
        assertThat(this.postalCodePort.cityMatches(postalCode, city)).isFalse();
    }

    @Test
    void shouldFindCountryOfPostalCodeWithoutSeparator() {
        assertThat(this.postalCodePort.findCountryCode("40001", null)).contains(CountryCode.PL);
    }

    @Test
    void shouldNotFindCountryOfUnknownOrBlankPostalCode() {
        assertThat(this.postalCodePort.findCountryCode("99-999", "Katowice")).isEmpty();
        assertThat(this.postalCodePort.findCountryCode(" ", "Katowice")).isEmpty();
    }

    @Test
    void shouldSearchByPostalCodePrefixWithSeparator() {
        final List<PostalCode> found = List.of(postalCode("40-001", "Katowice"));
        when(this.postalCodeRepository.findByPostalCodePrefix("40-0")).thenReturn(found);

        assertThat(this.postalCodePort.search("400")).isEqualTo(found);
    }

    private PostalCode postalCode(final String code, final String city) {
        return new PostalCode(CountryCode.PL, code, city, "83", new Coordinates(50.0, 19.0));
    }
}
