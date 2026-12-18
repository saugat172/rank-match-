import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** The rules of RankMatch for a single player */
public class Game {

    public static final int MIN_MATCHES = 2;
    public static final int MAX_MATCHES = 4;

    private Game() { }

    /** Plays a turn using a brand new shuffled deck. */
    public static GameResult play(String name, Rank target, int matches, int guess) {
        return play(name, target, matches, guess, new Deck());
    }

    /** Plays a turn using the supplied deck  */
    public static GameResult play(String name, Rank target, int matches, int guess, Deck deck) {
        if (matches < MIN_MATCHES || matches > MAX_MATCHES) {
            throw new IllegalArgumentException("Matches must be " + MIN_MATCHES + "-" + MAX_MATCHES);
        }
        List<Card> dealt = new ArrayList<>();
        int found = 0;
        while (found < matches) {
            Card card = deck.deal();
            dealt.add(card);
            if (card.rank() == target) found++;
        }
        return new GameResult(name, target, matches, guess, dealt, calculateScore(guess, dealt.size(), matches));
    }

    /** Absolute difference divided by matches rounded to one decimal place. */
    public static double calculateScore(int guess, int cardsDealt, int matches) {
        double raw = Math.abs(guess - cardsDealt) / (double) matches;
        return BigDecimal.valueOf(raw).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
