package src.discount;

public class PercentageDiscount implements DiscountStrategy {
    private final double percent;

    public PercentageDiscount(double percent) {
        if (percent > 100) throw new IllegalArgumentException("Maximum is 100%");
        this.percent = src.model.Check.money(percent);
    }

    @Override
    public double apply(double total) {
        return total * ((100 - percent) / 100.0);
    }
}
