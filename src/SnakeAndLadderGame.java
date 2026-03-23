import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class SnakeAndLadderGame {
    private final int boardSide;
    private final int lastCell;
    private final Difficulty difficulty;
    private final Random random;
    private final Board board;
    private final List<Player> players;

    SnakeAndLadderGame(int boardSide, int playerCount, Difficulty difficulty) {
        this.boardSide = boardSide;
        this.lastCell = boardSide * boardSide;
        this.difficulty = difficulty;
        this.random = new Random();
        this.players = new ArrayList<>();
        this.board = new Board(lastCell);

        validateFeasibility();
        initializePlayers(playerCount);
        generateBoardObjects();
    }

    private void validateFeasibility() {
        // Minimum usable cells are from 2 to (lastCell - 1).
        // We need room for n snakes + n ladders, each consumes 2 unique endpoints.
        int requiredUniqueEndpoints = boardSide * 4;
        int availableCells = Math.max(0, lastCell - 2);
        if (requiredUniqueEndpoints > availableCells) {
            throw new IllegalArgumentException(
                "Board too small for " + boardSide + " snakes and " + boardSide + " ladders. "
                    + "Choose a larger n."
            );
        }
    }

    private void initializePlayers(int playerCount) {
        for (int i = 1; i <= playerCount; i++) {
            players.add(new Player("Player-" + i));
        }
    }

    private void generateBoardObjects() {
        Map<Integer, Integer> transitions = new LinkedHashMap<>();
        Set<Integer> occupied = new HashSet<>();

        int targetCount = boardSide;
        int snakesAdded = 0;
        int laddersAdded = 0;

        int maxAttempts = Math.max(20_000, targetCount * 5_000);
        int attempts = 0;

        while ((snakesAdded < targetCount || laddersAdded < targetCount) && attempts < maxAttempts) {
            attempts++;

            boolean placeSnake;
            if (snakesAdded >= targetCount) {
                placeSnake = false;
            } else if (laddersAdded >= targetCount) {
                placeSnake = true;
            } else {
                placeSnake = random.nextBoolean();
            }

            if (placeSnake) {
                int[] snake = createSnakeCandidate(occupied);
                if (snake == null) {
                    continue;
                }
                int head = snake[0];
                int tail = snake[1];

                transitions.put(head, tail);
                if (hasCycle(transitions)) {
                    transitions.remove(head);
                    continue;
                }

                occupied.add(head);
                occupied.add(tail);
                board.addSnake(head, tail);
                snakesAdded++;
            } else {
                int[] ladder = createLadderCandidate(occupied);
                if (ladder == null) {
                    continue;
                }
                int start = ladder[0];
                int end = ladder[1];

                transitions.put(start, end);
                if (hasCycle(transitions)) {
                    transitions.remove(start);
                    continue;
                }

                occupied.add(start);
                occupied.add(end);
                board.addLadder(start, end);
                laddersAdded++;
            }
        }

        if (snakesAdded < targetCount || laddersAdded < targetCount) {
            throw new IllegalStateException(
                "Could not generate snakes and ladders without cycles. Please run again."
            );
        }

        printBoardConfig();
    }

    private int[] createSnakeCandidate(Set<Integer> occupied) {
        int minDrop;
        int maxDrop;
        if (difficulty == Difficulty.EASY) {
            minDrop = Math.max(1, boardSide / 2);
            maxDrop = Math.max(minDrop, boardSide + 2);
        } else {
            minDrop = Math.max(2, boardSide);
            maxDrop = Math.max(minDrop, (boardSide * 2) + 3);
        }

        for (int i = 0; i < 200; i++) {
            int head = randomBetween(3, lastCell - 1);
            int drop = randomBetween(minDrop, maxDrop);
            int tail = head - drop;
            if (tail < 2) {
                continue;
            }
            if (occupied.contains(head) || occupied.contains(tail)) {
                continue;
            }
            if (head <= tail) {
                continue;
            }
            return new int[] {head, tail};
        }
        return null;
    }

    private int[] createLadderCandidate(Set<Integer> occupied) {
        int minRise;
        int maxRise;
        if (difficulty == Difficulty.EASY) {
            minRise = Math.max(2, boardSide);
            maxRise = Math.max(minRise, (boardSide * 2) + 3);
        } else {
            minRise = Math.max(1, boardSide / 2);
            maxRise = Math.max(minRise, boardSide + 2);
        }

        for (int i = 0; i < 200; i++) {
            int start = randomBetween(2, lastCell - 2);
            int rise = randomBetween(minRise, maxRise);
            int end = start + rise;
            if (end > lastCell - 1) {
                continue;
            }
            if (occupied.contains(start) || occupied.contains(end)) {
                continue;
            }
            if (end <= start) {
                continue;
            }
            return new int[] {start, end};
        }
        return null;
    }

    private int randomBetween(int lowInclusive, int highInclusive) {
        if (highInclusive < lowInclusive) {
            return lowInclusive;
        }
        return random.nextInt(highInclusive - lowInclusive + 1) + lowInclusive;
    }

    private boolean hasCycle(Map<Integer, Integer> transitions) {
        Set<Integer> starts = transitions.keySet();
        for (int node : starts) {
            Set<Integer> pathVisited = new HashSet<>();
            int current = node;
            while (transitions.containsKey(current)) {
                if (!pathVisited.add(current)) {
                    return true;
                }
                current = transitions.get(current);
            }
        }
        return false;
    }

    void play() {
        Dice dice = new Dice();
        LinkedList<Player> activePlayers = new LinkedList<>(players);
        List<Player> winners = new ArrayList<>();

        System.out.println("\nGame started on a " + boardSide + "x" + boardSide + " board (1 to " + lastCell + ").");
        System.out.println("Difficulty: " + difficulty);

        while (activePlayers.size() >= 2) {
            Player current = activePlayers.removeFirst();
            int diceValue = dice.roll(random);
            int currentPos = current.getPosition();
            int attempted = currentPos + diceValue;

            System.out.println("\n" + current.getName() + " rolls: " + diceValue);

            if (attempted > lastCell) {
                System.out.println(
                    current.getName() + " stays at " + currentPos
                        + " (move exceeds last cell " + lastCell + ")."
                );
                activePlayers.addLast(current);
                continue;
            }

            current.setPosition(attempted);
            System.out.println(current.getName() + " moves to " + attempted);

            int updatedPos = board.applyJump(attempted);
            if (updatedPos != attempted) {
                current.setPosition(updatedPos);
            }

            if (current.getPosition() == lastCell) {
                winners.add(current);
                System.out.println(current.getName() + " has reached " + lastCell + " and secured a rank!");
            } else {
                activePlayers.addLast(current);
                System.out.println(current.getName() + " now at " + current.getPosition());
            }
        }

        if (!activePlayers.isEmpty()) {
            Player lastPlayer = activePlayers.getFirst();
            System.out.println("\n" + lastPlayer.getName() + " is the only player left without reaching the end.");
        }

        System.out.println("\nFinal Results:");
        if (winners.isEmpty()) {
            System.out.println("No player reached the final cell.");
        } else {
            for (int i = 0; i < winners.size(); i++) {
                System.out.println((i + 1) + ". " + winners.get(i).getName());
            }
        }
    }

    private void printBoardConfig() {
        System.out.println("\nGenerated Snakes:");
        List<Integer> heads = new ArrayList<>(board.getSnakes().keySet());
        Collections.sort(heads);
        for (Integer head : heads) {
            System.out.println("Snake: " + head + " -> " + board.getSnakes().get(head));
        }

        System.out.println("\nGenerated Ladders:");
        List<Integer> starts = new ArrayList<>(board.getLadders().keySet());
        Collections.sort(starts);
        for (Integer start : starts) {
            System.out.println("Ladder: " + start + " -> " + board.getLadders().get(start));
        }
    }
}
