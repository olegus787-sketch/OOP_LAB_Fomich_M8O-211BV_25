public class Main {
    private AdvertisementFactory onlineFactory;
    private AdvertisementFactory printFactory;
    private String heading;

    public Main(AdvertisementFactory onlineFactory, AdvertisementFactory printFactory, String heading) {
        setOnlineFactory(onlineFactory);
        setPrintFactory(printFactory);
        setHeading(heading);
    }

    public AdvertisementFactory getOnlineFactory() { return onlineFactory; }
    public final void setOnlineFactory(AdvertisementFactory factory) {
        onlineFactory = java.util.Objects.requireNonNull(factory);
    }
    public AdvertisementFactory getPrintFactory() { return printFactory; }
    public final void setPrintFactory(AdvertisementFactory factory) {
        printFactory = java.util.Objects.requireNonNull(factory);
    }
    public String getHeading() { return heading; }
    public final void setHeading(String heading) { this.heading = java.util.Objects.requireNonNull(heading); }

    public void showCampaign(AdvertisementFactory factory) {
        System.out.println("Cost: " + factory.estimateCost());
        System.out.println(factory.runCampaign());
    }

    public void run() {
        System.out.println(heading);
        showCampaign(onlineFactory);
        showCampaign(printFactory);
    }

    public double totalCost() {
        return onlineFactory.estimateCost() + printFactory.estimateCost();
    }

    public static void main(String[] args) {
        AdvertisementFactory online = new OnlineAdvertisementFactory(
                "Sale", "20% discount", 1000, "Website", 5000, 100);
        AdvertisementFactory print = new PrintAdvertisementFactory(
                "Opening", "Visit our shop", 1000, "Newspaper", 200, 3);
        Main demo = new Main(online, print, "Advertising campaigns");
        demo.run();
        System.out.println("Total cost: " + demo.totalCost());

        if (args.length > 0 && args[0].equals("--test")) {
            if (!(online.createAdvertisement() instanceof OnlineAdvertisement)
                    || !(print.createAdvertisement() instanceof PrintAdvertisement)
                    || online.estimateCost() != 500 || print.estimateCost() != 600
                    || demo.totalCost() != 1100) {
                throw new AssertionError("Factory or cost test failed");
            }
            online.setBudget(499);
            if (online.canPublish() || !online.runCampaign().equals("Budget exceeded")) {
                throw new AssertionError("Budget test failed");
            }
            try {
                print.setBudget(-1);
                throw new AssertionError("Validation test failed");
            } catch (IllegalArgumentException expected) {
                System.out.println("All tests passed");
            }
        }
    }
}
