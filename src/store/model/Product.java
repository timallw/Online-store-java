package store.model;

import java.util.Locale;
import store.exception.OutOfStockException;

/**
 * Abstract parent of all products (level 1 of the hierarchy).
 * Product -> Electronics -> Smartphone,  Product -> Clothing,  Product -> Food
 */
public abstract class Product implements Storable, Comparable<Product> {

    /** A product is "low on stock" when it has this many units or fewer. */
    public static final int LOW_STOCK_LIMIT = 5;

    private final String id;
    private String name;
    private double price;
    private int stock;

    protected Product(String id, String name, double price, int stock) {
        this.id = id;
        setName(name);
        setPrice(price);
        setStock(stock);
    }

    // ---- every product type must define these (abstract methods) ----

    public abstract String getCategory();

    /** Tax rate, for example 0.12 means 12 %. */
    public abstract double getTaxRate();

    /** Type-specific text shown in the product list. */
    protected abstract String getDetails();

    /** Type-specific fields for the CSV line (without a leading ';'). */
    protected abstract String extraCsv();

    // ---- common behaviour ----

    /** Can be overridden: for example expired food is never available. */
    public boolean isAvailableForSale() {
        return stock > 0;
    }

    public boolean isLowStock() {
        return stock <= LOW_STOCK_LIMIT;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        stock += quantity;
    }

    public void removeStock(int quantity) throws OutOfStockException {
        if (quantity > stock) {
            throw new OutOfStockException(name, quantity, stock);
        }
        stock -= quantity;
    }

    // ---- getters and setters with validation (encapsulation) ----

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }
        if (name.contains(";") || name.contains("|")) {
            throw new IllegalArgumentException("Name must not contain ';' or '|'.");
        }
        this.name = name.trim();
    }

    public double getPrice() {
        return price;
    }

    public final void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public final void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock must not be negative.");
        }
        this.stock = stock;
    }

    /** Natural order of products: alphabetical by name. */
    @Override
    public int compareTo(Product other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toCsv() {
        return getClass().getSimpleName() + ";" + id + ";" + name + ";" + price + ";" + stock
                + ";" + extraCsv();
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%-5s | %-22.22s | %-11s | %9.2f | %5d | %s",
                id, name, getCategory(), price, stock, getDetails());
    }
}
