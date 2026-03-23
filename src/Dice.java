import java.util.Random;

public class Dice {
    int roll(Random random) {
        return random.nextInt(6) + 1;
    }
}
