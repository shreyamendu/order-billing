package com.company.billing;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BillingServiceTest {

    private final BillingService billing = new BillingService();

    @Test
    void appliesDiscountSlabs() {
        assertEquals(1000, billing.total(1000, 1));
        assertEquals(2850, billing.total(1000, 3));
        assertEquals(4500, billing.total(1000, 5));
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> billing.total(0, 1));
        assertThrows(IllegalArgumentException.class, () -> billing.total(1, 0));
    }

    @Test
    void mainRuns() {
        assertDoesNotThrow(() -> BillingService.main(new String[0]));
    }
}
