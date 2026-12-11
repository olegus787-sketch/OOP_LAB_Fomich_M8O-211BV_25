import java.time.LocalDateTime;
import java.io.Console;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public final class Main {
    private static boolean confirmPartialOrder() {
        Console console = System.console();
        Charset encoding = console == null ? StandardCharsets.UTF_8 : console.charset();
        try (Scanner input = new Scanner(System.in, encoding)) {
            while (true) {
                System.out.print("Оформить неполный заказ? 1 — да, 2 — нет: ");
                System.out.flush();
                if (!input.hasNextLine()) return false;
                String answer = input.nextLine().strip().toLowerCase(Locale.ROOT);
                switch (answer) {
                    case "1", "да", "yes", "y" -> { return true; }
                    case "2", "нет", "no", "n" -> { return false; }
                    default -> System.out.println("Ответ не распознан. Введите 1 или 2.");
                }
            }
        }
    }

    public static void main(String[] args) {
        var service = new DeliveryService(LocalDateTime.of(2026, 12, 1, 10, 0));
        var north = service.addWarehouse("Север", new Point(10, 10), 8, 22);
        var south = service.addWarehouse("Юг", new Point(25, 30), 0, 24);
        var bread = new Product("Хлеб");
        var milk = new Product("Молоко");
        var supplier = new Supplier(Map.of(bread, 12, milk, 2));
        for (var warehouse : new Warehouse[]{north, south}) {
            warehouse.requestSupply(supplier, bread, 6);
            warehouse.requestSupply(supplier, milk, 1);
            new Picker().startShift(warehouse, 4);
            var courier = new Courier(0.1, 300, new Random());
            if (!courier.startShift(warehouse, 4))
                System.out.println(warehouse.name() + ": курьер пропустил смену, штраф 300 рублей");
        }

        var customer = new Customer("Александр", new Point(13, 14));
        var proposal = customer.request(service, Map.of(bread, 2, milk, 2));
        if (proposal.isEmpty()) {
            System.out.println("Сейчас ни один склад не может выполнить заказ.");
            return;
        }
        var offer = proposal.get();
        System.out.println("Склад: " + offer.warehouse().name());
        System.out.println("В заказе: " + offer.items());
        System.out.println("Ожидаемая доставка: " + offer.delivery().toLocalTime());
        boolean accept = true;
        if (!offer.missing().isEmpty()) {
            System.out.println("Не хватает: " + offer.missing());
            accept = confirmPartialOrder();
        }
        var result = offer.respond(accept);
        if (result.isEmpty()) {
            System.out.println("Заказ отменён.");
            return;
        }
        var order = result.get();
        service.advanceTo(order.expectedDelivery());
        System.out.println("Заказ доставлен. Получатель: " + order.customer().name());
    }
}
