import java.util.Objects;
import java.util.Random;

public final class Courier extends Worker {
    private final double absenceProbability;
    private final int fine;
    private final Random random;

    public Courier(double absenceProbability, int fine, Random random) {
        if (!(absenceProbability >= 0 && absenceProbability <= 1) || fine < 0)
            throw new IllegalArgumentException("Неверная вероятность или штраф");
        this.absenceProbability = absenceProbability;
        this.fine = fine;
        this.random = Objects.requireNonNull(random);
    }

    @Override boolean attendsShift() { return random.nextDouble() >= absenceProbability; }
    @Override int absenceFine() { return fine; }
}
