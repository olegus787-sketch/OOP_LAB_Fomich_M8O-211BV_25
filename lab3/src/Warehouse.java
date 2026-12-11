import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class Warehouse {
    private final DeliveryService service;
    private final String name;
    private final Point point;
    private final int opens, closes;
    private final Map<Product, Integer> stock = new HashMap<>();
    private final Map<Worker, Boolean> attendance = new LinkedHashMap<>();
    private long revision;

    Warehouse(DeliveryService service, String name, Point point, int opens, int closes) {
        if (opens < 0 || opens > 23 || closes < 0 || closes > 24 || opens == closes)
            throw new IllegalArgumentException("Для круглосуточного склада укажите 0 и 24");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Нет названия склада");
        this.service = service;
        this.name = name;
        this.point = Objects.requireNonNull(point);
        this.opens = opens;
        this.closes = closes;
    }

    public String name() { return name; }
    LocalDateTime now() { return service.now(); }
    long revision() { return revision; }

    public boolean isOpen() {
        int hour = now().getHour();
        if (opens < closes) return hour >= opens && hour < closes;
        return hour >= opens || hour < closes;
    }

    private LocalDateTime closingTime() {
        if (opens == 0 && closes == 24) return LocalDateTime.MAX;
        var end = now().toLocalDate().atStartOfDay().plusHours(closes);
        return end.isAfter(now()) ? end : end.plusDays(1);
    }

    public int quantity(Product product) { return stock.getOrDefault(product, 0); }

    public int requestSupply(Supplier supplier, Product product, int requested) {
        Objects.requireNonNull(product);
        if (requested <= 0) throw new IllegalArgumentException("Количество должно быть положительным");
        if (!isOpen()) throw new IllegalStateException("Склад закрыт");
        int delivered = Math.min(requested, supplier.available(product));
        if (delivered > 0) {
            int newTotal = Math.addExact(quantity(product), delivered);
            supplier.ship(product, delivered);
            stock.put(product, newTotal);
            revision++;
        }
        return delivered;
    }

    void addWorker(Worker worker, boolean present) {
        attendance.put(worker, present);
        revision++;
    }

    void settleShifts() {
        var shifts = attendance.entrySet().iterator();
        while (shifts.hasNext()) {
            var shift = shifts.next();
            if (!now().isBefore(shift.getKey().shiftEnd())) {
                shift.getKey().finishShift(shift.getValue());
                shifts.remove();
                revision++;
            }
        }
    }

    private static LocalDateTime later(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    Offer plan(Customer customer, Map<Product, Integer> requested) {
        if (!isOpen()) return null;
        Map<Product, Integer> items = new HashMap<>();
        Map<Product, Integer> missing = new HashMap<>();
        long units = 0;
        for (var entry : requested.entrySet()) {
            Product product = entry.getKey();
            int wanted = entry.getValue();
            int found = Math.min(wanted, quantity(product));
            if (found > 0) items.put(product, found);
            if (found < wanted) missing.put(product, wanted - found);
            units += found;
        }
        if (units == 0) return null;

        var close = closingTime();
        Picker picker = null;
        LocalDateTime start = null;
        LocalDateTime packed = null;
        for (var shift : attendance.entrySet()) {
            if (!shift.getValue() || !(shift.getKey() instanceof Picker candidate)) continue;
            var from = later(now(), candidate.freeAt());
            long remaining = Duration.between(from, candidate.shiftEnd()).getSeconds();
            if (units > remaining / Picker.SECONDS_PER_ITEM) continue;
            var until = from.plusSeconds(units * Picker.SECONDS_PER_ITEM);
            if (!until.isBefore(close)) continue;
            if (picker == null || until.isBefore(packed)) {
                picker = candidate;
                start = from;
                packed = until;
            }
        }
        if (picker == null) return null;

        long walk = point.walkSecondsTo(customer.address());
        Offer best = null;
        for (var shift : attendance.entrySet()) {
            if (!shift.getValue() || !(shift.getKey() instanceof Courier courier)) continue;
            var pickup = later(packed, courier.freeAt());
            var departure = pickup.plusMinutes(1);
            if (departure.isAfter(close)) continue;
            var delivery = departure.plusSeconds(walk).plusMinutes(1);
            var returned = delivery.plusSeconds(walk);
            if (returned.isAfter(courier.shiftEnd())) continue;
            if (best == null || delivery.isBefore(best.delivery())) {
                best = new Offer(this, customer, items, missing, picker, courier,
                        start, packed, pickup, delivery, returned, revision);
            }
        }
        return best;
    }

    void reserve(Offer offer) {
        for (var entry : offer.items().entrySet()) {
            Product product = entry.getKey();
            stock.put(product, quantity(product) - entry.getValue());
        }
        offer.picker().reserveUntil(offer.packed());
        offer.courier().reserveUntil(offer.returned());
        revision++;
    }
}
