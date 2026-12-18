import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console front end for RankMatch. */
public class Main {

    private static final Path SCORE_FILE = Path.of("highscores.txt");

    public static void main(String[] args) {
        ConsoleInput in = new ConsoleInput(new Scanner(System.in));
        HighScoreTable table = new HighScoreTable(SCORE_FILE);
        ComputerPlayer computer = new ComputerPlayer();
        SessionStats stats = new SessionStats();

        System.out.println("=== RankMatch ===");
        try {
            do {
                playSession(in, table, computer, stats);
            } while (in.readYesNo("Play again?"));
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed - goodbye.");
            return;
        }
        System.out.println("Thanks for playing!");
    }

    private static void playSession(ConsoleInput in, HighScoreTable table, ComputerPlayer computer, SessionStats stats) {
        int players = in.readInt("Number of players (1-4): ", 1, 4);
        List<GameResult> results = new ArrayList<>();

        for (int i = 1; i <= players; i++) {
            System.out.println("\n--- Player " + i + " ---");
            String name;

            while (true) {
                name = in.readName("Name: ");
                boolean duplicate = false;

                for (GameResult r : results) {
                    if (r.playerName().equalsIgnoreCase(name)) {
                        duplicate = true;
                        break;
                    }
                }

                if (!duplicate) {
                    break;
                }

                System.out.println("Name already taken. Please enter a different name.");
            }
            int matches;
            Rank rank;
            int guess;
            if (ComputerPlayer.isComputerName(name)) {
                name = ComputerPlayer.NAME;
                matches = computer.chooseMatches();
                rank = computer.chooseRank();
                guess = computer.calculateGuess(matches);
                System.out.println("Computer chooses: rank " + rank.symbol() + ", " + matches
                        + " matches, guess " + guess);
            } else {
                matches = in.readInt("Number of rank matches required (2-4): ", Game.MIN_MATCHES, Game.MAX_MATCHES);
                rank = in.readRank("Rank to search for (A,2-10,J,Q,K): ");
                guess = in.readInt("Your guess for the number of cards dealt (1-52): ", 1, 52);
            }
            GameResult result = Game.play(name, rank, matches, guess);
            System.out.println();
            Replay.printGame(result);
            results.add(result);
        }

        String winnerText = winnerText(results);
        System.out.println(winnerText);

        for (GameResult r : results) table.add(r.matchesRequired(), r.playerName(), r.score());
        stats.recordGame(results);
        if (in.readYesNo("View high scores?")) System.out.println(table.format());
        if (in.readYesNo("View session statistics?")) stats.display();
        if (in.readYesNo("View replay?")) Replay.printAll(results, winnerText);
    }

    /**
     * Declares the lowest score the winner; equal lowest scores are reported as a tie.
     */
    static String winnerText(List<GameResult> results) {
        double best = Double.POSITIVE_INFINITY;

        for (GameResult r : results)
            best = Math.min(best, r.score());

        List<String> winners = new ArrayList<>();

        for (GameResult r : results)
            if (r.score() == best)
                winners.add(r.playerName());

        if (results.size() == 1) return "Game over!";

        if (winners.size() == 1)
            return "Winner: " + winners.get(0) + " with " + best;

        return "It's a tie between " + String.join(" and ", winners) + " with " + best;
    }
}
