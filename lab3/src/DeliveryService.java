import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class DeliveryService {
    private LocalDateTime now;
    private final List<Warehouse> warehouses = new ArrayList<>();

    public DeliveryService(LocalDateTime start) { now = Objects.requireNonNull(start); }
    public LocalDateTime now() { return now; }

    public void advanceTo(LocalDateTime time) {
        if (time.isBefore(now)) throw new IllegalArgumentException("Время не может идти назад");
        now = time;
        for (Warehouse warehouse : warehouses) warehouse.settleShifts();
    }

    public Warehouse addWarehouse(String name, Point point, int opens, int closes) {
        Warehouse warehouse = new Warehouse(this, name, point, opens, closes);
        warehouses.add(warehouse);
        return warehouse;
    }

    Optional<Offer> findOffer(Customer customer, Map<Product, Integer> requested) {
        var items = Map.copyOf(requested);
        if (items.isEmpty() || items.values().stream().anyMatch(n -> n <= 0))
            throw new IllegalArgumentException("Нужен хотя бы один товар, количество должно быть положительным");
        Offer best = null;
        for (Warehouse warehouse : warehouses) {
            Offer offer = warehouse.plan(customer, items);
            if (offer != null && offer.betterThan(best)) best = offer;
        }
        return Optional.ofNullable(best);
    }
}
