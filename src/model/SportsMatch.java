package src.model;

public class SportsMatch extends Event {
    private String homeTeam;
    private String awayTeam;
    private double stadiumSurcharge;

    public SportsMatch(String code, String title, double basePrice,
            String homeTeam, String awayTeam, double stadiumSurcharge) {
        super(code, title, basePrice);
        setHomeTeam(homeTeam);
        setAwayTeam(awayTeam);
        setStadiumSurcharge(stadiumSurcharge);
    }

    public String getHomeTeam() { return homeTeam; }
    public void setHomeTeam(String value) { homeTeam = Check.text(value); }

    public String getAwayTeam() { return awayTeam; }
    public void setAwayTeam(String value) { awayTeam = Check.text(value); }

    public double getStadiumSurcharge() { return stadiumSurcharge; }
    public void setStadiumSurcharge(double value) { stadiumSurcharge = Check.money(value); }

    @Override
    public double calculateTicketPrice() {
        return Check.money(getBasePrice() + stadiumSurcharge);
    }
}
