/** The thirteen ranks of a standard deck, with the text a player types to select each one. */
public enum Rank {
    ACE("A"), TWO("2"), THREE("3"), FOUR("4"), FIVE("5"), SIX("6"), SEVEN("7"),
    EIGHT("8"), NINE("9"), TEN("10"), JACK("J"), QUEEN("Q"), KING("K");

    private final String symbol;

    Rank(String symbol) { this.symbol = symbol; }

    public String symbol() { return symbol; }

    /** Converts user text (case-insensitive, e.g. "k" or "10") to a Rank, or returns null if invalid. */
    public static Rank fromSymbol(String text) {
        if (text == null) return null;
        String t = text.trim();
        for (Rank r : values()) {
            if (r.symbol.equalsIgnoreCase(t)) return r;
        }
        return null;
    }
}
