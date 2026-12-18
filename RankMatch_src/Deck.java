import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** A shuffled 52-card deck. Cards are dealt from the top */
public class Deck {
    private final Deque<Card> cards;

    public Deck() { this(new Random()); }

    /** Seedable constructor so  tests builds a predictable deck. */
    public Deck(Random random) {
        List<Card> all = new ArrayList<>(52);
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                all.add(new Card(r, s));
            }
        }
        Collections.shuffle(all, random);
        cards = new ArrayDeque<>(all);
    }

    /** Test-only style constructor: a deck with exactly the given cards in the given order. */
    public Deck(List<Card> orderedCards) {
        cards = new ArrayDeque<>(orderedCards);
    }

    public boolean isEmpty() { return cards.isEmpty(); }

    public int size() { return cards.size(); }

    public Card deal() {
        Card c = cards.pollFirst();
        if (c == null) throw new IllegalStateException("Deck is empty");
        return c;
    }
}
