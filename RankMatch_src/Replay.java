import java.util.List;

/** Prints a game turn in full: inputs, every card dealt with the running match count, and the score. */
public class Replay {
    private static final String RED = "\u001B[31m";
    private static final String RESET = "\u001B[0m";

    private Replay() { }

    public static void printGame(GameResult r) {
        System.out.println("Player: " + r.playerName());
        System.out.println("Rank to search for: " + r.targetRank().symbol());
        System.out.println("Matches required: " + r.matchesRequired());
        System.out.println("Guess: " + r.guess());
        int found = 0;
        int n = 0;
        for (Card c : r.dealtCards()) {
            n++;
            boolean match = c.rank() == r.targetRank();
            if (match) found++;
            String cardText = String.format("%-4s", c);

            if (c.suit() == Suit.HEARTS || c.suit() == Suit.DIAMONDS) {
                cardText = RED + cardText + RESET;
            }

            System.out.printf("  %2d. %s %s  (matches: %d)%n",
                    n, cardText, match ? "MATCH" : "     ", found);
        }
        System.out.println("Cards dealt: " + r.cardsDealt());
        System.out.println("Absolute difference: |" + r.guess()
                + " - " + r.cardsDealt() + "| = "
                + Math.abs(r.guess() - r.cardsDealt()));
        System.out.printf("Final score: %.1f%n%n", r.score());
    }

    public static void printAll(List<GameResult> results, String winnerText) {
        System.out.println("===== REPLAY =====");
        for (GameResult r : results) printGame(r);
        System.out.println(winnerText);
    }
}
