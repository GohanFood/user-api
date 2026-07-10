package com.delivery.user.domain.user.vo;

import com.delivery.user.domain.user.exception.InvalidCpfException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CpfTest {

    @Test
    void shouldCreateValidFormattedCpf() {
        Cpf cpf = new Cpf("123.456.789-00");
        assertNotNull(cpf);
        assertEquals("123.456.789-00", cpf.formatted());
    }

    @Test
    void shouldCreateValidUnformattedCpf() {
        Cpf cpf = new Cpf("12345678900");
        assertNotNull(cpf);
        assertEquals("123.456.789-00", cpf.formatted());
    }

    @Test
    void shouldAcceptValidCpfWithLeadingZeros() {
        Cpf cpf = new Cpf("069.471.656-08");
        assertNotNull(cpf);
        assertEquals("069.471.656-08", cpf.formatted());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "111.111.111-11",
            "222.222.222-22",
            "333.333.333-33",
            "444.444.444-44",
            "555.555.555-55",
            "666.666.666-66",
            "777.777.777-77",
            "888.888.888-88",
            "999.999.999-99"
    })
    void shouldRejectAllSameDigitCpfs(String cpfValue) {
        assertThrows(InvalidCpfException.class, () -> new Cpf(cpfValue));
    }

    @Test
    void shouldRejectCpfWithWrongChecksum() {
        assertThrows(InvalidCpfException.class, () -> new Cpf("123.456.789-01"));
    }

    @Test
    void shouldRejectCpfWithWrongLength() {
        assertThrows(InvalidCpfException.class, () -> new Cpf("123.456.789"));
    }

    @Test
    void shouldRejectCpfWithExtraDigits() {
        assertThrows(InvalidCpfException.class, () -> new Cpf("123.456.789-000"));
    }

    @Test
    void shouldRejectBlankCpf() {
        assertThrows(InvalidCpfException.class, () -> new Cpf(""));
    }

    @Test
    void shouldRejectNullCpf() {
        assertThrows(InvalidCpfException.class, () -> new Cpf(null));
    }

    @Test
    void shouldRejectCpfWithLetters() {
        assertThrows(InvalidCpfException.class, () -> new Cpf("abc.def.ghi-jk"));
    }

    @Test
    void shouldPreserveEquality() {
        Cpf cpf1 = new Cpf("123.456.789-00");
        Cpf cpf2 = new Cpf("12345678900");
        assertEquals(cpf1, cpf2);
        assertEquals(cpf1.hashCode(), cpf2.hashCode());
    }

    @Test
    void shouldFormatOnlyDigits() {
        Cpf cpf = new Cpf("52998224725");
        assertEquals("529.982.247-25", cpf.formatted());
    }
}
