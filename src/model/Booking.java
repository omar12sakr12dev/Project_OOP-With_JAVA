package src.model;

import java.util.ArrayList;
import src.discount.DiscountStrategy;
import src.discount.NoDiscount;
import src.payment.Payable;
import src.payment.Refundable;

public class Booking {
    private final String id;
    private final Customer customer;
    private final ArrayList<BookingItem> items = new ArrayList<>();
    private DiscountStrategy discount = new NoDiscount();
    private boolean paid;
    private boolean cancelled;
    private double amountPaid;
    private Payable payment;

    public Booking(String id, Customer customer) {
        this.id = Check.text(id);
        if (customer == null) throw new IllegalArgumentException("Missing customer");
        this.customer = customer;
    }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public boolean isPaid() { return paid; }
    public boolean isCancelled() { return cancelled; }
    public double getAmountPaid() { return amountPaid; }
    public ArrayList<BookingItem> getItems() { return new ArrayList<>(items); }

    private void requireOpen() {
        if (paid) throw new IllegalStateException(id + " already paid");
    }

    public void addItem(Event event, int quantity) {
        requireOpen();
        items.add(new BookingItem(event, quantity));
    }

    public void setDiscount(DiscountStrategy discount) {
        requireOpen();
        if (discount == null) throw new IllegalArgumentException("Missing discount");
        this.discount = discount;
    }

    public double originalTotal() {
        double sum = 0;
        for (BookingItem item : items) sum += item.subtotal();
        return Check.money(sum);
    }

    public double totalAfterDiscount() {
        return Check.money(discount.apply(originalTotal()));
    }

    public double checkoutTotal() {
        requireOpen();
        if (items.isEmpty()) throw new IllegalStateException("Empty booking");
        return totalAfterDiscount();
    }

    public void markPaid(double amount, Payable payment) {
        requireOpen();
        if (payment == null) throw new IllegalArgumentException("Missing payment");
        this.amountPaid = Check.money(amount);
        this.payment = payment;
        paid = true;
    }

    public void checkCancellation(Refundable destination) {
        if (!paid) throw new IllegalStateException(id + " is unpaid");
        if (cancelled) throw new IllegalStateException(id + " already cancelled");
        if (payment != destination)
            throw new IllegalArgumentException("Use the original payment method");
    }

    public void markCancelled(Refundable destination) {
        checkCancellation(destination);
        cancelled = true;
    }
}
