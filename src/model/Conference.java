package src.model;

public class Conference extends Event {
    private int days;
    private double mealFeePerDay;

    public Conference(String code, String title, double basePrice,
            int days, double mealFeePerDay) {
        super(code, title, basePrice);
        setDays(days);
        setMealFeePerDay(mealFeePerDay);
    }

    public int getDays() { return days; }
    public void setDays(int value) { days = Check.positive(value); }

    public double getMealFeePerDay() { return mealFeePerDay; }
    public void setMealFeePerDay(double value) { mealFeePerDay = Check.money(value); }

    @Override
    public double calculateTicketPrice() {
        return Check.money(getBasePrice() + days * mealFeePerDay);
    }
}
