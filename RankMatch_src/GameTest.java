import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private static Card c(Rank r) { return new Card(r, Suit.SPADES); }

    @Test void specificationExampleScoresFourPointFive() {
        assertEquals(4.5, Game.calculateScore(16, 7, 2));
    }

    @Test void absoluteScoreWhenGuessTooLow() {
        assertEquals(2.0, Game.calculateScore(3, 7, 2));
    }

    @Test void zeroScoreWhenGuessExact() {
        assertEquals(0.0, Game.calculateScore(7, 7, 2));
    }

    @Test void scoreRoundedToOneDecimalPlace() {
        assertEquals(3.3, Game.calculateScore(10, 0, 3)); // 3.333...
        assertEquals(3.7, Game.calculateScore(11, 0, 3)); // 3.666...
    }

    @Test void gameStopsOnSecondMatch() {
        Deck d = new Deck(List.of(c(Rank.FOUR), c(Rank.SEVEN), c(Rank.KING), c(Rank.EIGHT),
                c(Rank.NINE), c(Rank.TWO), c(Rank.KING), c(Rank.ACE)));
        GameResult r = Game.play("Adrian", Rank.KING, 2, 16, d);
        assertEquals(7, r.cardsDealt());
        assertEquals(4.5, r.score());
        assertEquals("Adrian", r.playerName());
    }

    @Test void matchesAreOnlyCountedForTargetRank() {
        Deck d = new Deck(List.of(c(Rank.ACE), c(Rank.QUEEN), c(Rank.ACE), c(Rank.ACE)));
        GameResult r = Game.play("p", Rank.ACE, 3, 10, d);
        assertEquals(4, r.cardsDealt());
    }

    @Test void firstTwoCardsCanBothMatch() {
        Deck d = new Deck(List.of(c(Rank.TWO), c(Rank.TWO), c(Rank.FIVE)));
        assertEquals(2, Game.play("p", Rank.TWO, 2, 2, d).cardsDealt());
    }

    @Test void fourMatchesWorks() {
        Deck d = new Deck(List.of(c(Rank.JACK), c(Rank.JACK), c(Rank.JACK), c(Rank.JACK)));
        GameResult r = Game.play("p", Rank.JACK, 4, 44, d);
        assertEquals(4, r.cardsDealt());
        assertEquals(10.0, r.score());
    }

    @Test void invalidMatchCountsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Game.play("p", Rank.ACE, 1, 10));
        assertThrows(IllegalArgumentException.class, () -> Game.play("p", Rank.ACE, 5, 10));
    }

    @Test void realShuffledGameAlwaysTerminatesWithinDeckSize() {
        for (int i = 0; i < 1000; i++) {
            GameResult r = Game.play("p", Rank.QUEEN, 4, 30);
            assertTrue(r.cardsDealt() >= 4 && r.cardsDealt() <= 52);
        }
    }

    @Test void resultListCannotBeModifiedExternally() {
        Deck d = new Deck(List.of(c(Rank.TWO), c(Rank.TWO)));
        GameResult r = Game.play("p", Rank.TWO, 2, 5, d);
        assertThrows(UnsupportedOperationException.class, () -> r.dealtCards().add(c(Rank.ACE)));
    }
}
