import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class DeckTest {
    @Test void newDeckHas52Cards() { assertEquals(52, new Deck().size()); }

    @Test void all52CardsAreUnique() {
        Deck d = new Deck();
        Set<Card> seen = new HashSet<>();
        while (!d.isEmpty()) seen.add(d.deal());
        assertEquals(52, seen.size());
    }

    @Test void dealReducesSize() {
        Deck d = new Deck();
        d.deal();
        assertEquals(51, d.size());
    }

    @Test void dealingFromEmptyDeckThrows() {
        Deck d = new Deck(List.of());
        assertTrue(d.isEmpty());
        assertThrows(IllegalStateException.class, d::deal);
    }

    @Test void sameSeedGivesSameOrder() {
        Deck a = new Deck(new Random(42));
        Deck b = new Deck(new Random(42));
        while (!a.isEmpty()) assertEquals(a.deal(), b.deal());
    }

    @Test void fourCardsOfEachRank() {
        Deck d = new Deck();
        int aces = 0;
        while (!d.isEmpty()) if (d.deal().rank() == Rank.ACE) aces++;
        assertEquals(4, aces);
    }

    @Test void customDeckDealsInGivenOrder() {
        Card first = new Card(Rank.KING, Suit.HEARTS);
        Deck d = new Deck(List.of(first, new Card(Rank.TWO, Suit.CLUBS)));
        assertEquals(first, d.deal());
    }
}
