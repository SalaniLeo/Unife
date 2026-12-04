package dev.salanileo.logic;

public class Records {
    public record MenuItem(int id, String name, String description, Float price, int quantity, String createdAt) {
    }

    public record OrderLine(Records.MenuItem menuItem, int quantity) {
    }

    public record SoldItem(String name, int quantity, float revenue) {
    }

    public record Discount(int id, String name, int menuItemId, int quantity, float percentage) {
    }
}
