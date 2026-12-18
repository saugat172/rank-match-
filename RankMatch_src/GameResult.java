import java.util.List;
public record GameResult(String playerName, Rank targetRank, int matchesRequired,
                         int guess, List<Card> dealtCards, double score) {

    public GameResult {
        dealtCards = List.copyOf(dealtCards); // defensive copy keeps the record immutable
    }

    public int cardsDealt() { return dealtCards.size(); }
}
