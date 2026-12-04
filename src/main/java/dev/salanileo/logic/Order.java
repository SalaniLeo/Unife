package dev.salanileo.logic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import dev.salanileo.logic.Records.OrderLine;

public class Order {

    private final Map<Integer, OrderLine> items = new LinkedHashMap<>();

    public void addItem(Records.MenuItem menuItem) {
        Objects.requireNonNull(menuItem, "menuItem is null");
        items.compute(menuItem.id(),
                (id, currentLine) -> new OrderLine(menuItem, currentLine == null ? 1 : currentLine.quantity() + 1));
    }

    public void removeItem(Records.MenuItem menuItem) {
        Objects.requireNonNull(menuItem, "menuItem is null");
        items.computeIfPresent(menuItem.id(),
                (id, currentLine) -> currentLine.quantity() > 1 ? new OrderLine(menuItem, currentLine.quantity() - 1)
                        : null);
    }

    public List<OrderLine> getItems() {
        return List.copyOf(items.values());
    }

}