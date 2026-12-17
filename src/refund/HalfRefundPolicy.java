package src.refund;

public class HalfRefundPolicy implements RefundPolicy {
    @Override
    public double calculateRefund(double amountPaid) {
        return amountPaid / 2;
    }
}
