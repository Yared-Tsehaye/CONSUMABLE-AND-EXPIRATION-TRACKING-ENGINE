package com.expiryengine.domain;

import java.io.Serializable;


public class DiscountRule implements Serializable {

    private String category;   
    private int withinDays;
    private double percent; 

    public DiscountRule(String category, int withinDays, double percent) {
        if (withinDays < 0) throw new IllegalArgumentException("withinDays cannot be negative");
        if (percent < 0 || percent > 50) throw new IllegalArgumentException("Discount must be 0-50%");
        this.category = (category == null || category.isBlank()) ? "*" : category.trim();
        this.withinDays = withinDays;
        this.percent = percent;
    }

    public boolean appliesTo(String itemCategory, long daysLeft) {
        if (daysLeft < 0) return false;
        if (daysLeft > withinDays) return false;
        if ("*".equals(category)) return true;
        return itemCategory != null && category.equalsIgnoreCase(itemCategory.trim());
    }

    public String getCategory() { return category; }
    public int getWithinDays() { return withinDays; }
    public double getPercent() { return percent; }

    public void setPercent(double p) {
        if (p < 0 || p > 50) throw new IllegalArgumentException("Discount must be 0-50%");
        this.percent = p;
    }

    @Override
    public String toString() {
        return category + " <= " + withinDays + "d : " + percent + "% off";
    }
}

