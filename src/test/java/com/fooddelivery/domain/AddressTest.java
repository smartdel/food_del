
package com.fooddelivery.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {

    @Test
    void constructorStoresTrimmedFields() {
        Address address =
                new Address(" Main Street ", " Nablus ", " North ");

        assertEquals("Main Street", address.getStreet());
        assertEquals("Nablus", address.getCity());
        assertEquals("North", address.getZone());
    }

    @Test
    void constructorRejectsNullOrBlankFields() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Address(null, "Nablus", "North")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Address(" ", "Nablus", "North")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Address("Street", null, "North")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Address("Street", " ", "North")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Address("Street", "Nablus", null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Address("Street", "Nablus", " "))
        );
    }

    @Test
    void settersUpdateFieldsAndTrimValues() {
        Address address = new Address("Street", "City", "Zone");

        address.setStreet(" New Street ");
        address.setCity(" Nablus ");
        address.setZone(" North ");

        assertEquals("New Street", address.getStreet());
        assertEquals("Nablus", address.getCity());
        assertEquals("North", address.getZone());
    }

    @Test
    void settersRejectInvalidValues() {
        Address address = new Address("Street", "City", "Zone");

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> address.setStreet(" ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> address.setCity(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> address.setZone(""))
        );
    }

    @Test
    void toStringReturnsFormattedAddress() {
        Address address = new Address("Main Street", "Nablus", "North");

        assertEquals("Main Street, Nablus, North",
                address.toString());
    }
}
