package src.model;

public abstract class Event {
    private final String eventCode;
    private final String title;
    private final double basePrice;

    protected Event(String eventCode, String title, double basePrice) {
        this.eventCode = Check.text(eventCode);
        this.title = Check.text(title);
        this.basePrice = Check.money(basePrice);
    }

    public String getEventCode() { return eventCode; }
    public String getTitle() { return title; }
    public double getBasePrice() { return basePrice; }
    public abstract double calculateTicketPrice();
}
