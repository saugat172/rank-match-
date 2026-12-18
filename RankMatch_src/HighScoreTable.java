import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Persistent high scores, one list per number of matches (2, 3, 4).
 * File format - one entry per line: matches,score,name
 */
public class HighScoreTable {

    public static final int DISPLAY_SIZE = 5;

    public record Entry(String name, double score) { }

    private final Path file;
    private final Map<Integer, List<Entry>> tables = new TreeMap<>();

    public HighScoreTable(Path file) {
        this.file = file;
        for (int m = Game.MIN_MATCHES; m <= Game.MAX_MATCHES; m++) {
            tables.put(m, new ArrayList<>());
        }
        load();
    }

    public void add(int matches, String name, double score) {
        List<Entry> list = tables.get(matches);
        if (list == null) throw new IllegalArgumentException("Invalid matches: " + matches);
        list.add(new Entry(name, score));
        // List.sort is stable, so on equal scores the earlier entry stays ahead
        list.sort(Comparator.comparingDouble(Entry::score));
        save();
    }

    public List<Entry> top(int matches) {
        List<Entry> list = tables.get(matches);
        return new ArrayList<>(list.subList(0, Math.min(DISPLAY_SIZE, list.size())));
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        for (int m = Game.MIN_MATCHES; m <= Game.MAX_MATCHES; m++) {
            sb.append("--- High Scores: ").append(m).append(" matches ---\n");
            List<Entry> t = top(m);
            if (t.isEmpty()) sb.append("  (no scores yet)\n");
            for (int i = 0; i < t.size(); i++) {
                sb.append(String.format("  %d. %-20s %6.1f%n", i + 1, t.get(i).name(), t.get(i).score()));
            }
        }
        return sb.toString();
    }

    private void load() {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] parts = line.split(",", 3);
                if (parts.length != 3) continue; // skip malformed lines rather than crash
                try {
                    int m = Integer.parseInt(parts[0].trim());
                    double s = Double.parseDouble(parts[1].trim());
                    String name = parts[2].trim();

                    if (tables.containsKey(m)
                            && Double.isFinite(s)
                            && s >= 0
                            && !name.isEmpty()
                            && name.length() <= ConsoleInput.MAX_NAME_LENGTH
                            && !name.contains(",")) {

                        tables.get(m).add(new Entry(name, s));
                    }
                } catch (NumberFormatException ignored) {
                    // corrupt line - skip
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read high score file: " + e.getMessage());
        }
        for (List<Entry> list : tables.values()) {
            list.sort(Comparator.comparingDouble(Entry::score));
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<Integer, List<Entry>> t : tables.entrySet()) {
            for (Entry e : t.getValue()) {
                lines.add(t.getKey() + "," + e.score() + "," + e.name());
            }
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Warning: could not save high scores: " + e.getMessage());
        }
    }
}
