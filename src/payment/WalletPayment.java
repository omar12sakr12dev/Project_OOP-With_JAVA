package src.payment;

import src.model.Check;

public class WalletPayment implements Payable, Refundable {
    private double balance;

    public WalletPayment(double balance) {
        this.balance = Check.money(balance);
    }

    public double getBalance() { return balance; }

    @Override
    public boolean pay(double amount) {
        if (Check.money(amount) > balance) return false;
        balance -= amount;
        return true;
    }

    @Override
    public void refund(double amount) {
        balance = Check.money(balance + Check.money(amount));
    }
}
