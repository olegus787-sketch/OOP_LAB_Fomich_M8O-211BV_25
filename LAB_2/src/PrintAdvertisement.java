public class PrintAdvertisement extends Advertisement {
    private String publication;
    private int copies;
    private double pricePerCopy;

    public PrintAdvertisement(String title, String text, double budget,
                              String publication, int copies, double pricePerCopy) {
        super(title, text, budget);
        setPublication(publication);
        setCopies(copies);
        setPricePerCopy(pricePerCopy);
    }

    public String getPublication() { return publication; }
    public final void setPublication(String publication) {
        this.publication = java.util.Objects.requireNonNull(publication);
    }
    public int getCopies() { return copies; }
    public final void setCopies(int copies) {
        if (copies < 0) {
            throw new IllegalArgumentException("Invalid copies");
        }
        this.copies = copies;
    }
    public double getPricePerCopy() { return pricePerCopy; }
    public final void setPricePerCopy(double pricePerCopy) {
        if (!Double.isFinite(pricePerCopy) || pricePerCopy < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        this.pricePerCopy = pricePerCopy;
    }

    @Override
    public double calculateCost() { return copies * pricePerCopy; }

    @Override
    public String publish() {
        return "Print: " + publication + " | " + getTitle() + " | " + getText();
    }

    public void increaseCopies(int additional) {
        if (additional < 0) {
            throw new IllegalArgumentException("Invalid increment");
        }
        setCopies(Math.addExact(copies, additional));
    }

    public double halfCirculationCost() {
        return (copies / 2) * pricePerCopy;
    }

    public boolean hasCopies() {
        return copies > 0;
    }
}
