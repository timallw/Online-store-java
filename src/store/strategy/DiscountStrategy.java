package store.strategy;

/** Strategy pattern: each discount rule is one implementation of this interface. */
public interface DiscountStrategy {

    /** Returns how much money is taken off the given subtotal. */
    double calculateDiscount(double subtotal);

    String getName();
}
