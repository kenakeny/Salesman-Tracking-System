package salesmantrackingg22;

/** Sales measured against a goal. A goal of 0 means "no goal set", so it is never met. */
public record GoalProgress(double totalSales, double salesGoal) {

    public GoalProgress {
        InputValidator.nonNegative(totalSales, "Total sales");
        InputValidator.nonNegative(salesGoal, "Sales goal");
    }

    public boolean goalMet() {
        return salesGoal > 0 && totalSales >= salesGoal;
    }

    public double remaining() {
        return Math.max(0, salesGoal - totalSales);
    }

    /** Exceeds 100 when the goal is beaten. */
    public double completionPercent() {
        return salesGoal == 0 ? 0 : totalSales / salesGoal * 100;
    }
}
