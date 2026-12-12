package store.app;

import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Locale;
import store.exception.DataStorageException;
import store.model.Clothing;
import store.model.Food;
import store.model.Order;
import store.model.Product;
import store.model.ProductFactory;
import store.model.Smartphone;
import store.repository.FileRepository;
import store.service.StoreService;
import store.ui.ConsoleUI;

/** Entry point: creates the objects, loads the files and starts the menu. */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US); // print 12.50, not 12,50

        FileRepository<Product> products = new FileRepository<>(
                Paths.get("data", "products.csv"), "type;id;name;price;stock;extra...",
                ProductFactory::fromCsv);
        FileRepository<Order> orders = new FileRepository<>(
                Paths.get("data", "orders.csv"),
                "id;customer;date;discount;subtotal;discountAmount;tax;items",
                Order::fromCsv);

        try {
            products.load();
            orders.load();
            if (products.findAll().isEmpty()) {
                addSampleProducts(products);
                products.save();
                System.out.println("First run: sample products created in data/products.csv");
            }
        } catch (DataStorageException e) {
            System.out.println("WARNING: " + e.getMessage());
        }

        new ConsoleUI(new StoreService(products, orders)).start();
    }

    private static void addSampleProducts(FileRepository<Product> repo) {
        LocalDate today = LocalDate.now();
        repo.add(new Smartphone("P001", "Galaxy S24", 799.99, 15, "Samsung", 24, 256));
        repo.add(new Smartphone("P002", "iPhone 15", 899.00, 10, "Apple", 12, 128));
        repo.add(new Smartphone("P003", "Pixel 8", 699.00, 4, "Google", 24, 128));
        repo.add(new Clothing("P004", "Denim Jacket", 59.90, 25, "M"));
        repo.add(new Clothing("P005", "Cotton T-Shirt", 14.50, 40, "L"));
        repo.add(new Food("P006", "Organic Honey", 8.75, 60, today.plusMonths(12)));
        repo.add(new Food("P007", "Fresh Milk", 1.80, 3, today.plusDays(7)));
        repo.add(new Food("P008", "Old Yogurt", 1.20, 20, today.minusDays(2)));
    }
}
