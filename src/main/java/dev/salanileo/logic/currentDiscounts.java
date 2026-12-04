package dev.salanileo.logic;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.salanileo.logic.Records.Discount;
import dev.salanileo.logic.Records.OrderLine;

public final class currentDiscounts {
    private static List<Discount> discounts = List.of();

    private currentDiscounts() {
    }

    public static void set(List<Discount> newDiscounts) {
        discounts = List.copyOf(Objects.requireNonNull(newDiscounts, "discounts is null"));
    }

    public static List<Discount> get() {
        return discounts;
    }

    public static Optional<Discount> getFor(OrderLine line) {
        return discounts.stream()
                .filter(discount -> Discounts.appliesTo(discount, line))
                .max((a, b) -> Float.compare(Discounts.amount(a, line), Discounts.amount(b, line)));
    }

    public static float getAmountFor(OrderLine line) {
        return getFor(line).map(discount -> Discounts.amount(discount, line)).orElse(0f);
    }
}
