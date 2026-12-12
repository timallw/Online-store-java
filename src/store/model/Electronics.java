package store.model;

/** Abstract electronics product (level 2). Concrete type: Smartphone. */
public abstract class Electronics extends Product {

    private final String brand;
    private final int warrantyMonths;

    protected Electronics(String id, String name, double price, int stock,
                          String brand, int warrantyMonths) {
        super(id, name, price, stock);
        if (brand == null || brand.isBlank() || brand.contains(";")) {
            throw new IllegalArgumentException("Brand must not be empty or contain ';'.");
        }
        if (warrantyMonths < 0) {
            throw new IllegalArgumentException("Warranty must not be negative.");
        }
        this.brand = brand.trim();
        this.warrantyMonths = warrantyMonths;
    }

    public String getBrand() {
        return brand;
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }

    @Override
    public double getTaxRate() {
        return 0.12;
    }

    @Override
    protected String getDetails() {
        return brand + ", warranty " + warrantyMonths + " mo";
    }

    @Override
    protected String extraCsv() {
        return brand + ";" + warrantyMonths;
    }
}
