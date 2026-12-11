import java.time.LocalDateTime;

public abstract sealed class Worker permits Picker, Courier {
    private Warehouse workplace;
    private LocalDateTime shiftEnd;
    private LocalDateTime freeAt;
    private int hours;
    private long balance;

    public final boolean startShift(Warehouse warehouse, int hours) {
        if (workplace != null) workplace.settleShifts();
        if (workplace != null) throw new IllegalStateException("Смена уже назначена");
        if (hours < 1) throw new IllegalArgumentException("Длина смены должна быть положительной");
        var now = warehouse.now();
        if (!warehouse.isOpen()) throw new IllegalStateException("Склад закрыт");
        boolean present = attendsShift();
        this.hours = hours;
        workplace = warehouse;
        shiftEnd = now.plusHours(hours);
        freeAt = present ? now : shiftEnd;
        if (!present) balance -= absenceFine();
        warehouse.addWorker(this, present);
        return present;
    }

    boolean attendsShift() { return true; }
    int absenceFine() { return 0; }

    final LocalDateTime freeAt() { return freeAt; }
    final LocalDateTime shiftEnd() { return shiftEnd; }
    final void reserveUntil(LocalDateTime end) { freeAt = end; }
    public final long balance() { return balance; }

    final void finishShift(boolean present) {
        if (present) balance += 300L * hours;
        workplace = null;
    }
}
