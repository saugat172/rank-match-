/** The four suits of a standard deck. */
public enum Suit {
    SPADES("\u2660"), HEARTS("\u2665"), DIAMONDS("\u2666"), CLUBS("\u2663");

    private final String symbol;

    Suit(String symbol) { this.symbol = symbol; }

    public String symbol() { return symbol; }
}
