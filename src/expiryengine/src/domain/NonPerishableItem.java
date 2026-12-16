package com.expiryengine.domain;

public class NonPerishableItem extends Item {

    public NonPerishableItem(String n, String c, String b, PricingMode m,
                             double p, String s, double min) {
        super(n, c, b, m, p, s, min);
    }

    @Override
    public double calculatePrice(double q) {
        validateQty(q);
        return round2(getUnitPrice() * q);
    }

    @Override
    public boolean isPerishable() { return false; }
}

