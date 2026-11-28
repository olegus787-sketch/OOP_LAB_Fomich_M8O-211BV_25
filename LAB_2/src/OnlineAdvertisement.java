public class OnlineAdvertisement extends Advertisement {
    private String platform;
    private int impressions;
    private double costPerThousand;

    public OnlineAdvertisement(String title, String text, double budget,
                               String platform, int impressions, double costPerThousand) {
        super(title, text, budget);
        setPlatform(platform);
        setImpressions(impressions);
        setCostPerThousand(costPerThousand);
    }

    public String getPlatform() { return platform; }
    public final void setPlatform(String platform) { this.platform = java.util.Objects.requireNonNull(platform); }
    public int getImpressions() { return impressions; }
    public final void setImpressions(int impressions) {
        if (impressions < 0) throw new IllegalArgumentException("Invalid impressions");
        this.impressions = impressions;
    }
    public double getCostPerThousand() { return costPerThousand; }
    public final void setCostPerThousand(double costPerThousand) {
        if (!Double.isFinite(costPerThousand) || costPerThousand < 0) {
            throw new IllegalArgumentException("Invalid rate");
        }
        this.costPerThousand = costPerThousand;
    }

    @Override
    public double calculateCost() { return impressions / 1000.0 * costPerThousand; }

    @Override
    public String publish() {
        return "Online: " + platform + " | " + getTitle() + " | " + getText();
    }

    public double estimateClicks(double clickRate) {
        if (!(clickRate >= 0 && clickRate <= 1)) {
            throw new IllegalArgumentException("Invalid click rate");
        }
        return impressions * clickRate;
    }

    public double costPerImpression() {
        return costPerThousand / 1000.0;
    }

    public void increaseImpressions(int additional) {
        if (additional < 0) {
            throw new IllegalArgumentException("Invalid increment");
        }
        setImpressions(Math.addExact(impressions, additional));
    }
}
