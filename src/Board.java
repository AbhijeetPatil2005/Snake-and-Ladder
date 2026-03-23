import java.util.HashMap;
import java.util.Map;

public class Board {
    private final Map<Integer, Integer> snakes;
    private final Map<Integer, Integer> ladders;

    Board(int lastCell) {
        this.snakes = new HashMap<>();
        this.ladders = new HashMap<>();
    }

    void addSnake(int head, int tail) {
        snakes.put(head, tail);
    }

    void addLadder(int start, int end) {
        ladders.put(start, end);
    }

    int applyJump(int position) {
        if (snakes.containsKey(position)) {
            int tail = snakes.get(position);
            System.out.println("Hit a snake! " + position + " -> " + tail);
            return tail;
        }
        if (ladders.containsKey(position)) {
            int end = ladders.get(position);
            System.out.println("Climbed a ladder! " + position + " -> " + end);
            return end;
        }
        return position;
    }

    Map<Integer, Integer> getSnakes() {
        return snakes;
    }

    Map<Integer, Integer> getLadders() {
        return ladders;
    }
}
