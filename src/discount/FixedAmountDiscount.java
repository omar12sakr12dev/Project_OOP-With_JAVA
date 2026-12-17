package discount;

public class FixedAmountDiscount implements DiscountStrategy {
    private final double amount;

    public FixedAmountDiscount(double amount) {
        this.amount = model.Check.money(amount);
    }

    @Override
    public double apply(double total) {
        return Math.max(0, total - amount);
    }
}
