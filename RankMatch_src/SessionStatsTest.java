import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SessionStatsTest {

    private GameResult result(String name, double score) {
        return new GameResult(name, Rank.ACE, 2,
                25, List.of(), score);
    }

    private String output(SessionStats stats) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(buffer));
            stats.display();
        } finally {
            System.setOut(original);
        }

        return buffer.toString();
    }

    @Test
    void countsCompletedGames() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of(result("Sam", 5)));
        stats.recordGame(List.of(result("Sam", 3)));

        assertTrue(output(stats).contains("Games completed: 2"));
    }

    @Test
    void calculatesAverageScore() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of(result("Sam", 4)));
        stats.recordGame(List.of(result("Sam", 8)));

        assertTrue(output(stats).matches(
                "(?s).*Sam\\s+2\\s+0\\s+6\\.0.*"));
    }

    @Test
    void recordsMultiplayerWinner() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of(
                result("Sam", 8),
                result("Alex", 3)));

        String text = output(stats);

        assertTrue(text.matches(
                "(?s).*Sam\\s+1\\s+0\\s+8\\.0.*"));

        assertTrue(text.matches(
                "(?s).*Alex\\s+1\\s+1\\s+3\\.0.*"));

        assertTrue(text.contains("Session leader: Alex"));
    }

    @Test
    void handlesTiedWinners() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of(
                result("Sam", 5),
                result("Alex", 5)));

        String text = output(stats);

        assertTrue(text.matches(
                "(?s).*Sam\\s+1\\s+1\\s+5\\.0.*"));

        assertTrue(text.matches(
                "(?s).*Alex\\s+1\\s+1\\s+5\\.0.*"));

        assertTrue(text.contains(
                "Session leader: Sam and Alex"));
    }

    @Test
    void singlePlayerDoesNotReceiveWin() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of(result("Sam", 7)));

        assertTrue(output(stats).matches(
                "(?s).*Sam\\s+1\\s+0\\s+7\\.0.*"));

        assertTrue(output(stats).contains(
                "No multiplayer wins yet."));
    }

    @Test
    void handlesNamesIgnoringCase() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of(result("Sam", 4)));
        stats.recordGame(List.of(result("SAM", 6)));

        String text = output(stats);

        assertTrue(text.matches(
                "(?s).*Sam\\s+2\\s+0\\s+5\\.0.*"));

        assertFalse(text.contains("SAM"));
    }

    @Test
    void handlesZeroScore() {
        SessionStats stats = new SessionStats();
        stats.recordGame(List.of(
                result("Sam", 2),
                result("Alex", 0)));

        String text = output(stats);

        assertTrue(text.matches(
                "(?s).*Sam\\s+1\\s+0\\s+2\\.0.*"));
        assertTrue(text.matches(
                "(?s).*Alex\\s+1\\s+1\\s+0\\.0.*"));
        assertTrue(text.contains("Session leader: Alex"));
    }

    @Test
    void ignoresEmptyResults() {
        SessionStats stats = new SessionStats();

        stats.recordGame(List.of());

        assertTrue(output(stats).contains(
                "Games completed: 0"));
    }

    @Test
    void newSessionStartsEmpty() {
        SessionStats first = new SessionStats();
        first.recordGame(List.of(result("Sam", 5)));

        SessionStats second = new SessionStats();

        assertTrue(output(second).contains(
                "Games completed: 0"));

        assertFalse(output(second).contains("Sam"));
    }
}