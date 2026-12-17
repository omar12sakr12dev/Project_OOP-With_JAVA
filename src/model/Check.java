package src.model;

public final class Check {
    private Check() {}

    public static String text(String value) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException("Text cannot be empty");
        return value.trim();
    }

    public static double money(double value) {
        if (!Double.isFinite(value) || value < 0)
            throw new IllegalArgumentException("Invalid amount");
        return value;
    }

    public static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Expected a positive number");
        return value;
    }
}
