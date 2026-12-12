package store.model;

import java.time.LocalDate;

/**
 * Factory pattern: builds the right Product subclass from one line of products.csv.
 * Line: Type;id;name;price;stock;extra fields...
 */
public final class ProductFactory {

    private ProductFactory() {
    }

    public static Product fromCsv(String line) {
        String[] p = line.split(";", -1);
        if (p.length < 6) {
            throw new IllegalArgumentException("Too few fields.");
        }
        double price = Double.parseDouble(p[3]);
        int stock = Integer.parseInt(p[4]);
        switch (p[0]) {
            case "Smartphone":
                return new Smartphone(p[1], p[2], price, stock, p[5],
                        Integer.parseInt(p[6]), Integer.parseInt(p[7]));
            case "Clothing":
                return new Clothing(p[1], p[2], price, stock, p[5]);
            case "Food":
                return new Food(p[1], p[2], price, stock, LocalDate.parse(p[5]));
            default:
                throw new IllegalArgumentException("Unknown product type: " + p[0]);
        }
    }
}
