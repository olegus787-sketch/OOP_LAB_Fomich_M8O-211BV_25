public abstract class AdvertisementFactory {
    private String title;
    private String text;
    private double budget;

    protected AdvertisementFactory(String title, String text, double budget) {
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

    public abstract Advertisement createAdvertisement();

    public double estimateCost() {
        return createAdvertisement().calculateCost();
    }

    public boolean canPublish() {
        return createAdvertisement().isAffordable();
    }

    public String runCampaign() {
        Advertisement advertisement = createAdvertisement();
        if (!advertisement.isAffordable()) {
            return "Budget exceeded";
        }
        return advertisement.publish();
    }
}
