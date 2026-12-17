package src.exception;

public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String id) {
        super("Payment declined for " + id);
    }
}
