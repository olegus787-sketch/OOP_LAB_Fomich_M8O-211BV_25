import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

public final class DeliveryTest {
    private static final LocalDateTime TEN = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final Product TEA = new Product("Чай");
    private static final Point DEPOT = new Point(10, 10);
    private static final Customer CLIENT = new Customer("Анна", new Point(13, 14));

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException error) {
            if (type.isInstance(error)) return;
            throw error;
        }
        throw new AssertionError("Ожидалось исключение " + type.getSimpleName());
    }

    private static Courier courier(double probability) {
        return new Courier(probability, 200, new Random(1));
    }

    private static Warehouse staffed(DeliveryService service, Point point, int stock) {
        var warehouse = service.addWarehouse("Склад", point, 0, 24);
        warehouse.requestSupply(new Supplier(Map.of(TEA, stock)), TEA, stock);
        new Picker().startShift(warehouse, 2);
        courier(0).startShift(warehouse, 2);
        return warehouse;
    }

    private static void deliveryAndReturn() {
        var service = new DeliveryService(TEN);
        var warehouse = staffed(service, DEPOT, 4);
        var offer = CLIENT.request(service, Map.of(TEA, 2)).orElseThrow();
        var first = offer.respond(true).orElseThrow();
        check(first.expectedDelivery().equals(TEN.plusSeconds(360)), "90 + 60 + 150 + 60 секунд");
        check(first.status() == Order.Status.PACKING, "Начало сборки");
        var next = CLIENT.request(service, Map.of(TEA, 1)).orElseThrow();
        var second = next.respond(true).orElseThrow();
        check(second.status() == Order.Status.QUEUED, "Сборщик занят");
        service.advanceTo(TEN.plusSeconds(90));
        check(first.status() == Order.Status.ON_THE_WAY, "Курьер забрал заказ");
        check(second.status() == Order.Status.PACKING, "Сборщик освободился");
        service.advanceTo(first.expectedDelivery());
        check(first.status() == Order.Status.DELIVERED && second.status() == Order.Status.READY, "Курьер ещё в пути");
        service.advanceTo(TEN.plusSeconds(509));
        check(second.status() == Order.Status.READY, "Секунда до возврата");
        service.advanceTo(TEN.plusSeconds(510));
        check(second.status() == Order.Status.ON_THE_WAY && warehouse.quantity(TEA) == 1, "Повторная выдача");
    }

    private static void supplyAndConsent() {
        var service = new DeliveryService(TEN);
        var warehouse = staffed(service, DEPOT, 1);
        var supplier = new Supplier(Map.of(TEA, 2));
        check(warehouse.requestSupply(supplier, TEA, 8) == 2, "Частичная поставка");
        check(warehouse.requestSupply(supplier, TEA, 1) == 0, "Поставщик исчерпан");
        var coffee = new Product("Кофе");
        var request = Map.of(TEA, 4, coffee, 2);
        var offer = CLIENT.request(service, request).orElseThrow();
        check(offer.missing().equals(Map.of(TEA, 1, coffee, 2)), "Точные недостающие количества");
        check(offer.respond(false).isEmpty() && warehouse.quantity(TEA) == 3, "Отмена без списания");
        expect(IllegalStateException.class, () -> offer.respond(true));
        var fresh = CLIENT.request(service, request).orElseThrow();
        var competing = CLIENT.request(service, request).orElseThrow();
        var order = fresh.respond(true).orElseThrow();
        check(order.items().equals(Map.of(TEA, 3)) && warehouse.quantity(TEA) == 0, "Согласие на часть");
        expect(IllegalStateException.class, () -> competing.respond(true));
        check(CLIENT.request(service, request).isEmpty(), "Пустой заказ нельзя доставить");
    }

    private static void routingAndHours() {
        var service = new DeliveryService(TEN);
        var near = staffed(service, CLIENT.address(), 10);
        var far = staffed(service, DEPOT, 10);
        var one = Map.of(TEA, 1);
        check(CLIENT.request(service, one).orElseThrow().warehouse() == near, "Ближайший свободен");
        CLIENT.request(service, Map.of(TEA, 10)).orElseThrow().respond(true);
        near.requestSupply(new Supplier(Map.of(TEA, 10)), TEA, 10);
        check(CLIENT.request(service, one).orElseThrow().warehouse() == far, "Дальний склад доставит раньше");

        var night = service.addWarehouse("Ночной", DEPOT, 22, 6);
        check(!night.isOpen(), "Днём закрыт");
        service.advanceTo(TEN.withHour(22));
        check(night.isOpen(), "Открылся в 22");
        service.advanceTo(TEN.plusDays(1).withHour(5).withMinute(58));
        new Picker().startShift(night, 1);
        courier(0).startShift(night, 1);
        night.requestSupply(new Supplier(Map.of(TEA, 5)), TEA, 5);
        check(CLIENT.request(service, one).orElseThrow().warehouse() == night, "Можно вручить после закрытия");
        check(CLIENT.request(service, Map.of(TEA, 2)).isEmpty(), "Не успевает выйти до закрытия");
        service.advanceTo(TEN.plusDays(1).withHour(6));
        check(!night.isOpen() && CLIENT.request(service, one).isEmpty(), "В момент закрытия заказ не принимают");
    }

    private static void shiftsAndFines() {
        var service = new DeliveryService(TEN);
        var warehouse = service.addWarehouse("Первый", DEPOT, 0, 24);
        var other = service.addWarehouse("Второй", DEPOT, 0, 24);
        warehouse.requestSupply(new Supplier(Map.of(TEA, 3)), TEA, 3);
        var picker = new Picker();
        picker.startShift(warehouse, 1);
        var absent = courier(1);
        check(!absent.startShift(warehouse, 1) && absent.balance() == -200, "Штраф за неявку");
        expect(IllegalStateException.class, () -> absent.startShift(other, 1));
        check(CLIENT.request(service, Map.of(TEA, 1)).isEmpty(), "Нет курьера");
        var working = courier(0);
        working.startShift(warehouse, 1);
        expect(IllegalStateException.class, () -> working.startShift(other, 1));
        service.advanceTo(TEN.plusHours(1).minusSeconds(465));
        check(CLIENT.request(service, Map.of(TEA, 2)).isEmpty(), "Возврат позже конца смены");
        var last = CLIENT.request(service, Map.of(TEA, 1)).orElseThrow();
        check(last.returned().equals(TEN.plusHours(1)), "Возврат ровно к концу смены");
        last.respond(true);
        service.advanceTo(TEN.plusHours(1));
        service.advanceTo(service.now());
        check(absent.balance() == -200 && working.balance() == 300 && picker.balance() == 300, "Однократный расчёт");
        check(working.startShift(other, 2), "Новая смена на другом складе");
    }

    private static void invalidInputs() {
        var service = new DeliveryService(TEN);
        var warehouse = staffed(service, DEPOT, 1);
        expect(IllegalArgumentException.class, () -> new Point(0, 100));
        expect(IllegalArgumentException.class, () -> new Point(100, 101));
        expect(IllegalArgumentException.class, () -> CLIENT.request(service, Map.of()));
        expect(IllegalArgumentException.class, () -> CLIENT.request(service, Map.of(TEA, -1)));
        expect(IllegalArgumentException.class, () -> service.advanceTo(TEN.minusSeconds(1)));
        expect(IllegalArgumentException.class, () -> courier(Double.NaN));
        expect(IllegalArgumentException.class, () -> new Picker().startShift(warehouse, 0));
        var supplier = new Supplier(Map.of(TEA, Integer.MAX_VALUE));
        expect(ArithmeticException.class, () -> warehouse.requestSupply(supplier, TEA, Integer.MAX_VALUE));
        check(supplier.available(TEA) == Integer.MAX_VALUE && warehouse.quantity(TEA) == 1, "Переполнение без списания");
    }

    public static void main(String[] args) {
        deliveryAndReturn();
        supplyAndConsent();
        routingAndHours();
        shiftsAndFines();
        invalidInputs();
        System.out.println("Все проверки пройдены");
    }
}
