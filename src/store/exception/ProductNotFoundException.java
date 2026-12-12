package store.exception;

/** Thrown when a product id does not exist. */
public class ProductNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public ProductNotFoundException(String productId) {
        super("Product with id '" + productId + "' was not found.");
    }
}
