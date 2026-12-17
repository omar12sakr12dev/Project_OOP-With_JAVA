package src.payment;

public class CashPayment implements Payable {
    @Override
    public boolean pay(double amount) {
        return true;
    }
}
