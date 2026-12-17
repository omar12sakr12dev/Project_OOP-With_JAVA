package src.payment;

import src.model.Check;

public class CreditCardPayment implements Payable, Refundable {
    private final boolean valid;
    private double netCharged;

    public CreditCardPayment(String number) {
        valid = number != null && number.matches("[0-9]{16}");
    }

    public double getNetCharged() { return netCharged; }

    @Override
    public boolean pay(double amount) {
        if (!valid) return false;
        netCharged = Check.money(netCharged + Check.money(amount));
        return true;
    }

    @Override
    public void refund(double amount) {
        if (Check.money(amount) > netCharged)
            throw new IllegalArgumentException("Refund exceeds charges");
        netCharged -= amount;
    }
}
