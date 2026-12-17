package src.test;

import src.model.*;
import src.payment.*;
import src.discount.*;
import src.notification.NotificationChannel;
import src.exception.*;
import src.repository.*;
import src.refund.*;
import src.service.BookingService;

public class BookingTest implements NotificationChannel {
    private int messages;
    private int checks;

    @Override
    public void send(Customer recipient, String message) {
        messages++;
    }

    private void check(boolean result, String name) {
        if (!result) throw new AssertionError(name);
        checks++;
    }

    public static void main(String[] args) {
        new BookingTest().run();
    }

    private void run() {
        Customer user = new Customer("Test", "test@example.com", "01000000000");
        Concert concert = new Concert("CNC-01", "Live", 400, "Band", 100);
        EventCatalog catalog = new EventCatalog();
        catalog.addEvent(concert);
        catalog.addEvent(new Conference("C", "Tech", 100, 3, 20));
        catalog.addEvent(new SportsMatch("S", "Cup", 75, "A", "B", 25));
        check(catalog.findByCode("C").calculateTicketPrice() == 160, "Conference");
        check(catalog.findByCode("S").calculateTicketPrice() == 100, "Match");
        try {
            catalog.addEvent(concert);
            throw new AssertionError("Duplicate code");
        } catch (IllegalArgumentException expected) { checks++; }
        try {
            concert.setStageFee(-1);
            throw new AssertionError("Negative fee");
        } catch (IllegalArgumentException expected) { checks++; }

        BookingRepository repo = new InMemoryBookingRepository();
        BookingService full = new BookingService(repo, new FullRefundPolicy(), this);
        Booking one = full.createBooking(user);
        full.addItem("B1", concert, 2);
        check(one.totalAfterDiscount() == 1000, "Default discount");
        full.applyDiscount("B1", new PercentageDiscount(10));
        CreditCardPayment card = new CreditCardPayment("1111222233334444");
        check(full.checkout("B1", card) == 900 && messages == 1, "Card checkout");
        try {
            full.checkout("B1", card);
            throw new AssertionError("Double charge");
        } catch (IllegalStateException expected) {
            check(card.getNetCharged() == 900 && messages == 1, "Charge guard");
        }
        concert.setStageFee(150);
        full.cancel("B1", card);
        check(one.isCancelled() && card.getNetCharged() == 0 && messages == 2, "Refund paid amount");
        concert.setStageFee(100);
        check(!new CreditCardPayment("123456789012345X").pay(1), "Invalid card");

        BookingService half = new BookingService(repo, new HalfRefundPolicy(), this);
        Booking two = half.createBooking(user);
        half.addItem("B2", concert, 2);
        half.applyDiscount("B2", new PercentageDiscount(10));
        WalletPayment wallet = new WalletPayment(2000);
        half.checkout("B2", wallet);
        check(wallet.getBalance() == 1100 && two.isPaid(), "Wallet debit");
        half.cancel("B2", wallet);
        check(wallet.getBalance() == 1550 && messages == 4, "Half refund");
        try {
            half.cancel("B2", wallet);
            throw new AssertionError("Double refund");
        } catch (IllegalStateException expected) {
            check(wallet.getBalance() == 1550 && messages == 4, "Refund guard");
        }

        Booking three = half.createBooking(user);
        half.addItem("B3", concert, 2);
        half.applyDiscount("B3", new PercentageDiscount(10));
        WalletPayment low = new WalletPayment(100);
        try {
            half.checkout("B3", low);
            throw new AssertionError("Insufficient balance");
        } catch (PaymentFailedException expected) {
            check(!three.isPaid() && low.getBalance() == 100 && messages == 4, "Decline");
        }
        try {
            half.cancel("B3", low);
            throw new AssertionError("Unpaid cancellation");
        } catch (IllegalStateException expected) { checks++; }
        half.addItem("B3", catalog.findByCode("C"), 1);
        half.addItem("B3", catalog.findByCode("S"), 1);
        check(three.originalTotal() == 1260, "Mixed events");
        half.applyDiscount("B3", new FixedAmountDiscount(1300));
        check(three.totalAfterDiscount() == 0, "Discount floor");
        half.applyDiscount("B3", new FixedAmountDiscount(60));
        check(half.checkout("B3", new CashPayment()) == 1200, "Retry with cash");
        check(repo.findAll().size() == 3, "No duplicate records");
        try {
            repo.findById("missing");
            throw new AssertionError("Unknown ID");
        } catch (BookingNotFoundException expected) { checks++; }
        System.out.println("Passed " + checks + " checks.");
    }
}
