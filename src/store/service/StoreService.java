package store.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import store.exception.DataStorageException;
import store.exception.OutOfStockException;
import store.exception.ProductNotFoundException;
import store.model.Cart;
import store.model.CartItem;
import store.model.Order;
import store.model.Product;
import store.repository.Repository;
import store.strategy.DiscountStrategy;
import store.strategy.NoDiscount;
import store.strategy.PercentageDiscount;

/** All business logic of the store: catalogue, checkout and reports. */
public class StoreService {

    private final Repository<Product> products;
    private final Repository<Order> orders;

    public StoreService(Repository<Product> products, Repository<Order> orders) {
        this.products = products;
        this.orders = orders;
    }

    // ================= catalogue =================

    public String nextProductId() {
        int max = products.findAll().stream()
                .map(Product::getId)
                .filter(id -> id.matches("P\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(1)))
                .max()
                .orElse(0);
        return String.format("P%03d", max + 1);
    }

    public void addProduct(Product product) throws DataStorageException {
        products.add(product);
        products.save();
    }

    public Product getProduct(String id) throws ProductNotFoundException {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public void restock(String id, int quantity) throws ProductNotFoundException, DataStorageException {
        getProduct(id).addStock(quantity);
        products.save();
    }

    /** All products sorted with the given Comparator. */
    public List<Product> getProducts(Comparator<Product> comparator) {
        return products.findAll().stream().sorted(comparator).collect(Collectors.toList());
    }

    /** Case-insensitive search in the name and category. */
    public List<Product> search(String keyword) {
        String k = keyword.toLowerCase();
        return products.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(k)
                        || p.getCategory().toLowerCase().contains(k))
                .sorted()
                .collect(Collectors.toList());
    }

    /** Stock alert: products with few units left, the emptiest first. */
    public List<Product> getLowStockProducts() {
        return products.findAll().stream()
                .filter(Product::isLowStock)
                .sorted(Comparator.comparingInt(Product::getStock))
                .collect(Collectors.toList());
    }

    /** Set of distinct categories (no duplicates, alphabetical). */
    public Set<String> getCategories() {
        return products.findAll().stream()
                .map(Product::getCategory)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    // ================= discounts =================

    /** Turns a promo code into a discount strategy. */
    public DiscountStrategy getDiscountByCode(String code) {
        switch (code.trim().toUpperCase()) {
            case "SAVE10":
                return new PercentageDiscount(10);
            case "SAVE20":
                return new PercentageDiscount(20);
            default:
                throw new IllegalArgumentException("Promo code '" + code + "' is not valid.");
        }
    }

    // ================= checkout and orders =================

    public Order checkout(String customerName, Cart cart, DiscountStrategy discount)
            throws OutOfStockException, DataStorageException {
        if (cart.isEmpty()) {
            throw new IllegalStateException("The cart is empty.");
        }
        List<CartItem> lines = cart.getItems();

        // 1) check the stock of every line first
        for (CartItem line : lines) {
            Product p = line.getProduct();
            if (line.getQuantity() > p.getStock()) {
                throw new OutOfStockException(p.getName(), line.getQuantity(), p.getStock());
            }
        }

        // 2) money: subtotal - discount + tax (tax rate depends on the product type)
        double subtotal = cart.getSubtotal();
        double discountAmount = Math.min(subtotal, discount.calculateDiscount(subtotal));
        double share = (subtotal - discountAmount) / subtotal;
        double tax = lines.stream()
                .mapToDouble(l -> l.getLineTotal() * l.getProduct().getTaxRate())
                .sum() * share;

        // 3) take the goods from the warehouse and remember what was bought
        Map<String, Integer> bought = new LinkedHashMap<>();
        for (CartItem line : lines) {
            line.getProduct().removeStock(line.getQuantity());
            bought.put(line.getProduct().getId(), line.getQuantity());
        }

        // 4) create, save, clear
        Order order = new Order(nextOrderId(), customerName, LocalDateTime.now(), bought,
                discount.getName(), round2(subtotal), round2(discountAmount), round2(tax));
        orders.add(order);
        products.save();
        orders.save();
        cart.clear();
        return order;
    }

    public List<Order> getOrdersByCustomer(String customerName) {
        return orders.findAll().stream()
                .filter(o -> o.getCustomerName().equalsIgnoreCase(customerName))
                .collect(Collectors.toList());
    }

    public List<Order> getAllOrders() {
        return orders.findAll();
    }

    private String nextOrderId() {
        int max = orders.findAll().stream()
                .map(Order::getId)
                .filter(id -> id.matches("O\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(1)))
                .max()
                .orElse(0);
        return String.format("O%03d", max + 1);
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // ================= sales report (Stream API) =================

    public String buildSalesReport() {
        List<Order> all = orders.findAll();
        double revenue = all.stream().mapToDouble(Order::getTotal).sum();
        double average = all.stream().mapToDouble(Order::getTotal).average().orElse(0);

        // product id -> total units sold
        Map<String, Integer> unitsSold = all.stream()
                .flatMap(o -> o.getItems().entrySet().stream())
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.summingInt(Map.Entry::getValue)));

        // category -> units in stock (Map built with a collector)
        Map<String, Integer> stockByCategory = products.findAll().stream()
                .collect(Collectors.groupingBy(Product::getCategory,
                        TreeMap::new, Collectors.summingInt(Product::getStock)));

        StringBuilder sb = new StringBuilder();
        sb.append("========== SALES REPORT ==========\n");
        sb.append(String.format(Locale.US, "Orders:        %d%n", all.size()));
        sb.append(String.format(Locale.US, "Total revenue: %.2f%n", revenue));
        sb.append(String.format(Locale.US, "Average order: %.2f%n", average));
        sb.append("Top 3 products by units sold:\n");
        unitsSold.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .forEach(e -> sb.append(String.format("  %-22s %d units%n",
                        products.findById(e.getKey()).map(Product::getName).orElse(e.getKey()),
                        e.getValue())));
        sb.append("Units in stock by category: ").append(stockByCategory).append('\n');
        sb.append("==================================");
        return sb.toString();
    }
}
