package com.delivery.user.domain.user.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneTest {

    @Test
    void shouldCreatePhoneWithDDI() {
        Phone phone = new Phone("+5511999999999");
        assertNotNull(phone);
        assertEquals("+5511999999999", phone.formatted());
    }

    @Test
    void shouldCreatePhoneFromRawDigits() {
        Phone phone = Phone.fromRawDigits("11999999999");
        assertEquals("+5511999999999", phone.formatted());
    }

    @Test
    void shouldCreatePhoneFromRawDigitsWithElevenDigits() {
        Phone phone = Phone.fromRawDigits("11988888888");
        assertEquals("+5511988888888", phone.formatted());
    }

    @Test
    void shouldCreatePhoneWithLandlineFromRawDigits() {
        Phone phone = Phone.fromRawDigits("1133333333");
        assertEquals("+551133333333", phone.formatted());
    }

    @Test
    void shouldRejectPhoneWithLessThanTenDigits() {
        assertThrows(IllegalArgumentException.class, () -> new Phone("+551199999999"));
    }

    @Test
    void shouldRejectPhoneWithMoreThanElevenDigits() {
        assertThrows(IllegalArgumentException.class, () -> new Phone("+551199999999999"));
    }

    @Test
    void shouldRejectBlankPhone() {
        assertThrows(IllegalArgumentException.class, () -> new Phone(""));
    }

    @Test
    void shouldRejectNullPhone() {
        assertThrows(IllegalArgumentException.class, () -> new Phone(null));
    }

    @Test
    void shouldRejectNullRawDigits() {
        assertThrows(IllegalArgumentException.class, () -> Phone.fromRawDigits(null));
    }

    @Test
    void shouldRejectBlankRawDigits() {
        assertThrows(IllegalArgumentException.class, () -> Phone.fromRawDigits(""));
    }

    @Test
    void shouldStripNonDigitsFromRawInput() {
        Phone phone = Phone.fromRawDigits("(11) 99999-9999");
        assertEquals("+5511999999999", phone.formatted());
    }

    @Test
    void shouldPreserveEquality() {
        Phone phone1 = new Phone("+5511999999999");
        Phone phone2 = new Phone("+5511999999999");
        assertEquals(phone1, phone2);
        assertEquals(phone1.hashCode(), phone2.hashCode());
    }
}
