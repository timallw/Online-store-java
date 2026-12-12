package store.model;

/** Concrete product, level 3 of the hierarchy: Product -> Electronics -> Smartphone. */
public class Smartphone extends Electronics {

    private final int storageGb;

    public Smartphone(String id, String name, double price, int stock,
                      String brand, int warrantyMonths, int storageGb) {
        super(id, name, price, stock, brand, warrantyMonths); // constructor chaining
        if (storageGb <= 0) {
            throw new IllegalArgumentException("Storage must be greater than 0.");
        }
        this.storageGb = storageGb;
    }

    public int getStorageGb() {
        return storageGb;
    }

    @Override
    protected String getDetails() {
        return super.getDetails() + ", " + storageGb + " GB";
    }

    @Override
    protected String extraCsv() {
        return super.extraCsv() + ";" + storageGb;
    }
}
