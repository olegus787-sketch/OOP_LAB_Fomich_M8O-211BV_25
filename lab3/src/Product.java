public record Product(String name) {
    public Product {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Нет названия товара");
        name = name.strip();
    }

    @Override public String toString() { return name; }
}
