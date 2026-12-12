package store.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import store.exception.OutOfStockException;

/** Shopping cart: a Map from product id to CartItem. */
public class Cart {

    private final Map<String, CartItem> items = new LinkedHashMap<>();

    /** Adds units, making sure the cart never holds more than the warehouse has. */
    public void addItem(Product product, int quantity) throws OutOfStockException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        if (!product.isAvailableForSale()) {
            throw new IllegalStateException("'" + product.getName() + "' is not available for sale.");
        }
        CartItem existing = items.get(product.getId());
        int inCart = existing == null ? 0 : existing.getQuantity();
        if (inCart + quantity > product.getStock()) {
            throw new OutOfStockException(product.getName(), inCart + quantity, product.getStock());
        }
        if (existing == null) {
            items.put(product.getId(), new CartItem(product, quantity));
        } else {
            existing.addQuantity(quantity);
        }
    }

    public boolean removeItem(String productId) {
        return items.remove(productId) != null;
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public double getSubtotal() {
        return items.values().stream().mapToDouble(CartItem::getLineTotal).sum();
    }
}
