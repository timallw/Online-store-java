package store.model;

/** Clothing product (level 2). */
public class Clothing extends Product {

    private final String size;

    public Clothing(String id, String name, double price, int stock, String size) {
        super(id, name, price, stock);
        if (size == null || size.isBlank() || size.contains(";")) {
            throw new IllegalArgumentException("Size must not be empty or contain ';'.");
        }
        this.size = size.trim().toUpperCase();
    }

    public String getSize() {
        return size;
    }

    @Override
    public String getCategory() {
        return "Clothing";
    }

    @Override
    public double getTaxRate() {
        return 0.12;
    }

    @Override
    protected String getDetails() {
        return "size " + size;
    }

    @Override
    protected String extraCsv() {
        return size;
    }
}
