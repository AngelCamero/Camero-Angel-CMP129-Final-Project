public class GachaItems {
    private static final String[] items = {
        "The void monarch - Abyssal Sovereign (7★)",
        "The Unbound Champion - Celestial Brawler (7★)",
        "The Cosmic guardian - Astral Sentinel (7★)",
        "Koda Hoshizora - Astral Swordsman (5★)",
        "Flin stryker - Vanguard Sentinel (5★)",
        "Spooder - Eclipse Weaver (5★)",
        "Nebula Katana (5★)",
        "LunaNee - Nebula Tactician (4★)",
        "Magic portal - Comet Striker (4★)",
        "Starfall Edge (4★)",
        "Orbit Recurve (4★)",
        "Common Blade 1 - Iron Squire (3★)",
        "Common Bow 2 - Scout Shortbow (3★)",
        "Common Tome 3 - Novice Grimoire (3★)",
    };

    private static final double[] weights = {
        0.0, 0.0, 0.0,                // 7★
        0.006, 0.006, 0.006, 0.006, // 5★
        0.051, 0.051, 0.051, 0.051, // 4★
        0.943, 0.943, 0.943          // 3★
    };

    public static String[] getItems() {
        return items;
    }

    public static double[] getWeights() {
        return weights;
    }
}
