import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Simple self-checking test runner. Run its main method; every line prints PASS or FAIL. */
public class ManualTests {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) passed++; else failed++;
        System.out.println((condition ? "PASS  " : "FAIL  ") + name);
    }

    private static Card c(Rank r) { return new Card(r, Suit.SPADES); }

    public static void main(String[] args) throws IOException {
        // ---- Rank ----
        check("Rank: 13 ranks", Rank.values().length == 13);
        check("Rank: 'k' parses to KING", Rank.fromSymbol("k") == Rank.KING);
        check("Rank: ' 10 ' parses to TEN", Rank.fromSymbol(" 10 ") == Rank.TEN);
        check("Rank: 'Z' invalid", Rank.fromSymbol("Z") == null);
        check("Rank: '1' invalid", Rank.fromSymbol("1") == null);
        check("Rank: null invalid", Rank.fromSymbol(null) == null);

        // ---- Deck ----
        Deck d = new Deck();
        check("Deck: 52 cards", d.size() == 52);
        Set<Card> seen = new HashSet<>();
        while (!d.isEmpty()) seen.add(d.deal());
        check("Deck: all 52 cards unique", seen.size() == 52);
        boolean threw = false;
        try {
            d.deal();
        } catch (IllegalStateException e) {
            threw = true;
        }
        check("Deck: dealing from empty deck throws", threw);

        // ---- Score calculation ----
        check("Score: spec example 16,7,2 = 4.5", Game.calculateScore(16, 7, 2) == 4.5);
        check("Score: absolute difference when guess too low", Game.calculateScore(3, 7, 2) == 2.0);
        check("Score: exact guess = 0.0", Game.calculateScore(7, 7, 2) == 0.0);
        check("Score: rounds 3.333 to 3.3", Game.calculateScore(10, 0, 3) == 3.3);
        check("Score: rounds 3.666 to 3.7", Game.calculateScore(11, 0, 3) == 3.7);

        // ---- Game with a fixed deck (spec example) ----
        Deck fixed = new Deck(List.of(c(Rank.FOUR), c(Rank.SEVEN), c(Rank.KING), c(Rank.EIGHT),
                c(Rank.NINE), c(Rank.TWO), c(Rank.KING), c(Rank.ACE)));
        GameResult r = Game.play("Adrian", Rank.KING, 2, 16, fixed);
        check("Game: spec example deals 7 cards", r.cardsDealt() == 7);
        check("Game: spec example score 4.5", r.score() == 4.5);
        Deck four = new Deck(List.of(c(Rank.JACK), c(Rank.JACK), c(Rank.JACK), c(Rank.JACK)));
        check("Game: 4 matches deals 4 cards", Game.play("p", Rank.JACK, 4, 44, four).cardsDealt() == 4);
        threw = false;
        try {
            Game.play("p", Rank.ACE, 5, 10);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("Game: 5 matches rejected", threw);
        threw = false;
        try {
            Game.play("p", Rank.ACE, 1, 10);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("Game: 1 match rejected", threw);
        boolean allOk = true;
        for (int i = 0; i < 1000; i++) {
            int n = Game.play("p", Rank.QUEEN, 4, 30).cardsDealt();
            if (n < 4 || n > 52) allOk = false;
        }
        check("Game: 1000 random games all end within 4-52 cards", allOk);

        // ---- Computer player ----
        ComputerPlayer cp = new ComputerPlayer();
        check("Computer: name check case-insensitive", ComputerPlayer.isComputerName("  cOmPuTeR "));
        check("Computer: 'Comp' is not the computer", !ComputerPlayer.isComputerName("Comp"));
        boolean inRange = true;
        for (int i = 0; i < 500; i++) {
            int m = cp.chooseMatches();
            if (m < 2 || m > 4) inRange = false;
        }
        check("Computer: matches always 2-4", inRange);
        check("Computer: guesses 21/32/42", cp.calculateGuess(2) == 21
                && cp.calculateGuess(3) == 32 && cp.calculateGuess(4) == 42);

        // ---- High score table ----
        Path tmp = Files.createTempFile("scores", ".txt");
        Files.delete(tmp);
        HighScoreTable t = new HighScoreTable(tmp);
        for (int i = 1; i <= 8; i++) t.add(3, "p" + i, i);
        check("HighScores: only top 5 returned", t.top(3).size() == 5);
        check("HighScores: lowest first", t.top(3).get(0).score() == 1.0);
        check("HighScores: tables separate", t.top(2).isEmpty() && t.top(4).isEmpty());
        HighScoreTable reloaded = new HighScoreTable(tmp);
        check("HighScores: persist after reload", reloaded.top(3).size() == 5
                && reloaded.top(3).get(0).name().equals("p1"));
        Files.write(tmp, List.of("garbage", "2,abc,bob", "9,1.0,x", "2,3.5,ok"));
        HighScoreTable corrupt = new HighScoreTable(tmp);
        check("HighScores: corrupt lines skipped", corrupt.top(2).size() == 1);
        threw = false;
        try {
            t.add(5, "x", 1.0);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("HighScores: invalid match count rejected", threw);
        Files.deleteIfExists(tmp);

        // ---- Winner text ----
        // ---- Winner text ----
        GameResult a = new GameResult("a", Rank.ACE, 2, 10, List.of(), 4.0);
        GameResult b = new GameResult("b", Rank.ACE, 2, 10, List.of(), 7.5);
        GameResult e = new GameResult("e", Rank.ACE, 2, 10, List.of(), 4.0);

        check("Winner: lowest score wins",
                Main.winnerText(List.of(a, b)).equals("Winner: a with 4.0"));

        check("Winner: tie reported",
                Main.winnerText(List.of(a, e)).equals("It's a tie between a and e with 4.0"));

        check("Winner: single player",
                Main.winnerText(List.of(a)).equals("Game over!"));
    }
}
