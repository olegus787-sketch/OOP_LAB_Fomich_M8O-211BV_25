import java.util.HashMap;
import java.util.Map;

public final class Supplier {
    private final Map<Product, Integer> stock;

    public Supplier(Map<Product, Integer> stock) {
        this.stock = new HashMap<>(Map.copyOf(stock));
        if (stock.values().stream().anyMatch(n -> n < 0))
            throw new IllegalArgumentException("Отрицательный остаток");
    }

    int available(Product product) {
        return stock.getOrDefault(product, 0);
    }

    void ship(Product product, int quantity) {
        if (quantity <= 0 || quantity > available(product))
            throw new IllegalArgumentException("Недоступное количество");
        stock.put(product, available(product) - quantity);
    }
}
