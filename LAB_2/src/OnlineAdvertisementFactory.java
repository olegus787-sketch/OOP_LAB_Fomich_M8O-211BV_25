public class OnlineAdvertisementFactory extends AdvertisementFactory {
    private String platform;
    private int impressions;
    private double costPerThousand;

    public OnlineAdvertisementFactory(String title, String text, double budget,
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
        if (impressions < 0) {
            throw new IllegalArgumentException("Invalid impressions");
        }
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
    public Advertisement createAdvertisement() {
        return new OnlineAdvertisement(getTitle(), getText(), getBudget(),
                                       platform, impressions, costPerThousand);
    }

    public void expandReach(int additional) {
        if (additional < 0) {
            throw new IllegalArgumentException("Invalid increment");
        }
        setImpressions(Math.addExact(impressions, additional));
    }

    public double estimateReachCost(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Invalid count");
        }
        return count / 1000.0 * costPerThousand;
    }

    public double doubleReachCost() {
        return estimateCost() * 2;
    }
}
