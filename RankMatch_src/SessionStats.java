import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class SessionStats {

    private int gamesCompleted = 0;
    private final Map<String, PlayerStats> players = new LinkedHashMap<>();

    private static class PlayerStats {
        int played;
        int wins;
        double totalScore;
    }

    public void recordGame(List<GameResult> results) {
        if (results.isEmpty()) {
            return;
        }

        gamesCompleted++;

        double bestScore = Double.POSITIVE_INFINITY;

        for (GameResult result : results) {
            bestScore = Math.min(bestScore, result.score());
        }

        for (GameResult result : results) {
            String playerName = result.playerName();

            for (String existingName : players.keySet()) {
                if (existingName.equalsIgnoreCase(playerName)) {
                    playerName = existingName;
                    break;
                }
            }

            PlayerStats stats = players.computeIfAbsent(
                    playerName, name -> new PlayerStats());

            stats.played++;
            stats.totalScore += result.score();

            if (results.size() > 1 && result.score() == bestScore) {
                stats.wins++;
            }
        }
    }

    public void display() {
        System.out.println("\n===== SESSION STATISTICS =====");
        System.out.println("Games completed: " + gamesCompleted);

        System.out.printf("%-20s %8s %8s %12s%n",
                "Player", "Played", "Wins", "Avg Score");

        int highestWins = -1;
        String leader = "";

        for (Map.Entry<String, PlayerStats> entry : players.entrySet()) {

            PlayerStats stats = entry.getValue();
            double average = stats.totalScore / stats.played;

            System.out.printf("%-20s %8d %8d %12.1f%n",
                    entry.getKey(), stats.played, stats.wins, average);

            if (stats.wins > highestWins) {
                highestWins = stats.wins;
                leader = entry.getKey();
            } else if (stats.wins == highestWins) {
                leader += " and " + entry.getKey();
            }
        }

        if (highestWins > 0) {
            System.out.println("Session leader: " + leader);
        } else {
            System.out.println("No multiplayer wins yet.");
        }

        System.out.println("==============================");
    }
}
