package src.model;

public class BookingItem {
    private final Event event;
    private final int quantity;

    public BookingItem(Event event, int quantity) {
        if (event == null) throw new IllegalArgumentException("Missing event");
        this.event = event;
        this.quantity = Check.positive(quantity);
    }

    public Event getEvent() { return event; }
    public int getQuantity() { return quantity; }

    public double subtotal() {
        return Check.money(event.calculateTicketPrice() * quantity);
    }
}
