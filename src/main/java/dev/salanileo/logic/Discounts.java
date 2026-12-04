package dev.salanileo.logic;

import dev.salanileo.logic.Records.Discount;
import dev.salanileo.logic.Records.OrderLine;

public final class Discounts {

    private Discounts() {
    }

    public static boolean appliesTo(Discount discount, OrderLine line) {
        return discount.menuItemId() == line.menuItem().id() && line.quantity() >= discount.quantity();
    }

    public static float amount(Discount discount, OrderLine line) {
        if (!appliesTo(discount, line)) {
            return 0;
        }
        float percentage = Math.max(0, Math.min(100, discount.percentage()));
        return line.menuItem().price() * line.quantity() * percentage / 100;
    }
}
