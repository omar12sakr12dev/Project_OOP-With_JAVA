import src.model.*;
import src.payment.*;
import src.discount.PercentageDiscount;
import src.notification.*;
import src.refund.*;
import src.repository.*;
import src.service.BookingService;
import src.exception.PaymentFailedException;

public class Main {
    public static void main(String[] args) {
        EventCatalog catalog = new EventCatalog();
        catalog.addEvent(new Concert("CNC-01", "Live in Assiut", 400, "The Band", 100));
        Event concert = catalog.findByCode("CNC-01");
        Customer customer = new Customer("Alex", "alex@example.com", "01000000000");
        BookingRepository store = new InMemoryBookingRepository();

        System.out.println("1. Credit card | Full refund | Email");
        BookingService first = new BookingService(store, new FullRefundPolicy(), new EmailNotification());
        CreditCardPayment card = new CreditCardPayment("1234567812345678");
        run(first, customer, concert, card, card);
        System.out.printf("Net card charge: %.2f%n%n", card.getNetCharged());

        System.out.println("2. Wallet | Half refund | SMS");
        BookingService second = new BookingService(store, new HalfRefundPolicy(), new SmsNotification());
        WalletPayment wallet = new WalletPayment(2000);
        System.out.printf("Opening balance: %.2f%n", wallet.getBalance());
        run(second, customer, concert, wallet, wallet);
        System.out.printf("Closing balance: %.2f%n%n", wallet.getBalance());

        System.out.println("3. Declined wallet payment");
        WalletPayment low = new WalletPayment(100);
        Booking booking = prepare(second, customer, concert);
        try {
            second.checkout(booking.getId(), low);
        } catch (PaymentFailedException ex) {
            System.out.println("PaymentFailedException: " + ex.getMessage());
        }
        System.out.printf("Paid: %b | Balance: %.2f%n", booking.isPaid(), low.getBalance());
    }

    private static Booking prepare(BookingService service, Customer customer, Event event) {
        Booking booking = service.createBooking(customer);
        System.out.printf("%s | %s | Ticket: %.2f%n", booking.getId(),
                event.getEventCode(), event.calculateTicketPrice());
        service.addItem(booking.getId(), event, 2);
        System.out.printf("2 tickets: %.2f%n", booking.originalTotal());
        service.applyDiscount(booking.getId(), new PercentageDiscount(10));
        System.out.printf("After 10%% discount: %.2f%n", booking.totalAfterDiscount());
        return booking;
    }

    private static void run(BookingService service, Customer customer, Event event,
                            Payable payment, Refundable destination) {
        Booking booking = prepare(service, customer, event);
        String id = booking.getId();
        double total = service.checkout(id, payment);
        System.out.printf("Paid: %b | Amount: %.2f%n", booking.isPaid(), total);
        service.cancel(id, destination);
        System.out.println("Cancelled: " + booking.isCancelled());
        try {
            service.cancel(id, destination);
        } catch (IllegalStateException ex) {
            System.out.println("IllegalStateException: " + ex.getMessage());
        }
    }
}
