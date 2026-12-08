import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PullTracker {
    private static final List<Pull> history = new ArrayList<>();

    public static void recordPull(String item) {
        history.add(new Pull(history.size() + 1, item));
    }

    public static String getHistory() {
        if (history.isEmpty()) {
            return "No pulls yet.";
        }

        List<Pull> sortedHistory = new ArrayList<>(history);
        sortedHistory.sort(Comparator
                .comparingInt((Pull pull) -> rarityRank(pull.item))
                .reversed()
                .thenComparingInt(pull -> pull.number));

        StringBuilder output = new StringBuilder();
        for (Pull pull : sortedHistory) {
            output.append(pull.number)
                  .append(". ")
                  .append(pull.item)
                  .append("\n");
        }
        return output.toString();
    }

    private static int rarityRank(String item) {
        if (item.contains("(7★)")) {
            return 7;
        }
        if (item.contains("(5★)")) {
            return 5;
        }
        if (item.contains("(4★)")) {
            return 4;
        }
        if (item.contains("(3★)")) {
            return 3;
        }
        return 0;
    }

    private static class Pull {
        private final int number;
        private final String item;

        private Pull(int number, String item) {
            this.number = number;
            this.item = item;
        }
    }
}
