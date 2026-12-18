import java.util.Random;


public class ComputerPlayer {
    public static final String NAME = "Computer";

    private final Random random;

    public ComputerPlayer() { this(new Random()); }

    public ComputerPlayer(Random random) { this.random = random; }

    public static boolean isComputerName(String name) {
        return NAME.equalsIgnoreCase(name.trim());
    }

    /** Random number of matches in 2-4. */
    public int chooseMatches() {
        return Game.MIN_MATCHES + random.nextInt(Game.MAX_MATCHES - Game.MIN_MATCHES + 1);
    }

    /** Random rank. */
    public Rank chooseRank() {
        Rank[] ranks = Rank.values();
        return ranks[random.nextInt(ranks.length)];
    }

    /**
     * Calculated guess. For a 52 card deck with 4 cards of the target rank, the expected position of
     * the k-th match is k * (52 + 1) / (4 + 1) = k * 10.6, so that is rounded and used as the guess.
     */
    public int calculateGuess(int matches) {
        return (int) Math.round(matches * 53.0 / 5.0);
    }
}
