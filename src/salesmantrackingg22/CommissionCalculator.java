package salesmantrackingg22;

/**
 * Two-tier commission. Rates are percentages (5 means 5%). The base rate always applies;
 * once the goal is met, the bonus rate is added on all sales, not only those above the goal.
 */
public record CommissionCalculator(double baseRate, double bonusRate) {

    public static final CommissionCalculator DEFAULT = new CommissionCalculator(5, 2);

    public CommissionCalculator {
        InputValidator.percentage(baseRate, "Base rate");
        InputValidator.percentage(bonusRate, "Bonus rate");
        InputValidator.percentage(baseRate + bonusRate, "Base plus bonus rate");
    }

    /** Commission on a single sale, before any goal bonus. */
    public double baseCommission(double amount) {
        return percentOf(InputValidator.nonNegative(amount, "Sale amount"), baseRate);
    }

    public double calculate(GoalProgress progress) {
        return percentOf(progress.totalSales(), progress.goalMet() ? baseRate + bonusRate : baseRate);
    }

    private static double percentOf(double amount, double rate) {
        return Math.round(amount * rate) / 100.0; // amount * rate is already in cents
    }
}
