package store.strategy;

/** Takes a fixed percent off the whole cart. */
public class PercentageDiscount implements DiscountStrategy {

    private final int percent;

    public PercentageDiscount(int percent) {
        if (percent <= 0 || percent > 100) {
            throw new IllegalArgumentException("Percent must be between 1 and 100.");
        }
        this.percent = percent;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return subtotal * percent / 100.0;
    }

    @Override
    public String getName() {
        return percent + "% off";
    }
}
