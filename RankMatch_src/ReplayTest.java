import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReplayTest {

    private GameResult sampleResult() {
        return new GameResult("Sam", Rank.ACE, 2, 9,
                List.of(
                        new Card(Rank.ACE, Suit.HEARTS),
                        new Card(Rank.KING, Suit.SPADES),
                        new Card(Rank.ACE, Suit.CLUBS)
                ), 3.0);
    }

    private String captureOutput(Runnable action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(buffer));
            action.run();
        } finally {
            System.setOut(original);
        }

        return buffer.toString();
    }

    @Test
    void displaysPlayerDetails() {
        String text = captureOutput(
                () -> Replay.printGame(sampleResult()));

        assertTrue(text.contains("Player: Sam"));
        assertTrue(text.contains("Rank to search for: A"));
        assertTrue(text.contains("Matches required: 2"));
        assertTrue(text.contains("Guess: 9"));
    }

    @Test
    void displaysEveryDealtCard() {
        GameResult result = sampleResult();

        String text = captureOutput(
                () -> Replay.printGame(result));

        for (Card card : result.dealtCards()) {
            assertTrue(text.contains(card.toString()));
        }

        assertTrue(text.contains("Cards dealt: 3"));
    }

    @Test
    void displaysCorrectRunningMatchCount() {
        String text = captureOutput(
                () -> Replay.printGame(sampleResult()));

        assertTrue(text.matches(
                "(?s).*1\\..*?MATCH\\s+\\(matches: 1\\).*"));

        assertTrue(text.matches(
                "(?s).*2\\.[^\\r\\n]*\\(matches: 1\\).*"));

        assertTrue(text.matches(
                "(?s).*3\\..*?MATCH\\s+\\(matches: 2\\).*"));
    }

    @Test
    void displaysDifferenceAndFinalScore() {
        String text = captureOutput(
                () -> Replay.printGame(sampleResult()));

        assertTrue(text.contains("Absolute difference: |9 - 3| = 6"));
        assertTrue(text.contains("Final score: 3.0"));
    }

    @Test
    void displaysAbsoluteScoreWhenGuessTooLow() {
        GameResult result = new GameResult(
                "Sam", Rank.ACE, 2, 1,
                sampleResult().dealtCards(), 1.0);

        String text = captureOutput(
                () -> Replay.printGame(result));

        assertTrue(text.contains("Absolute difference: |1 - 3| = 2"));
        assertTrue(text.contains("Final score: 1.0"));
    }
    @Test
    void displaysMultiplayerReplay() {
        GameResult first = sampleResult();

        GameResult second = new GameResult(
                "Alex", Rank.ACE, 2, 5,
                first.dealtCards(), 1.0);

        List<GameResult> results = List.of(first, second);
        String winner = Main.winnerText(results);

        String text = captureOutput(
                () -> Replay.printAll(results, winner));

        assertTrue(text.contains("===== REPLAY ====="));
        assertTrue(text.contains("Player: Sam"));
        assertTrue(text.contains("Player: Alex"));
        assertTrue(text.contains("Winner: Alex with 1.0"));

        assertTrue(text.indexOf("Player: Sam")
                < text.indexOf("Player: Alex"));
    }

    @Test
    void displaysTieResult() {
        GameResult first = sampleResult();

        GameResult second = new GameResult(
                "Alex", Rank.ACE, 2, 9,
                first.dealtCards(), 3.0);

        String text = captureOutput(() ->
                Replay.printAll(List.of(first, second),
                        "It's a tie between Sam and Alex with 3.0"));

        assertTrue(text.contains(
                "It's a tie between Sam and Alex with 3.0"));
    }
}