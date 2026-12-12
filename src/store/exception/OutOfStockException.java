package store.exception;

/** Thrown when a customer wants more units than the warehouse has. */
public class OutOfStockException extends Exception {

    private static final long serialVersionUID = 1L;

    public OutOfStockException(String productName, int requested, int available) {
        super("Not enough stock for '" + productName + "': requested " + requested
                + ", available " + available + ".");
    }
}
