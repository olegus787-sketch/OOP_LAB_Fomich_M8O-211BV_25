import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

public final class Offer {
    private final Warehouse warehouse;
    private final Customer customer;
    private final Map<Product, Integer> items;
    private final Map<Product, Integer> missing;
    private final Picker picker;
    private final Courier courier;
    private final LocalDateTime created, start, packed, pickup, delivery, returned;
    private final long revision;
    private boolean answered;

    Offer(Warehouse warehouse, Customer customer, Map<Product, Integer> items, Map<Product, Integer> missing,
          Picker picker, Courier courier, LocalDateTime start, LocalDateTime packed, LocalDateTime pickup,
          LocalDateTime delivery, LocalDateTime returned, long revision) {
        this.warehouse = warehouse;
        this.customer = customer;
        this.items = Map.copyOf(items);
        this.missing = Map.copyOf(missing);
        this.picker = picker;
        this.courier = courier;
        this.created = warehouse.now();
        this.start = start;
        this.packed = packed;
        this.pickup = pickup;
        this.delivery = delivery;
        this.returned = returned;
        this.revision = revision;
    }

    public Optional<Order> respond(boolean accept) {
        if (answered) throw new IllegalStateException("Ответ уже получен");
        answered = true;
        if (!accept) return Optional.empty();
        if (!warehouse.now().equals(created) || warehouse.revision() != revision)
            throw new IllegalStateException("Предложение устарело, запросите новое");
        warehouse.reserve(this);
        return Optional.of(new Order(this));
    }

    boolean betterThan(Offer other) {
        if (other == null) return true;
        int time = delivery.compareTo(other.delivery);
        if (time != 0) return time < 0;
        long count = items.values().stream().mapToLong(Integer::longValue).sum();
        return count > other.items.values().stream().mapToLong(Integer::longValue).sum();
    }

    public Warehouse warehouse() { return warehouse; }
    public Customer customer() { return customer; }
    public Map<Product, Integer> items() { return items; }
    public Map<Product, Integer> missing() { return missing; }
    public LocalDateTime delivery() { return delivery; }
    LocalDateTime start() { return start; }
    LocalDateTime packed() { return packed; }
    LocalDateTime pickup() { return pickup; }
    LocalDateTime returned() { return returned; }
    Picker picker() { return picker; }
    Courier courier() { return courier; }
}
