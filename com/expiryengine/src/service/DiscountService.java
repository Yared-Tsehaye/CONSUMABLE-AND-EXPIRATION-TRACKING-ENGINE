package com.expiryengine.service;

import com.expiryengine.domain.DiscountRule;
import com.expiryengine.domain.Item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Member 4 - Yoseph: near-expiry discount policy. FR-07.
 * Default: any category within 7 days -> 20% off. Admin can tune rules in UI.
 */
public class DiscountService implements Serializable {

    private List<DiscountRule> rules = new ArrayList<DiscountRule>();

    public DiscountService() {
        rules.add(new DiscountRule("*", 7, 20.0));
    }

    public List<DiscountRule> getRules() { return rules; }

    public void addRule(DiscountRule r) {
        if (r == null) throw new IllegalArgumentException("Rule required");
        rules.add(r);
    }

    public void clearRules() { rules.clear(); }

    /** Best matching discount percent for this item + days-left. */
    public double bestPercent(Item item, long daysLeft, boolean isNear) {
        if (!isNear) return 0;
        double best = 0;
        String cat = (item == null) ? "*" : item.getCategory();
        for (DiscountRule r : rules) {
            if (r.appliesTo(cat, daysLeft) && r.getPercent() > best) best = r.getPercent();
        }
        return best;
    }

    public double discountedTotal(double gross, double percent) {
        double d = gross * (percent / 100.0);
        return Math.round(d * 100.0) / 100.0;
    }
}
