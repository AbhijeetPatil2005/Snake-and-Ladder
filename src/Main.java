import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            int boardSize = readPositiveInt(scanner, "Enter board size n (board will be n x n): ");
            int playerCount = readMinInt(scanner, "Enter number of players: ", 2);
            Difficulty difficulty = readDifficulty(scanner);

            SnakeAndLadderGame game = new SnakeAndLadderGame(boardSize, playerCount, difficulty);
            game.play();
        } finally {
            scanner.close();
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                if (value > 0) {
                    return value;
                }
            } catch (InputMismatchException ex) {
                scanner.nextLine();
            }
            System.out.println("Please enter a valid positive integer.");
        }
    }

    private static int readMinInt(Scanner scanner, String prompt, int minimum) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                if (value >= minimum) {
                    return value;
                }
            } catch (InputMismatchException ex) {
                scanner.nextLine();
            }
            System.out.println("Please enter an integer >= " + minimum + ".");
        }
    }

    private static Difficulty readDifficulty(Scanner scanner) {
        while (true) {
            System.out.print("Enter difficulty level (easy/hard): ");
            String input = scanner.next().toLowerCase(Locale.ROOT);
            if ("easy".equals(input)) {
                return Difficulty.EASY;
            }
            if ("hard".equals(input)) {
                return Difficulty.HARD;
            }
            System.out.println("Invalid difficulty. Please type 'easy' or 'hard'.");
        }
    }
}
