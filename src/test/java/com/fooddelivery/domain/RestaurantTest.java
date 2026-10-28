package com.fooddelivery.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantTest {

    private Restaurant restaurant;
    private MenuItem availableItem;
    private MenuItem unavailableItem;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant(1L, "Pizza House", true);

        availableItem = new MenuItem(
                1L, "Margherita", "Cheese pizza", 18.0, true
        );

        unavailableItem = new MenuItem(
                2L, "Pepperoni", "Pepperoni pizza", 25.0, false
        );
    }

    @Test
    @DisplayName("Constructor initializes restaurant fields")
    void constructorSetsRestaurantFields() {
        assertEquals(1L, restaurant.getId());
        assertEquals("Pizza House", restaurant.getName());
        assertTrue(restaurant.isOpen());
        assertNotNull(restaurant.getMenuItems());
        assertTrue(restaurant.getMenuItems().isEmpty());
    }

    @Test
    @DisplayName("Constructor trims restaurant name")
    void constructorTrimsName() {
        Restaurant result = new Restaurant(2L, "  Burger House  ", false);

        assertEquals("Burger House", result.getName());
        assertFalse(result.isOpen());
    }

    @Test
    @DisplayName("Constructor rejects null ID")
    void constructorRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(null, "Pizza House", true)
        );
    }

    @Test
    @DisplayName("Constructor rejects zero ID")
    void constructorRejectsZeroId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(0L, "Pizza House", true)
        );
    }

    @Test
    @DisplayName("Constructor rejects negative ID")
    void constructorRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(-1L, "Pizza House", true)
        );
    }

    @Test
    @DisplayName("Constructor rejects null name")
    void constructorRejectsNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(1L, null, true)
        );
    }

    @Test
    @DisplayName("Constructor rejects empty name")
    void constructorRejectsEmptyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(1L, "", true)
        );
    }

    @Test
    @DisplayName("Constructor rejects whitespace-only name")
    void constructorRejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(1L, "   ", true)
        );
    }

    @Test
    @DisplayName("Full constructor initializes delivery and location fields")
    void fullConstructorSetsFields() {
        Restaurant result = new Restaurant(
                2L, "  Burger House  ", true,
                "  North  ", 25.0, 31.9, 35.2
        );

        assertEquals(2L, result.getId());
        assertEquals("Burger House", result.getName());
        assertEquals("North", result.getDeliveryZone());
        assertEquals(25.0, result.getMinimumOrderValue(), 0.001);
        assertEquals(31.9, result.getLatitude(), 0.001);
        assertEquals(35.2, result.getLongitude(), 0.001);
    }

    @Test
    @DisplayName("Full constructor rejects invalid delivery zone")
    void fullConstructorRejectsInvalidDeliveryZone() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(
                        2L, "Burger House", true,
                        null, 10.0, 31.9, 35.2
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(
                        2L, "Burger House", true,
                        "   ", 10.0, 31.9, 35.2
                )
        );
    }

    @Test
    @DisplayName("Full constructor rejects invalid minimum order value")
    void fullConstructorRejectsInvalidMinimumOrderValue() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(
                        2L, "Burger House", true,
                        "North", -1.0, 31.9, 35.2
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(
                        2L, "Burger House", true,
                        "North", Double.NaN, 31.9, 35.2
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Restaurant(
                        2L, "Burger House", true,
                        "North", Double.POSITIVE_INFINITY, 31.9, 35.2
                )
        );
    }

    @Test
    @DisplayName("setOpen updates restaurant status")
    void setOpenChangesRestaurantStatus() {
        restaurant.setOpen(false);
        assertFalse(restaurant.isOpen());

        restaurant.setOpen(true);
        assertTrue(restaurant.isOpen());
    }

    @Test
    @DisplayName("addMenuItem adds an item")
    void addMenuItemAddsItemToMenu() {
        restaurant.addMenuItem(availableItem);

        assertEquals(1, restaurant.getMenuItems().size());
        assertSame(availableItem, restaurant.getMenuItems().get(0));
    }

    @Test
    @DisplayName("addMenuItem rejects null")
    void addNullMenuItemThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.addMenuItem(null)
        );

        assertTrue(restaurant.getMenuItems().isEmpty());
    }

    @Test
    @DisplayName("getMenuItems returns an unmodifiable list")
    void getMenuItemsReturnsUnmodifiableList() {
        restaurant.addMenuItem(availableItem);

        List<MenuItem> items = restaurant.getMenuItems();

        assertThrows(
                UnsupportedOperationException.class,
                () -> items.add(unavailableItem)
        );

        assertEquals(1, restaurant.getMenuItems().size());
    }

    @Test
    @DisplayName("getAvailableMenuItems filters unavailable items")
    void getAvailableMenuItemsReturnsOnlyAvailableItems() {
        restaurant.addMenuItem(availableItem);
        restaurant.addMenuItem(unavailableItem);

        List<MenuItem> result = restaurant.getAvailableMenuItems();

        assertEquals(1, result.size());
        assertSame(availableItem, result.get(0));
    }

    @Test
    @DisplayName("getAvailableMenuItems returns empty list for empty menu")
    void getAvailableMenuItemsReturnsEmptyListForEmptyMenu() {
        assertTrue(restaurant.getAvailableMenuItems().isEmpty());
    }

    @Test
    @DisplayName("getAvailableMenuItems returns empty list if all items are unavailable")
    void getAvailableMenuItemsReturnsEmptyWhenAllUnavailable() {
        restaurant.addMenuItem(unavailableItem);

        assertTrue(restaurant.getAvailableMenuItems().isEmpty());
    }

    @Test
    @DisplayName("Available menu list reflects later availability changes")
    void getAvailableMenuItemsReflectsAvailabilityChanges() {
        restaurant.addMenuItem(availableItem);

        assertEquals(1, restaurant.getAvailableMenuItems().size());

        availableItem.setAvailable(false);
        assertTrue(restaurant.getAvailableMenuItems().isEmpty());

        availableItem.setAvailable(true);
        assertEquals(1, restaurant.getAvailableMenuItems().size());
    }

    @Test
    @DisplayName("Delivery zone is trimmed and stored")
    void setDeliveryZoneStoresTrimmedZone() {
        restaurant.setDeliveryZone("  North  ");

        assertEquals("North", restaurant.getDeliveryZone());
    }

    @Test
    @DisplayName("Delivery zone rejects null")
    void setNullDeliveryZoneThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setDeliveryZone(null)
        );
    }

    @Test
    @DisplayName("Delivery zone rejects blank input")
    void setBlankDeliveryZoneThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setDeliveryZone("   ")
        );
    }


    @Test
    @DisplayName("Minimum order value accepts a valid value")
    void setMinimumOrderValueStoresValidValue() {
        restaurant.setMinimumOrderValue(30.0);

        assertEquals(30.0, restaurant.getMinimumOrderValue(), 0.001);
    }

    @Test
    @DisplayName("Minimum order value accepts zero")
    void setZeroMinimumOrderValueIsAllowed() {
        restaurant.setMinimumOrderValue(0.0);

        assertEquals(0.0, restaurant.getMinimumOrderValue(), 0.001);
    }

    @Test
    @DisplayName("Minimum order value rejects negative values")
    void setNegativeMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(-1.0)
        );
    }

    @Test
    @DisplayName("Minimum order value rejects NaN")
    void setNaNMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(Double.NaN)
        );
    }

    @Test
    @DisplayName("Minimum order value rejects positive infinity")
    void setPositiveInfinityMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(Double.POSITIVE_INFINITY)
        );
    }

    @Test
    @DisplayName("Minimum order value rejects negative infinity")
    void setNegativeInfinityMinimumOrderValueThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.setMinimumOrderValue(Double.NEGATIVE_INFINITY)
        );
    }

    @Test
    @DisplayName("Latitude getter and setter work")
    void latitudeGetterAndSetterWork() {
        restaurant.setLatitude(31.9);

        assertEquals(31.9, restaurant.getLatitude(), 0.001);
    }

    @Test
    @DisplayName("Longitude getter and setter work")
    void longitudeGetterAndSetterWork() {
        restaurant.setLongitude(35.2);

        assertEquals(35.2, restaurant.getLongitude(), 0.001);
    }

    @Test
    @DisplayName("Coordinates can store zero")
    void coordinatesCanBeZero() {
        restaurant.setLatitude(0.0);
        restaurant.setLongitude(0.0);

        assertEquals(0.0, restaurant.getLatitude(), 0.001);
        assertEquals(0.0, restaurant.getLongitude(), 0.001);
    }

    @Test
    @DisplayName("Peak-hour defaults are initialized correctly")
    void peakHourDefaultsAreCorrect() {
        assertFalse(restaurant.isPeakHourPricingEnabled());
        assertEquals(LocalTime.of(12, 0), restaurant.getPeakHourStart());
        assertEquals(LocalTime.of(14, 0), restaurant.getPeakHourEnd());
        assertEquals(1.5, restaurant.getPeakHourMultiplier(), 0.001);
    }

    @Test
    @DisplayName("Peak-hour configuration stores valid settings")
    void configurePeakHourPricingStoresSettings() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(17, 0),
                LocalTime.of(20, 0), 2.0
        );

        assertTrue(restaurant.isPeakHourPricingEnabled());
        assertEquals(LocalTime.of(17, 0), restaurant.getPeakHourStart());
        assertEquals(LocalTime.of(20, 0), restaurant.getPeakHourEnd());
        assertEquals(2.0, restaurant.getPeakHourMultiplier(), 0.001);
    }

    @Test
    @DisplayName("Peak-hour configuration can be disabled")
    void configurePeakHourPricingCanBeDisabled() {
        restaurant.configurePeakHourPricing(
                false, LocalTime.of(17, 0),
                LocalTime.of(20, 0), 1.5
        );

        assertFalse(restaurant.isPeakHourPricingEnabled());
    }

    @Test
    @DisplayName("Peak-hour configuration rejects null start")
    void configurePeakHourPricingRejectsNullStart() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePeakHourPricing(
                        true, null, LocalTime.of(14, 0), 1.5
                )
        );
    }

    @Test
    @DisplayName("Peak-hour configuration rejects null end")
    void configurePeakHourPricingRejectsNullEnd() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePeakHourPricing(
                        true, LocalTime.of(12, 0), null, 1.5
                )
        );
    }

    @Test
    @DisplayName("Peak-hour configuration rejects equal times")
    void configurePeakHourPricingRejectsEqualTimes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePeakHourPricing(
                        true, LocalTime.of(12, 0),
                        LocalTime.of(12, 0), 1.5
                )
        );
    }

    @Test
    @DisplayName("Peak-hour configuration rejects multiplier below one")
    void configurePeakHourPricingRejectsMultiplierBelowOne() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePeakHourPricing(
                        true, LocalTime.of(12, 0),
                        LocalTime.of(14, 0), 0.99
                )
        );
    }

    @Test
    @DisplayName("Peak-hour configuration rejects NaN multiplier")
    void configurePeakHourPricingRejectsNaNMultiplier() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePeakHourPricing(
                        true, LocalTime.of(12, 0),
                        LocalTime.of(14, 0), Double.NaN
                )
        );
    }

    @Test
    @DisplayName("Peak-hour configuration rejects infinite multiplier")
    void configurePeakHourPricingRejectsInfiniteMultiplier() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePeakHourPricing(
                        true, LocalTime.of(12, 0),
                        LocalTime.of(14, 0), Double.POSITIVE_INFINITY
                )
        );
    }

    @Test
    @DisplayName("Peak-hour configuration accepts multiplier exactly one")
    void configurePeakHourPricingAcceptsMultiplierOne() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(12, 0),
                LocalTime.of(14, 0), 1.0
        );

        assertEquals(1.0, restaurant.getPeakHourMultiplier(), 0.001);
    }

    @Test
    @DisplayName("Peak-hour check is false when pricing is disabled")
    void isPeakHourNowReturnsFalseWhenDisabled() {
        assertFalse(restaurant.isPeakHourNow(LocalTime.of(13, 0)));
    }

    @Test
    @DisplayName("Peak-hour check is false for null time")
    void isPeakHourNowReturnsFalseForNullTime() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(12, 0),
                LocalTime.of(14, 0), 1.5
        );

        assertFalse(restaurant.isPeakHourNow(null));
    }

    @Test
    @DisplayName("Peak-hour check includes start time")
    void isPeakHourNowIncludesStartTime() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(12, 0),
                LocalTime.of(14, 0), 1.5
        );

        assertTrue(restaurant.isPeakHourNow(LocalTime.of(12, 0)));
    }

    @Test
    @DisplayName("Peak-hour check includes time inside interval")
    void isPeakHourNowIncludesTimeInsideInterval() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(12, 0),
                LocalTime.of(14, 0), 1.5
        );

        assertTrue(restaurant.isPeakHourNow(LocalTime.of(13, 0)));
    }

    @Test
    @DisplayName("Peak-hour check excludes end time")
    void isPeakHourNowExcludesEndTime() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(12, 0),
                LocalTime.of(14, 0), 1.5
        );

        assertFalse(restaurant.isPeakHourNow(LocalTime.of(14, 0)));
    }

    @Test
    @DisplayName("Peak-hour check excludes times outside interval")
    void isPeakHourNowExcludesOutsideTimes() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(12, 0),
                LocalTime.of(14, 0), 1.5
        );

        assertFalse(restaurant.isPeakHourNow(LocalTime.of(11, 59)));
        assertFalse(restaurant.isPeakHourNow(LocalTime.of(14, 1)));
    }

    @Test
    @DisplayName("Peak-hour check supports an interval crossing midnight")
    void isPeakHourNowSupportsMidnightCrossing() {
        restaurant.configurePeakHourPricing(
                true, LocalTime.of(22, 0),
                LocalTime.of(2, 0), 1.5
        );

        assertTrue(restaurant.isPeakHourNow(LocalTime.of(22, 0)));
        assertTrue(restaurant.isPeakHourNow(LocalTime.of(23, 30)));
        assertTrue(restaurant.isPeakHourNow(LocalTime.of(0, 30)));
        assertTrue(restaurant.isPeakHourNow(LocalTime.of(1, 59)));

        assertFalse(restaurant.isPeakHourNow(LocalTime.of(2, 0)));
        assertFalse(restaurant.isPeakHourNow(LocalTime.of(12, 0)));
    }


    @Test
    @DisplayName("Promotion defaults are initialized correctly")
    void promotionDefaultsAreCorrect() {
        assertFalse(restaurant.isPromotionEnabled());
        assertEquals(20.0, restaurant.getPromotionPercent(), 0.001);
    }

    @Test
    @DisplayName("Promotion configuration stores valid values")
    void configurePromotionStoresValues() {
        restaurant.configurePromotion(true, 15.0);

        assertTrue(restaurant.isPromotionEnabled());
        assertEquals(15.0, restaurant.getPromotionPercent(), 0.001);
    }

    @Test
    @DisplayName("Promotion can be disabled")
    void configurePromotionCanBeDisabled() {
        restaurant.configurePromotion(false, 15.0);

        assertFalse(restaurant.isPromotionEnabled());
        assertEquals(15.0, restaurant.getPromotionPercent(), 0.001);
    }

    @Test
    @DisplayName("Promotion accepts zero percent")
    void configurePromotionAcceptsZeroPercent() {
        restaurant.configurePromotion(true, 0.0);

        assertTrue(restaurant.isPromotionEnabled());
        assertEquals(0.0, restaurant.getPromotionPercent(), 0.001);
    }

    @Test
    @DisplayName("Promotion accepts 100 percent")
    void configurePromotionAccepts100Percent() {
        restaurant.configurePromotion(true, 100.0);

        assertEquals(100.0, restaurant.getPromotionPercent(), 0.001);
    }

    @Test
    @DisplayName("Promotion rejects negative percentage")
    void configurePromotionRejectsNegativePercent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePromotion(true, -0.01)
        );
    }

    @Test
    @DisplayName("Promotion rejects percentage above 100")
    void configurePromotionRejectsPercentAbove100() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePromotion(true, 100.01)
        );
    }

    @Test
    @DisplayName("Promotion rejects NaN percentage")
    void configurePromotionRejectsNaN() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePromotion(true, Double.NaN)
        );
    }

    @Test
    @DisplayName("Promotion rejects positive infinity")
    void configurePromotionRejectsPositiveInfinity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePromotion(
                        true, Double.POSITIVE_INFINITY
                )
        );
    }

    @Test
    @DisplayName("Promotion rejects negative infinity")
    void configurePromotionRejectsNegativeInfinity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> restaurant.configurePromotion(
                        true, Double.NEGATIVE_INFINITY
                )
        );
    }
}
