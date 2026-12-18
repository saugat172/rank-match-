import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RankTest {
    @Test void thirteenRanks() { assertEquals(13, Rank.values().length); }

    @Test void parsesEverySymbol() {
        for (Rank r : Rank.values()) assertEquals(r, Rank.fromSymbol(r.symbol()));
    }

    @Test void parsingIsCaseInsensitive() {
        assertEquals(Rank.KING, Rank.fromSymbol("k"));
        assertEquals(Rank.ACE, Rank.fromSymbol("a"));
    }

    @Test void parsingTrimsWhitespace() { assertEquals(Rank.TEN, Rank.fromSymbol("  10 ")); }

    @Test void invalidInputReturnsNull() {
        assertNull(Rank.fromSymbol("1"));
        assertNull(Rank.fromSymbol("11"));
        assertNull(Rank.fromSymbol("Z"));
        assertNull(Rank.fromSymbol(""));
        assertNull(Rank.fromSymbol(null));
    }
}
