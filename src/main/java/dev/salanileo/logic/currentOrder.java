package dev.salanileo.logic;

import java.util.List;

import dev.salanileo.logic.Records.OrderLine;

public final class currentOrder {
    private static Order order = new Order();
    private static float userCredit = 0;
    private static String paymentMethod;

    private currentOrder() {
    }

    public static Order get() {
        return order;
    }

    public static void setPaymentMethod(String method) {
        paymentMethod = method;
    }

    public static String getPaymentMethod() {
        return paymentMethod;
    }

    public static void addUserCredit(Float credit) {
        userCredit += credit;
    }

    public static Float getUserCredit() {
        return userCredit;
    }

    public static List<OrderLine> getItems() {
        return order.getItems();
    }

    public static void addItem(Records.MenuItem menuItem) {
        order.addItem(menuItem);
    }

    public static void removeItem(Records.MenuItem menuItem) {
        order.removeItem(menuItem);
    }

    public static float getSubtotal() {
        float subtotal = 0;
        for (OrderLine item : order.getItems()) {
            subtotal += item.menuItem().price() * item.quantity();
        }
        return subtotal;
    }

    public static float getDiscountTotal() {
        float discount = 0;
        for (OrderLine item : order.getItems()) {
            discount += currentDiscounts.getAmountFor(item);
        }
        return discount;
    }

    public static float getTotalPrice() {
        return Math.max(0, getSubtotal() - getDiscountTotal());
    }

    public static void reset() {
        order = new Order();
        userCredit = 0;
    }
}
