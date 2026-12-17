package src.model;

public class Concert extends Event {
    private String artist;
    private double stageFee;

    public Concert(String code, String title, double basePrice,
            String artist, double stageFee) {
        super(code, title, basePrice);
        setArtist(artist);
        setStageFee(stageFee);
    }

    public String getArtist() { return artist; }
    public void setArtist(String value) { artist = Check.text(value); }

    public double getStageFee() { return stageFee; }
    public void setStageFee(double value) { stageFee = Check.money(value); }

    @Override
    public double calculateTicketPrice() {
        return Check.money(getBasePrice() + stageFee);
    }
}
