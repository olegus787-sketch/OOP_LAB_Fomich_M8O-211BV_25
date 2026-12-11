import java.time.LocalDateTime;
import java.util.Map;

public final class Order {
    public enum Status { QUEUED, PACKING, READY, ON_THE_WAY, DELIVERED }

    private final Offer offer;

    Order(Offer offer) { this.offer = offer; }

    public Map<Product, Integer> items() { return offer.items(); }
    public Customer customer() { return offer.customer(); }
    public LocalDateTime expectedDelivery() { return offer.delivery(); }
    public Warehouse warehouse() { return offer.warehouse(); }

    public Status status() {
        var now = warehouse().now();
        if (now.isBefore(offer.start())) return Status.QUEUED;
        if (now.isBefore(offer.packed())) return Status.PACKING;
        if (now.isBefore(offer.pickup())) return Status.READY;
        if (now.isBefore(expectedDelivery())) return Status.ON_THE_WAY;
        return Status.DELIVERED;
    }
}
