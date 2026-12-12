package store.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** A completed purchase. One line in orders.csv. Items are stored as product id -> quantity. */
public class Order implements Storable {

    private final String id;
    private final String customerName;
    private final LocalDateTime createdAt;
    private final Map<String, Integer> items;
    private final String discountName;
    private final double subtotal;
    private final double discount;
    private final double tax;

    public Order(String id, String customerName, LocalDateTime createdAt, Map<String, Integer> items,
                 String discountName, double subtotal, double discount, double tax) {
        if (customerName == null || customerName.isBlank() || customerName.contains(";")) {
            throw new IllegalArgumentException("Customer name must not be empty or contain ';'.");
        }
        this.id = id;
        this.customerName = customerName.trim();
        this.createdAt = createdAt.truncatedTo(ChronoUnit.SECONDS);
        this.items = new LinkedHashMap<>(items);
        this.discountName = discountName;
        this.subtotal = subtotal;
        this.discount = discount;
        this.tax = tax;
    }

    public double getTotal() {
        return Math.round((subtotal - discount + tax) * 100.0) / 100.0;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Map<String, Integer> getItems() {
        return new LinkedHashMap<>(items);
    }

    /** Line format: id;customer;date;discountName;subtotal;discount;tax;P001:2|P003:1 */
    @Override
    public String toCsv() {
        StringBuilder itemsText = new StringBuilder();
        items.forEach((productId, quantity) -> {
            if (itemsText.length() > 0) {
                itemsText.append('|');
            }
            itemsText.append(productId).append(':').append(quantity);
        });
        return String.join(";", id, customerName, createdAt.toString(), discountName,
                String.valueOf(subtotal), String.valueOf(discount), String.valueOf(tax),
                itemsText.toString());
    }

    public static Order fromCsv(String line) {
        String[] p = line.split(";", -1);
        if (p.length != 8) {
            throw new IllegalArgumentException("Expected 8 fields but found " + p.length + ".");
        }
        Map<String, Integer> items = new LinkedHashMap<>();
        for (String part : p[7].split("\\|")) {
            if (!part.isBlank()) {
                String[] pair = part.split(":");
                items.put(pair[0], Integer.parseInt(pair[1]));
            }
        }
        return new Order(p[0], p[1], LocalDateTime.parse(p[2]), items, p[3],
                Double.parseDouble(p[4]), Double.parseDouble(p[5]), Double.parseDouble(p[6]));
    }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "Order %s | %s | %s%n  items: %s%n  subtotal %.2f, discount (%s) -%.2f, tax %.2f, TOTAL %.2f",
                id, createdAt.toString().replace('T', ' '), customerName, items,
                subtotal, discountName, discount, tax, getTotal());
    }
}
