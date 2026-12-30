package com.company.billing;

import java.util.logging.Logger;

public class BillingService {

    private static final Logger LOG = Logger.getLogger(BillingService.class.getName());

    public int subtotal(int price, int quantity) {
        if (price <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("Price and quantity must be positive");
        }
        return Math.multiplyExact(price, quantity);
    }

    public int discount(int amount) {
        if (amount >= 5000) {
            return amount / 10;
        }
        if (amount >= 2000) {
            return amount / 20;
        }
        return 0;
    }

    public int total(int price, int quantity) {
        int amount = subtotal(price, quantity);
        return amount - discount(amount);
    }

    public static void main(String[] args) {
        BillingService billing = new BillingService();
        LOG.info(() -> "Bill: INR " + billing.total(1000, 3));
    }
}
