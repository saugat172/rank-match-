import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WinnerTextTest {

    private static GameResult r(String name, double score) {
        return new GameResult(name, Rank.ACE, 2, 10, List.of(), score);
    }

    @Test
    void singlePlayerHasNoWinnerAnnouncement() {
        assertEquals("Game over!",
                Main.winnerText(List.of(r("a", 5))));
    }

    @Test
    void lowestScoreWins() {
        String s = Main.winnerText(List.of(
                r("a", 1.0), r("b", 7.5), r("c", 3.0)));

        assertEquals("Winner: a with 1.0", s);
    }

    @Test
    void tieIsReported() {
        String s = Main.winnerText(List.of(
                r("a", 1.0), r("b", 1.0), r("c", 4.0)));

        assertEquals("It's a tie between a and b with 1.0", s);
    }

    @Test
    void zeroScoreBeatsPositiveScore() {
        String s = Main.winnerText(List.of(
                r("a", 0.0), r("b", 1.0)));

        assertEquals("Winner: a with 0.0", s);
    }
}