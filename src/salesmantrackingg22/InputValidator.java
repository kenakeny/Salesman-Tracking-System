package salesmantrackingg22;

/** Checks shared by the domain classes. Each returns the value so it can be used inline. */
public final class InputValidator {

    private InputValidator() {
    }

    /** Also rejects NaN and Infinity, which Double.parseDouble accepts from a text field. */
    public static double nonNegative(double value, String field) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(field + " must be a non-negative number.");
        }
        return value;
    }

    public static double percentage(double value, String field) {
        if (nonNegative(value, field) > 100) {
            throw new IllegalArgumentException(field + " must be between 0 and 100.");
        }
        return value;
    }

    public static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value;
    }
}
