import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Customer {
    private final String name;
    private final Point address;

    public Customer(String name, Point address) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Нет имени");
        this.name = name;
        this.address = Objects.requireNonNull(address);
    }

    public String name() { return name; }
    public Point address() { return address; }

    public Optional<Offer> request(DeliveryService service, Map<Product, Integer> items) {
        return service.findOffer(this, items);
    }
}
