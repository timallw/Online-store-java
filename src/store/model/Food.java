package store.model;

import java.time.LocalDate;

/** Food product (level 2). It has an expiry date, and expired food cannot be sold. */
public class Food extends Product {

    private final LocalDate expiryDate;

    public Food(String id, String name, double price, int stock, LocalDate expiryDate) {
        super(id, name, price, stock);
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date is required.");
        }
        this.expiryDate = expiryDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    /** Overrides the parent method (polymorphism): expired food is not for sale. */
    @Override
    public boolean isAvailableForSale() {
        return !isExpired() && super.isAvailableForSale();
    }

    @Override
    public String getCategory() {
        return "Food";
    }

    @Override
    public double getTaxRate() {
        return 0.05;
    }

    @Override
    protected String getDetails() {
        return "expires " + expiryDate + (isExpired() ? " [EXPIRED]" : "");
    }

    @Override
    protected String extraCsv() {
        return expiryDate.toString();
    }
}
