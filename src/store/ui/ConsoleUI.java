package store.ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import store.exception.DataStorageException;
import store.exception.OutOfStockException;
import store.exception.ProductNotFoundException;
import store.model.Cart;
import store.model.CartItem;
import store.model.Clothing;
import store.model.Food;
import store.model.Order;
import store.model.Product;
import store.model.Smartphone;
import store.service.StoreService;
import store.strategy.DiscountStrategy;
import store.strategy.NoDiscount;

/** Console menu. It only asks the user and prints; the logic is in StoreService. */
public class ConsoleUI {

    private static final String ADMIN_PIN = "1234";

    private final StoreService service;
    private final Scanner scanner = new Scanner(System.in);
    private final Cart cart = new Cart();
    private DiscountStrategy discount = new NoDiscount();
    private String customerName;

    public ConsoleUI(StoreService service) {
        this.service = service;
    }

    public void start() {
        try {
            System.out.println("===== ONLINE STORE =====");
            customerName = readText("Your name: ");
            mainMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        }
    }

    // ================= menus =================

    private void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU (" + customerName + ") ---");
            System.out.println("1. Show products");
            System.out.println("2. Search products");
            System.out.println("3. Add product to cart");
            System.out.println("4. Show cart / remove item");
            System.out.println("5. Enter promo code");
            System.out.println("6. Checkout");
            System.out.println("7. My orders");
            System.out.println("8. Admin panel");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ", 0, 8);
            try {
                switch (choice) {
                    case 1 -> showProducts();
                    case 2 -> printProducts(service.search(readText("Search: ")));
                    case 3 -> addToCart();
                    case 4 -> showCart();
                    case 5 -> enterPromoCode();
                    case 6 -> checkout();
                    case 7 -> showMyOrders();
                    case 8 -> adminPanel();
                    default -> running = false;
                }
            } catch (ProductNotFoundException | OutOfStockException | DataStorageException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("INVALID: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private void adminPanel() throws ProductNotFoundException, DataStorageException {
        if (!readText("Admin PIN (demo: " + ADMIN_PIN + "): ").equals(ADMIN_PIN)) {
            System.out.println("Wrong PIN.");
            return;
        }
        System.out.println("1. Add product  2. Restock  3. Low stock alerts  4. Sales report  5. All orders");
        int choice = readInt("Choose: ", 1, 5);
        switch (choice) {
            case 1 -> addProduct();
            case 2 -> {
                String id = readText("Product id: ").toUpperCase();
                service.restock(id, readInt("Units to add: ", 1, 100000));
                System.out.println("Done.");
            }
            case 3 -> {
                System.out.println("LOW STOCK (" + Product.LOW_STOCK_LIMIT + " units or fewer):");
                printProducts(service.getLowStockProducts());
            }
            case 4 -> System.out.println(service.buildSalesReport());
            default -> service.getAllOrders().forEach(System.out::println);
        }
    }

    // ================= customer actions =================

    private void showProducts() {
        System.out.println("Sort by: 1) name  2) price  3) stock");
        int sort = readInt("Choose: ", 1, 3);
        Comparator<Product> comparator = switch (sort) {
            case 2 -> Comparator.comparingDouble(Product::getPrice);
            case 3 -> Comparator.comparingInt(Product::getStock);
            default -> Comparator.naturalOrder(); // Comparable: by name
        };
        printProducts(service.getProducts(comparator));
        System.out.println("Categories: " + service.getCategories());
    }

    private void addToCart() throws ProductNotFoundException, OutOfStockException {
        Product product = service.getProduct(readText("Product id (e.g. P001): ").toUpperCase());
        int quantity = readInt("Quantity: ", 1, 1000);
        cart.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName());
    }

    private void showCart() {
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        for (CartItem item : cart.getItems()) {
            System.out.printf(Locale.US, "  %-5s %-22.22s x%-3d %10.2f%n", item.getProduct().getId(),
                    item.getProduct().getName(), item.getQuantity(), item.getLineTotal());
        }
        double subtotal = cart.getSubtotal();
        System.out.printf(Locale.US, "Subtotal: %.2f   Discount (%s): -%.2f%n", subtotal,
                discount.getName(), Math.min(subtotal, discount.calculateDiscount(subtotal)));
        String id = readLine("Product id to remove (Enter = back): ").toUpperCase();
        if (!id.isEmpty()) {
            System.out.println(cart.removeItem(id) ? "Removed." : "Not in your cart.");
        }
    }

    private void enterPromoCode() {
        System.out.println("Demo codes: SAVE10, SAVE20");
        discount = service.getDiscountByCode(readText("Promo code: "));
        System.out.println("Applied: " + discount.getName());
    }

    private void checkout() throws OutOfStockException, DataStorageException {
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        Order order = service.checkout(customerName, cart, discount);
        discount = new NoDiscount();
        System.out.println("Thank you for your order!");
        System.out.println(order);
    }

    private void showMyOrders() {
        List<Order> mine = service.getOrdersByCustomer(customerName);
        if (mine.isEmpty()) {
            System.out.println("You have no orders yet.");
        }
        mine.forEach(System.out::println);
    }

    // ================= admin: add product =================

    private void addProduct() throws DataStorageException {
        System.out.println("Type: 1) Smartphone  2) Clothing  3) Food");
        int type = readInt("Choose: ", 1, 3);
        String id = service.nextProductId();
        String name = readText("Name: ");
        double price = readDouble("Price: ");
        int stock = readInt("Stock: ", 0, 100000);
        Product product;
        if (type == 1) {
            product = new Smartphone(id, name, price, stock, readText("Brand: "),
                    readInt("Warranty (months): ", 0, 120), readInt("Storage (GB): ", 1, 4096));
        } else if (type == 2) {
            product = new Clothing(id, name, price, stock, readText("Size: "));
        } else {
            product = new Food(id, name, price, stock, readDate("Expiry date (yyyy-MM-dd): "));
        }
        service.addProduct(product);
        System.out.println("Added with id " + id);
    }

    // ================= safe input helpers =================

    private void printProducts(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.println(String.format("%-5s | %-22s | %-11s | %9s | %5s | %s",
                "ID", "Name", "Category", "Price", "Stock", "Details"));
        list.forEach(System.out::println);
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readText(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("  Input must not be empty.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  That is not a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt).replace(',', '.'));
                if (value > 0) {
                    return value;
                }
                System.out.println("  The number must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("  That is not a valid number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("  Use the format yyyy-MM-dd, for example 2027-03-15.");
            }
        }
    }
}
