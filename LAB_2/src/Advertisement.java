public abstract class Advertisement {
    private String title;
    private String text;
    private double budget;

    protected Advertisement(String title, String text, double budget) {
        setTitle(title);
        setText(text);
        setBudget(budget);
    }

    public String getTitle() { return title; }
    public final void setTitle(String title) { this.title = java.util.Objects.requireNonNull(title); }
    public String getText() { return text; }
    public final void setText(String text) { this.text = java.util.Objects.requireNonNull(text); }
    public double getBudget() { return budget; }
    public final void setBudget(double budget) {
        if (!Double.isFinite(budget) || budget < 0) {
            throw new IllegalArgumentException("Invalid budget");
        }
        this.budget = budget;
    }

    public abstract double calculateCost();
    public abstract String publish();

    public boolean isAffordable() {
        return calculateCost() <= budget;
    }

    public double remainingBudget() {
        return budget - calculateCost();
    }

    public boolean hasBudget() {
        return budget > 0;
    }
}
