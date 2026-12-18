import java.util.Scanner;

/** Validated console input. Every method loops until the user supplies acceptable data. */
public class ConsoleInput {
    public static final int MAX_NAME_LENGTH = 20;

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) { this.scanner = scanner; }

    public String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println("Name cannot be empty.");
            } else if (s.length() > MAX_NAME_LENGTH) {
                System.out.println("Name must be at most " + MAX_NAME_LENGTH + " characters.");
            } else if (s.contains(",")) {
                System.out.println("Name cannot contain commas."); // commas would corrupt the score file
            } else {
                return s;
            }
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
                // fall through to message
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    public Rank readRank(String prompt) {
        while (true) {
            System.out.print(prompt);
            Rank r = Rank.fromSymbol(scanner.nextLine());
            if (r != null) return r;
            System.out.println("Please enter A, 2-10, J, Q or K.");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String s = scanner.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("Please answer y or n.");
        }
    }
}
