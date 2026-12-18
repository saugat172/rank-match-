import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class ComputerPlayerTest {
    private final ComputerPlayer cp = new ComputerPlayer();

    @Test void nameCheckIsCaseInsensitiveAndTrimmed() {
        assertTrue(ComputerPlayer.isComputerName("Computer"));
        assertTrue(ComputerPlayer.isComputerName("computer"));
        assertTrue(ComputerPlayer.isComputerName("  COMPUTER "));
        assertFalse(ComputerPlayer.isComputerName("Comp"));
        assertFalse(ComputerPlayer.isComputerName("Computer2"));
    }

    @Test void matchesAlwaysBetweenTwoAndFour() {
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            int m = cp.chooseMatches();
            assertTrue(m >= 2 && m <= 4);
            seen.add(m);
        }
        assertEquals(3, seen.size()); //
    }

    @Test void rankIsNeverNull() {
        for (int i = 0; i < 200; i++) assertNotNull(cp.chooseRank());
    }

    @Test void calculatedGuessesMatchExpectedPositions() {
        assertEquals(21, cp.calculateGuess(2));
        assertEquals(32, cp.calculateGuess(3));
        assertEquals(42, cp.calculateGuess(4));
    }

    @Test void guessIsWithinValidRange() {
        for (int m = 2; m <= 4; m++) {
            int g = cp.calculateGuess(m);
            assertTrue(g >= 1 && g <= 52);
        }
    }
}
