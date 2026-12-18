import org.junit.jupiter.api.Test;
import java.util.Scanner;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class ConsoleInputTest {

    private ConsoleInput input(String text) {
        return new ConsoleInput(new Scanner(text));
    }

    @Test
    void acceptsValidName() {
        assertEquals("Saugat",
                input("Saugat\n").readName("Name: "));
    }

    @Test
    void rejectsEmptyName() {
        assertEquals("Sam",
                input("\n   \nSam\n").readName("Name: "));
    }

    @Test
    void trimsNameWhitespace() {
        assertEquals("Sam",
                input("  Sam  \n").readName("Name: "));
    }

    @Test
    void acceptsMaximumNameLength() {
        String name = "A".repeat(20);

        assertEquals(name,
                input(name + "\n").readName("Name: "));
    }

    @Test
    void rejectsOverlongName() {
        String invalid = "A".repeat(21);

        assertEquals("Sam",
                input(invalid + "\nSam\n").readName("Name: "));
    }

    @Test
    void rejectsCommaInName() {
        assertEquals("Sam",
                input("Sam,100\nSam\n").readName("Name: "));
    }

    @Test
    void acceptsMinimumInteger() {
        assertEquals(1,
                input("1\n").readInt("Players: ", 1, 4));
    }

    @Test
    void acceptsMaximumInteger() {
        assertEquals(4,
                input("4\n").readInt("Players: ", 1, 4));
    }

    @Test
    void rejectsOutOfRangeIntegers() {
        assertEquals(3,
                input("0\n5\n-1\n3\n")
                        .readInt("Players: ", 1, 4));
    }

    @Test
    void rejectsInvalidNumericInput() {
        assertEquals(2,
                input("abc\n2.5\n\n2\n")
                        .readInt("Players: ", 1, 4));
    }

    @Test
    void rejectsIntegerOverflow() {
        assertEquals(3,
                input("999999999999999\n3\n")
                        .readInt("Players: ", 1, 4));
    }

    @Test
    void acceptsValidRank() {
        assertEquals(Rank.ACE,
                input("A\n").readRank("Rank: "));
    }

    @Test
    void rejectsInvalidRank() {
        assertEquals(Rank.ACE,
                input("1\n55\nA\n").readRank("Rank: "));
    }

    @Test
    void acceptsYesIgnoringCase() {
        assertTrue(input("YES\n").readYesNo("Continue?"));
    }

    @Test
    void acceptsNoIgnoringCase() {
        assertFalse(input("N\n").readYesNo("Continue?"));
    }

    @Test
    void rejectsInvalidYesNoInput() {
        assertTrue(input("maybe\n123\ny\n")
                .readYesNo("Continue?"));
    }

    @Test
    void handlesClosedInput() {
        assertThrows(NoSuchElementException.class,
                () -> input("").readName("Name: "));
    }
}