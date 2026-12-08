import java.util.ArrayList;
import java.util.List;

public class GachaPulls {
    private static final double SEVEN_STAR_CHANCE = 0.01;
    private static final PityCount fiveStarPity = new PityCount();
    private static final SevenStarPity sevenStarPity = new SevenStarPity();

    public static String singlePull() {
        return pull(false);
    }

    private static String pull(boolean forceFiveStar) {
        String[] items = GachaItems.getItems();
        double[] weights = GachaItems.getWeights();

        if (items.length != weights.length) {
            throw new IllegalStateException("Each item must have a matching weight.");
        }

        boolean guaranteedSevenStar = sevenStarPity.getCount() >= 179;
        boolean guaranteedFiveStar = fiveStarPity.getCount() >= 89;

        String result;
        if (forceFiveStar) {
            result = drawWeightedItem(items, weights, true);
        } else if (guaranteedSevenStar) {
            result = drawSevenStarItem(items);
        } else if (Math.random() < SEVEN_STAR_CHANCE) {
            result = drawSevenStarItem(items);
        } else if (guaranteedFiveStar) {
            result = drawWeightedItem(items, weights, true);
        } else {
            result = drawWeightedItem(items, weights, false);
        }

        fiveStarPity.recordPull(result.contains("(5★)"));
        sevenStarPity.recordPull(result.contains("(7★)"));
        PullTracker.recordPull(result);
        return result;
    }

    private static String drawSevenStarItem(String[] items) {
        List<String> sevenStarItems = new ArrayList<>();
        for (String item : items) {
            if (item.contains("(7★)")) {
                sevenStarItems.add(item);
            }
        }
        if (sevenStarItems.isEmpty()) {
            throw new IllegalStateException("No 7-star item is available.");
        }

        return sevenStarItems.get((int) (Math.random() * sevenStarItems.size()));
    }

    private static String drawWeightedItem(
            String[] items, double[] weights, boolean guaranteedFiveStar) {
        double totalWeight = 0;
        for (int i = 0; i < items.length; i++) {
            if (!items[i].contains("(7★)")
                    && (!guaranteedFiveStar || items[i].contains("(5★)"))) {
                totalWeight += weights[i];
            }
        }

        if (totalWeight <= 0) {
            throw new IllegalStateException("No eligible items to pull.");
        }

        double roll = Math.random() * totalWeight;
        double cumulativeWeight = 0;
        for (int i = 0; i < items.length; i++) {
            if (items[i].contains("(7★)")
                    || (guaranteedFiveStar && !items[i].contains("(5★)"))) {
                continue;
            }

            cumulativeWeight += weights[i];
            if (roll < cumulativeWeight) {
                return items[i];
            }
        }

        throw new IllegalStateException("Could not select an item.");
    }

    public static String tenPulls() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            boolean resolveFiveBeforeFinalSeven = i == 8
                    && fiveStarPity.getCount() == 88
                    && sevenStarPity.getCount() == 178;
            result.append(pull(resolveFiveBeforeFinalSeven)).append("\n");
        }
        return result.toString();
    }

    public static int getPityCount() {
        return fiveStarPity.getCount();
    }

    public static int getSevenStarPityCount() {
        return sevenStarPity.getCount();
    }
}
