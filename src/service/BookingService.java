package src.service;

import src.model.*;
import src.discount.DiscountStrategy;
import src.payment.Payable;
import src.payment.Refundable;
import src.refund.RefundPolicy;
import src.notification.NotificationChannel;
import src.repository.BookingRepository;
import src.exception.PaymentFailedException;

public class BookingService {
    private final BookingRepository repository;
    private final RefundPolicy policy;
    private final NotificationChannel channel;
    private int counter;

    public BookingService(BookingRepository repository, RefundPolicy policy,
                          NotificationChannel channel) {
        if (repository == null || policy == null || channel == null)
            throw new IllegalArgumentException("Missing service dependency");
        this.repository = repository;
        this.policy = policy;
        this.channel = channel;
        counter = repository.findAll().size();
    }

    public Booking createBooking(Customer customer) {
        // Two services can share a repository during the swap demo.
        counter = Math.max(counter, repository.findAll().size());
        Booking booking = new Booking("B" + (++counter), customer);
        repository.save(booking);
        return booking;
    }

    public void addItem(String id, Event event, int quantity) {
        Booking booking = repository.findById(id);
        booking.addItem(event, quantity);
        repository.save(booking);
    }

    public void applyDiscount(String id, DiscountStrategy discount) {
        Booking booking = repository.findById(id);
        booking.setDiscount(discount);
        repository.save(booking);
    }

    public double checkout(String id, Payable payment) {
        Booking booking = repository.findById(id);
        double total = booking.checkoutTotal();
        if (!payment.pay(total)) throw new PaymentFailedException(id);
        booking.markPaid(total, payment);
        repository.save(booking);
        channel.send(booking.getCustomer(), String.format("%s paid %.2f", id, total));
        return total;
    }

    public void cancel(String id, Refundable destination) {
        Booking booking = repository.findById(id);
        booking.checkCancellation(destination);
        double refund = Check.money(policy.calculateRefund(booking.getAmountPaid()));
        if (refund > booking.getAmountPaid())
            throw new IllegalArgumentException("Refund exceeds payment");
        destination.refund(refund);
        booking.markCancelled(destination);
        repository.save(booking);
        channel.send(booking.getCustomer(), String.format("%s cancelled, refund %.2f", id, refund));
    }
}
